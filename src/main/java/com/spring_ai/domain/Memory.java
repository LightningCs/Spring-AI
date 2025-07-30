package com.spring_ai.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("spring_ai_chat_memory")
@Builder
public class Memory {
    @TableField("conversation_id")
    private String conversationId;

    @TableField("content")
    private String content;

    @TableField("type")
    private String type;

    @TableField(value = "create_time")
    private LocalDateTime createTime;
}
