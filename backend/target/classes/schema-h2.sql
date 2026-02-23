-- H2 数据库初始化脚本 (开发模式)
-- 数据库名: melodyhub

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 歌曲表
CREATE TABLE IF NOT EXISTS songs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    artist VARCHAR(100),
    album VARCHAR(100),
    duration INT,
    file_path VARCHAR(500) NOT NULL,
    cover_path VARCHAR(500),
    play_count BIGINT DEFAULT 0,
    upload_user_id BIGINT,
    lrc_content CLOB,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 歌单表
CREATE TABLE IF NOT EXISTS playlists (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    cover_path VARCHAR(500),
    description CLOB,
    user_id BIGINT NOT NULL,
    is_public BOOLEAN DEFAULT TRUE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 歌单-歌曲关联表
CREATE TABLE IF NOT EXISTS playlist_songs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    playlist_id BIGINT NOT NULL,
    song_id BIGINT NOT NULL,
    sort_order INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 收藏表
CREATE TABLE IF NOT EXISTS likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    song_id BIGINT NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_songs_title ON songs(title);
CREATE INDEX IF NOT EXISTS idx_songs_artist ON songs(artist);
CREATE INDEX IF NOT EXISTS idx_songs_play_count ON songs(play_count DESC);
CREATE INDEX IF NOT EXISTS idx_playlists_user_id ON playlists(user_id);
CREATE INDEX IF NOT EXISTS idx_playlist_songs_playlist_id ON playlist_songs(playlist_id);
CREATE INDEX IF NOT EXISTS idx_likes_user_id ON likes(user_id);

-- 插入测试数据
INSERT INTO users (username, email, password, nickname) VALUES 
('demo', 'demo@melodyhub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.OSW5H/9qx5.fankaSq', 'Demo用户'),
('test', 'test@melodyhub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.OSW5H/9qx5.fankaSq', '测试用户');

INSERT INTO songs (title, artist, album, duration, file_path, play_count) VALUES 
('示例歌曲1', '示例歌手1', '示例专辑1', 245, '/uploads/music/demo1.mp3', 100),
('示例歌曲2', '示例歌手2', '示例专辑2', 198, '/uploads/music/demo2.mp3', 50),
('示例歌曲3', '示例歌手3', '示例专辑3', 312, '/uploads/music/demo3.mp3', 30);

INSERT INTO playlists (name, description, user_id, is_public) VALUES 
('示例歌单1', '这是一个示例歌单', 1, TRUE),
('我喜欢的音乐', '收藏的歌曲', 1, TRUE);
