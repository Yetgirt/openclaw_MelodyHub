package com.melodyhub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 歌单-歌曲关联实体
 */
@Data
@TableName("playlist_songs")
public class PlaylistSong {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long playlistId;
    
    private Long songId;
    
    private Integer sortOrder;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
