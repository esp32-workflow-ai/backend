package cn.iocoder.yudao.module.system.service.iot;

import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotTaskRuleDO;

import java.util.List;

public interface AppIotTaskRuleService {

    List<AppIotTaskRuleDO> listMyRules(Long userId);

    Long createRule(Long userId, AppIotTaskRuleDO rule);

    void updateRule(Long userId, AppIotTaskRuleDO rule);

    void deleteRule(Long userId, Long id);

    void toggleRule(Long userId, Long id, Boolean enabled);

    void updateRuleStatus(Long userId, Long id, String status);

    long countActiveRules(Long userId);

}
