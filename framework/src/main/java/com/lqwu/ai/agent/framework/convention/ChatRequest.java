package com.lqwu.ai.agent.framework.convention;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用大模型请求对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    /**
     * 完整消息列表
     */
    private List<ChatMessage> messages = new ArrayList<>();


    // ================== 模型控制参数 ==================
    /**
     * 采样温度参数，取值通常为 0～2
     */
    private Double temperature;

    /**
     * nucleus sampling（Top-P）参数
     */
    private Double topP;

    /**
     * Top-K 采样参数
     */
    private Integer topK;

    /**
     * 限制模型本次回答最多生成的 token 数量
     */
    private Integer maxTokens;

    /**
     * 可选：是否开启模型思考
     */
    private Boolean thinking;

    /**
     * 可选：是否启用工具调用（Tool Calling / Function Calling）
     */
    private Boolean enableTools;
}
