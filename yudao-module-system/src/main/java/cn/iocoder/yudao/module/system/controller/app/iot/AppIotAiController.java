package cn.iocoder.yudao.module.system.controller.app.iot;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 APP - IoT AI 对话")
@RestController
@RequestMapping("/iot/terminal/ai")
@Validated
@Slf4j
public class AppIotAiController {

    private static final String ROLE_USER = "user";
    private static final String ROLE_ASSISTANT = "assistant";

    @Value("${iot.ai.agent-url:http://127.0.0.1:8000}")
    private String agentUrl;

    @Value("${iot.ai.internal-secret:}")
    private String internalSecret;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void initTables() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS app_iot_ai_conversation (
                    id VARCHAR(64) PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    tenant_id BIGINT,
                    title VARCHAR(200) NOT NULL,
                    deleted BOOLEAN NOT NULL DEFAULT FALSE,
                    create_time TIMESTAMP NOT NULL,
                    update_time TIMESTAMP NOT NULL
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS app_iot_ai_message (
                    id VARCHAR(64) PRIMARY KEY,
                    conversation_id VARCHAR(64) NOT NULL,
                    user_id BIGINT NOT NULL,
                    tenant_id BIGINT,
                    role VARCHAR(20) NOT NULL,
                    content TEXT NOT NULL,
                    create_time TIMESTAMP NOT NULL
                )
                """);
    }

    @GetMapping("/conversations")
    @Operation(summary = "获取 AI 会话列表")
    public CommonResult<List<AiConversationRespVO>> listConversations() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, title, create_time, update_time
                FROM app_iot_ai_conversation
                WHERE user_id = ? AND deleted = FALSE
                ORDER BY update_time DESC
                LIMIT 50
                """, userId);
        return success(rows.stream().map(this::toConversationVO).toList());
    }

    @GetMapping("/conversations/{conversationId}/messages")
    @Operation(summary = "获取 AI 会话消息")
    public CommonResult<List<AiMessageRespVO>> listMessages(@PathVariable String conversationId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        assertConversationOwner(userId, conversationId);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, role, content, create_time
                FROM app_iot_ai_message
                WHERE user_id = ? AND conversation_id = ?
                ORDER BY create_time ASC
                """, userId, conversationId);
        return success(rows.stream().map(this::toMessageVO).toList());
    }

    @DeleteMapping("/conversations/{conversationId}")
    @Operation(summary = "删除 AI 会话")
    public CommonResult<Boolean> deleteConversation(@PathVariable String conversationId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        jdbcTemplate.update("""
                UPDATE app_iot_ai_conversation
                SET deleted = TRUE, update_time = ?
                WHERE user_id = ? AND id = ?
                """, LocalDateTime.now(), userId, conversationId);
        return success(true);
    }

    @DeleteMapping("/conversations")
    @Operation(summary = "清空 AI 会话")
    public CommonResult<Boolean> clearConversations() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        jdbcTemplate.update("""
                UPDATE app_iot_ai_conversation
                SET deleted = TRUE, update_time = ?
                WHERE user_id = ?
                """, LocalDateTime.now(), userId);
        return success(true);
    }

    @PostMapping("/chat")
    @Operation(summary = "AI 对话（非流式兼容）")
    public CommonResult<AiChatRespVO> chat(@Valid @RequestBody AiChatReqVO reqVO, HttpServletRequest request) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long tenantId = TenantContextHolder.getTenantId();
        String authorization = obtainUserAuthorization(request);
        String tenantHeader = obtainTenantHeader(request, tenantId);
        String conversationId = ensureConversation(userId, tenantId, reqVO);
        saveMessage(userId, tenantId, conversationId, ROLE_USER, reqVO.getMessage());

        AiChatRespVO response = callAgentChat(reqVO, authorization, tenantHeader, conversationId);
        saveMessage(userId, tenantId, conversationId, ROLE_ASSISTANT, response.getContent());
        touchConversation(conversationId);
        return success(response);
    }

    @PostMapping("/simple_chat")
    @Operation(summary = "工作流用ai简单对话")
    public CommonResult<Map<String, Object>> simpleChat(@Valid @RequestBody AppIotAiController.SimpleChatReqVO reqVO,
                                                        HttpServletRequest request) {
        Long tenantId = TenantContextHolder.getTenantId();
        String authorization = obtainUserAuthorization(request);
        String tenantHeader = obtainTenantHeader(request, tenantId);
        try {
            HttpURLConnection connection = openAgentConnection("/simple_chat", authorization, tenantHeader,
                    IdUtil.fastSimpleUUID());
            writeJson(connection, Map.of("message", reqVO.getMessage()));
            String body = readBody(connection);
            return success(JsonUtils.parseMap(body));
        } catch (Exception ex) {
            throw new RuntimeException("AI 对话失败：" + ex.getMessage(), ex);
        }
    }

    @PostMapping("/chat/stream")
    @Operation(summary = "AI 对话（SSE 流式）")
    public SseEmitter chatStream(@Valid @RequestBody AiChatReqVO reqVO, HttpServletRequest request) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long tenantId = TenantContextHolder.getTenantId();
        String authorization = obtainUserAuthorization(request);
        String tenantHeader = obtainTenantHeader(request, tenantId);
        String conversationId = ensureConversation(userId, tenantId, reqVO);
        saveMessage(userId, tenantId, conversationId, ROLE_USER, reqVO.getMessage());

        SseEmitter emitter = new SseEmitter(0L);
        CompletableFuture.runAsync(() -> proxyAgentStream(reqVO, authorization, tenantHeader, userId, tenantId,
                conversationId, emitter));
        return emitter;
    }

    private void proxyAgentStream(AiChatReqVO reqVO, String authorization, String tenantHeader, Long userId,
                                  Long tenantId, String conversationId, SseEmitter emitter) {
        StringBuilder assistant = new StringBuilder();
        try {
            sendSseJson(emitter, "meta", Map.of("conversationId", conversationId));
            HttpURLConnection connection = openAgentConnection("/chat/stream", authorization, tenantHeader,
                    conversationId);
            writeJson(connection, buildAgentBody(reqVO, conversationId));

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String event = "message";
                StringBuilder data = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isEmpty()) {
                        if (!data.isEmpty()) {
                            handleAgentEvent(event, data.toString(), assistant, emitter);
                        }
                        event = "message";
                        data.setLength(0);
                    } else if (line.startsWith("event:")) {
                        event = line.substring("event:".length()).trim();
                    } else if (line.startsWith("data:")) {
                        if (!data.isEmpty()) {
                            data.append('\n');
                        }
                        data.append(readSseDataValue(line));
                    }
                }
            }
            if (!assistant.isEmpty()) {
                saveMessage(userId, tenantId, conversationId, ROLE_ASSISTANT, assistant.toString());
                touchConversation(conversationId);
            }
            sendSseJson(emitter, "done", Map.of(
                    "conversationId", conversationId,
                    "content", assistant.toString()
            ));
            emitter.complete();
        } catch (Exception ex) {
            log.error("[chatStream][conversationId({}) proxy failed]", conversationId, ex);
            try {
                sendSseJson(emitter, "error", Map.of("message", ex.getMessage()));
            } catch (IOException ignored) {
                // ignore
            }
            emitter.complete();
        }
    }

    private void handleAgentEvent(String event, String data, StringBuilder assistant, SseEmitter emitter) throws IOException {
        if ("token".equals(event)) {
            String token = parseSseString(data);
            assistant.append(token);
            sendSseJson(emitter, "token", token);
        } else if ("error".equals(event)) {
            sendSseJson(emitter, "error", parseSseObject(data));
        }
    }

    private void sendSseJson(SseEmitter emitter, String event, Object data) throws IOException {
        emitter.send(SseEmitter.event().name(event).data(JsonUtils.toJsonString(data)));
    }

    private String readSseDataValue(String line) {
        String value = line.substring("data:".length());
        return value.startsWith(" ") ? value.substring(1) : value;
    }

    private AiChatRespVO callAgentChat(AiChatReqVO reqVO, String authorization, String tenantHeader,
                                       String conversationId) {
        try {
            HttpURLConnection connection = openAgentConnection("/chat", authorization, tenantHeader, conversationId);
            writeJson(connection, buildAgentBody(reqVO, conversationId));
            String body = readBody(connection);
            return JsonUtils.parseObject(body, AiChatRespVO.class);
        } catch (Exception ex) {
            throw new RuntimeException("AI Agent 调用失败：" + ex.getMessage(), ex);
        }
    }

    private HttpURLConnection openAgentConnection(String path, String authorization, String tenantHeader,
                                                  String conversationId) throws IOException {
        URL url = new URL(agentUrl.replaceAll("/$", "") + path);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(0);
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        connection.setRequestProperty("Accept", path.endsWith("/stream") ? "text/event-stream" : "application/json");
        if (StrUtil.isNotBlank(internalSecret)) {
            connection.setRequestProperty("X-Internal-Secret", internalSecret);
        }
        if (StrUtil.isNotBlank(authorization)) {
            connection.setRequestProperty("X-User-Authorization", authorization);
        }
        if (StrUtil.isNotBlank(tenantHeader)) {
            connection.setRequestProperty("tenant-id", tenantHeader);
        }
        connection.setRequestProperty("X-Conversation-Id", conversationId);
        log.info("[openAgentConnection][path({}) conversationId({}) authorizationPresent({}) tenantId({})]",
                path, conversationId, StrUtil.isNotBlank(authorization), tenantHeader);
        return connection;
    }

    private String obtainUserAuthorization(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (StrUtil.isBlank(authorization)) {
            authorization = request.getParameter("token");
        }
        if (StrUtil.isBlank(authorization)) {
            return null;
        }
        return StrUtil.startWithIgnoreCase(authorization, "Bearer ") ? authorization : "Bearer " + authorization;
    }

    private String obtainTenantHeader(HttpServletRequest request, Long tenantId) {
        String tenantHeader = request.getHeader("tenant-id");
        return StrUtil.blankToDefault(tenantHeader, tenantId != null ? String.valueOf(tenantId) : null);
    }

    private Map<String, Object> buildAgentBody(AiChatReqVO reqVO, String conversationId) {
        return Map.of(
                "message", reqVO.getMessage(),
                "conversationId", conversationId,
                "history", reqVO.getHistory() != null ? reqVO.getHistory() : List.of()
        );
    }

    private void writeJson(HttpURLConnection connection, Object body) throws IOException {
        byte[] bytes = JsonUtils.toJsonString(body).getBytes(StandardCharsets.UTF_8);
        connection.setRequestProperty("Content-Length", String.valueOf(bytes.length));
        try (OutputStream output = connection.getOutputStream()) {
            output.write(bytes);
        }
    }

    private String readBody(HttpURLConnection connection) throws IOException {
        InputStream input = connection.getResponseCode() >= 400 ? connection.getErrorStream() : connection.getInputStream();
        try (InputStream in = input) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String parseSseString(String data) {
        if (StrUtil.isBlank(data)) {
            return "";
        }
        String trimmed = data.trim();
        if (!StrUtil.startWith(trimmed, "\"")) {
            return data;
        }
        if (!StrUtil.endWith(trimmed, "\"") || trimmed.length() < 2) {
            return data;
        }
        try {
            return JsonUtils.parseObject(trimmed, String.class);
        } catch (Exception ignored) {
            return data;
        }
    }

    private Object parseSseObject(String data) {
        try {
            return JsonUtils.parseMap(data);
        } catch (Exception ignored) {
            return Map.of("message", data);
        }
    }

    private String ensureConversation(Long userId, Long tenantId, AiChatReqVO reqVO) {
        String conversationId = reqVO.getConversationId();
        if (StrUtil.isNotBlank(conversationId) && existsConversation(userId, conversationId)) {
            return conversationId;
        }
        String id = StrUtil.blankToDefault(conversationId, IdUtil.fastSimpleUUID());
        LocalDateTime now = LocalDateTime.now();
        jdbcTemplate.update("""
                INSERT INTO app_iot_ai_conversation (id, user_id, tenant_id, title, deleted, create_time, update_time)
                VALUES (?, ?, ?, ?, FALSE, ?, ?)
                """, id, userId, tenantId, buildTitle(reqVO.getMessage()), now, now);
        return id;
    }

    private boolean existsConversation(Long userId, String conversationId) {
        Long count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM app_iot_ai_conversation
                WHERE user_id = ? AND id = ? AND deleted = FALSE
                """, Long.class, userId, conversationId);
        return count != null && count > 0;
    }

    private void assertConversationOwner(Long userId, String conversationId) {
        if (!existsConversation(userId, conversationId)) {
            throw new IllegalArgumentException("会话不存在或无权访问");
        }
    }

    private String buildTitle(String message) {
        String title = StrUtil.blankToDefault(message, "新会话").replaceAll("\\s+", " ").trim();
        return title.length() > 32 ? title.substring(0, 32) + "..." : title;
    }

    private void saveMessage(Long userId, Long tenantId, String conversationId, String role, String content) {
        jdbcTemplate.update("""
                INSERT INTO app_iot_ai_message (id, conversation_id, user_id, tenant_id, role, content, create_time)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, IdUtil.fastSimpleUUID(), conversationId, userId, tenantId, role,
                StrUtil.blankToDefault(content, ""), LocalDateTime.now());
    }

    private void touchConversation(String conversationId) {
        jdbcTemplate.update("UPDATE app_iot_ai_conversation SET update_time = ? WHERE id = ?",
                LocalDateTime.now(), conversationId);
    }

    private AiConversationRespVO toConversationVO(Map<String, Object> row) {
        AiConversationRespVO vo = new AiConversationRespVO();
        vo.setId(String.valueOf(row.get("id")));
        vo.setTitle(String.valueOf(row.get("title")));
        vo.setCreateTime(String.valueOf(row.get("create_time")));
        vo.setUpdateTime(String.valueOf(row.get("update_time")));
        return vo;
    }

    private AiMessageRespVO toMessageVO(Map<String, Object> row) {
        AiMessageRespVO vo = new AiMessageRespVO();
        vo.setId(String.valueOf(row.get("id")));
        vo.setRole(String.valueOf(row.get("role")));
        vo.setContent(String.valueOf(row.get("content")));
        vo.setCreateTime(String.valueOf(row.get("create_time")));
        return vo;
    }

    @Data
    public static class AiChatReqVO {
        @NotBlank(message = "消息不能为空")
        private String message;
        private String conversationId;
        private List<AiChatMessageVO> history;
    }

    @Data
    public static class SimpleChatReqVO {
        @NotBlank(message = "消息不能为空")
        private String message;
    }

    @Data
    public static class AiChatMessageVO {
        private String role;
        private String content;
    }

    @Data
    public static class AiChatRespVO {
        private String conversationId;
        private String content;
    }

    @Data
    public static class AiConversationRespVO {
        private String id;
        private String title;
        private String createTime;
        private String updateTime;
    }

    @Data
    public static class AiMessageRespVO {
        private String id;
        private String role;
        private String content;
        private String createTime;
    }

}
