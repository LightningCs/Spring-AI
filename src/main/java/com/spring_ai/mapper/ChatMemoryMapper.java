package com.spring_ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.spring_ai.domain.Memory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMemoryMapper extends BaseMapper<Memory> {
}
