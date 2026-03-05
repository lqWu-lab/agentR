package com.lqwu.ai.agent.user.service;

import com.lqwu.ai.agent.user.controller.request.LoginRequest;
import com.lqwu.ai.agent.user.controller.vo.LoginVO;

public interface AuthService {

    /**
     * 登录
     * @param requestParam 请求参数
     * @return 登录信息
     */
    LoginVO login(LoginRequest requestParam);

    /**
     * 登出
     */
    void logout();
}
