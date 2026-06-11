package com.zzyl;

import com.zzyl.nursing.service.impl.WechatServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class WxchatText {
    @Autowired
    private WechatServiceImpl wechatServiceImpl;

    @Test
    public void testGetOpenid() {
        String openid = wechatServiceImpl.getOpenid("0f3enHGa16sJSL00GGJa1vVPKC0enHGy");//临时的,每次用都啊哟换
        System.out.println(openid);
    }
    @Test
    public void testGetPhone() {
        String phone = wechatServiceImpl.getPhone("ae653fc86f01353167c93e6c92d279a9d95b2a312eba0db7b200447dd65ab000");//临时的,每次用都啊哟换
        System.out.println(phone);
    }
}
