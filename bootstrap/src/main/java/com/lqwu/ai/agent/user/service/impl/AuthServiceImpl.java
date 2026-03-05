package com.lqwu.ai.agent.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lqwu.ai.agent.framework.exception.ClientException;
import com.lqwu.ai.agent.user.controller.request.LoginRequest;
import com.lqwu.ai.agent.user.controller.vo.LoginVO;
import com.lqwu.ai.agent.user.dao.entity.UserEntity;
import com.lqwu.ai.agent.user.dao.mapper.UserMapper;
import com.lqwu.ai.agent.user.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_AVATAR_URL = "https://avatars.githubusercontent.com/u/583231?v=4";
    private final UserMapper userMapper;

    /**
     * 登录
     * @param requestParam 请求参数
     * @return 登录信息
     */
    @Override
    public LoginVO login(LoginRequest requestParam) {
        String username = requestParam.getUsername();
        String password = requestParam.getPassword();
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            throw new ClientException("用户名或密码不能为空");
        }
        UserEntity user = findByUsername(username);
        if (user == null || !passwordMatches(password, user.getPassword())) {
            throw new ClientException("用户名或密码错误");
        }
        if (user.getId() == null) {
            throw new ClientException("用户信息异常");
        }
        String loginId = user.getId().toString();
        StpUtil.login(loginId);
        String avatar = StrUtil.isBlank(user.getAvatar()) ? DEFAULT_AVATAR_URL : user.getAvatar();
        return new LoginVO(loginId, user.getRole(), StpUtil.getTokenValue(), avatar);
    }

    /**
     * 密码匹配
     * @param input 输入密码
     * @param stored 存储密码
     * @return 匹配结果
     */
    private boolean passwordMatches(String input, String stored) {
        if (stored == null) {
            return input == null;
        }
        return stored.equals(getEncryptPassword(input));
    }

    /**
     * 获取加密后的密码
     * @param userPassword 密码
     * @return 加密后的密码
     */
    public String getEncryptPassword(String userPassword) {
        // 盐值，混淆密码
        final String SALT = "lqwu";
        return DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
    }

    /**
     * 根据用户名查询用户信息
     * @param username 用户名
     * @return 用户信息
     */
    private UserEntity findByUsername(String username) {
        if (StrUtil.isBlank(username)){
            return null;
        }
        return userMapper.selectOne(
                Wrappers.lambdaQuery(UserEntity.class)
                        .eq(UserEntity::getUsername, username)
                        .eq(UserEntity::getDeleted, 0)
        );
    }

    /**
     * 登出
     */
    @Override
    public void logout() {
        StpUtil.logout();
    }
}
