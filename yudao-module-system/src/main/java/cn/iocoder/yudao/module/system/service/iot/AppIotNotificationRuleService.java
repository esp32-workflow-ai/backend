package cn.iocoder.yudao.module.system.service.iot;

import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotNotificationRuleDO;

import java.util.List;

public interface AppIotNotificationRuleService {

    List<AppIotNotificationRuleDO> listMyRules(Long userId);

    Long createRule(Long userId, AppIotNotificationRuleDO rule);

    void updateRule(Long userId, AppIotNotificationRuleDO rule);

    void deleteRule(Long userId, Long id);

    void toggleRule(Long userId, Long id, Boolean enabled);

    long countActiveRules(Long userId);

}
