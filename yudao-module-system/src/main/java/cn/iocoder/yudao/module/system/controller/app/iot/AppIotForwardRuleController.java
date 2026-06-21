package cn.iocoder.yudao.module.system.controller.app.iot;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotNotificationRuleDO;
import cn.iocoder.yudao.module.system.service.iot.AppIotNotificationRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 APP - IoT 消息转发规则")
@RestController
@RequestMapping("/iot/terminal/forward/rule")
@Validated
public class AppIotForwardRuleController {

    @Resource
    private AppIotNotificationRuleService ruleService;

    @GetMapping("/list")
    @Operation(summary = "获取我的消息转发规则列表")
    public CommonResult<List<ForwardRuleVO>> listRules() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(ruleService.listMyRules(userId).stream().map(this::toVO).collect(Collectors.toList()));
    }

    @PostMapping("/create")
    @Operation(summary = "创建消息转发规则")
    public CommonResult<Long> createRule(@Valid @RequestBody ForwardRuleSaveVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(ruleService.createRule(userId, req.toDO()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新消息转发规则")
    public CommonResult<Boolean> updateRule(@Valid @RequestBody ForwardRuleSaveVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        ruleService.updateRule(userId, req.toDO());
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除消息转发规则")
    @Parameter(name = "id", description = "规则ID", required = true)
    public CommonResult<Boolean> deleteRule(@RequestParam("id") @NotNull Long id) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        ruleService.deleteRule(userId, id);
        return success(true);
    }

    @PutMapping("/toggle")
    @Operation(summary = "启用/禁用消息转发规则")
    public CommonResult<Boolean> toggleRule(@Valid @RequestBody ToggleVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        ruleService.toggleRule(userId, req.getId(), req.getEnabled());
        return success(true);
    }

    private ForwardRuleVO toVO(AppIotNotificationRuleDO d) {
        ForwardRuleVO vo = new ForwardRuleVO();
        vo.setId(d.getId());
        vo.setUserId(d.getUserId());
        vo.setRuleName(d.getName());
        vo.setSourceApp(d.getAppName());
        vo.setAppPackage(d.getAppPackage());
        vo.setKeyword(d.getKeyword());
        vo.setTitleFilter(d.getTitleFilter());
        vo.setSubtitleFilter(d.getSubtitleFilter());
        vo.setSender(d.getSender());
        vo.setEnabled(d.getStatus() != null && d.getStatus() == 1);
        vo.setActionVibrate(d.getActionVibrate() == null || d.getActionVibrate() == 1);
        vo.setActionOled(d.getActionOled() == null || d.getActionOled() == 1);
        vo.setActionBuzzer(false);
        vo.setActionLedBlink(d.getActionLedColor() != null && !d.getActionLedColor().isBlank());
        vo.setActionMessage(d.getActionOledMsg());
        vo.setPriority(d.getPriority());
        vo.setCreateTime(d.getCreateTime() != null ? d.getCreateTime().toString() : null);
        return vo;
    }

    @Data
    public static class ForwardRuleVO {
        private Long id;
        private Long userId;
        private String ruleName;
        private String sourceApp;
        private String appPackage;
        private String keyword;
        private String titleFilter;
        private String subtitleFilter;
        private String sender;
        private Boolean enabled;
        private Boolean actionVibrate;
        private Boolean actionBuzzer;
        private Boolean actionOled;
        private Boolean actionLedBlink;
        private String actionMessage;
        private Integer priority;
        private String createTime;
    }

    @Data
    public static class ForwardRuleSaveVO {
        private Long id;
        @NotBlank(message = "规则名称不能为空")
        private String ruleName;
        private String sourceApp;
        private String appPackage;
        private String keyword;
        private String titleFilter;
        private String subtitleFilter;
        private String sender;
        private Boolean enabled;
        private Boolean actionVibrate;
        private Boolean actionBuzzer;
        private Boolean actionOled;
        private Boolean actionLedBlink;
        private String actionMessage;
        private Integer priority;

        public AppIotNotificationRuleDO toDO() {
            AppIotNotificationRuleDO d = new AppIotNotificationRuleDO();
            d.setId(id);
            d.setName(ruleName);
            d.setStatus(Boolean.FALSE.equals(enabled) ? 0 : 1);
            d.setAppName(blankToNull(sourceApp));
            d.setAppPackage(blankToNull(appPackage));
            d.setKeyword(blankToNull(keyword));
            d.setTitleFilter(blankToNull(titleFilter));
            d.setSubtitleFilter(blankToNull(subtitleFilter));
            d.setSender(blankToNull(sender));
            d.setActionVibrate(Boolean.FALSE.equals(actionVibrate) ? 0 : 1);
            d.setActionOled(Boolean.FALSE.equals(actionOled) ? 0 : 1);
            d.setActionOledMsg(blankToNull(actionMessage));
            d.setActionLedColor(Boolean.TRUE.equals(actionLedBlink) ? "white" : null);
            d.setPriority(priority != null ? priority : 0);
            return d;
        }

        private String blankToNull(String value) {
            return value == null || value.isBlank() ? null : value.trim();
        }
    }

    @Data
    public static class ToggleVO {
        @NotNull private Long id;
        @NotNull private Boolean enabled;
    }

}
