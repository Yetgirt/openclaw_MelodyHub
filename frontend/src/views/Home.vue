<template>
  <div class="home-page">
    <!-- 头部导航 -->
    <header class="header">
      <div class="header-content">
        <div class="logo">
          <n-icon size="32"><MusicalNote /></n-icon>
          <span class="logo-text">MelodyHub</span>
        </div>
        
        <div class="search-box">
          <n-input 
            v-model:value="searchKeyword" 
            placeholder="搜索歌曲、歌手、专辑..."
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <n-icon><Search /></n-icon>
            </template>
          </n-input>
        </div>
        
        <div class="header-actions">
          <template v-if="userStore.isLoggedIn">
            <n-button quaternary @click="router.push('/my/liked')">
              <template #icon><n-icon><HeartOutline /></n-icon></template>
              我喜欢的
            </n-button>
            <n-button quaternary @click="router.push('/my/playlists')">
              <template #icon><n-icon><ListOutline /></n-icon></template>
              我的歌单
            </n-button>
            <n-dropdown :options="userMenuOptions" @select="handleUserMenu">
              <n-avatar round size="medium" class="user-avatar">
                {{ userStore.user?.nickname?.[0] || userStore.user?.username?.[0] }}
              </n-avatar>
            </n-dropdown>
          </template>
          <template v-else>
            <n-button quaternary @click="router.push('/login')">登录</n-button>
            <n-button type="primary" @click="router.push('/register')">注册</n-button>
          </template>
        </div>
      </div>
    </header>
    
    <!-- 主要内容 -->
    <main class="main-content">
      <!-- 欢迎区域 -->
      <section class="hero-section">
        <div class="hero-content">
          <h1 class="hero-title">
            发现好音乐<br>
            <span class="gradient-text">沉浸式聆听体验</span>
          </h1>
          <p class="hero-subtitle">百万首高品质音乐，随时随地畅听</p>
          <div class="hero-actions">
            <n-button type="primary" size="large" @click="playRandomSong">
              <template #icon><n-icon><Play /></n-icon></template>
              随机播放
            </n-button>
            <n-button size="large" @click="router.push('/my/liked')">
              <template #icon><n-icon><HeartOutline /></n-icon></template>
              我的收藏
            </n-button>
          </div>
        </div>
        <div class="hero-visual">
          <div class="music-visual">
            <div class="circle circle-1"></div>
            <div class="circle circle-2"></div>
            <div class="circle circle-3"></div>
          </div>
        </div>
      </section>
      
      <!-- 推荐歌单 -->
      <section class="section">
        <div class="section-header">
          <h2 class="section-title">推荐歌单</h2>
          <n-button quaternary size="small" @click="router.push('/search')">
            查看更多 <template #icon><n-icon><ChevronForward /></n-icon></template>
          </n-button>
        </div>
        <div class="playlist-grid">
          <div 
            v-for="playlist in playlists" 
            :key="playlist.id"
            class="playlist-card card"
            @click="router.push(`/playlist/${playlist.id}`)"
          >
            <div class="card-cover">
              <img :src="playlist.cover_url || '/default-playlist.png'" :alt="playlist.name" />
              <div class="card-overlay">
                <n-button circle type="primary">
                  <template #icon><n-icon><Play /></n-icon></template>
                </n-button>
              </div>
            </div>
            <div class="card-info">
              <h3 class="card-title">{{ playlist.name }}</h3>
              <p class="card-desc">{{ playlist.description || '暂无描述' }}</p>
            </div>
          </div>
        </div>
      </section>
      
      <!-- 热门歌曲 -->
      <section class="section">
        <div class="section-header">
          <h2 class="section-title">热门歌曲</h2>
          <n-button quaternary size="small" @click="router.push('/search?sort=hot')">
            查看更多 <template #icon><n-icon><ChevronForward /></n-icon></template>
          </n-button>
        </div>
        <div class="song-list">
          <div 
            v-for="(song, index) in hotSongs" 
            :key="song.id"
            class="song-item"
            @click="playSong(song)"
          >
            <div class="song-index" :class="{ top: index < 3 }">{{ index + 1 }}</div>
            <img :src="song.cover_url || '/default-cover.png'" class="song-cover" />
            <div class="song-info">
              <div class="song-title">{{ song.title }}</div>
              <div class="song-artist">{{ song.artist || '未知艺术家' }}</div>
            </div>
            <div class="song-album">{{ song.album || '未知专辑' }}</div>
            <div class="song-duration">{{ formatDuration(song.duration_sec) }}</div>
            <div class="song-actions">
              <n-button quaternary circle size="small">
                <template #icon><n-icon><HeartOutline /></n-icon></template>
              </n-button>
              <n-button quaternary circle size="small" @click.stop="addToPlaylist(song)">
                <template #icon><n-icon><Add /></n-icon></template>
              </n-button>
            </div>
          </div>
        </div>
      </section>
      
      <!-- 最新上传 -->
      <section class="section">
        <div class="section-header">
          <h2 class="section-title">最新上传</h2>
          <n-button quaternary size="small" @click="router.push('/search?sort=new')">
            查看更多 <template #icon><n-icon><ChevronForward /></n-icon></template>
          </n-button>
        </div>
        <div class="grid-4">
          <div 
            v-for="song in latestSongs" 
            :key="song.id"
            class="song-card card"
            @click="playSong(song)"
          >
            <div class="card-cover">
              <img :src="song.cover_url || '/default-cover.png'" :alt="song.title" />
              <div class="card-overlay">
                <n-button circle type="primary">
                  <template #icon><n-icon><Play /></n-icon></template>
                </n-button>
              </div>
            </div>
            <div class="card-info">
              <h3 class="card-title">{{ song.title }}</h3>
              <p class="card-artist">{{ song.artist || '未知艺术家' }}</p>
            </div>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { usePlayerStore } from '@/stores/player'
