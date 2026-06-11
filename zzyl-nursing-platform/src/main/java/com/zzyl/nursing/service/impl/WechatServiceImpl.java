package com.zzyl.nursing.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.zzyl.nursing.service.WeChatService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class WechatServiceImpl implements WeChatService {
    // 登录凭证获取url
    private static final String GET_OPENID_URL = "https://api.weixin.qq.com/sns/jscode2session?grant_type=authorization_code";

    // 手机号获取前提的access_token的获取 url
    private static final String GET_ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential";

    // 手机号获取url
    private static final String GET_PHONE_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=";

    /**
     * 获取openid
     *
     * @param code
     * @return String openid
     */
    @Override
    public String getOpenid(String code) {
        Map<String, Object> params = new HashMap<>();
        params.put("appid", "wx930bd0bd73209978");
        params.put("secret", "f5c2efc45c820a8f92dbf5b726b4a749");
        params.put("js_code", code);
        // 发送请求
        String result = HttpUtil.get(GET_OPENID_URL, params);
        JSONObject jsonObject = JSONUtil.parseObj(result);//本质是一个map集合
        // 判断是否获取失败
        if (jsonObject.getInt("errcode") != null) {
            throw new RuntimeException("获取openid失败");
        }
        String openid = jsonObject.getStr("openid");
        return openid;
    }
    /**
     * 获取access_token
     *
     */
    @Override
    public String getAccessToken() {
        // 定义请求参数
        Map<String, Object> params = new HashMap<>();
        params.put("appid", "wx930bd0bd73209978");
        params.put("secret", "f5c2efc45c820a8f92dbf5b726b4a749");
        // 发送请求获取响应体
        String result = HttpUtil.get(GET_ACCESS_TOKEN_URL, params);
        JSONObject jsonObject = JSONUtil.parseObj(result);
        // 判断获取的结果是否为空
        if (jsonObject.getInt("errcode") != null) {
            throw new RuntimeException("获取access_token失败");
        }
        String access_token = jsonObject.getStr("access_token");
        return access_token;
    }
    /**
     * 获取手机号
     *
     * @param phoneCode
     * @return
     */
    @Override
    public String getPhone(String phoneCode) {
        // 定义请求参数
        Map<String, Object> params = new HashMap<>();
        params.put("code", phoneCode);

        // 拼接url
        String url = GET_PHONE_URL+getAccessToken();

        // 获取结果
        // 请求集合转成json请求体
        String jsonCode = JSONUtil.toJsonStr(params);
        String result = HttpUtil.post(url, jsonCode);
        JSONObject jsonObject = JSONUtil.parseObj(result);


        String phone = jsonObject.getJSONObject("phone_info").getStr("phoneNumber");
        return phone;
    }

}
