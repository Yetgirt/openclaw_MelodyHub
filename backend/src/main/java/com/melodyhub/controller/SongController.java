package com.melodyhub.controller;

import com.melodyhub.dto.Result;
import com.melodyhub.dto.SongDTO;
import com.melodyhub.service.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 歌曲控制器
 */
@RestController
@RequestMapping("/songs")
public class SongController {
    
    @Autowired
    private SongService songService;
    
    /**
     * 获取热门歌曲
     */
    @GetMapping("/hot")
    public Result<List<SongDTO>> getHotSongs(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(songService.getHotSongs(limit));
    }
    
    /**
     * 获取最新歌曲
     */
    @GetMapping("/latest")
    public Result<List<SongDTO>> getLatestSongs(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(songService.getLatestSongs(limit));
    }
    
    /**
     * 搜索歌曲
     */
    @GetMapping("/search")
    public Result<List<SongDTO>> searchSongs(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "20") Integer limit) {
        return Result.success(songService.searchSongs(keyword, limit));
    }
    
    /**
     * 获取歌曲详情
     */
    @GetMapping("/{id}")
    public Result<SongDTO> getSongById(@PathVariable Long id) {
        try {
            return Result.success(songService.getSongById(id));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 上传歌曲
     */
    @PostMapping("/upload")
    public Result<SongDTO> uploadSong(
            @RequestParam("file") MultipartFile file,
            @RequestParam String title,
            @RequestParam(required = false) String artist,
            @RequestParam(required = false) String album,
            @RequestHeader("X-User-Id") Long userId) {
        try {
            return Result.success(songService.uploadSong(file, title, artist, album, userId));
        } catch (IOException e) {
            return Result.error("文件上传失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
