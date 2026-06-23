package cn.iocoder.yudao.module.system.controller.app.iot;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 APP - IoT 工作流配置")
@RestController
@RequestMapping("/iot/terminal/workflow/config")
@Validated
public class AppIotWorkflowConfigController {

    @Resource
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void initTable() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS app_iot_workflow_config (
                    id VARCHAR(80) PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    tenant_id BIGINT,
                    config_json TEXT NOT NULL,
                    create_time TIMESTAMP NOT NULL,
                    update_time TIMESTAMP NOT NULL
                )
                """);
    }

    @GetMapping
    @Operation(summary = "获取我的工作流配置")
    public CommonResult<WorkflowConfigRespVO> getConfig() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long tenantId = TenantContextHolder.getTenantId();
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT config_json, update_time
                FROM app_iot_workflow_config
                WHERE id = ?
                """, configId(userId, tenantId));
        if (rows.isEmpty()) {
            return success(WorkflowConfigRespVO.empty());
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> config = JsonUtils.parseMap(String.valueOf(row.get("config_json")));
        WorkflowConfigRespVO vo = WorkflowConfigRespVO.from(config);
        vo.setUpdateTime(String.valueOf(row.get("update_time")));
        return success(vo);
    }

    @PutMapping
    @Operation(summary = "保存我的工作流配置")
    public CommonResult<WorkflowConfigRespVO> saveConfig(@Valid @RequestBody WorkflowConfigSaveReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long tenantId = TenantContextHolder.getTenantId();
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> config = Map.of(
                "workflows", reqVO.getWorkflows(),
                "forwardRuleWorkflowBindings", reqVO.getForwardRuleWorkflowBindings() != null
                        ? reqVO.getForwardRuleWorkflowBindings() : Collections.emptyMap()
        );
        String configJson = JsonUtils.toJsonString(config);
        String id = configId(userId, tenantId);

        int updated = jdbcTemplate.update("""
                UPDATE app_iot_workflow_config
                SET config_json = ?, update_time = ?
                WHERE id = ?
                """, configJson, now, id);
        if (updated == 0) {
            jdbcTemplate.update("""
                    INSERT INTO app_iot_workflow_config (id, user_id, tenant_id, config_json, create_time, update_time)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, id, userId, tenantId, configJson, now, now);
        }
        WorkflowConfigRespVO vo = WorkflowConfigRespVO.from(config);
        vo.setUpdateTime(now.toString());
        return success(vo);
    }

    private static String configId(Long userId, Long tenantId) {
        return (tenantId == null ? 0 : tenantId) + ":" + userId;
    }

    @Data
    public static class WorkflowConfigSaveReqVO {
        @NotNull(message = "工作流配置不能为空")
        private List<Map<String, Object>> workflows;
        private Map<String, Object> forwardRuleWorkflowBindings;
    }

    @Data
    public static class WorkflowConfigRespVO {
        private List<Object> workflows;
        private Map<String, Object> forwardRuleWorkflowBindings;
        private String updateTime;

        static WorkflowConfigRespVO empty() {
            WorkflowConfigRespVO vo = new WorkflowConfigRespVO();
            vo.setWorkflows(Collections.emptyList());
            vo.setForwardRuleWorkflowBindings(Collections.emptyMap());
            return vo;
        }

        static WorkflowConfigRespVO from(Map<String, Object> config) {
            WorkflowConfigRespVO vo = empty();
            if (config == null) {
                return vo;
            }
            Object workflows = config.get("workflows");
            if (workflows instanceof List<?>) {
                vo.setWorkflows((List<Object>) workflows);
            }
            Object bindings = config.get("forwardRuleWorkflowBindings");
            if (bindings instanceof Map<?, ?>) {
                vo.setForwardRuleWorkflowBindings((Map<String, Object>) bindings);
            }
            return vo;
        }
    }

}
