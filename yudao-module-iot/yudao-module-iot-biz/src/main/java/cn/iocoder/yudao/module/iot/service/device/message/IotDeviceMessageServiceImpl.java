package cn.iocoder.yudao.module.iot.service.device.message;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.iot.controller.admin.device.vo.message.IotDeviceMessagePageReqVO;
import cn.iocoder.yudao.module.iot.controller.admin.statistics.vo.IotStatisticsDeviceMessageReqVO;
import cn.iocoder.yudao.module.iot.controller.admin.statistics.vo.IotStatisticsDeviceMessageSummaryByDateRespVO;
import cn.iocoder.yudao.module.iot.core.enums.IotDeviceMessageMethodEnum;
import cn.iocoder.yudao.module.iot.core.enums.device.IotDeviceStateEnum;
import cn.iocoder.yudao.module.iot.core.mq.message.IotDeviceMessage;
import cn.iocoder.yudao.module.iot.core.mq.producer.IotDeviceMessageProducer;
import cn.iocoder.yudao.module.iot.core.topic.IotDeviceIdentity;
import cn.iocoder.yudao.module.iot.core.topic.event.IotDeviceEventPostReqDTO;
import cn.iocoder.yudao.module.iot.core.topic.property.IotDevicePropertyPackPostReqDTO;
import cn.iocoder.yudao.module.iot.core.topic.property.IotDevicePropertyPostReqDTO;
import cn.iocoder.yudao.module.iot.core.util.IotDeviceMessageUtils;
import cn.iocoder.yudao.module.iot.dal.dataobject.device.IotDeviceDO;
import cn.iocoder.yudao.module.iot.dal.dataobject.device.IotDeviceMessageDO;
import cn.iocoder.yudao.module.iot.dal.timescaledb.IotDeviceMessageMapper;
import cn.iocoder.yudao.module.iot.service.device.IotDeviceService;
import cn.iocoder.yudao.module.iot.service.device.property.IotDevicePropertyService;
import cn.iocoder.yudao.module.iot.service.ota.IotOtaTaskRecordService;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotDeviceDO;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotNotificationRuleDO;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotReminderLogDO;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotTaskRuleDO;
import cn.iocoder.yudao.module.system.dal.mysql.iot.AppIotDeviceMapper;
import cn.iocoder.yudao.module.system.dal.mysql.iot.AppIotNotificationRuleMapper;
import cn.iocoder.yudao.module.system.dal.mysql.iot.AppIotReminderLogMapper;
import cn.iocoder.yudao.module.system.dal.mysql.iot.AppIotTaskRuleMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.base.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.CRC32;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.iot.enums.ErrorCodeConstants.DEVICE_DOWNSTREAM_FAILED_SERVER_ID_NULL;

