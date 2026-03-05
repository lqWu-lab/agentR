package com.lqwu.ai.agent.user.controller.request;

import lombok.Data;
import org.springframework.util.DigestUtils;

/**
 * 用户更新请求
 */
@Data
public class UserUpdateRequest {

    /**
     * 用户名
     */
    private String username;

    /**
     * 新密码（可选）
     */
    private String password;

    /**
     * 角色（admin/user）
     */
    private String role;

    /**
     * 头像地址
     */
    private String avatar;
}
