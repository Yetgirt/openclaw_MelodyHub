package com.melodyhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.melodyhub.dto.SongDTO;
import com.melodyhub.entity.Song;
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
 * 歌曲服务
 */
@Service
public class SongService {
    
    @Autowired
    private SongMapper songMapper;
    
    @Autowired
    private com.melodyhub.utils.FileUtil fileUtil;
    
    @Value("${server.servlet.context-path:}")
    private String contextPath;
    
    /**
     * 获取热门歌曲
     */
    public List<SongDTO> getHotSongs(Integer limit) {
        return songMapper.findHotSongs(limit).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * 获取最新歌曲
     */
    public List<SongDTO> getLatestSongs(Integer limit) {
        return songMapper.findLatestSongs(limit).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * 搜索歌曲
     */
    public List<SongDTO> searchSongs(String keyword, Integer limit) {
        return songMapper.searchSongs(keyword, limit).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * 获取歌曲详情
     */
    public SongDTO getSongById(Long id) {
        Song song = songMapper.selectById(id);
        if (song == null) {
            throw new RuntimeException("歌曲不存在");
        }
        
        // 增加播放次数
        song.setPlayCount((song.getPlayCount() == null ? 0 : song.getPlayCount()) + 1);
        songMapper.updateById(song);
        
        return toDTO(song);
    }
    
    /**
     * 上传歌曲
     */
    @Transactional
    public SongDTO uploadSong(MultipartFile file, String title, String artist, String album, Long userId) 
            throws IOException {
        // 上传文件
        String filePath = fileUtil.uploadMusic(file);
        
        Song song = new Song();
        song.setTitle(title);
        song.setArtist(artist);
        song.setAlbum(album);
        song.setFilePath(filePath);
        song.setUploadUserId(userId);
        song.setPlayCount(0L);
        
        songMapper.insert(song);
        
        return toDTO(song);
    }
    
    /**
     * 分页获取歌曲
     */
    public Page<Song> getSongsByPage(Integer pageNum, Integer pageSize) {
        Page<Song> page = new Page<>(pageNum, pageSize);
        return songMapper.selectPage(page, null);
    }
    
    private SongDTO toDTO(Song song) {
        SongDTO dto = new SongDTO();
        dto.setId(song.getId());
        dto.setTitle(song.getTitle());
        dto.setArtist(song.getArtist());
        dto.setAlbum(song.getAlbum());
        dto.setDuration(song.getDuration());
        dto.setPlayCount(song.getPlayCount());
        dto.setLrcContent(song.getLrcContent());
        
        if (song.getCoverPath() != null) {
            dto.setCoverUrl(contextPath + song.getCoverPath());
        }
        
        return dto;
    }
}
