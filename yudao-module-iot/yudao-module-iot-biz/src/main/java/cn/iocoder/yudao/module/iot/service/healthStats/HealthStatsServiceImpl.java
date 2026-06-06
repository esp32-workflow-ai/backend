package cn.iocoder.yudao.module.iot.service.healthStats;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.iot.controller.admin.healthStats.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.healthStats.HealthStatsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.iot.dal.mysql.healthStats.HealthStatsMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.iot.enums.ErrorCodeConstants.*;

/**
 * 健康统计 Service 实现类
 *
 * @author penguin
 */
@Service
@Validated
public class HealthStatsServiceImpl implements HealthStatsService {

    @Resource
    private HealthStatsMapper healthStatsMapper;

    @Override
    public Long createHealthStats(HealthStatsSaveReqVO createReqVO) {
        // 插入
        HealthStatsDO healthStats = BeanUtils.toBean(createReqVO, HealthStatsDO.class);
        healthStatsMapper.insert(healthStats);

        // 返回
        return healthStats.getId();
    }

    @Override
    public void updateHealthStats(HealthStatsSaveReqVO updateReqVO) {
        // 校验存在
        validateHealthStatsExists(updateReqVO.getId());
        // 更新
        HealthStatsDO updateObj = BeanUtils.toBean(updateReqVO, HealthStatsDO.class);
        healthStatsMapper.updateById(updateObj);
    }

    @Override
    public void deleteHealthStats(Long id) {
        // 校验存在
        validateHealthStatsExists(id);
        // 删除
        healthStatsMapper.deleteById(id);
    }

    @Override
        public void deleteHealthStatsListByIds(List<Long> ids) {
        // 删除
        healthStatsMapper.deleteByIds(ids);
        }


    private void validateHealthStatsExists(Long id) {
        if (healthStatsMapper.selectById(id) == null) {
            throw exception(HEALTH_STATS_NOT_EXISTS);
        }
    }

    @Override
    public HealthStatsDO getHealthStats(Long id) {
        return healthStatsMapper.selectById(id);
    }

    @Override
    public PageResult<HealthStatsDO> getHealthStatsPage(HealthStatsPageReqVO pageReqVO) {
        return healthStatsMapper.selectPage(pageReqVO);
    }

}