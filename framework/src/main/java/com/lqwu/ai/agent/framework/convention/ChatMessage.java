package com.lqwu.ai.agent.framework.convention;

import com.lqwu.ai.agent.framework.convention.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对话消息实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    /**
     * 当前消息的角色（系统 / 用户 / 助手）
     */
    private Role role;

    /**
     * 消息的具体文本内容
     */
    private String context;

    /**
     * 创建一条系统消息
     * @param context 消息内容
     * @return 系统消息
     */
    public static ChatMessage system(String context) {
        return new ChatMessage(Role.SYSTEM, context);
    }

    /**
     * 创建一条用户消息
     * @param context 消息内容
     * @return 用户消息
     */
    public static ChatMessage user(String context) {
        return new ChatMessage(Role.USER, context);
    }

    /**
     * 创建一条助手消息
     * @param context 消息内容
     * @return 助手消息
     */
    public static ChatMessage assistant(String context) {
        return new ChatMessage(Role.ASSISTANT, context);
    }
}
