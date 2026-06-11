package com.zzyl.nursing.service.impl;

import java.util.*;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zzyl.common.utils.DateUtils;
import com.zzyl.framework.web.service.TokenService;
import com.zzyl.nursing.dto.UserLoginRequestDto;
import com.zzyl.nursing.vo.LoginVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.zzyl.nursing.mapper.FamilyMemberMapper;
import com.zzyl.nursing.domain.FamilyMember;
import com.zzyl.nursing.service.IFamilyMemberService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 老人家属Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-06-08
 */
@Service
public class FamilyMemberServiceImpl extends ServiceImpl<FamilyMemberMapper,FamilyMember> implements IFamilyMemberService
{
    @Autowired
    private FamilyMemberMapper familyMemberMapper;

    /**
     * 查询老人家属
     * 
     * @param id 老人家属主键
     * @return 老人家属
     */
    @Override
    public FamilyMember selectFamilyMemberById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询老人家属列表
     * 
     * @param familyMember 老人家属
     * @return 老人家属
     */
    @Override
    public List<FamilyMember> selectFamilyMemberList(FamilyMember familyMember)
    {
        return familyMemberMapper.selectFamilyMemberList(familyMember);
    }

    /**
     * 新增老人家属
     * 
     * @param familyMember 老人家属
     * @return 结果
     */
    @Override
    public int insertFamilyMember(FamilyMember familyMember)
    {
        return save(familyMember)?1:0;
    }

    /**
     * 修改老人家属
     * 
     * @param familyMember 老人家属
     * @return 结果
     */
    @Override
    public int updateFamilyMember(FamilyMember familyMember)
    {
        return updateById(familyMember)?1:0;
    }

    /**
     * 批量删除老人家属
     * 
     * @param ids 需要删除的老人家属主键
     * @return 结果
     */
    @Override
    public int deleteFamilyMemberByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids))?1:0;
    }

    /**
     * 删除老人家属信息
     * 
     * @param id 老人家属主键
     * @return 结果
     */
    @Override
    public int deleteFamilyMemberById(Long id)
    {
        return removeById(id)?1:0;
    }

    /**
     * 微信小程序登录
     *
     * @param userLoginRequestDto
     * @return
     */
    static List<String> DEFAULT_NICKNAME_PREFIX = ListUtil.of("生活更美好",
            "大桔大利",
            "日富一日",
            "好柿开花",
            "柿柿如意",
            "一椰暴富",
            "大柚所为",
            "杨梅吐气",
            "天生荔枝"
    );
    @Autowired
    private WechatServiceImpl wechatServiceImpl;
    @Autowired
    private TokenService tokenService;
    @Override
    public LoginVo login(UserLoginRequestDto userLoginRequestDto) {

        // 获取OpenId  微信服务器获取
        String openId = wechatServiceImpl.getOpenid(userLoginRequestDto.getCode());
        // 利用OpenId获取老人家属信息  查数据端
        FamilyMember familyMember = familyMemberMapper.selectOne(Wrappers.<FamilyMember>lambdaQuery().eq(FamilyMember::getOpenId, openId));
        // 获取phone   微信服务器获取
        String phone = wechatServiceImpl.getPhone(userLoginRequestDto.getPhoneCode());
        // 保存或更新用户
        if (familyMember == null) {
            // 保存一个新的
            Random random = new Random();
            String nikeName = DEFAULT_NICKNAME_PREFIX.get(random.nextInt(DEFAULT_NICKNAME_PREFIX.size())) + phone.substring(7);
            familyMember = FamilyMember.builder().
                    phone(phone).
                    name(nikeName).
                    openId(openId).
                    build();
            familyMemberMapper.insert(familyMember);
        } else if (familyMember != null && !phone.equals(familyMember.getPhone())) {
            familyMember.setPhone(phone);
            updateById(familyMember);

        }

        // 用户存在且电话号码与之前的也一致 :直接生成token和小程序昵称 响应信息
        LoginVo loginVo = new LoginVo();
        Map<String, Object> map = new HashMap<>();
        map.put("userName", familyMember.getName());
        map.put("userId", familyMember.getId());
        String token = tokenService.createToken(map);
        loginVo.setToken(token);
        loginVo.setNickName(familyMember.getName());
        return loginVo;
    }

}
