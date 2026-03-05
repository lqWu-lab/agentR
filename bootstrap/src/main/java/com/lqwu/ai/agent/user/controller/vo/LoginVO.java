package com.lqwu.ai.agent.user.controller.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录返回结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 角色
     */
    private String role;

    /**
     * 登录凭证
     */
    private String token;

    /**
     * 头像
     */
    private String avatar;
}
