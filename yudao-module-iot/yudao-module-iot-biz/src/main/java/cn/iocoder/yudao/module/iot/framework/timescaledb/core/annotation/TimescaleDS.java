package cn.iocoder.yudao.module.iot.framework.timescaledb.core.annotation;

import com.baomidou.dynamic.datasource.annotation.DS;

import java.lang.annotation.*;

/**
 * TimescaleDB 数据源
 *
 * @author 芋道源码
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@DS("timescaledb")
public @interface TimescaleDS {
}