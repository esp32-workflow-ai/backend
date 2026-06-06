package cn.iocoder.yudao.module.iot.service.deviceConfig;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.iot.controller.admin.deviceConfig.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.deviceConfig.DeviceConfigDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 设备配置 Service 接口
 *
 * @author penguin
 */
public interface DeviceConfigService {

    /**
     * 创建设备配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDeviceConfig(@Valid DeviceConfigSaveReqVO createReqVO);

    /**
     * 更新设备配置
     *
     * @param updateReqVO 更新信息
     */
    void updateDeviceConfig(@Valid DeviceConfigSaveReqVO updateReqVO);

    /**
     * 删除设备配置
     *
     * @param id 编号
     */
    void deleteDeviceConfig(Long id);

    /**
    * 批量删除设备配置
    *
    * @param ids 编号
    */
    void deleteDeviceConfigListByIds(List<Long> ids);

    /**
     * 获得设备配置
     *
     * @param id 编号
     * @return 设备配置
     */
    DeviceConfigDO getDeviceConfig(Long id);

    /**
     * 获得设备配置分页
     *
     * @param pageReqVO 分页查询
     * @return 设备配置分页
     */
    PageResult<DeviceConfigDO> getDeviceConfigPage(DeviceConfigPageReqVO pageReqVO);

}