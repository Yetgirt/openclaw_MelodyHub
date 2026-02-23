package com.melodyhub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.melodyhub.entity.Playlist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PlaylistMapper extends BaseMapper<Playlist> {
    
    @Select("SELECT * FROM playlists WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Playlist> findByUserId(@Param("userId") Long userId);
    
    @Select("SELECT * FROM playlists WHERE is_public = 1 ORDER BY create_time DESC LIMIT #{limit}")
    List<Playlist> findPublicPlaylists(@Param("limit") Integer limit);
}
