package com.jxust.grade.controller;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.LoginUser;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.LoginDTO;
import com.jxust.grade.dto.LoginVO;
import com.jxust.grade.dto.PasswordDTO;
import com.jxust.grade.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录认证接口
 * 登录成功后把用户放进 HttpSession，浏览器带着 JSESSIONID 回来就知道是谁，
 * 这套机制和课本里 Cookie 加 Session 是一回事
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO dto, HttpServletRequest request) {
        LoginUser user = authService.login(dto);
        request.getSession().setAttribute("loginUser", user);
        LoginVO vo = new LoginVO(user.getUserId(), user.getUsername(), user.getRealName(),
                user.getRole(), user.getRefId());
        return Result.ok(vo);
    }

    @GetMapping("/info")
    public Result<LoginUser> info(HttpServletRequest request) {
        return Result.ok(currentUser(request));
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Result.ok();
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody PasswordDTO dto, HttpServletRequest request) {
        authService.changePassword(currentUser(request).getUserId(), dto);
        return Result.ok();
    }

    /**
     * 从 session 里取当前登录用户，取不到说明没登录
     */
    private LoginUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        LoginUser user = null;
        if (session != null) {
            user = (LoginUser) session.getAttribute("loginUser");
        }
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return user;
    }
}
