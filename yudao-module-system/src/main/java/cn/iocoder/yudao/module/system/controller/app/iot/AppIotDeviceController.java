package cn.iocoder.yudao.module.system.controller.app.iot;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotDeviceDO;
import cn.iocoder.yudao.module.system.service.iot.AppIotDeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 APP - IoT 设备管理")
@RestController
@RequestMapping("/iot/terminal/device")
@Validated
public class AppIotDeviceController {

    @Resource
    private AppIotDeviceService deviceService;

    @GetMapping("/my")
    @Operation(summary = "获取我的设备")
    public CommonResult<DeviceRespVO> getMyDevice() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        AppIotDeviceDO device = deviceService.getMyDevice(userId);
        return success(toRespVO(device));
    }

    @PostMapping("/bind")
    @Operation(summary = "绑定设备")
    public CommonResult<Long> bindDevice(@Valid @RequestBody BindReqVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(deviceService.bindDevice(userId, req.getDeviceSn(), req.getDeviceName()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新设备信息")
    public CommonResult<Boolean> updateDevice(@Valid @RequestBody UpdateReqVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        deviceService.updateDevice(userId, req.getId(), req.getDeviceName(), req.getRemark());
        return success(true);
    }

    @PutMapping("/settings")
    @Operation(summary = "更新设备同步配置")
    public CommonResult<Boolean> updateDeviceSettings(@Valid @RequestBody SettingsReqVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        deviceService.updateDeviceSettings(userId, req.getId(), req.getOledBrightness(), req.getPollingIntervalMs(),
                req.getDndEnabled(), req.getDndStartTime(), req.getDndEndTime(), req.getSittingConfigJson());
        return success(true);
    }

    @DeleteMapping("/unbind")
    @Operation(summary = "解绑设备")
    @Parameter(name = "id", description = "设备ID", required = true)
    public CommonResult<Boolean> unbindDevice(@RequestParam("id") @NotNull Long id) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        deviceService.unbindDevice(userId, id);
        return success(true);
    }

    @PostMapping("/command")
    @Operation(summary = "发送设备指令")
    public CommonResult<Boolean> sendCommand(@Valid @RequestBody CommandReqVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        deviceService.sendCommand(userId, req.getCommandType(), req.getPayload());
        return success(true);
    }

    @PostMapping("/heartbeat")
    @Operation(summary = "设备心跳上报（设备端调用）")
    public CommonResult<Boolean> heartbeat(@Valid @RequestBody HeartbeatReqVO req) {
        deviceService.reportHeartbeat(req.getDeviceSn(), req.getIpAddress(), req.getFirmwareVersion());
        return success(true);
    }

    // ========== 内部方法 ==========

    private DeviceRespVO toRespVO(AppIotDeviceDO d) {
        if (d == null) return null;
        DeviceRespVO vo = new DeviceRespVO();
        vo.setId(d.getId());
        vo.setUserId(d.getUserId());
        vo.setDeviceSn(d.getDeviceId());
        vo.setDeviceName(d.getName());
        vo.setStatus(d.getOnlineStatus());
        vo.setFirmwareVersion(d.getFirmwareVersion());
        vo.setOledBrightness(d.getOledBrightness());
        vo.setPollingIntervalMs(d.getPollingIntervalMs());
        vo.setDndEnabled(d.getDndEnabled());
        vo.setDndStartTime(d.getDndStartTime());
        vo.setDndEndTime(d.getDndEndTime());
        vo.setSittingConfigJson(d.getSittingConfigJson());
        vo.setIpAddress(d.getIpAddress());
        vo.setLastOnlineTime(d.getLastHeartbeatTime());
        vo.setRemark(d.getRemark());
        return vo;
    }

    // ========== VO ==========

    @Data
    public static class DeviceRespVO {
        private Long id;
        private Long userId;
        private String deviceSn;
        private String deviceName;
        private Integer status;
        private String firmwareVersion;
        private Integer oledBrightness;
        private Integer pollingIntervalMs;
        private Boolean dndEnabled;
        private String dndStartTime;
        private String dndEndTime;
        private String sittingConfigJson;
        private String ipAddress;
        private LocalDateTime lastOnlineTime;
        private String remark;
    }

    @Data
    public static class BindReqVO {
        @NotBlank(message = "设备序列号不能为空")
        private String deviceSn;
        private String deviceName;
    }

    @Data
    public static class UpdateReqVO {
        @NotNull(message = "设备ID不能为空")
        private Long id;
        @NotBlank(message = "设备名称不能为空")
        private String deviceName;
        private String remark;
    }

    @Data
    public static class SettingsReqVO {
        @NotNull(message = "设备ID不能为空")
        private Long id;
        @NotNull(message = "OLED亮度不能为空")
        private Integer oledBrightness;
        @NotNull(message = "数据刷新频率不能为空")
        private Integer pollingIntervalMs;
        private Boolean dndEnabled;
        private String dndStartTime;
        private String dndEndTime;
        private String sittingConfigJson;
    }

    @Data
    public static class CommandReqVO {
        @NotBlank(message = "指令类型不能为空")
        private String commandType;
        private String payload;
    }

    @Data
    public static class HeartbeatReqVO {
        @NotBlank(message = "设备标识不能为空")
        private String deviceSn;
        private String ipAddress;
        private String firmwareVersion;
    }

}
