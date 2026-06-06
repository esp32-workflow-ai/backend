package cn.iocoder.yudao.module.iot.controller.admin.reminderRule;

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

import cn.iocoder.yudao.module.iot.controller.admin.reminderRule.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.reminderRule.ReminderRuleDO;
import cn.iocoder.yudao.module.iot.service.reminderRule.ReminderRuleService;

@Tag(name = "管理后台 - 提醒规则")
@RestController
@RequestMapping("/iot/reminder-rule")
@Validated
public class ReminderRuleController {

    @Resource
    private ReminderRuleService reminderRuleService;

    @PostMapping("/create")
    @Operation(summary = "创建提醒规则")
    @PreAuthorize("@ss.hasPermission('iot:reminder-rule:create')")
    public CommonResult<Long> createReminderRule(@Valid @RequestBody ReminderRuleSaveReqVO createReqVO) {
        return success(reminderRuleService.createReminderRule(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新提醒规则")
    @PreAuthorize("@ss.hasPermission('iot:reminder-rule:update')")
    public CommonResult<Boolean> updateReminderRule(@Valid @RequestBody ReminderRuleSaveReqVO updateReqVO) {
        reminderRuleService.updateReminderRule(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除提醒规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:reminder-rule:delete')")
    public CommonResult<Boolean> deleteReminderRule(@RequestParam("id") Long id) {
        reminderRuleService.deleteReminderRule(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除提醒规则")
                @PreAuthorize("@ss.hasPermission('iot:reminder-rule:delete')")
    public CommonResult<Boolean> deleteReminderRuleList(@RequestParam("ids") List<Long> ids) {
        reminderRuleService.deleteReminderRuleListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得提醒规则")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:reminder-rule:query')")
    public CommonResult<ReminderRuleRespVO> getReminderRule(@RequestParam("id") Long id) {
        ReminderRuleDO reminderRule = reminderRuleService.getReminderRule(id);
        return success(BeanUtils.toBean(reminderRule, ReminderRuleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得提醒规则分页")
    @PreAuthorize("@ss.hasPermission('iot:reminder-rule:query')")
    public CommonResult<PageResult<ReminderRuleRespVO>> getReminderRulePage(@Valid ReminderRulePageReqVO pageReqVO) {
        PageResult<ReminderRuleDO> pageResult = reminderRuleService.getReminderRulePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ReminderRuleRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出提醒规则 Excel")
    @PreAuthorize("@ss.hasPermission('iot:reminder-rule:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportReminderRuleExcel(@Valid ReminderRulePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ReminderRuleDO> list = reminderRuleService.getReminderRulePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "提醒规则.xls", "数据", ReminderRuleRespVO.class,
                        BeanUtils.toBean(list, ReminderRuleRespVO.class));
    }

}