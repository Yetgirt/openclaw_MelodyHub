<template>
  <div class="playlist-detail-page">
    <header class="header">
      <div class="header-content">
        <router-link to="/" class="logo">
          <n-icon size="28"><ArrowBack /></n-icon>
          返回
        </router-link>
        <h1 class="page-title">歌单详情</h1>
        <div class="header-actions">
          <n-button type="primary" @click="playAll">
            <template #icon><n-icon><Play /></n-icon></template>
            播放全部
          </n-button>
        </div>
      </div>
    </header>
    
    <main class="main-content">
      <!-- 歌单信息 -->
      <div class="playlist-header">
        <img :src="playlist.cover_url || '/default-playlist.png'" class="playlist-cover" />
        <div class="playlist-info">
          <h1 class="playlist-name">{{ playlist.name }}</h1>
          <p class="playlist-desc">{{ playlist.description || '暂无描述' }}</p>
          <div class="playlist-meta">
            <span>{{ playlist.songCount }} 首歌曲</span>
            <span>播放 {{ playlist.playCount || 0 }} 次</span>
          </div>
          <div class="playlist-actions">
            <n-button type="primary" @click="playAll">
              <template #icon><n-icon><Play /></n-icon></template>
              播放全部
            </n-button>
            <n-button @click="addAllToPlaylist">
              <template #icon><n-icon><Add /></n-icon></template>
              添加到播放列表
            </n-button>
          </div>
        </div>
      </div>
      
      <!-- 歌曲列表 -->
      <div class="song-section">
        <div class="section-header">
          <h2>歌曲列表</h2>
        </div>
        
        <div v-if="songs.length === 0" class="empty-tip">
          <n-empty description="还没有歌曲，快去添加吧！" />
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
              <n-button quaternary circle size="small" @click.stop="addToPlaylist(song)">
                <template #icon><n-icon><Add /></n-icon></template>
              </n-button>
              <n-button quaternary circle size="small" @click.stop="removeSong(song.id)">
                <template #icon><n-icon><TrashOutline /></n-icon></template>
              </n-button>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { usePlayerStore } from '@/stores/player'
import { ArrowBack, Play, Add, TrashOutline } from '@vicons/ionicons5'

const route = useRoute()
const playerStore = usePlayerStore()

const playlistId = route.params.id
const playlist = ref({})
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

function addToPlaylist(song) {
  playerStore.addToPlaylist(song, 'end')
}

function removeSong(songId) {
  // TODO: 调用 API 从歌单移除歌曲
  const index = songs.value.findIndex(s => s.id === songId)
  if (index > -1) {
    songs.value.splice(index, 1)
  }
}

function formatDuration(seconds) {
  if (!seconds) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

onMounted(async () => {
  // TODO: 调用 API 获取歌单详情
  // playlist.value = await api.getPlaylist(playlistId)
  // songs.value = await api.getPlaylistSongs(playlistId)
  
  // 模拟数据
  playlist.value = {
    id: playlistId,
    name: '我喜欢的音乐',
    description: '这是一个收藏歌曲的歌单',
    cover_url: null,
    songCount: 10,
    playCount: 1234
  }
  
  songs.value = Array.from({ length: 10 }, (_, i) => ({
    id: i + 1,
    title: `歌曲 ${i + 1}`,
    artist: '歌手',
    album: '专辑',
    duration_sec: 180 + i * 30,
    cover_url: null
  }))
})
</script>

<style scoped>
.playlist-detail-page {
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
  padding-top: 64px;
}

.playlist-header {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 24px;
  display: flex;
  gap: 32px;
}

.playlist-cover {
  width: 240px;
  height: 240px;
  border-radius: 16px;
  object-fit: cover;
  box-shadow: var(--shadow-lg);
}

.playlist-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.playlist-name {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 16px;
}

.playlist-desc {
  color: var(--text-secondary);
  margin-bottom: 16px;
  line-height: 1.6;
}

.playlist-meta {
  display: flex;
  gap: 24px;
  font-size: 14px;
  color: var(--text-muted);
  margin-bottom: 24px;
}

.playlist-actions {
  display: flex;
  gap: 12px;
}

.song-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px 60px;
}

.section-header {
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 20px;
  font-weight: 600;
}

.empty-tip {
  padding: 60px 0;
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
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}

.song-item:hover .song-actions {
  opacity: 1;
}

@media (max-width: 768px) {
  .playlist-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .playlist-cover {
    width: 200px;
    height: 200px;
  }
  
  .song-album {
    display: none;
  }
  
  .playlist-actions {
    justify-content: center;
  }
}
</style>
