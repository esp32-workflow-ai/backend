package cn.iocoder.yudao.module.iot.service.deviceConfig;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.iot.controller.admin.deviceConfig.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.deviceConfig.DeviceConfigDO;
import cn.iocoder.yudao.module.iot.dal.dataobject.device.IotDeviceDO;
import cn.iocoder.yudao.module.iot.service.device.IotDeviceService;
import cn.iocoder.yudao.module.iot.core.enums.device.IotDeviceStateEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.iot.dal.mysql.deviceConfig.DeviceConfigMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.iot.enums.ErrorCodeConstants.*;

/**
 * 设备配置 Service 实现类
 *
 * @author penguin
 */
@Service
@Validated
public class DeviceConfigServiceImpl implements DeviceConfigService {

    @Resource
    private DeviceConfigMapper deviceConfigMapper;

    @Resource
    private IotDeviceService deviceService;

    @Override
    public Long createDeviceConfig(DeviceConfigSaveReqVO createReqVO) {
        // 插入（新设备默认离线）
        DeviceConfigDO deviceConfig = BeanUtils.toBean(createReqVO, DeviceConfigDO.class);
        deviceConfig.setOnlineStatus(0);
        deviceConfigMapper.insert(deviceConfig);

        // 返回
        return deviceConfig.getId();
    }

    @Override
    public void updateDeviceConfig(DeviceConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateDeviceConfigExists(updateReqVO.getId());
        // 更新
        DeviceConfigDO updateObj = BeanUtils.toBean(updateReqVO, DeviceConfigDO.class);
        deviceConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteDeviceConfig(Long id) {
        // 校验存在
        validateDeviceConfigExists(id);
        // 删除
        deviceConfigMapper.deleteById(id);
    }

    @Override
        public void deleteDeviceConfigListByIds(List<Long> ids) {
        // 删除
        deviceConfigMapper.deleteByIds(ids);
        }


    private void validateDeviceConfigExists(Long id) {
        if (deviceConfigMapper.selectById(id) == null) {
            throw exception(DEVICE_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public DeviceConfigDO getDeviceConfig(Long id) {
        return deviceConfigMapper.selectById(id);
    }

    @Override
    public PageResult<DeviceConfigDO> getDeviceConfigPage(DeviceConfigPageReqVO pageReqVO) {
        PageResult<DeviceConfigDO> page = deviceConfigMapper.selectPage(pageReqVO);
        // 实时同步在线状态：从 iot_device 读取真实 state，避免 onlineStatus 字段过时
        page.getList().forEach(config -> {
            if (StrUtil.isBlank(config.getDeviceId())) {
                return;
            }
            String[] parts = config.getDeviceId().split("\\.", 2);
            if (parts.length != 2) {
                return;
            }
            try {
                IotDeviceDO device = deviceService.getDeviceFromCache(parts[0], parts[1]);
                if (device != null) {
                    config.setOnlineStatus(IotDeviceStateEnum.ONLINE.getState().equals(device.getState()) ? 1 : 0);
                }
            } catch (Exception ignored) {
            }
        });
        return page;
    }

}