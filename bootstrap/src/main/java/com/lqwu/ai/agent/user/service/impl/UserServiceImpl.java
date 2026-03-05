package com.lqwu.ai.agent.user.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lqwu.ai.agent.framework.context.LoginUser;
import com.lqwu.ai.agent.framework.context.UserContext;
import com.lqwu.ai.agent.framework.exception.ClientException;
import com.lqwu.ai.agent.user.controller.request.ChangePasswordRequest;
import com.lqwu.ai.agent.user.controller.request.UserCreateRequest;
import com.lqwu.ai.agent.user.controller.request.UserPageRequest;
import com.lqwu.ai.agent.user.controller.request.UserUpdateRequest;
import com.lqwu.ai.agent.user.controller.vo.UserVO;
import com.lqwu.ai.agent.user.dao.entity.UserEntity;
import com.lqwu.ai.agent.user.dao.mapper.UserMapper;
import com.lqwu.ai.agent.user.enums.UserRole;
import com.lqwu.ai.agent.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, UserEntity>
        implements UserService {

    private static final String DEFAULT_ADMIN_USERNAME = "admin";

    /**
     * 分页查询用户列表
     * @param requestParam 请求参数
     * @return 用户列表
     */
    @Override
    public IPage<UserVO> pageQuery(UserPageRequest requestParam) {
        String keyword = StrUtil.trimToNull(requestParam.getKeyword());
        Page<UserEntity> page = new Page<>(requestParam.getCurrent(), requestParam.getSize());
        Page<UserEntity> result = this.page(
                page,
                Wrappers.lambdaQuery(UserEntity.class)
                        .eq(UserEntity::getDeleted, 0)
                        .and(StrUtil.isNotBlank(keyword), wrapper -> wrapper
                                .like(UserEntity::getUsername, keyword)
                                .or()
                                .like(UserEntity::getRole, keyword))
                        .orderByDesc(UserEntity::getUpdateTime)
        );
        return result.convert(this::toVO);
    }

    /**
     * 创建用户
     * @param requestParam 请求参数
     * @return 创建成功的用户ID
     */
    @Override
    public String create(UserCreateRequest requestParam) {
        Assert.notNull(requestParam, () -> new ClientException("请求不能为空"));
        String username = StrUtil.trimToNull(requestParam.getUsername());
        String password = StrUtil.trimToNull(requestParam.getPassword());
        password = getEncryptPassword(password);// 加密
        String role = StrUtil.trimToNull(requestParam.getRole());
        Assert.notBlank(username, () -> new ClientException("用户名不能为空"));
        Assert.notBlank(password, () -> new ClientException("密码不能为空"));

        if (DEFAULT_ADMIN_USERNAME.equalsIgnoreCase(username)) {
            throw new ClientException("默认管理员用户名不可用");
        }
        role = normalizeRole(role);
        ensureUsernameAvailable(username, null);

        UserEntity record = UserEntity.builder()
                .username(username)
                .password(password)
                .role(role)
                .avatar(StrUtil.trimToNull(requestParam.getAvatar()))
                .build();
        this.save(record);
        return String.valueOf(record.getId());
    }

    /**
     * 修改用户
     * @param id 用户ID
     * @param requestParam 请求参数
     */
    @Override
    public void updateUser(String id, UserUpdateRequest requestParam) {
        Assert.notNull(requestParam, () -> new ClientException("请求不能为空"));
        UserEntity record = loadById(id);
        ensureNotDefaultAdmin(record);

        if (requestParam.getUsername() != null) {
            String username = StrUtil.trimToNull(requestParam.getUsername());
            Assert.notBlank(username, () -> new ClientException("用户名不能为空"));
            if (!username.equals(record.getUsername())) {
                if (DEFAULT_ADMIN_USERNAME.equalsIgnoreCase(username)) {
                    throw new ClientException("默认管理员用户名不可用");
                }
                ensureUsernameAvailable(username, record.getId());
            }
            record.setUsername(username);
        }

        if (requestParam.getRole() != null) {
            record.setRole(normalizeRole(requestParam.getRole()));
        }

        if (requestParam.getAvatar() != null) {
            record.setAvatar(StrUtil.trimToNull(requestParam.getAvatar()));
        }

        if (requestParam.getPassword() != null) {
            String password = StrUtil.trimToNull(requestParam.getPassword());
            Assert.notBlank(password, () -> new ClientException("新密码不能为空"));
            password = getEncryptPassword(password);// 加密
            record.setPassword(password);
        }

        this.updateById(record);
    }

    /**
     * 删除用户
     * @param id 用户ID
     */
    @Override
    public void delete(String id) {
        UserEntity record = loadById(id);
        ensureNotDefaultAdmin(record);
        this.removeById(record.getId());
    }

    /**
     * 修改密码
     * @param requestParam 请求参数
     */
    @Override
    public void changePassword(ChangePasswordRequest requestParam) {
        Assert.notNull(requestParam, () -> new ClientException("请求不能为空"));
        String current = StrUtil.trimToNull(requestParam.getCurrentPassword());
        String next = StrUtil.trimToNull(requestParam.getNewPassword());
        Assert.notBlank(current, () -> new ClientException("当前密码不能为空"));
        Assert.notBlank(next, () -> new ClientException("新密码不能为空"));

        LoginUser loginUser = UserContext.requireUser();
        UserEntity record = this.getOne(
                Wrappers.lambdaQuery(UserEntity.class)
                        .eq(UserEntity::getId, parseId(loginUser.getUserId()))
                        .eq(UserEntity::getDeleted, 0)
        );
        Assert.notNull(record, () -> new ClientException("用户不存在"));
        if (!passwordMatches(current, record.getPassword())) {
            throw new ClientException("当前密码不正确");
        }
        record.setPassword(getEncryptPassword(next));
        this.updateById(record);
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
     * 确保管理员不可修改
     * @param record 用户
     */
    private void ensureNotDefaultAdmin(UserEntity record) {
        if (record != null && DEFAULT_ADMIN_USERNAME.equalsIgnoreCase(record.getUsername())) {
            throw new ClientException("默认管理员不允许修改或删除");
        }
    }

    /**
     * 根据用户 id 获取用户
     * @param id 用户ID
     * @return  用户
     */
    private UserEntity loadById(String id) {
        Long parsedId = parseId(id);
        UserEntity record = this.getOne(
                Wrappers.lambdaQuery(UserEntity.class)
                        .eq(UserEntity::getId, parsedId)
                        .eq(UserEntity::getDeleted, 0)
        );
        Assert.notNull(record, () -> new ClientException("用户不存在"));
        return record;
    }

    /**
     * 转换用户 ID(String 转 Long，防止隐式类型转换)
     * @param id 用户ID
     * @return 用户ID
     */
    private Long parseId(String id) {
        if (StrUtil.isBlank(id)) {
            throw new ClientException("用户ID不能为空");
        }
        try {
            return Long.parseLong(id);
        } catch (NumberFormatException ex) {
            throw new ClientException("用户ID非法");
        }
    }

    /**
     * 确保用户名可用
     * @param username 用户名
     * @param excludeId 排除的ID
     */
    private void ensureUsernameAvailable(String username, Long excludeId) {
        UserEntity existing = this.getOne(
                Wrappers.lambdaQuery(UserEntity.class)
                        .eq(UserEntity::getUsername, username)
                        .eq(UserEntity::getDeleted, 0)
                        .ne(excludeId != null, UserEntity::getId, excludeId)
        );
        if (existing != null) {
            throw new ClientException("用户名已存在");
        }
    }

    /**
     * 角色类型转换
     * @param role 角色
     * @return 角色
     */
    private String normalizeRole(String role) {
        String value = StrUtil.trimToNull(role);
        if (StrUtil.isBlank(value)) {
            return UserRole.USER.getCode();
        }
        if (UserRole.ADMIN.getCode().equalsIgnoreCase(value)) {
            return UserRole.ADMIN.getCode();
        }
        if (UserRole.USER.getCode().equalsIgnoreCase(value)) {
            return UserRole.USER.getCode();
        }
        throw new ClientException("角色类型不合法");
    }

    /**
     * 实体转VO
     * @param record 实体
     * @return VO
     */
    private UserVO toVO(UserEntity record) {
        return UserVO.builder()
                .id(String.valueOf(record.getId()))
                .username(record.getUsername())
                .role(record.getRole())
                .avatar(record.getAvatar())
                .createTime(record.getCreateTime())
                .updateTime(record.getUpdateTime())
                .build();
    }
}
