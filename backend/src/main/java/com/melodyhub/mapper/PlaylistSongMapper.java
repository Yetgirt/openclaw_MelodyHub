package com.melodyhub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.melodyhub.entity.PlaylistSong;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PlaylistSongMapper extends BaseMapper<PlaylistSong> {
    
    @Delete("DELETE FROM playlist_songs WHERE playlist_id = #{playlistId}")
    void deleteByPlaylistId(@Param("playlistId") Long playlistId);
}
