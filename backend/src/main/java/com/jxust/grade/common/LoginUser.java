package com.jxust.grade.common;

import java.io.Serializable;

/**
 * 登录态用户信息
 * 这个对象要放进 HttpSession，所以实现 Serializable，
 * 万一服务器重启把会话写盘也不会出错
 */
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private String username;
    private String realName;
    private String role;
    /** 学生 id 或教师 id */
    private Long refId;

    public LoginUser() {
    }

    public LoginUser(Long userId, String username, String realName, String role, Long refId) {
        this.userId = userId;
        this.username = username;
        this.realName = realName;
        this.role = role;
        this.refId = refId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Long getRefId() {
        return refId;
    }

    public void setRefId(Long refId) {
        this.refId = refId;
    }
}
