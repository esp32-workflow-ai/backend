package cn.iocoder.yudao.module.iot.dal.timescaledb;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.iot.controller.admin.device.vo.property.IotDevicePropertyHistoryListReqVO;
import cn.iocoder.yudao.module.iot.controller.admin.device.vo.property.IotDevicePropertyRespVO;
import cn.iocoder.yudao.module.iot.dal.dataobject.device.IotDeviceDO;
import cn.iocoder.yudao.module.iot.framework.timescaledb.core.TimescaleTableField;
import cn.iocoder.yudao.module.iot.framework.timescaledb.core.annotation.TimescaleDS;
import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
@TimescaleDS
@InterceptorIgnore(tenantLine = "true") // 避免 SQL 解析，因为 JSqlParser 对 Timescale 的 SQL 解析会报错
public interface IotDevicePropertyMapper {

    List<TimescaleTableField> getProductPropertyTableFieldList(@Param("productId") Long productId);

    void createProductPropertyTable(@Param("productId") Long productId,
                                     @Param("fields") List<TimescaleTableField> fields);

    @SuppressWarnings("SimplifyStreamApiCallChains") // 保持 JDK8 兼容性
    default void alterProductPropertyTable(Long productId,
                                            List<TimescaleTableField> oldFields,
                                            List<TimescaleTableField> newFields) {
        oldFields.removeIf(field -> StrUtil.equalsAny(field.getField(),
                TimescaleTableField.FIELD_TS, "report_time", "device_id"));
        List<TimescaleTableField> addFields = newFields.stream().filter( // 新增的字段
                        newField -> oldFields.stream().noneMatch(oldField -> oldField.getField().equals(newField.getField())))
                .collect(Collectors.toList());
        List<TimescaleTableField> dropFields = oldFields.stream().filter( // 删除的字段
                        oldField -> newFields.stream().noneMatch(n -> n.getField().equals(oldField.getField())))
                .collect(Collectors.toList());
        List<TimescaleTableField> modifyTypeFields = new ArrayList<>(); // 变更类型的字段
        List<TimescaleTableField> modifyLengthFields = new ArrayList<>(); // 变更长度的字段
        newFields.forEach(newField -> {
            TimescaleTableField oldField = CollUtil.findOne(oldFields, field -> field.getField().equals(newField.getField()));
            if (oldField == null) {
                return;
            }
            if (ObjectUtil.notEqual(oldField.getType(), newField.getType())) {
                modifyTypeFields.add(newField);
                return;
            }
            if (newField.getLength() != null) {
                if (newField.getLength() > oldField.getLength()) {
                    modifyLengthFields.add(newField);
                } else if (newField.getLength() < oldField.getLength()) {
                    // 特殊：Timescale 长度修改时，只允许变长，所以此时认为是修改类型
                    modifyTypeFields.add(newField);
                }
            }
        });

        // 执行
        addFields.forEach(field -> alterProductPropertyTableAddField(productId, field));
        dropFields.forEach(field -> alterProductPropertyTableDropField(productId, field));
        modifyLengthFields.forEach(field -> alterProductPropertyTableModifyField(productId, field));
        modifyTypeFields.forEach(field -> {
            alterProductPropertyTableDropField(productId, field);
            alterProductPropertyTableAddField(productId, field);
        });
    }

    void alterProductPropertyTableAddField(@Param("productId") Long productId,
                                            @Param("field") TimescaleTableField field);

    void alterProductPropertyTableModifyField(@Param("productId") Long productId,
                                               @Param("field") TimescaleTableField field);

    void alterProductPropertyTableDropField(@Param("productId") Long productId,
                                             @Param("field") TimescaleTableField field);

    void insert(@Param("device") IotDeviceDO device,
                @Param("properties") Map<String, Object> properties,
                @Param("ts") Long ts,
                @Param("reportTime") Long reportTime);

    List<IotDevicePropertyRespVO> selectListByHistory(@Param("reqVO") IotDevicePropertyHistoryListReqVO reqVO);

    /**
     * 查询设备传感器历史数据（用于前端历史记录页）
     *
     * @param productId 产品编号（product_property_${productId} 表名后缀）
     * @param deviceId   设备数值 id（device_property_${id} 表名后缀）
     * @param startTime  起始时间戳（毫秒）
     * @param endTime    结束时间戳（毫秒）
     * @return 每行包含 record_time / temperature / light_level
     */
    List<Map<String, Object>> selectSensorHistory(
            @Param("productId") Long productId,
            @Param("deviceId") Long deviceId,
            @Param("startTime") long startTime,
            @Param("endTime") long endTime
    );

}
