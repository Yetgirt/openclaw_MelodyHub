package com.melodyhub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 歌单实体
 */
@Data
@TableName("playlists")
public class Playlist {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String coverPath;
    
    private String description;
    
    private Long userId;
    
    private Boolean isPublic;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
