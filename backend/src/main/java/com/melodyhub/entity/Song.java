package com.melodyhub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 歌曲实体
 */
@Data
@TableName("songs")
public class Song {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private String artist;
    
    private String album;
    
    private Integer duration;
    
    private String filePath;
    
    private String coverPath;
    
    private Long playCount;
    
    private Long uploadUserId;
    
    private String lrcContent;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
