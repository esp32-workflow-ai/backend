package cn.iocoder.yudao.module.system.controller.admin.account;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.system.controller.admin.account.vo.VerifyImageCheckReqVO;
import cn.iocoder.yudao.module.system.controller.admin.account.vo.VerifyImageRespVO;
import cn.iocoder.yudao.module.system.controller.admin.account.vo.VerifyLoginReqVO;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthLoginRespVO;
import cn.iocoder.yudao.module.system.service.account.VerifyAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import javax.validation.Valid;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户端 - 图形验证码登录")
@RestController
@RequestMapping("/account")
@Validated
public class AccountController {

    @Resource
    private VerifyAccountService verifyAccountService;

    @PostMapping("/getVerifyImg")
    @Operation(summary = "获得点选图形验证码")
    @PermitAll
    @TenantIgnore
    public CommonResult<VerifyImageRespVO> getVerifyImg() throws Exception {
        return success(verifyAccountService.getVerifyImg());
    }

    @PostMapping("/verifyImage")
    @Operation(summary = "校验点选图形验证码")
    @PermitAll
    @TenantIgnore
    public CommonResult<Boolean> verifyImage(@RequestBody @Valid VerifyImageCheckReqVO reqVO) throws Exception {
        verifyAccountService.verifyImage(reqVO.getUuid(), reqVO.getPointArr());
        return success(true);
    }

    @PostMapping("/verifyAndLogin")
    @Operation(summary = "校验点选图形验证码并登录")
    @PermitAll
    public CommonResult<AuthLoginRespVO> verifyAndLogin(@RequestBody @Valid VerifyLoginReqVO reqVO) throws Exception {
        return success(verifyAccountService.verifyAndLogin(reqVO));
    }

}
