package cn.iocoder.yudao.module.iot.controller.admin.terminalStats;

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

import cn.iocoder.yudao.module.iot.controller.admin.terminalStats.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.terminalStats.TerminalStatsDO;
import cn.iocoder.yudao.module.iot.service.terminalStats.TerminalStatsService;

@Tag(name = "管理后台 - 终端统计")
@RestController
@RequestMapping("/iot/terminal-stats")
@Validated
public class TerminalStatsController {

    @Resource
    private TerminalStatsService terminalStatsService;

    @PostMapping("/create")
    @Operation(summary = "创建终端统计")
    @PreAuthorize("@ss.hasPermission('iot:terminal-stats:create')")
    public CommonResult<Long> createTerminalStats(@Valid @RequestBody TerminalStatsSaveReqVO createReqVO) {
        return success(terminalStatsService.createTerminalStats(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新终端统计")
    @PreAuthorize("@ss.hasPermission('iot:terminal-stats:update')")
    public CommonResult<Boolean> updateTerminalStats(@Valid @RequestBody TerminalStatsSaveReqVO updateReqVO) {
        terminalStatsService.updateTerminalStats(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除终端统计")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:terminal-stats:delete')")
    public CommonResult<Boolean> deleteTerminalStats(@RequestParam("id") Long id) {
        terminalStatsService.deleteTerminalStats(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除终端统计")
                @PreAuthorize("@ss.hasPermission('iot:terminal-stats:delete')")
    public CommonResult<Boolean> deleteTerminalStatsList(@RequestParam("ids") List<Long> ids) {
        terminalStatsService.deleteTerminalStatsListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得终端统计")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:terminal-stats:query')")
    public CommonResult<TerminalStatsRespVO> getTerminalStats(@RequestParam("id") Long id) {
        TerminalStatsDO terminalStats = terminalStatsService.getTerminalStats(id);
        return success(BeanUtils.toBean(terminalStats, TerminalStatsRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得终端统计分页")
    @PreAuthorize("@ss.hasPermission('iot:terminal-stats:query')")
    public CommonResult<PageResult<TerminalStatsRespVO>> getTerminalStatsPage(@Valid TerminalStatsPageReqVO pageReqVO) {
        PageResult<TerminalStatsDO> pageResult = terminalStatsService.getTerminalStatsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TerminalStatsRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出终端统计 Excel")
    @PreAuthorize("@ss.hasPermission('iot:terminal-stats:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTerminalStatsExcel(@Valid TerminalStatsPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<TerminalStatsDO> list = terminalStatsService.getTerminalStatsPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "终端统计.xls", "数据", TerminalStatsRespVO.class,
                        BeanUtils.toBean(list, TerminalStatsRespVO.class));
    }

}