import { useUserStore } from '@/stores/user'
import { songApi, playlistApi } from '@/api'
import { useMessage } from 'naive-ui'
import {
  Search, Play, HeartOutline, ListOutline, MusicalNote,
  ChevronForward, Add
} from '@vicons/ionicons5'

const router = useRouter()
const playerStore = usePlayerStore()
const userStore = useUserStore()
const message = useMessage()

const searchKeyword = ref('')
const playlists = ref([])
const hotSongs = ref([])
const latestSongs = ref([])

const userMenuOptions = [
  { label: '个人中心', key: 'profile' },
  { label: '我的歌单', key: 'playlists' },
  { type: 'divider' },
  { label: '退出登录', key: 'logout' }
]

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/search', query: { q: searchKeyword.value } })
  }
}

function playSong(song) {
  playerStore.playSong(song)
}

function playRandomSong() {
  if (hotSongs.value.length > 0) {
    const randomIndex = Math.floor(Math.random() * hotSongs.value.length)
    playSong(hotSongs.value[randomIndex])
  }
}

function addToPlaylist(song) {
  playerStore.addToPlaylist(song, 'end')
  // TODO: 显示成功提示
}

function handleUserMenu(key) {
  switch (key) {
    case 'profile':
      router.push('/profile')
      break
    case 'playlists':
      router.push('/my/playlists')
      break
    case 'logout':
      userStore.logout()
      router.push('/')
      break
  }
}

