package cn.iocoder.yudao.module.iot.controller.admin.healthStats;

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

import cn.iocoder.yudao.module.iot.controller.admin.healthStats.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.healthStats.HealthStatsDO;
import cn.iocoder.yudao.module.iot.service.healthStats.HealthStatsService;

@Tag(name = "管理后台 - 健康统计")
@RestController
@RequestMapping("/iot/health-stats")
@Validated
public class HealthStatsController {

    @Resource
    private HealthStatsService healthStatsService;

    @PostMapping("/create")
    @Operation(summary = "创建健康统计")
    @PreAuthorize("@ss.hasPermission('iot:health-stats:create')")
    public CommonResult<Long> createHealthStats(@Valid @RequestBody HealthStatsSaveReqVO createReqVO) {
        return success(healthStatsService.createHealthStats(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新健康统计")
    @PreAuthorize("@ss.hasPermission('iot:health-stats:update')")
    public CommonResult<Boolean> updateHealthStats(@Valid @RequestBody HealthStatsSaveReqVO updateReqVO) {
        healthStatsService.updateHealthStats(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除健康统计")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:health-stats:delete')")
    public CommonResult<Boolean> deleteHealthStats(@RequestParam("id") Long id) {
        healthStatsService.deleteHealthStats(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除健康统计")
                @PreAuthorize("@ss.hasPermission('iot:health-stats:delete')")
    public CommonResult<Boolean> deleteHealthStatsList(@RequestParam("ids") List<Long> ids) {
        healthStatsService.deleteHealthStatsListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得健康统计")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:health-stats:query')")
    public CommonResult<HealthStatsRespVO> getHealthStats(@RequestParam("id") Long id) {
        HealthStatsDO healthStats = healthStatsService.getHealthStats(id);
        return success(BeanUtils.toBean(healthStats, HealthStatsRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得健康统计分页")
    @PreAuthorize("@ss.hasPermission('iot:health-stats:query')")
    public CommonResult<PageResult<HealthStatsRespVO>> getHealthStatsPage(@Valid HealthStatsPageReqVO pageReqVO) {
        PageResult<HealthStatsDO> pageResult = healthStatsService.getHealthStatsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, HealthStatsRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出健康统计 Excel")
    @PreAuthorize("@ss.hasPermission('iot:health-stats:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportHealthStatsExcel(@Valid HealthStatsPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<HealthStatsDO> list = healthStatsService.getHealthStatsPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "健康统计.xls", "数据", HealthStatsRespVO.class,
                        BeanUtils.toBean(list, HealthStatsRespVO.class));
    }

}