package com.spring_ai.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "scene", autoResultMap = true)
public class Scene {
    // 会话id
    @TableField(value = "conversation_id")
    private Long conversationId;
    // 涉及场景
    @TableField(value = "scene", typeHandler = JacksonTypeHandler.class)
    private List<String> scene;
    // 涉及大类
    @TableField(value = "category", typeHandler = JacksonTypeHandler.class)
    private List<String> category;
    // 是否涉及行政处罚
    @TableField(value = "is_punishment")
    private Integer isPunishment;
    // 是否涉及外市电高压
    @TableField(value = "is_electric")
    private Integer isElectric;
    // 经度
    @TableField(value = "longitude")
    private Double longitude = null;
    // 纬度
    @TableField(value = "dimension")
    private Double dimension = null;
}
