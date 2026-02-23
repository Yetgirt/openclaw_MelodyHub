# MelodyHub API 文档

## 基础信息
- **Base URL**: `http://localhost:8080/api`
- **Content-Type**: `application/json`

## 认证接口

### 1. 用户注册
**POST** `/auth/register`

**请求参数**:
```json
{
  "username": "用户名",
  "email": "邮箱",
  "password": "密码"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "用户名",
    "nickname": "昵称",
    "avatar": "头像URL",
    "token": "jwt-token"
  }
}
```

### 2. 用户登录
**POST** `/auth/login`

**请求参数**:
```json
{
  "username": "用户名",
  "password": "密码"
}
```

**响应**: 同注册接口

## 歌曲接口

### 1. 获取热门歌曲
**GET** `/songs/hot?limit=10`

### 2. 获取最新歌曲
**GET** `/songs/latest?limit=10`

### 3. 搜索歌曲
**GET** `/songs/search?keyword=关键词&limit=20`

### 4. 获取歌曲详情
**GET** `/songs/{id}`

### 5. 上传歌曲
**POST** `/songs/upload`

**Form Data**:
- file: 音频文件
- title: 歌曲标题
- artist: 艺术家
- album: 专辑

## 歌单接口

### 1. 获取公开歌单
**GET** `/playlists/public?limit=10`

### 2. 获取歌单详情
**GET** `/playlists/{id}`

### 3. 获取歌单歌曲
**GET** `/playlists/{id}/songs`

### 4. 获取我的歌单
**GET** `/playlists/my`
- **Header**: `X-User-Id: {userId}`

### 5. 创建歌单
**POST** `/playlists`
- **Header**: `X-User-Id: {userId}`
- **Form Data**:
  - name: 歌单名称
  - description: 描述（可选）
  - cover: 封面文件（可选）

### 6. 更新歌单
**PUT** `/playlists/{id}`

### 7. 删除歌单
**DELETE** `/playlists/{id}`

### 8. 添加歌曲到歌单
**POST** `/playlists/{id}/songs?songId={songId}`

### 9. 从歌单移除歌曲
**DELETE** `/playlists/{id}/songs/{songId}`

## 错误响应
```json
{
  "code": 500,
  "message": "错误信息"
}
```