function formatDuration(seconds) {
  if (!seconds) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

onMounted(async () => {
  try {
    // 调用 API 获取数据
    const [playlistsRes, hotSongsRes, latestSongsRes] = await Promise.allSettled([
      playlistApi.getPublic(4),
      songApi.getHotSongs(10),
      songApi.getLatestSongs(8)
    ])
    
    if (playlistsRes.status === 'fulfilled') {
      playlists.value = playlistsRes.value.data || []
    }
    if (hotSongsRes.status === 'fulfilled') {
      hotSongs.value = hotSongsRes.value.data || []
    }
    if (latestSongsRes.status === 'fulfilled') {
      latestSongs.value = latestSongsRes.value.data || []
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    message.warning('获取数据失败，显示演示数据')
    
    // 使用演示数据
    playlists.value = [
      { id: 1, name: '热门推荐', description: '本周最火的歌曲合集' },
      { id: 2, name: '轻音乐', description: '放松心情的轻音乐' },
      { id: 3, name: '经典老歌', description: '回忆中的经典旋律' },
      { id: 4, name: '工作学习', description: '提高专注力的背景音乐' }
    ]
    
    hotSongs.value = Array.from({ length: 10 }, (_, i) => ({
      id: i + 1,
      title: `热门歌曲 ${i + 1}`,
      artist: '热门歌手',
      album: '专辑名称',
      duration_sec: 180 + i * 30
    }))
    
    latestSongs.value = Array.from({ length: 8 }, (_, i) => ({
      id: i + 100,
      title: `最新歌曲 ${i + 1}`,
      artist: '新晋歌手',
      duration_sec: 200 + i * 20
    }))
  }
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
}

.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px;
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--border-color);
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--accent-primary);
  cursor: pointer;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  background: var(--accent-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.search-box {
  width: 400px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  cursor: pointer;
  background: var(--accent-gradient);
}

.main-content {
  padding-top: 64px;
}

.hero-section {
  max-width: 1400px;
  margin: 0 auto;
  padding: 80px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 60px;
}

.hero-content {
  flex: 1;
}

.hero-title {
  font-size: 48px;
  font-weight: 800;
  line-height: 1.2;
  margin-bottom: 20px;
}

.hero-subtitle {
  font-size: 18px;
  color: var(--text-secondary);
  margin-bottom: 32px;
}

.hero-actions {
  display: flex;
  gap: 16px;
}

.hero-visual {
  width: 400px;
  height: 400px;
}

.music-visual {
  position: relative;
  width: 100%;
  height: 100%;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: var(--accent-gradient);
  opacity: 0.3;
  animation: float 6s ease-in-out infinite;
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: 0s;
}

.circle-2 {
  width: 200px;
  height: 200px;
  top: 20%;
  left: 20%;
  animation-delay: 1s;
}

.circle-3 {
  width: 150px;
  height: 150px;
  bottom: 20%;
  right: 20%;
  animation-delay: 2s;
}

@keyframes float {
  0%, 100% { transform: translate(-50%, -50%) scale(1); }
  50% { transform: translate(-50%, -50%) scale(1.1); }
}

.section {
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 24px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.playlist-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.playlist-card {
  cursor: pointer;
}

.card-cover {
  position: relative;
  aspect-ratio: 1;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 12px;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.card-cover:hover .card-overlay {
  opacity: 1;
}

.card-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-desc {
  font-size: 12px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-artist {
  font-size: 12px;
  color: var(--text-secondary);
}

.song-list {
  background: var(--bg-card);
  border-radius: 16px;
  overflow: hidden;
}

.song-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 20px;
  cursor: pointer;
  transition: background 0.2s;
}

.song-item:hover {
  background: var(--bg-glass);
}

.song-index {
  width: 30px;
  font-size: 14px;
  color: var(--text-secondary);
  text-align: center;
}

.song-index.top {
  color: var(--accent-primary);
  font-weight: 700;
}

.song-cover {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  object-fit: cover;
}

.song-info {
  flex: 1;
  min-width: 0;
}

.song-title {
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-artist {
  font-size: 12px;
  color: var(--text-secondary);
}

.song-album {
  width: 150px;
  font-size: 13px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-duration {
  width: 60px;
  font-size: 13px;
  color: var(--text-secondary);
  text-align: right;
}

.song-actions {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}

.song-item:hover .song-actions {
  opacity: 1;
}

.song-card {
  cursor: pointer;
}

@media (max-width: 1024px) {
  .hero-section {
    flex-direction: column;
    text-align: center;
  }
  
  .hero-visual {
    display: none;
  }
  
  .hero-actions {
    justify-content: center;
  }
  
  .playlist-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .search-box {
    display: none;
  }
  
  .playlist-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .song-album {
    display: none;
  }
  
  .hero-title {
    font-size: 32px;
  }
}
</style>
