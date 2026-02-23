-- MelodyHub 数据库初始化脚本
-- 数据库名: melodyhub

CREATE DATABASE IF NOT EXISTS melodyhub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE melodyhub;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    email VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像URL',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 歌曲表
CREATE TABLE IF NOT EXISTS songs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '歌曲ID',
    title VARCHAR(200) NOT NULL COMMENT '歌曲标题',
    artist VARCHAR(100) COMMENT '艺术家',
    album VARCHAR(100) COMMENT '专辑',
    duration INT COMMENT '时长(秒)',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    cover_path VARCHAR(500) COMMENT '封面路径',
    play_count BIGINT DEFAULT 0 COMMENT '播放次数',
    upload_user_id BIGINT COMMENT '上传用户ID',
    lrc_content TEXT COMMENT '歌词内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_title (title),
    INDEX idx_artist (artist),
    INDEX idx_album (album),
    INDEX idx_play_count (play_count DESC),
    INDEX idx_create_time (create_time DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌曲表';

-- 歌单表
CREATE TABLE IF NOT EXISTS playlists (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '歌单ID',
    name VARCHAR(100) NOT NULL COMMENT '歌单名称',
    cover_path VARCHAR(500) COMMENT '封面路径',
    description TEXT COMMENT '描述',
    user_id BIGINT NOT NULL COMMENT '创建用户ID',
    is_public TINYINT DEFAULT 1 COMMENT '是否公开: 0-私密, 1-公开',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_is_public (is_public),
    INDEX idx_create_time (create_time DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌单表';

-- 歌单-歌曲关联表
CREATE TABLE IF NOT EXISTS playlist_songs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    playlist_id BIGINT NOT NULL COMMENT '歌单ID',
    song_id BIGINT NOT NULL COMMENT '歌曲ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_playlist_song (playlist_id, song_id),
    INDEX idx_playlist_id (playlist_id),
    INDEX idx_song_id (song_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌单-歌曲关联表';

-- 收藏表
CREATE TABLE IF NOT EXISTS likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    song_id BIGINT NOT NULL COMMENT '歌曲ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_song (user_id, song_id),
    INDEX idx_user_id (user_id),
    INDEX idx_song_id (song_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- 插入测试数据
INSERT INTO users (username, email, password, nickname) VALUES 
('demo', 'demo@melodyhub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.OSW5H/9qx5.fankaSq', 'Demo用户'),
('test', 'test@melodyhub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.OSW5H/9qx5.fankaSq', '测试用户');

INSERT INTO songs (title, artist, album, duration, file_path, play_count) VALUES 
('示例歌曲1', '示例歌手1', '示例专辑1', 245, '/uploads/music/demo1.mp3', 100),
('示例歌曲2', '示例歌手2', '示例专辑2', 198, '/uploads/music/demo2.mp3', 50),
('示例歌曲3', '示例歌手3', '示例专辑3', 312, '/uploads/music/demo3.mp3', 30);

INSERT INTO playlists (name, description, user_id, is_public) VALUES 
('示例歌单1', '这是一个示例歌单', 1, 1),
('我喜欢的音乐', '收藏的歌曲', 1, 1);
