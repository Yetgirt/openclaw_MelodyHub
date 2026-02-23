package com.melodyhub.dto;

import lombok.Data;

/**
 * 歌曲DTO
 */
@Data
public class SongDTO {
    private Long id;
    private String title;
    private String artist;
    private String album;
    private Integer duration;
    private String coverUrl;
    private Long playCount;
    private String lrcContent;
}
