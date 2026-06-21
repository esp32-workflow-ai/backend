package cn.iocoder.yudao.module.iot.service.terminalStats;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.iot.controller.admin.terminalStats.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.terminalStats.TerminalStatsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 终端统计 Service 接口
 *
 * @author penguin
 */
public interface TerminalStatsService {

    /**
     * 创建终端统计
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTerminalStats(@Valid TerminalStatsSaveReqVO createReqVO);

    /**
     * 更新终端统计
     *
     * @param updateReqVO 更新信息
     */
    void updateTerminalStats(@Valid TerminalStatsSaveReqVO updateReqVO);

    /**
     * 删除终端统计
     *
     * @param id 编号
     */
    void deleteTerminalStats(Long id);

    /**
    * 批量删除终端统计
    *
    * @param ids 编号
    */
    void deleteTerminalStatsListByIds(List<Long> ids);

    /**
     * 获得终端统计
     *
     * @param id 编号
     * @return 终端统计
     */
    TerminalStatsDO getTerminalStats(Long id);

    /**
     * 获得终端统计分页
     *
     * @param pageReqVO 分页查询
     * @return 终端统计分页
     */
    PageResult<TerminalStatsDO> getTerminalStatsPage(TerminalStatsPageReqVO pageReqVO);

}