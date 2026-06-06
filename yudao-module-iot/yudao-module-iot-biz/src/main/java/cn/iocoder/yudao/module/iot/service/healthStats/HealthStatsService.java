package cn.iocoder.yudao.module.iot.service.healthStats;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.iot.controller.admin.healthStats.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.healthStats.HealthStatsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 健康统计 Service 接口
 *
 * @author penguin
 */
public interface HealthStatsService {

    /**
     * 创建健康统计
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createHealthStats(@Valid HealthStatsSaveReqVO createReqVO);

    /**
     * 更新健康统计
     *
     * @param updateReqVO 更新信息
     */
    void updateHealthStats(@Valid HealthStatsSaveReqVO updateReqVO);

    /**
     * 删除健康统计
     *
     * @param id 编号
     */
    void deleteHealthStats(Long id);

    /**
    * 批量删除健康统计
    *
    * @param ids 编号
    */
    void deleteHealthStatsListByIds(List<Long> ids);

    /**
     * 获得健康统计
     *
     * @param id 编号
     * @return 健康统计
     */
    HealthStatsDO getHealthStats(Long id);

    /**
     * 获得健康统计分页
     *
     * @param pageReqVO 分页查询
     * @return 健康统计分页
     */
    PageResult<HealthStatsDO> getHealthStatsPage(HealthStatsPageReqVO pageReqVO);

}