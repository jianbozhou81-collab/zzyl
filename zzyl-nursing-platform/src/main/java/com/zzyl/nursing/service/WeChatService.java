package com.zzyl.nursing.service;

public interface WeChatService {
    /**
     * 获取openid
     * @param code
     * @return
     */
    public String getOpenid(String code);
    /**
     * 获取access_token
     */
    public String getAccessToken();
    /**
     * 获取手机号
     * @param phoneCode
     * @return
     */
    public String getPhone(String phoneCode);

}
