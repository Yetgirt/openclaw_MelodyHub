package com.melodyhub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.melodyhub.entity.Song;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SongMapper extends BaseMapper<Song> {
    
    @Select("SELECT * FROM songs ORDER BY play_count DESC LIMIT #{limit}")
    List<Song> findHotSongs(@Param("limit") Integer limit);
    
    @Select("SELECT * FROM songs ORDER BY create_time DESC LIMIT #{limit}")
    List<Song> findLatestSongs(@Param("limit") Integer limit);
    
    @Select("SELECT * FROM songs WHERE title LIKE CONCAT('%', #{keyword}, '%') " +
           "OR artist LIKE CONCAT('%', #{keyword}, '%') " +
           "OR album LIKE CONCAT('%', #{keyword}, '%') " +
           "LIMIT #{limit}")
    List<Song> searchSongs(@Param("keyword") String keyword, @Param("limit") Integer limit);
}
