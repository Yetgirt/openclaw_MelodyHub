package com.melodyhub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.melodyhub.entity.Like;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LikeMapper extends BaseMapper<Like> {
    
    @Delete("DELETE FROM likes WHERE user_id = #{userId}")
    void deleteByUserId(@Param("userId") Long userId);
}
