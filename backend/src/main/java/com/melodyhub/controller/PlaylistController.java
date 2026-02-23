package com.melodyhub.controller;

import com.melodyhub.dto.PlaylistDTO;
import com.melodyhub.dto.Result;
import com.melodyhub.dto.SongDTO;
import com.melodyhub.service.PlaylistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 歌单控制器
 */
@RestController
@RequestMapping("/playlists")
public class PlaylistController {
    
    @Autowired
    private PlaylistService playlistService;
    
    /**
     * 获取公开歌单
     */
    @GetMapping("/public")
    public Result<List<PlaylistDTO>> getPublicPlaylists(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(playlistService.getPublicPlaylists(limit));
    }
    
    /**
     * 获取歌单详情
     */
    @GetMapping("/{id}")
    public Result<PlaylistDTO> getPlaylistById(@PathVariable Long id) {
        try {
            return Result.success(playlistService.getPlaylistById(id));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取歌单歌曲列表
     */
    @GetMapping("/{id}/songs")
    public Result<List<SongDTO>> getPlaylistSongs(@PathVariable Long id) {
        return Result.success(playlistService.getPlaylistSongs(id));
    }
    
    /**
     * 获取当前用户的歌单列表
     */
    @GetMapping("/my")
    public Result<List<PlaylistDTO>> getMyPlaylists(
            @RequestHeader("X-User-Id") Long userId) {
        return Result.success(playlistService.getUserPlaylists(userId));
    }
    
    /**
     * 创建歌单
     */
    @PostMapping
    public Result<PlaylistDTO> createPlaylist(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) MultipartFile cover,
            @RequestHeader("X-User-Id") Long userId) {
        try {
            return Result.success(playlistService.createPlaylist(name, description, userId, cover));
        } catch (IOException e) {
            return Result.error("封面上传失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新歌单
     */
    @PutMapping("/{id}")
    public Result<Void> updatePlaylist(
            @PathVariable Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) MultipartFile cover) {
        try {
            playlistService.updatePlaylist(id, name, description, cover);
            return Result.success();
        } catch (IOException e) {
            return Result.error("封面上传失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除歌单
     */
    @DeleteMapping("/{id}")
    public Result<Void> deletePlaylist(@PathVariable Long id) {
        try {
            playlistService.deletePlaylist(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 添加歌曲到歌单
     */
    @PostMapping("/{id}/songs")
    public Result<Void> addSongToPlaylist(
            @PathVariable Long id,
            @RequestParam Long songId) {
        try {
            playlistService.addSongToPlaylist(id, songId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 从歌单移除歌曲
     */
    @DeleteMapping("/{id}/songs/{songId}")
    public Result<Void> removeSongFromPlaylist(
            @PathVariable Long id,
            @PathVariable Long songId) {
        try {
            playlistService.removeSongFromPlaylist(id, songId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
