package com.melodyhub.dto;

import lombok.Data;

/**
 * 歌单DTO
 */
@Data
public class PlaylistDTO {
    private Long id;
    private String name;
    private String coverUrl;
    private String description;
    private Long userId;
    private String username;
    private Integer songCount;
    private Long playCount;
    private Boolean isPublic;
}
