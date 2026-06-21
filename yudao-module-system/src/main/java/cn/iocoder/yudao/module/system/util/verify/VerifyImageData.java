package cn.iocoder.yudao.module.system.util.verify;

import cn.iocoder.yudao.module.system.controller.admin.account.vo.VerifyPointVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyImageData {

    private String uuid;

    private String baseImgUid;

    private String textImgUid;

    private List<VerifyPointVO> pointArr;

}
