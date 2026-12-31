package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.LoginUser;
import com.jxust.grade.dto.LoginDTO;
import com.jxust.grade.dto.PasswordDTO;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

/**
 * 登录认证与账号服务
 * 密码直接比对明文，教学演示够用，真实项目要换成加密存储
 */
@Service
public class AuthService {

    private final SysUserMapper sysUserMapper;

    public AuthService(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    /**
     * 校验账号密码，通过了就返回登录用户对象，由 Controller 放进 session
     */
    public LoginUser login(LoginDTO dto) {
        SysUser user = sysUserMapper.findByUsername(dto.getUsername().trim());
        if (user == null) {
            throw new BusinessException("账号或密码不正确");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被停用，请联系管理员");
        }
        if (!user.getPassword().equals(dto.getPassword())) {
            throw new BusinessException("账号或密码不正确");
        }
        return new LoginUser(user.getId(), user.getUsername(), user.getRealName(),
                user.getRole(), user.getRefId());
    }

    public void changePassword(Long userId, PasswordDTO dto) {
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        if (!user.getPassword().equals(dto.getOldPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (user.getPassword().equals(dto.getNewPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        sysUserMapper.updatePassword(userId, dto.getNewPassword());
    }
}
