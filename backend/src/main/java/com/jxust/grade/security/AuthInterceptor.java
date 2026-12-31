package com.jxust.grade.security;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.LoginUser;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 登录校验拦截器
 * 干两件事：
 * 1. 看 session 里有没有登录用户，没有就返回 401
 * 2. 按请求路径和请求方式判断这个角色能不能进，不能就返回 403
 * 角色规则集中写在这里，不用在每个接口上贴注解，一眼能看完
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        String method = request.getMethod();

        // 登录接口不需要登录态
        if (path.equals("/api/auth/login")) {
            return true;
        }

        HttpSession session = request.getSession();
        LoginUser user = (LoginUser) session.getAttribute("loginUser");
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }

        String role = user.getRole();

        // 学生只能用个人成绩相关接口，成绩单页面的学期下拉也要用
        if ("STUDENT".equals(role)) {
            boolean allowed = path.startsWith("/api/scores/my")
                    || path.startsWith("/api/auth/")
                    || path.equals("/api/offerings/semesters");
            if (allowed) {
                return true;
            }
            throw new BusinessException(403, "没有操作权限");
        }

        // 教师只能看数据，能录成绩和提交，不能增删改基础数据
        if ("TEACHER".equals(role)) {
            boolean readOnly = "GET".equals(method);
            boolean allowedWrite = path.equals("/api/scores/batch")
                    || path.endsWith("/submit")
                    || path.startsWith("/api/auth/");
            if (readOnly || allowedWrite) {
                return true;
            }
            throw new BusinessException(403, "没有操作权限");
        }

        // 管理员全部放行
        if ("ADMIN".equals(role)) {
            return true;
        }

        throw new BusinessException(403, "没有操作权限");
    }
}
