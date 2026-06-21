package cn.iocoder.yudao.module.system.service.account;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.system.controller.admin.account.vo.VerifyImageRespVO;
import cn.iocoder.yudao.module.system.controller.admin.account.vo.VerifyLoginReqVO;
import cn.iocoder.yudao.module.system.controller.admin.account.vo.VerifyPointVO;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthLoginRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.enums.oauth2.OAuth2ClientConstants;
import cn.iocoder.yudao.module.system.service.auth.AdminAuthService;
import cn.iocoder.yudao.module.system.service.oauth2.OAuth2TokenService;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import cn.iocoder.yudao.module.system.util.verify.VerifyImageData;
import cn.iocoder.yudao.module.system.util.verify.VerifyImageRender;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.AUTH_LOGIN_BAD_CREDENTIALS;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.AUTH_LOGIN_CAPTCHA_CODE_ERROR;

@Service
public class VerifyAccountService {

    private static final String VERIFY_KEY_PREFIX = "user-login-verify:";
    private static final long VERIFY_EXPIRE_MINUTES = 5;
    private static final int MAX_SIZE = 30;

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private AdminAuthService authService;
    @Resource
    private OAuth2TokenService oauth2TokenService;
    @Resource
    private AdminUserService userService;

    public VerifyImageRespVO getVerifyImg() throws Exception {
        VerifyImageData data = VerifyImageRender.renderImage();
        stringRedisTemplate.opsForValue().set(VERIFY_KEY_PREFIX + data.getUuid(),
                objectMapper.writeValueAsString(data.getPointArr()), VERIFY_EXPIRE_MINUTES, TimeUnit.MINUTES);
        return new VerifyImageRespVO(data.getUuid(), data.getBaseImgUid(), data.getTextImgUid());
    }

    public AuthLoginRespVO verifyAndLogin(VerifyLoginReqVO reqVO) throws Exception {
        verifyImage(reqVO.getUuid(), reqVO.getPointArr());

        String username = reqVO.getLoginUsername();
        if (username == null || username.isBlank()) {
            throw exception(AUTH_LOGIN_BAD_CREDENTIALS);
        }
        AdminUserDO user = authService.authenticate(username, reqVO.getPassword());
        return TenantUtils.execute(user.getTenantId(), () -> {
            userService.updateUserLogin(user.getId(), ServletUtils.getClientIP());
            OAuth2AccessTokenDO accessToken = oauth2TokenService.createAccessToken(user.getId(), UserTypeEnum.ADMIN.getValue(),
                    OAuth2ClientConstants.CLIENT_ID_DEFAULT, null);
            return BeanUtils.toBean(accessToken, AuthLoginRespVO.class);
        });
    }

    public void verifyImage(String uuid, List<VerifyPointVO> pointArr) throws Exception {
        String key = VERIFY_KEY_PREFIX + uuid;
        String json = stringRedisTemplate.opsForValue().getAndDelete(key);
        if (json == null) {
            throw exception(AUTH_LOGIN_CAPTCHA_CODE_ERROR, "验证不通过！原因：超过五分钟期限");
        }

        List<VerifyPointVO> savedPoints = objectMapper.readValue(json,
                objectMapper.getTypeFactory().constructCollectionType(List.class, VerifyPointVO.class));
        if (!isPointListMatched(savedPoints, pointArr)) {
            throw exception(AUTH_LOGIN_CAPTCHA_CODE_ERROR, "验证不通过！原因：勾选错误！");
        }
    }

    private boolean isPointListMatched(List<VerifyPointVO> savedPoints, List<VerifyPointVO> inputPoints) {
        if (savedPoints == null || inputPoints == null || savedPoints.size() != inputPoints.size()) {
            return false;
        }
        for (int i = 0; i < savedPoints.size(); i++) {
            VerifyPointVO savedPoint = savedPoints.get(i);
            VerifyPointVO inputPoint = inputPoints.get(i);
            if (savedPoint.getX() == null || savedPoint.getY() == null
                    || inputPoint.getX() == null || inputPoint.getY() == null) {
                return false;
            }
            int xDiff = Math.abs(savedPoint.getX() - inputPoint.getX());
            int yDiff = Math.abs(savedPoint.getY() - inputPoint.getY());
            if (!((MAX_SIZE * MAX_SIZE) * 1.5 > xDiff * xDiff + yDiff * yDiff)) {
                return false;
            }
        }
        return true;
    }

}
