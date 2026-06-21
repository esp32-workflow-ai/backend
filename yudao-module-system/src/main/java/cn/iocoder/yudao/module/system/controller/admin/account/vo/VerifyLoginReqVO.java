package cn.iocoder.yudao.module.system.controller.admin.account.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class VerifyLoginReqVO {

    @NotBlank(message = "验证码编号不能为空")
    private String uuid;

    @NotEmpty(message = "请选择验证码坐标")
    private List<VerifyPointVO> pointArr;

    @NotBlank(message = "登录账号不能为空")
    private String username;

    private String email;

    @NotBlank(message = "密码不能为空")
    private String password;

    public String getLoginUsername() {
        return username != null && !username.isBlank() ? username : email;
    }

}
