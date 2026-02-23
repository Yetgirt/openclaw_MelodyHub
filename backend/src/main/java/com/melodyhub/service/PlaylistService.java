package com.melodyhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.melodyhub.dto.PlaylistDTO;
import com.melodyhub.entity.Playlist;
import com.melodyhub.entity.PlaylistSong;
import com.melodyhub.mapper.PlaylistMapper;
import com.melodyhub.mapper.PlaylistSongMapper;
import com.melodyhub.mapper.SongMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 歌单服务
 */
@Service
public class PlaylistService {
    
    @Autowired
    private PlaylistMapper playlistMapper;
    
    @Autowired
    private PlaylistSongMapper playlistSongMapper;
    
    @Autowired
    private SongMapper songMapper;
    
    @Autowired
    private com.melodyhub.utils.FileUtil fileUtil;
    
    @Value("${server.servlet.context-path:}")
    private String contextPath;
    
    /**
     * 获取公开歌单
     */
    public List<PlaylistDTO> getPublicPlaylists(Integer limit) {
        return playlistMapper.findPublicPlaylists(limit).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * 获取用户所有歌单
     */
    public List<PlaylistDTO> getUserPlaylists(Long userId) {
        return playlistMapper.findByUserId(userId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * 获取歌单详情
     */
    public PlaylistDTO getPlaylistById(Long id) {
        Playlist playlist = playlistMapper.selectById(id);
        if (playlist == null) {
            throw new RuntimeException("歌单不存在");
        }
        return toDTO(playlist);
    }
    
    /**
     * 创建歌单
     */
    @Transactional
    public PlaylistDTO createPlaylist(String name, String description, Long userId, MultipartFile cover) 
            throws IOException {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setUserId(userId);
        playlist.setIsPublic(true);
        
        if (cover != null && !cover.isEmpty()) {
            String coverPath = fileUtil.uploadCover(cover);
            playlist.setCoverPath(coverPath);
        }
        
        playlistMapper.insert(playlist);
        
        return toDTO(playlist);
    }
    
    /**
     * 更新歌单
     */
    @Transactional
    public void updatePlaylist(Long id, String name, String description, MultipartFile cover) 
            throws IOException {
        Playlist playlist = playlistMapper.selectById(id);
        if (playlist == null) {
            throw new RuntimeException("歌单不存在");
        }
        
        if (name != null) {
            playlist.setName(name);
        }
        if (description != null) {
            playlist.setDescription(description);
        }
        if (cover != null && !cover.isEmpty()) {
            String coverPath = fileUtil.uploadCover(cover);
            playlist.setCoverPath(coverPath);
        }
        
        playlistMapper.updateById(playlist);
    }
    
    /**
     * 删除歌单
     */
    @Transactional
    public void deletePlaylist(Long id) {
        playlistSongMapper.deleteByPlaylistId(id);
        playlistMapper.deleteById(id);
    }
    
    /**
     * 添加歌曲到歌单
     */
    @Transactional
    public void addSongToPlaylist(Long playlistId, Long songId) {
        PlaylistSong ps = new PlaylistSong();
        ps.setPlaylistId(playlistId);
        ps.setSongId(songId);
        playlistSongMapper.insert(ps);
    }
    
    /**
     * 从歌单移除歌曲
     */
    @Transactional
    public void removeSongFromPlaylist(Long playlistId, Long songId) {
        playlistSongMapper.delete(new LambdaQueryWrapper<PlaylistSong>()
            .eq(PlaylistSong::getPlaylistId, playlistId)
            .eq(PlaylistSong::getSongId, songId));
    }
    
    /**
     * 获取歌单歌曲列表
     */
    public List<com.melodyhub.dto.SongDTO> getPlaylistSongs(Long playlistId) {
        List<Long> songIds = playlistSongMapper.selectList(
            new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, playlistId)
                .orderByAsc(PlaylistSong::getSortOrder)
        ).stream().map(PlaylistSong::getSongId).collect(Collectors.toList());
        
        if (songIds.isEmpty()) {
            return List.of();
        }
        
        return songMapper.selectBatchIds(songIds).stream()
            .map(song -> {
                com.melodyhub.dto.SongDTO dto = new com.melodyhub.dto.SongDTO();
                dto.setId(song.getId());
                dto.setTitle(song.getTitle());
                dto.setArtist(song.getArtist());
                dto.setAlbum(song.getAlbum());
                dto.setDuration(song.getDuration());
                if (song.getCoverPath() != null) {
                    dto.setCoverUrl(contextPath + song.getCoverPath());
                }
                return dto;
            })
            .collect(Collectors.toList());
    }
    
    private PlaylistDTO toDTO(Playlist playlist) {
        PlaylistDTO dto = new PlaylistDTO();
        dto.setId(playlist.getId());
        dto.setName(playlist.getName());
        dto.setDescription(playlist.getDescription());
        dto.setUserId(playlist.getUserId());
        dto.setIsPublic(playlist.getIsPublic());
        
        if (playlist.getCoverPath() != null) {
            dto.setCoverUrl(contextPath + playlist.getCoverPath());
        }
        
        // 统计歌曲数量
        Long count = playlistSongMapper.selectCount(
            new LambdaQueryWrapper<PlaylistSong>()
                .eq(PlaylistSong::getPlaylistId, playlist.getId()));
        dto.setSongCount(count.intValue());
        
        return dto;
    }
}
