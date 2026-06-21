package cn.iocoder.yudao.module.iot.framework.timescaledb.config;

import cn.iocoder.yudao.module.iot.service.device.message.IotDeviceMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Timescale 表初始化的 Configuration
 *
 * @author alwayssuper
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TimescaleTableInitRunner implements ApplicationRunner {

    private final IotDeviceMessageService deviceMessageService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            // 初始化设备消息表
            deviceMessageService.defineDeviceMessageTable();
        } catch (Exception ex) {
            // Timescale 未配置时降级为警告，不阻止系统启动
            log.warn("[run][Timescale未配置或初始化失败，设备消息存储将不可用: {}]", ex.getMessage());
        }
    }

}
