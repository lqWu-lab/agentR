package com.lqwu.ai.agent.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lqwu.ai.agent.user.controller.request.ChangePasswordRequest;
import com.lqwu.ai.agent.user.controller.request.UserCreateRequest;
import com.lqwu.ai.agent.user.controller.request.UserPageRequest;
import com.lqwu.ai.agent.user.controller.request.UserUpdateRequest;
import com.lqwu.ai.agent.user.controller.vo.UserVO;
import com.lqwu.ai.agent.user.dao.entity.UserEntity;

public interface UserService extends IService<UserEntity> {

    /**
     * 分页查询用户列表
     * @param requestParam 请求参数
     * @return 用户列表
     */
    IPage<UserVO> pageQuery(UserPageRequest requestParam);

    /**
     * 创建用户
     * @param requestParam 请求参数
     * @return 创建成功的用户ID
     */
    String create(UserCreateRequest requestParam);

    /**
     * 修改用户
     * @param id 用户ID
     * @param requestParam 请求参数
     */
    void updateUser(String id, UserUpdateRequest requestParam);

    /**
     * 删除用户
     * @param id 用户ID
     */
    void delete(String id);

    /**
     * 修改密码
     * @param requestParam 请求参数
     */
    void changePassword(ChangePasswordRequest requestParam);
}
