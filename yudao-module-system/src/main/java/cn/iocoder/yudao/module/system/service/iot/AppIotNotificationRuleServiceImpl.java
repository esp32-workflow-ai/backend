package cn.iocoder.yudao.module.system.service.iot;

import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotDeviceDO;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotNotificationRuleDO;
import cn.iocoder.yudao.module.system.dal.mysql.iot.AppIotNotificationRuleMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.invalidParamException;

@Service
public class AppIotNotificationRuleServiceImpl implements AppIotNotificationRuleService {

    @Resource
    private AppIotNotificationRuleMapper ruleMapper;
    @Resource
    private AppIotDeviceService deviceService;

    @Override
    public List<AppIotNotificationRuleDO> listMyRules(Long userId) {
        return ruleMapper.selectByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRule(Long userId, AppIotNotificationRuleDO rule) {
        rule.setUserId(userId);
        if (rule.getDeviceId() == null || rule.getDeviceId().isBlank()) {
            AppIotDeviceDO device = deviceService.getMyDevice(userId);
            if (device == null || device.getDeviceId() == null || device.getDeviceId().isBlank()) {
                throw invalidParamException("请先绑定设备，再创建转发规则");
            }
            rule.setDeviceId(device.getDeviceId());
        }
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        if (rule.getPriority() == null) {
            rule.setPriority(0);
        }
        ruleMapper.insert(rule);
        return rule.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRule(Long userId, AppIotNotificationRuleDO rule) {
        getOwned(userId, rule.getId());
        ruleMapper.update(null, new LambdaUpdateWrapper<AppIotNotificationRuleDO>()
                .eq(AppIotNotificationRuleDO::getId, rule.getId())
                .eq(AppIotNotificationRuleDO::getUserId, userId)
                .set(AppIotNotificationRuleDO::getName, rule.getName())
                .set(AppIotNotificationRuleDO::getStatus, rule.getStatus())
                .set(AppIotNotificationRuleDO::getAppName, rule.getAppName())
                .set(AppIotNotificationRuleDO::getAppPackage, rule.getAppPackage())
                .set(AppIotNotificationRuleDO::getKeyword, rule.getKeyword())
                .set(AppIotNotificationRuleDO::getTitleFilter, rule.getTitleFilter())
                .set(AppIotNotificationRuleDO::getSubtitleFilter, rule.getSubtitleFilter())
                .set(AppIotNotificationRuleDO::getSender, rule.getSender())
                .set(AppIotNotificationRuleDO::getActionVibrate, rule.getActionVibrate())
                .set(AppIotNotificationRuleDO::getActionOled, rule.getActionOled())
                .set(AppIotNotificationRuleDO::getActionOledMsg, rule.getActionOledMsg())
                .set(AppIotNotificationRuleDO::getActionLedColor, rule.getActionLedColor())
                .set(AppIotNotificationRuleDO::getPriority, rule.getPriority())
                .set(AppIotNotificationRuleDO::getRemark, rule.getRemark()));
    }

    @Override
    public void deleteRule(Long userId, Long id) {
        getOwned(userId, id);
        ruleMapper.deleteById(id);
    }

    @Override
    public void toggleRule(Long userId, Long id, Boolean enabled) {
        AppIotNotificationRuleDO rule = getOwned(userId, id);
        rule.setStatus(Boolean.TRUE.equals(enabled) ? 1 : 0);
        ruleMapper.updateById(rule);
    }

    @Override
    public long countActiveRules(Long userId) {
        return ruleMapper.countActiveByUserId(userId);
    }

    private AppIotNotificationRuleDO getOwned(Long userId, Long id) {
        AppIotNotificationRuleDO rule = ruleMapper.selectById(id);
        if (rule == null || !rule.getUserId().equals(userId)) {
            throw invalidParamException("转发规则不存在或无权操作");
        }
        return rule;
    }

}
