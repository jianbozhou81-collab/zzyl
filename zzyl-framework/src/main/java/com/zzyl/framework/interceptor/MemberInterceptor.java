package com.zzyl.framework.interceptor;

import cn.hutool.core.map.MapUtil;
import com.zzyl.common.utils.StringUtils;
import com.zzyl.common.utils.UserThreadLocal;
import com.zzyl.framework.web.service.TokenService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
@Component
public class MemberInterceptor implements HandlerInterceptor {

    @Autowired
    private TokenService tokenService;
    /**
     * 放行前进行处理
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取前端header中的token
        String token = request.getHeader("authorization");
        if (StringUtils.isEmpty( token)){
            throw new RuntimeException("认证失败");

        }
        // 解析token
        Claims claims = tokenService.parseToken(token);
        if (ObjectUtils.isEmpty( claims)){
            throw new RuntimeException("认证失败");
        }

        // 获取当前用户userId
        Long userId = MapUtil.get(claims, "userId", Long.class);

        // 存入到Threadlocal中
        UserThreadLocal.set(userId);
        // 放行
        return true;
    }

    /**
     * 放行后一定处理
     * @param request
     * @param response
     * @param handler
     * @param ex
     * @throws Exception
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserThreadLocal.remove();
    }
}
