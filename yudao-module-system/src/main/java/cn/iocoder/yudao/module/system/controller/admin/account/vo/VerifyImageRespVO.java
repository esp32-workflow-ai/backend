
package cn.iocoder.yudao.module.system.controller.admin.account.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyImageRespVO {

    private String uuid;

    private String baseImgUid;

    private String textImgUid;

}
