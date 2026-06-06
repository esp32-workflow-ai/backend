package cn.iocoder.yudao.module.iot.controller.admin.reminderLog;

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

import cn.iocoder.yudao.module.iot.controller.admin.reminderLog.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.reminderLog.ReminderLogDO;
import cn.iocoder.yudao.module.iot.service.reminderLog.ReminderLogService;

@Tag(name = "管理后台 - 提醒日志")
@RestController
@RequestMapping("/iot/reminder-log")
@Validated
public class ReminderLogController {

    @Resource
    private ReminderLogService reminderLogService;

    @PostMapping("/create")
    @Operation(summary = "创建提醒日志")
    @PreAuthorize("@ss.hasPermission('iot:reminder-log:create')")
    public CommonResult<Long> createReminderLog(@Valid @RequestBody ReminderLogSaveReqVO createReqVO) {
        return success(reminderLogService.createReminderLog(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新提醒日志")
    @PreAuthorize("@ss.hasPermission('iot:reminder-log:update')")
    public CommonResult<Boolean> updateReminderLog(@Valid @RequestBody ReminderLogSaveReqVO updateReqVO) {
        reminderLogService.updateReminderLog(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除提醒日志")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:reminder-log:delete')")
    public CommonResult<Boolean> deleteReminderLog(@RequestParam("id") Long id) {
        reminderLogService.deleteReminderLog(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除提醒日志")
                @PreAuthorize("@ss.hasPermission('iot:reminder-log:delete')")
    public CommonResult<Boolean> deleteReminderLogList(@RequestParam("ids") List<Long> ids) {
        reminderLogService.deleteReminderLogListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得提醒日志")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:reminder-log:query')")
    public CommonResult<ReminderLogRespVO> getReminderLog(@RequestParam("id") Long id) {
        ReminderLogDO reminderLog = reminderLogService.getReminderLog(id);
        return success(BeanUtils.toBean(reminderLog, ReminderLogRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得提醒日志分页")
    @PreAuthorize("@ss.hasPermission('iot:reminder-log:query')")
    public CommonResult<PageResult<ReminderLogRespVO>> getReminderLogPage(@Valid ReminderLogPageReqVO pageReqVO) {
        PageResult<ReminderLogDO> pageResult = reminderLogService.getReminderLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ReminderLogRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出提醒日志 Excel")
    @PreAuthorize("@ss.hasPermission('iot:reminder-log:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportReminderLogExcel(@Valid ReminderLogPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ReminderLogDO> list = reminderLogService.getReminderLogPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "提醒日志.xls", "数据", ReminderLogRespVO.class,
                        BeanUtils.toBean(list, ReminderLogRespVO.class));
    }

}