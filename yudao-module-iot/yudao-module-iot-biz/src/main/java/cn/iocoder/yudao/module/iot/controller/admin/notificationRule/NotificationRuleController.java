package cn.iocoder.yudao.module.iot.controller.admin.notificationRule;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.constraints.*;
import javax.validation.*;
import javax.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.iot.controller.admin.notificationRule.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.notificationRule.NotificationRuleDO;
import cn.iocoder.yudao.module.iot.service.notificationRule.NotificationRuleService;

@Tag(name = "管理后台 - 消息转发规则")
@RestController
@RequestMapping("/iot/notification-rule")
@Validated
public class NotificationRuleController {

    @Resource
    private NotificationRuleService notificationRuleService;

    @PostMapping("/create")
    @Operation(summary = "创建消息转发规则")
    @PreAuthorize("@ss.hasPermission('iot:notification-rule:create')")
    public CommonResult<Long> createNotificationRule(@Valid @RequestBody NotificationRuleSaveReqVO createReqVO) {
        return success(notificationRuleService.createNotificationRule(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新消息转发规则")
    @PreAuthorize("@ss.hasPermission('iot:notification-rule:update')")
    public CommonResult<Boolean> updateNotificationRule(@Valid @RequestBody NotificationRuleSaveReqVO updateReqVO) {
        notificationRuleService.updateNotificationRule(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除消息转发规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:notification-rule:delete')")
    public CommonResult<Boolean> deleteNotificationRule(@RequestParam("id") Long id) {
        notificationRuleService.deleteNotificationRule(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除消息转发规则")
                @PreAuthorize("@ss.hasPermission('iot:notification-rule:delete')")
    public CommonResult<Boolean> deleteNotificationRuleList(@RequestParam("ids") List<Long> ids) {
        notificationRuleService.deleteNotificationRuleListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得消息转发规则")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:notification-rule:query')")
    public CommonResult<NotificationRuleRespVO> getNotificationRule(@RequestParam("id") Long id) {
        NotificationRuleDO notificationRule = notificationRuleService.getNotificationRule(id);
        return success(BeanUtils.toBean(notificationRule, NotificationRuleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得消息转发规则分页")
    @PreAuthorize("@ss.hasPermission('iot:notification-rule:query')")
    public CommonResult<PageResult<NotificationRuleRespVO>> getNotificationRulePage(@Valid NotificationRulePageReqVO pageReqVO) {
        PageResult<NotificationRuleDO> pageResult = notificationRuleService.getNotificationRulePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, NotificationRuleRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出消息转发规则 Excel")
    @PreAuthorize("@ss.hasPermission('iot:notification-rule:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportNotificationRuleExcel(@Valid NotificationRulePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<NotificationRuleDO> list = notificationRuleService.getNotificationRulePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "消息转发规则.xls", "数据", NotificationRuleRespVO.class,
                        BeanUtils.toBean(list, NotificationRuleRespVO.class));
    }

}