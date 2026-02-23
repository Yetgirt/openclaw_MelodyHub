package com.melodyhub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户-歌曲收藏实体
 */
@Data
@TableName("likes")
public class Like {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long songId;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
