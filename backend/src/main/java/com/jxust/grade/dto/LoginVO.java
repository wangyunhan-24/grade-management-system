package com.jxust.grade.dto;


/**
 * 登录返回结果
 * 会话改成 HttpSession 之后，这里不再返回令牌，只返回给前端显示用的基本信息
 */
public class LoginVO {

    private Long userId;
    private String username;
    private String realName;
    private String role;
    private Long refId;

    public LoginVO() {
    }

    public LoginVO(Long userId, String username, String realName, String role, Long refId) {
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