/**
 * IoT 设备消息 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class IotDeviceMessageServiceImpl implements IotDeviceMessageService {

    @Resource
    private IotDeviceService deviceService;
    @Resource
    private IotDevicePropertyService devicePropertyService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private IotOtaTaskRecordService otaTaskRecordService;

    @Resource
    private IotDeviceMessageMapper deviceMessageMapper;

    @Resource
    private IotDeviceMessageProducer deviceMessageProducer;
    @Resource
    private AppIotDeviceMapper appIotDeviceMapper;
    @Resource
    private AppIotTaskRuleMapper appIotTaskRuleMapper;
    @Resource
    private AppIotNotificationRuleMapper appIotNotificationRuleMapper;
    @Resource
    private AppIotReminderLogMapper appIotReminderLogMapper;

    private static final DateTimeFormatter ESP_CONFIG_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void defineDeviceMessageTable() {
        if (StrUtil.isNotEmpty(deviceMessageMapper.showTable())) {
            log.info("[defineDeviceMessageTable][设备消息hypertable已存在，创建跳过]");
            return;
        }
        log.info("[defineDeviceMessageTable][设备消息hypertable不存在，创建开始...]");
        deviceMessageMapper.createTable();
        log.info("[defineDeviceMessageTable][设备消息hypertable不存在，创建成功]");
    }

    @Async
    public void createDeviceLogAsync(IotDeviceMessage message) {
        IotDeviceMessageDO messageDO = BeanUtils.toBean(message, IotDeviceMessageDO.class)
                .setUpstream(IotDeviceMessageUtils.isUpstreamMessage(message))
                .setReply(IotDeviceMessageUtils.isReplyMessage(message))
                .setIdentifier(IotDeviceMessageUtils.getIdentifier(message));
        if (message.getParams() != null) {
            messageDO.setParams(JsonUtils.toJsonString(messageDO.getParams()));
        }
        if (messageDO.getData() != null) {
            messageDO.setData(JsonUtils.toJsonString(messageDO.getData()));
        }
        if (messageDO.getTs() == null) {
            messageDO.setTs(System.currentTimeMillis());
        }
        try {
            deviceMessageMapper.insert(messageDO);
        } catch (Exception ex) {
            // 特殊：@Async 方法的异常默认会被 handler 吞掉，这里显式记录便于排查
            log.error("[createDeviceLogAsync][消息日志写入失败 deviceId({}) messageId({}) paramsLen({}) dataLen({})]",
                    messageDO.getDeviceId(), messageDO.getId(),
                    StrUtil.length((String) messageDO.getParams()),
                    StrUtil.length((String) messageDO.getData()), ex);
        }
    }

    @Override
    public IotDeviceMessage sendDeviceMessage(IotDeviceMessage message) {
        IotDeviceDO device = deviceService.validateDeviceExists(message.getDeviceId());
        return sendDeviceMessage(message, device);
    }

    @Override
    public IotDeviceMessage sendDeviceMessage(IotDeviceMessage message, IotDeviceDO device) {
        return sendDeviceMessage(message, device, null);
    }

    private IotDeviceMessage sendDeviceMessage(IotDeviceMessage message, IotDeviceDO device, String serverId) {
        // 1. 补充信息
        appendDeviceMessage(message, device);

        // 2.1 情况一：发送上行消息
        boolean upstream = IotDeviceMessageUtils.isUpstreamMessage(message);
        if (upstream) {
            deviceMessageProducer.sendDeviceMessage(message);
            return message;
        }

        // 2.2 情况二：发送下行消息
        // 如果是下行消息，需要校验 serverId 存在
        // TODO 芋艿：【设计】下行消息需要区分 PUSH 和 PULL 模型
        // 1. PUSH 模型：适用于 MQTT 等长连接协议。通过 serverId 将消息路由到指定网关，实时推送。
        // 2. PULL 模型：适用于 HTTP 等短连接协议。设备无固定 serverId，无法主动推送。
        // 解决方案：
        // 当 serverId 不存在时，将下行消息存入“待拉取消息表”（例如 iot_device_pull_message）。
        // 设备端通过定时轮询一个新增的 API（例如 /iot/message/pull）来拉取属于自己的消息。
        if (StrUtil.isEmpty(serverId)) {
            serverId = devicePropertyService.getDeviceServerId(device.getId());
            if (StrUtil.isEmpty(serverId)) {
                throw exception(DEVICE_DOWNSTREAM_FAILED_SERVER_ID_NULL);
            }
        }
        deviceMessageProducer.sendDeviceMessageToGateway(serverId, message);
        // 特殊：记录消息日志。原因：上行消息，消费时，已经会记录；下行消息，因为消费在 Gateway 端，所以需要在这里记录
        getSelf().createDeviceLogAsync(message);
        return message;
    }

    /**
     * 补充消息的后端字段
     *
     * @param message 消息
     * @param device  设备信息
     */
    private void appendDeviceMessage(IotDeviceMessage message, IotDeviceDO device) {
        message.setId(IotDeviceMessageUtils.generateMessageId()).setReportTime(LocalDateTime.now())
                .setDeviceId(device.getId()).setTenantId(device.getTenantId());
        // 特殊：如果设备没有指定 requestId，则使用 messageId
        if (StrUtil.isEmpty(message.getRequestId())) {
            message.setRequestId(message.getId());
        }
    }

    @Override
    public void handleUpstreamDeviceMessage(IotDeviceMessage message, IotDeviceDO device) {
        // 1. 处理消息
        Object replyData = null;
        ServiceException serviceException = null;
        try {
            replyData = handleUpstreamDeviceMessage0(message, device);
        } catch (ServiceException ex) {
            serviceException = ex;
            log.warn("[handleUpstreamDeviceMessage][message({}) 业务异常]", message, serviceException);
        } catch (Exception ex) {
            log.error("[handleUpstreamDeviceMessage][message({}) 发生异常]", message, ex);
            throw ex;
        }

        // 2. 记录消息
        getSelf().createDeviceLogAsync(message);

        // 3. 回复消息。前提：非 _reply 消息、非禁用回复的消息
        if (IotDeviceMessageUtils.isReplyMessage(message)
                || IotDeviceMessageMethodEnum.isReplyDisabled(message.getMethod())
                || StrUtil.isEmpty(message.getServerId())) {
            return;
        }
        try {
            IotDeviceMessage replyMessage = IotDeviceMessage.replyOf(message.getRequestId(), message.getMethod(), replyData,
                    serviceException != null ? serviceException.getCode() : null,
                    serviceException != null ? serviceException.getMessage() : null);
            sendDeviceMessage(replyMessage, device, message.getServerId());
        } catch (Exception ex) {
            log.error("[handleUpstreamDeviceMessage][message({}) 回复消息失败]", message, ex);
        }
    }

    // TODO @芋艿：可优化：未来逻辑复杂后，可以独立拆除 Processor 处理器
    private Object handleUpstreamDeviceMessage0(IotDeviceMessage message, IotDeviceDO device) {
        // 设备上下线
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.STATE_UPDATE.getMethod())) {
            String stateStr = IotDeviceMessageUtils.getIdentifier(message);
            assert stateStr != null;
            Assert.notEmpty(stateStr, "设备状态不能为空");
            Integer state = Integer.valueOf(stateStr);
            deviceService.updateDeviceState(device, state);
            syncAppDeviceOnlineInfo(device, state, message);
            return null;
        }

        // 属性上报（兼容 thing.property.post 和 thing.event.property.post 两种 method）
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.PROPERTY_POST.getMethod())
                || Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.PROPERTY_EVENT_POST.getMethod())) {
            syncAppDeviceOnlineInfo(device, IotDeviceStateEnum.ONLINE.getState(), message);
            devicePropertyService.saveDeviceProperty(device, message);
            return null;
        }

        // esp 配置拉取
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.EVENT_PULL_CONFIG.getMethod())) {
            return handlePullConfigMessage(message, device);
        }

        // ESP 待办规则状态上报
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.EVENT_REMINDER_RULE_STATUS_POST.getMethod())) {
            handleReminderRuleStatusMessage(message, device);
            return null;
        }

        // ESP 普通提醒事件上报，例如久坐提醒、远程提醒
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.EVENT_POST.getMethod())) {
            handleReminderEventMessage(message, device);
            return null;
        }

        // 批量上报（属性+事件+子设备）
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.PROPERTY_PACK_POST.getMethod())) {
            handlePackMessage(message, device);
            return null;
        }

        // OTA 上报升级进度
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.OTA_PROGRESS.getMethod())) {
            otaTaskRecordService.updateOtaRecordProgress(device, message);
            return null;
        }

        // 添加拓扑关系
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.TOPO_ADD.getMethod())) {
            return deviceService.handleTopoAddMessage(message, device);
        }
        // 删除拓扑关系
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.TOPO_DELETE.getMethod())) {
            return deviceService.handleTopoDeleteMessage(message, device);
        }
        // 获取拓扑关系
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.TOPO_GET.getMethod())) {
            return deviceService.handleTopoGetMessage(device);
        }

        // 子设备动态注册
        if (Objects.equal(message.getMethod(), IotDeviceMessageMethodEnum.SUB_DEVICE_REGISTER.getMethod())) {
            return deviceService.handleSubDeviceRegisterMessage(message, device);
        }

        return null;
    }

    private void syncAppDeviceOnlineInfo(IotDeviceDO device, Integer state, IotDeviceMessage message) {
        String deviceCode = device.getProductKey() + "." + device.getDeviceName();
        AppIotDeviceDO appDevice = appIotDeviceMapper.selectByDeviceId(deviceCode);
        if (appDevice == null) {
            return;
        }

        boolean online = IotDeviceStateEnum.ONLINE.getState().equals(state);
        appDevice.setOnlineStatus(online ? 1 : 0);
        if (online) {
            appDevice.setLastHeartbeatTime(LocalDateTime.now());
        }

        String ipAddress = firstNotBlank(
                readStringParam(message.getParams(), "ipAddress"),
                readStringParam(message.getParams(), "ip"));
        if (StrUtil.isNotBlank(ipAddress)) {
            appDevice.setIpAddress(ipAddress);
        }

        String firmwareVersion = firstNotBlank(
                readStringParam(message.getParams(), "firmwareVersion"),
                readStringParam(message.getParams(), "firmware"));
        if (StrUtil.isNotBlank(firmwareVersion)) {
            appDevice.setFirmwareVersion(firmwareVersion);
        }

        appIotDeviceMapper.updateById(appDevice);
    }

    private Map<String, Object> handlePullConfigMessage(IotDeviceMessage message, IotDeviceDO device) {
        String deviceCode = device.getProductKey() + "." + device.getDeviceName();
        Map<String, Object> config = buildEspConfig(deviceCode);
        String serverStateCode = calculateStateCode(config);
        String clientStateCode = readStringParam(message.getParams(), "stateCode");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("stateCode", serverStateCode);
        result.put("serverEpochMs", System.currentTimeMillis());
        result.put("needUpdate", StrUtil.isBlank(clientStateCode) || !Objects.equal(clientStateCode, serverStateCode));
        if (Boolean.TRUE.equals(result.get("needUpdate"))) {
            result.put("config", config);
        }
        return result;
    }

    private Map<String, Object> buildEspConfig(String deviceCode) {
        Map<String, Object> config = new LinkedHashMap<>();

        AppIotDeviceDO appDevice = appIotDeviceMapper.selectByDeviceId(deviceCode);
        Map<String, Object> deviceConfig = new LinkedHashMap<>();
        if (appDevice != null) {
            deviceConfig.put("sittingAlertMin", appDevice.getSittingAlertMin());
            deviceConfig.put("sittingResetMin", appDevice.getSittingResetMin());
            deviceConfig.put("oledBrightness", appDevice.getOledBrightness());
            deviceConfig.put("pollingIntervalMs", appDevice.getPollingIntervalMs());
            deviceConfig.put("dndEnabled", Boolean.TRUE.equals(appDevice.getDndEnabled()));
            deviceConfig.put("dndStartTime", StrUtil.blankToDefault(appDevice.getDndStartTime(), "23:00"));
            deviceConfig.put("dndEndTime", StrUtil.blankToDefault(appDevice.getDndEndTime(), "08:00"));
            deviceConfig.put("sittingConfigJson", appDevice.getSittingConfigJson());
            deviceConfig.put("vibrateLevel", appDevice.getVibrateLevel());
            deviceConfig.put("lightAutoOled", appDevice.getLightAutoOled());
        }
        config.put("device", deviceConfig);

        List<AppIotTaskRuleDO> ruleList = appIotTaskRuleMapper.selectActiveByDeviceId(deviceCode);
        List<Map<String, Object>> rules = new ArrayList<>(ruleList.size());
        for (AppIotTaskRuleDO rule : ruleList) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", rule.getId());
            item.put("name", rule.getName());
            item.put("title", rule.getName());
            item.put("type", rule.getType());
            item.put("repeatType", rule.getRepeatType());
            item.put("repeatDays", rule.getRepeatDays());
            item.put("oneTimeAt", formatDateTime(rule.getOneTimeAt()));
            item.put("activeStartTime", rule.getActiveStartTime() != null ? rule.getActiveStartTime().toString() : null);
            item.put("activeEndTime", rule.getActiveEndTime() != null ? rule.getActiveEndTime().toString() : null);
            item.put("triggerMinutes", rule.getTriggerMinutes());
            item.put("lightThresholdLow", rule.getLightThresholdLow());
            item.put("lightThresholdHigh", rule.getLightThresholdHigh());
            item.put("actionVibrate", rule.getActionVibrate());
            item.put("actionVibrateMs", rule.getActionVibrateMs());
            item.put("actionVibrateDurationMs", rule.getActionVibrateMs());
            item.put("actionOled", rule.getActionOled());
            item.put("actionOledMsg", rule.getActionOledMsg());
            item.put("actionMessage", rule.getActionOledMsg());
            item.put("actionLedBlink", StrUtil.isNotBlank(rule.getActionLedColor()));
            Map<String, Object> advancedSettings = parseRuleAdvancedSettings(rule.getRemark());
            item.put("status", isRepeatRule(rule) ? "pending"
                    : normalizeRuleStatus(StrUtil.toStringOrNull(advancedSettings.get("ruleStatus"))));
            putIfNotNull(item, "actionVibrateIntervalSec", readInteger(advancedSettings, "actionVibrateIntervalSec"));
            putIfNotNull(item, "actionLedIntervalSec", readInteger(advancedSettings, "actionLedIntervalSec"));
            putIfNotNull(item, "actionLedDurationMs", readInteger(advancedSettings, "actionLedDurationMs"));
            putIfNotNull(item, "reminderTotalDurationSec", readInteger(advancedSettings, "reminderTotalDurationSec"));
            putIfNotNull(item, "remindUntilAck", readBoolean(advancedSettings, "remindUntilAck"));
            rules.add(item);
        }
        config.put("rules", rules);

        List<AppIotNotificationRuleDO> forwardRuleList = appIotNotificationRuleMapper.selectActiveByDeviceId(deviceCode);
        List<Map<String, Object>> forwardRules = new ArrayList<>(forwardRuleList.size());
        for (AppIotNotificationRuleDO rule : forwardRuleList) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", rule.getId());
            item.put("name", rule.getName());
            item.put("appName", rule.getAppName());
            item.put("appPackage", rule.getAppPackage());
            item.put("keyword", rule.getKeyword());
            item.put("titleFilter", rule.getTitleFilter());
            item.put("subtitleFilter", rule.getSubtitleFilter());
            item.put("sender", rule.getSender());
            item.put("actionVibrate", rule.getActionVibrate());
            item.put("actionOled", rule.getActionOled());
            item.put("actionOledMsg", rule.getActionOledMsg());
            item.put("actionLedBlink", StrUtil.isNotBlank(rule.getActionLedColor()));
            item.put("priority", rule.getPriority());
            forwardRules.add(item);
        }
        config.put("forwardRules", forwardRules);
        return config;
    }

    private void handleReminderRuleStatusMessage(IotDeviceMessage message, IotDeviceDO device) {
        Long ruleId = readLongParam(message.getParams(), "ruleId");
        String status = normalizeRuleStatus(readStringParam(message.getParams(), "status"));
        if (ruleId == null) {
            log.warn("[handleReminderRuleStatusMessage][消息({}) 缺少 ruleId]", message.getId());
            return;
        }

        AppIotTaskRuleDO rule = appIotTaskRuleMapper.selectById(ruleId);
        String deviceCode = device.getProductKey() + "." + device.getDeviceName();
        if (rule == null || !Objects.equal(rule.getDeviceId(), deviceCode)) {
            log.warn("[handleReminderRuleStatusMessage][规则({}) 不存在或不属于设备({})]", ruleId, deviceCode);
            return;
        }

        LocalDateTime eventTime = firstNotNull(
                readTimeParam(message.getParams(), "startedAt"),
                readTimeParam(message.getParams(), "finishedAt"));
        if ("triggered".equals(readStringParam(message.getParams(), "status"))) {
            insertReminderLog(rule, deviceCode, "triggered", eventTime);
            advanceRepeatRuleNextTime(rule, eventTime);
            log.info("[handleReminderRuleStatusMessage][规则({}) 已触发提醒]", ruleId);
            return;
        }

        if (!Boolean.FALSE.equals(readBooleanParam(message.getParams(), "repeatOnce"))) {
            Map<String, Object> settings = new LinkedHashMap<>(parseRuleAdvancedSettings(rule.getRemark()));
            settings.put("ruleStatus", status);
            rule.setRemark(JsonUtils.toJsonString(settings));
            appIotTaskRuleMapper.updateById(rule);
        }

        finishReminderLog(rule, deviceCode, status, eventTime);
        log.info("[handleReminderRuleStatusMessage][规则({}) 状态更新为({})]", ruleId, status);
    }

    @SuppressWarnings("unchecked")
    private void handleReminderEventMessage(IotDeviceMessage message, IotDeviceDO device) {
        String identifier = readStringParam(message.getParams(), "identifier");
        if (!"sitting_alert".equals(identifier) && !"reminder".equals(identifier)) {
            return;
        }

        String deviceCode = device.getProductKey() + "." + device.getDeviceName();
        AppIotDeviceDO appDevice = appIotDeviceMapper.selectByDeviceId(deviceCode);
        if (appDevice == null || appDevice.getUserId() == null) {
            log.warn("[handleReminderEventMessage][设备({}) 未绑定 APP 用户，跳过提醒日志]", deviceCode);
            return;
        }

        Object value = readParamValue(message.getParams(), "value");
        Map<String, Object> valueMap = value instanceof Map ? (Map<String, Object>) value : Map.of();
        String title = firstNotBlank(StrUtil.toStringOrNull(valueMap.get("title")), readStringParam(message.getParams(), "title"), "提醒");
        String content = firstNotBlank(StrUtil.toStringOrNull(valueMap.get("content")), readStringParam(message.getParams(), "content"), "");
        String reminderType = resolveReminderType(identifier, title);
        String status = firstNotBlank(readStringParam(message.getParams(), "status"), "triggered");
        LocalDateTime eventTime = firstNotNull(readTimeParam(message.getParams(), "time"), message.getReportTime(), LocalDateTime.now());

        if ("acknowledged".equals(status)) {
            AppIotReminderLogDO latest = appIotReminderLogMapper.selectLatestTriggeredByType(
                    appDevice.getUserId(), deviceCode, reminderType);
            if (latest != null) {
                latest.setStatus("acknowledged");
                latest.setAcknowledgedAt(eventTime);
                appIotReminderLogMapper.updateById(latest);
                log.info("[handleReminderEventMessage][设备({}) 确认提醒日志({})]", deviceCode, latest.getId());
                return;
            }
        }

        AppIotReminderLogDO logDO = new AppIotReminderLogDO();
        logDO.setTenantId(device.getTenantId());
        logDO.setUserId(appDevice.getUserId());
        logDO.setDeviceId(deviceCode);
        logDO.setReminderTitle(title);
        logDO.setReminderType(reminderType);
        logDO.setContent(content);
        logDO.setStatus("acknowledged".equals(status) ? "acknowledged" : "triggered");
        logDO.setTriggeredAt(eventTime);
        if ("acknowledged".equals(logDO.getStatus())) {
            logDO.setAcknowledgedAt(eventTime);
        }
        appIotReminderLogMapper.insert(logDO);
        log.info("[handleReminderEventMessage][设备({}) 写入提醒日志({})]", deviceCode, logDO.getId());
    }

    private void insertReminderLog(AppIotTaskRuleDO rule, String deviceCode, String ruleStatus, LocalDateTime eventTime) {
        AppIotReminderLogDO logDO = new AppIotReminderLogDO();
        logDO.setTenantId(rule.getTenantId());
        logDO.setUserId(rule.getUserId());
        logDO.setDeviceId(deviceCode);
        logDO.setReminderId(rule.getId());
        logDO.setReminderTitle(rule.getName());
        logDO.setReminderType(typeToString(rule.getType()));
        logDO.setContent(firstNotBlank(rule.getActionOledMsg(), rule.getName()));
        logDO.setStatus(toLogStatus(ruleStatus));
        LocalDateTime triggeredAt = firstNotNull(eventTime, LocalDateTime.now());
        logDO.setTriggeredAt(triggeredAt);
        if ("acknowledged".equals(logDO.getStatus())) {
            logDO.setAcknowledgedAt(triggeredAt);
        }
        appIotReminderLogMapper.insert(logDO);
    }

    private void finishReminderLog(AppIotTaskRuleDO rule, String deviceCode, String ruleStatus, LocalDateTime eventTime) {
        AppIotReminderLogDO logDO = appIotReminderLogMapper.selectLatestTriggeredByRule(rule.getUserId(), rule.getId(), deviceCode);
        if (logDO == null) {
            insertReminderLog(rule, deviceCode, ruleStatus, eventTime);
            return;
        }
        String logStatus = toLogStatus(ruleStatus);
        logDO.setStatus(logStatus);
        if ("acknowledged".equals(logStatus)) {
            logDO.setAcknowledgedAt(firstNotNull(eventTime, LocalDateTime.now()));
        }
        appIotReminderLogMapper.updateById(logDO);
    }

    private void advanceRepeatRuleNextTime(AppIotTaskRuleDO rule, LocalDateTime eventTime) {
        if (!isRepeatRule(rule)) {
            return;
        }
        LocalDateTime baseTime = firstNotNull(eventTime, LocalDateTime.now());
        LocalDateTime nextTime = calculateNextRepeatTime(rule, baseTime);
        if (nextTime == null) {
            return;
        }

        Map<String, Object> settings = new LinkedHashMap<>(parseRuleAdvancedSettings(rule.getRemark()));
        settings.put("ruleStatus", "pending");
        rule.setOneTimeAt(nextTime);
        rule.setRemark(JsonUtils.toJsonString(settings));
        appIotTaskRuleMapper.updateById(rule);
        log.info("[advanceRepeatRuleNextTime][周期规则({}) 下次提醒时间更新为({})]", rule.getId(), nextTime);
    }

    private LocalDateTime calculateNextRepeatTime(AppIotTaskRuleDO rule, LocalDateTime baseTime) {
        LocalTime reminderTime = rule.getOneTimeAt() != null
                ? rule.getOneTimeAt().toLocalTime()
                : baseTime.toLocalTime();
        for (int offset = 0; offset <= 14; offset++) {
            LocalDate date = baseTime.toLocalDate().plusDays(offset);
            LocalDateTime candidate = LocalDateTime.of(date, reminderTime);
            if (candidate.isAfter(baseTime) && repeatRuleMatchesDate(rule, date)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean repeatRuleMatchesDate(AppIotTaskRuleDO rule, LocalDate date) {
        String repeatType = StrUtil.blankToDefault(rule.getRepeatType(), "once");
        int weekday = date.getDayOfWeek().getValue();
        if ("daily".equals(repeatType)) {
            return true;
        }
        if ("weekdays".equals(repeatType)) {
            return weekday >= 1 && weekday <= 5;
        }
        if ("weekends".equals(repeatType)) {
            return weekday == 6 || weekday == 7;
        }
        if ("custom".equals(repeatType)) {
            return StrUtil.contains(rule.getRepeatDays(), String.valueOf(weekday));
        }
        return false;
    }

    private boolean isRepeatRule(AppIotTaskRuleDO rule) {
        String repeatType = rule != null ? rule.getRepeatType() : null;
        return StrUtil.isNotBlank(repeatType) && !"once".equals(repeatType);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseRuleAdvancedSettings(String remark) {
        if (StrUtil.isBlank(remark) || !StrUtil.startWith(remark.trim(), "{")) {
            return Map.of();
        }
        try {
            Map<String, Object> settings = JsonUtils.parseObject(remark, Map.class);
            return settings != null ? settings : Map.of();
        } catch (Exception ignored) {
            return Map.of();
        }
    }

    private void putIfNotNull(Map<String, Object> target, String key, Object value) {
        if (value != null) {
            target.put(key, value);
        }
    }

    private Integer readInteger(Map<String, Object> settings, String key) {
        Object value = settings.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String && StrUtil.isNotBlank((String) value)) {
            return Integer.valueOf((String) value);
        }
        return null;
    }

    private Boolean readBoolean(Map<String, Object> settings, String key) {
        Object value = settings.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return value != null ? Boolean.valueOf(String.valueOf(value)) : null;
    }

    private Long readLongParam(Object params, String key) {
        Object value = readParamValue(params, key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String && StrUtil.isNotBlank((String) value)) {
            return Long.valueOf((String) value);
        }
        return null;
    }

    private Boolean readBooleanParam(Object params, String key) {
        Object value = readParamValue(params, key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return value != null ? Boolean.valueOf(String.valueOf(value)) : null;
    }

    private LocalDateTime readTimeParam(Object params, String key) {
        Long timestamp = readLongParam(params, key);
        if (timestamp == null || timestamp <= 0) {
            return null;
        }
        long millis = timestamp < 10_000_000_000L ? timestamp * 1000 : timestamp;
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
    }

    private String normalizeRuleStatus(String status) {
        if ("completed".equals(status) || "overdue".equals(status) || "triggered".equals(status)) {
            return status;
        }
        return "pending";
    }

    private String toLogStatus(String ruleStatus) {
        if ("completed".equals(ruleStatus)) {
            return "acknowledged";
        }
        if ("overdue".equals(ruleStatus)) {
            return "overdue";
        }
        return "triggered";
    }

    private String typeToString(Integer type) {
        if (type == null) {
            return "custom";
        }
        return switch (type) {
            case 1 -> "sitting";
            case 2 -> "drink";
            case 3 -> "rest";
            default -> "custom";
        };
    }

    private String resolveReminderType(String identifier, String title) {
        if ("sitting_alert".equals(identifier) || StrUtil.contains(title, "久坐")) {
            return "sitting";
        }
        return "custom";
    }

    @SuppressWarnings("unchecked")
    private String readStringParam(Object params, String key) {
        Object value = readParamValue(params, key);
        return StrUtil.toStringOrNull(value);
    }

    @SuppressWarnings("unchecked")
    private Object readParamValue(Object params, String key) {
        if (params == null) {
            return null;
        }
        if (params instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) params;
            Object value = map.get(key);
            if (value != null) {
                return value;
            }
            Object properties = map.get("properties");
            return properties instanceof Map ? ((Map<String, Object>) properties).get(key) : null;
        }
        try {
            return ReflectUtil.getFieldValue(params, key);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String firstNotBlank(String... values) {
        for (String value : values) {
            if (StrUtil.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    @SafeVarargs
    private final <T> T firstNotNull(T... values) {
        for (T value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private String calculateStateCode(Map<String, Object> config) {
        byte[] bytes = JsonUtils.toJsonByte(config);
        CRC32 crc32 = new CRC32();
        crc32.update(bytes, 0, bytes.length);
        return Long.toHexString(crc32.getValue());
    }

    private String formatDateTime(LocalDateTime time) {
        return time != null ? ESP_CONFIG_TIME_FORMATTER.format(time) : null;
    }

    // ========== 批量上报处理方法 ==========

    /**
     * 处理批量上报消息
     * <p>
     * 将 pack 消息拆分成多条标准消息，发送到 MQ 让规则引擎处理
     *
     * @param packMessage   批量消息
     * @param gatewayDevice 网关设备
     */
    private void handlePackMessage(IotDeviceMessage packMessage, IotDeviceDO gatewayDevice) {
        // 1. 解析参数
        IotDevicePropertyPackPostReqDTO params = JsonUtils.convertObject(
                packMessage.getParams(), IotDevicePropertyPackPostReqDTO.class);
        if (params == null) {
            log.warn("[handlePackMessage][消息({}) 参数解析失败]", packMessage);
            return;
        }

        // 2. 处理网关设备（自身）的数据
        sendDevicePackData(gatewayDevice, packMessage.getServerId(), params.getProperties(), params.getEvents());

        // 3. 处理子设备的数据
        if (CollUtil.isEmpty(params.getSubDevices())) {
            return;
        }
        for (IotDevicePropertyPackPostReqDTO.SubDeviceData subDeviceData : params.getSubDevices()) {
            try {
                IotDeviceIdentity identity = subDeviceData.getIdentity();
                IotDeviceDO subDevice = deviceService.getDeviceFromCache(identity.getProductKey(), identity.getDeviceName());
                if (subDevice == null) {
                    log.warn("[handlePackMessage][子设备({}/{}) 不存在]", identity.getProductKey(), identity.getDeviceName());
                    continue;
                }
                // 特殊：子设备不需要指定 serverId，因为子设备实际可能连接在不同的 gateway-server 上，导致 serverId 不同
                sendDevicePackData(subDevice, null, subDeviceData.getProperties(), subDeviceData.getEvents());
            } catch (Exception ex) {
                log.error("[handlePackMessage][子设备({}/{}) 数据处理失败]", subDeviceData.getIdentity().getProductKey(),
                        subDeviceData.getIdentity().getDeviceName(), ex);
            }
        }
    }

    /**
     * 发送设备 pack 数据到 MQ（属性 + 事件）
     *
     * @param device     设备
     * @param serverId   服务标识
     * @param properties 属性数据
     * @param events     事件数据
     */
    private void sendDevicePackData(IotDeviceDO device, String serverId,
                                    Map<String, Object> properties,
                                    Map<String, IotDevicePropertyPackPostReqDTO.EventValue> events) {
        // 1. 发送属性消息
        if (MapUtil.isNotEmpty(properties)) {
            IotDeviceMessage propertyMsg = IotDeviceMessage.requestOf(
                    device.getId(), device.getTenantId(), serverId,
                    IotDeviceMessageMethodEnum.PROPERTY_POST.getMethod(),
                    IotDevicePropertyPostReqDTO.of(properties));
            deviceMessageProducer.sendDeviceMessage(propertyMsg);
        }

        // 2. 发送事件消息
        if (MapUtil.isNotEmpty(events)) {
            for (Map.Entry<String, IotDevicePropertyPackPostReqDTO.EventValue> eventEntry : events.entrySet()) {
                String eventId = eventEntry.getKey();
                IotDevicePropertyPackPostReqDTO.EventValue eventValue = eventEntry.getValue();
                if (eventValue == null) {
                    continue;
                }
                IotDeviceMessage eventMsg = IotDeviceMessage.requestOf(
                        device.getId(), device.getTenantId(), serverId,
                        IotDeviceMessageMethodEnum.EVENT_POST.getMethod(),
                        IotDeviceEventPostReqDTO.of(eventId, eventValue.getValue(), eventValue.getTime()));
                deviceMessageProducer.sendDeviceMessage(eventMsg);
            }
        }
    }

    // ========= 设备消息查询 ==========

    @Override
    public PageResult<IotDeviceMessageDO> getDeviceMessagePage(IotDeviceMessagePageReqVO pageReqVO) {
        IPage<IotDeviceMessageDO> page = deviceMessageMapper.selectPage(
                new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize()), pageReqVO);
        return new PageResult<>(page.getRecords(), page.getTotal());
    }

    @Override
    public List<IotDeviceMessageDO> getDeviceMessageListByRequestIdsAndReply(Long deviceId, List<String> requestIds, Boolean reply) {
        if (CollUtil.isEmpty(requestIds)) {
            return ListUtil.of();
        }
        return deviceMessageMapper.selectListByRequestIdsAndReply(deviceId, requestIds, reply);
    }

    @Override
    public Long getDeviceMessageCount(LocalDateTime createTime) {
        return deviceMessageMapper.selectCountByCreateTime(
                createTime != null ? LocalDateTimeUtil.toEpochMilli(createTime) : null);
    }

    @Override
    public List<IotStatisticsDeviceMessageSummaryByDateRespVO> getDeviceMessageSummaryByDate(
            IotStatisticsDeviceMessageReqVO reqVO) {
        // 1. 按小时统计，获取分项统计数据
        List<Map<String, Object>> countList = deviceMessageMapper.selectDeviceMessageCountGroupByDate(
                LocalDateTimeUtil.toEpochMilli(reqVO.getTimes()[0]),
                LocalDateTimeUtil.toEpochMilli(reqVO.getTimes()[1]));

        // 2. 按照日期间隔，合并数据
        List<LocalDateTime[]> timeRanges = LocalDateTimeUtils.getDateRangeList(reqVO.getTimes()[0], reqVO.getTimes()[1],
                reqVO.getInterval());
        return convertList(timeRanges, times -> {
            Integer upstreamCount = countList.stream()
                    .filter(vo -> LocalDateTimeUtils.isBetween(times[0], times[1], (Timestamp) vo.get("time")))
                    .mapToInt(value -> MapUtil.getInt(value, "upstream_count")).sum();
            Integer downstreamCount = countList.stream()
                    .filter(vo -> LocalDateTimeUtils.isBetween(times[0], times[1], (Timestamp) vo.get("time")))
                    .mapToInt(value -> MapUtil.getInt(value, "downstream_count")).sum();
            return new IotStatisticsDeviceMessageSummaryByDateRespVO()
                    .setTime(LocalDateTimeUtils.formatDateRange(times[0], times[1], reqVO.getInterval()))
                    .setUpstreamCount(upstreamCount).setDownstreamCount(downstreamCount);
        });
    }

    private IotDeviceMessageService getSelf() {
        return SpringUtil.getBean(IotDeviceMessageService.class);
    }

}
