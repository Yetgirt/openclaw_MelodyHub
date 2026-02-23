# MelodyHub 项目开发计划

## 项目结构

```
MelodyHub/
├── frontend/                    # Vue 3 前端
│   ├── src/
│   │   ├── api/                # API 接口封装
│   │   ├── assets/             # 静态资源
│   │   ├── components/         # 公共组件
│   │   │   ├── Player.vue      # 全局播放器组件
│   │   │   ├── PlayBar.vue     # 底部播放条
│   │   │   ├── SongCard.vue    # 歌曲卡片
│   │   │   ├── PlaylistCard.vue # 歌单卡片
│   │   │   └── ...
│   │   ├── composables/        # 组合式函数
│   │   │   ├── useAudio.js     # 音频播放逻辑
│   │   │   ├── usePlayer.js    # 播放器状态管理
│   │   │   └── useLrc.js       # 歌词解析
│   │   ├── router/             # 路由配置
│   │   ├── stores/             # Pinia 状态管理
│   │   │   ├── player.js       # 播放器状态
│   │   │   ├── user.js         # 用户状态
│   │   │   └── playlist.js     # 播放列表状态
│   │   ├── styles/            # 全局样式
│   │   ├── views/              # 页面组件
│   │   │   ├── Home.vue        # 首页
│   │   │   ├── Search.vue      # 搜索页
│   │   │   ├── Login.vue       # 登录页
│   │   │   ├── Register.vue    # 注册页
│   │   │   ├── Playlist.vue    # 歌单详情
│   │   │   ├── Liked.vue       # 我喜欢的音乐
│   │   │   └── MyPlaylists.vue # 我的歌单
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
├── backend/                     # Java Spring Boot 后端
│   ├── src/main/
│   │   ├── java/com/melodyhub/
│   │   │   ├── MelodyHubApplication.java
│   │   │   ├── config/         # 配置类
│   │   │   ├── controller/     # 控制器
│   │   │   ├── service/       # 服务层
│   │   │   ├── mapper/        # MyBatis Mapper
│   │   │   ├── entity/        # 实体类
│   │   │   ├── dto/           # 数据传输对象
│   │   │   └── utils/         # 工具类
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-prod.yml
│   │       └── mapper/         # MyBatis XML 映射文件
│   └── pom.xml
├── uploads/                     # 上传文件目录
│   ├── music/                  # 音乐文件
│   └── covers/                 # 封面图片
└── pom.xml                      # 父级 Maven
```

## 开发阶段

### 阶段 1：基础骨架搭建
- [ ] 初始化前后端项目结构
- [ ] 配置数据库连接
- [ ] 实现用户注册/登录（JWT）
- [ ] 搭建基础前端页面框架

### 阶段 2：核心功能实现
- [ ] 音乐上传接口
- [ ] 音频播放前端实现
- [ ] 播放列表管理
- [ ] 歌单功能

### 阶段 3：扩展功能
- [ ] 歌词同步
- [ ] 搜索功能
- [ ] 收藏功能
- [ ] 最近播放

### 阶段 4：UI/UX 优化
- [ ] 深色主题
- [ ] 动画效果
- [ ] 响应式适配

## 技术要点

### 前端
- Vue 3 Composition API + `<script setup>`
- Pinia 状态管理
- Vue Router
- Naive UI（暗色主题友好）
- Vite 构建

### 后端
- Spring Boot 3.x
- MyBatis-Plus
- JWT 认证
- MySQL 8.x

## 数据库表

```sql
-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    avatar_url VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 歌曲表
CREATE TABLE songs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    artist VARCHAR(100),
    album VARCHAR(100),
    duration_sec INT,
    file_path VARCHAR(500) NOT NULL,
    cover_url VARCHAR(500),
    upload_user_id BIGINT,
    play_count BIGINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 歌单表
CREATE TABLE playlists (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    cover_url VARCHAR(500),
    description TEXT,
    user_id BIGINT NOT NULL,
    is_public TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 歌单-歌曲关联表
CREATE TABLE playlist_songs (
    playlist_id BIGINT,
    song_id BIGINT,
    sort_order INT DEFAULT 0,
    PRIMARY KEY (playlist_id, song_id)
);

-- 收藏表
CREATE TABLE likes (
    user_id BIGINT,
    song_id BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, song_id)
);
```

## 启动方式

### 开发模式
```bash
# 后端
cd backend
./mvnw spring-boot:run

# 前端
cd frontend
npm install
npm run dev
```

### 生产模式
```bash
# 打包
cd MelodyHub
./mvnw clean package -DskipTests

# 运行
java -jar target/melodyhub-1.0.0.jar
```
