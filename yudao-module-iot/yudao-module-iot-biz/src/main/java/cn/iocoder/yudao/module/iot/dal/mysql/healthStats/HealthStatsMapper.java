package cn.iocoder.yudao.module.iot.dal.mysql.healthStats;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.iot.dal.dataobject.healthStats.HealthStatsDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.iot.controller.admin.healthStats.vo.*;

/**
 * 健康统计 Mapper
 *
 * @author penguin
 */
@Mapper
public interface HealthStatsMapper extends BaseMapperX<HealthStatsDO> {

    default PageResult<HealthStatsDO> selectPage(HealthStatsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<HealthStatsDO>()
                .eqIfPresent(HealthStatsDO::getUserId, reqVO.getUserId())
                .eqIfPresent(HealthStatsDO::getDeviceId, reqVO.getDeviceId())
                .betweenIfPresent(HealthStatsDO::getStatDate, reqVO.getStatDate())
                .eqIfPresent(HealthStatsDO::getSittingTotalMin, reqVO.getSittingTotalMin())
                .eqIfPresent(HealthStatsDO::getSittingCount, reqVO.getSittingCount())
                .eqIfPresent(HealthStatsDO::getActiveTotalMin, reqVO.getActiveTotalMin())
                .eqIfPresent(HealthStatsDO::getReminderTotal, reqVO.getReminderTotal())
                .eqIfPresent(HealthStatsDO::getReminderAcked, reqVO.getReminderAcked())
                .eqIfPresent(HealthStatsDO::getAvgLight, reqVO.getAvgLight())
                .eqIfPresent(HealthStatsDO::getMinLight, reqVO.getMinLight())
                .eqIfPresent(HealthStatsDO::getMaxLight, reqVO.getMaxLight())
                .eqIfPresent(HealthStatsDO::getOnlineMin, reqVO.getOnlineMin())
                .betweenIfPresent(HealthStatsDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(HealthStatsDO::getId));
    }

}