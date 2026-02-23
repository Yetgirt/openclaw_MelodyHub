<template>
  <div class="liked-page">
    <header class="header">
      <div class="header-content">
        <router-link to="/" class="logo">
          <n-icon size="28"><ArrowBack /></n-icon>
          返回
        </router-link>
        <h1 class="page-title">我喜欢的音乐</h1>
        <div class="header-actions">
          <n-button quaternary @click="playAll">
            <template #icon><n-icon><Play /></n-icon></template>
            播放全部
          </n-button>
          <n-button quaternary @click="addAllToPlaylist">
            <template #icon><n-icon><Add /></n-icon></template>
            添加到播放列表
          </n-button>
        </div>
      </div>
    </header>

    
    
    <main class="main-content page-container">
      <div class="page-header">
        <div class="header-cover">
          <n-icon size="80" class="heart-icon"><Heart /></n-icon>
        </div>
        <div class="header-info">
          <h1 class="page-title">我喜欢的音乐</h1>
          <p class="song-count">共 {{ songs.length }} 首歌曲</p>
        </div>
      </div>
      
      <div class="action-bar">
        <n-button type="primary" size="large" @click="playAll">
          <template #icon><n-icon><Play /></n-icon></template>
          播放全部
        </n-button>
        <n-button size="large" @click="addAllToPlaylist">
          <template #icon><n-icon><Add /></n-icon></template>
          添加到播放列表
        </n-button>
        <n-button quaternary size="large" @click="clearLiked">
          <template #icon><n-icon><TrashOutline /></n-icon></template>
          清除全部
        </n-button>
      </div>
      
      <div v-if="songs.length === 0" class="empty-state">
        <n-empty description="还没有喜欢的歌曲">
          <template #extra>
            <n-button type="primary" @click="router.push('/')">去发现音乐</n-button>
          </template>
        </n-empty>
      </div>
      
      <div v-else class="song-list">
        <div 
          v-for="(song, index) in songs" 
          :key="song.id"
          class="song-item"
          :class="{ playing: playerStore.currentSong?.id === song.id }"
          @click="playSong(song)"
        >
          <div class="song-index">{{ index + 1 }}</div>
          <img :src="song.cover_url || '/default-cover.png'" class="song-cover" />
          <div class="song-info">
            <div class="song-title">{{ song.title }}</div>
            <div class="song-artist">{{ song.artist || '未知艺术家' }}</div>
          </div>
          <div class="song-album">{{ song.album || '未知专辑' }}</div>
          <div class="song-duration">{{ formatDuration(song.duration_sec) }}</div>
          <div class="song-actions">
            <n-button 
              quaternary 
              circle 
              size="small"
              @click.stop="removeFromLiked(song.id)"
            >
              <template #icon><n-icon><HeartDislike /></n-icon></template>
            </n-button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { usePlayerStore } from '@/stores/player'
import { ArrowBack, Play, Add, TrashOutline, Heart, HeartDislike } from '@vicons/ionicons5'

const router = useRouter()
const playerStore = usePlayerStore()

const songs = ref([])

function playAll() {
  if (songs.value.length === 0) return
  songs.value.forEach((song, index) => {
    if (index === 0) {
      playerStore.playSong(song)
    } else {
      playerStore.addToPlaylist(song, 'end')
    }
  })
}

function addAllToPlaylist() {
  songs.value.forEach(song => {
    playerStore.addToPlaylist(song, 'end')
  })
}

function playSong(song) {
  playerStore.playSong(song)
}

function removeFromLiked(songId) {
  // TODO: 调用 API 取消收藏
  const index = songs.value.findIndex(s => s.id === songId)
  if (index > -1) {
    songs.value.splice(index, 1)
  }
}

function clearLiked() {
  // TODO: 调用 API 清除所有收藏
  songs.value = []
}

function formatDuration(seconds) {
  if (!seconds) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

onMounted(async () => {
  // TODO: 调用 API 获取收藏列表
  // songs.value = await api.getLikedSongs()
  
  // 模拟数据
  songs.value = Array.from({ length: 15 }, (_, i) => ({
    id: i + 1,
    title: `喜欢的歌曲 ${i + 1}`,
    artist: '歌手',
    album: '专辑',
    duration_sec: 180 + i * 30,
    cover_url: null
  }))
})
</script>

<style scoped>
.liked-page {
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
  max-width: 1200px;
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
  gap: 8px;
  color: var(--text-primary);
  font-size: 14px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
}

.main-content {
  padding-top: 120px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 32px;
}

.header-cover {
  width: 160px;
  height: 160px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-lg);
}

.heart-icon {
  color: white;
}

.header-info .page-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
}

.song-count {
  color: var(--text-secondary);
}

.action-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.empty-state {
  padding: 80px 0;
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

.song-item.playing {
  color: var(--accent-primary);
}

.song-index {
  width: 30px;
  font-size: 14px;
  color: var(--text-secondary);
  text-align: center;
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
  opacity: 0;
  transition: opacity 0.2s;
}

.song-item:hover .song-actions {
  opacity: 1;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    text-align: center;
  }
  
  .song-album {
    display: none;
  }
}
</style>
