package cn.iocoder.yudao.module.iot.framework.timescaledb.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TimescaleDB 表字段
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimescaleTableField {

    /**
     * 字段名 - 时序数据时间列
     */
    public static final String FIELD_TS = "ts";

    public static final String TYPE_SMALLINT = "SMALLINT";
    public static final String TYPE_INTEGER = "INTEGER";
    public static final String TYPE_REAL = "REAL";
    public static final String TYPE_DOUBLE = "DOUBLE PRECISION";
    public static final String TYPE_BOOL = "BOOLEAN";
    public static final String TYPE_VARCHAR = "VARCHAR";
    public static final String TYPE_TIMESTAMP = "TIMESTAMP";
    public static final String TYPE_TIMESTAMPTZ = "TIMESTAMPTZ";

    /**
     * 字段长度 - VARCHAR 默认长度
     */
    public static final int LENGTH_VARCHAR = 1024;

    /**
     * 备注
     */
    public static final String NOTE_TAG = "TAG";

    /**
     * 字段名
     */
    private String field;

    /**
     * 字段类型
     */
    private String type;

    /**
     * 字段长度
     */
    private Integer length;

    /**
     * 注释
     */
    private String note;

    public TimescaleTableField(String field, String type) {
        this.field = field;
        this.type = type;
    }

}
