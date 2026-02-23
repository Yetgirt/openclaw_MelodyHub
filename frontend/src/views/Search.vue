<template>
  <div class="search-page">
    <header class="header">
      <div class="header-content">
        <router-link to="/" class="logo">
          <n-icon size="28"><MusicalNote /></n-icon>
          <span>MelodyHub</span>
        </router-link>
        
        <div class="search-box">
          <n-input 
            v-model:value="keyword" 
            placeholder="搜索歌曲、歌手、专辑..."
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <n-icon><Search /></n-icon>
            </template>
          </n-input>
        </div>
      </div>
    </header>
    
    <main class="main-content page-container">
      <div v-if="!keyword" class="search-tips">
        <n-icon size="64" class="tips-icon"><Search /></n-icon>
        <h2>搜索你喜欢的音乐</h2>
        <p>输入歌曲名、歌手或专辑名称开始搜索</p>
      </div>
      
      <div v-else-if="loading" class="loading">
        <n-spin size="large" />
        <p>搜索中...</p>
      </div>
      
      <div v-else-if="results.length === 0" class="no-results">
        <n-icon size="64" class="results-icon"><SadOutline /></n-icon>
        <h2>未找到相关结果</h2>
        <p>试试其他关键词吧</p>
      </div>
      
      <div v-else class="search-results">
        <!-- 搜索结果分类 -->
        <n-tabs v-model:value="activeTab" type="line" animated>
          <n-tab-pane name="songs" tab="歌曲">
            <div class="song-list">
              <div 
                v-for="(song, index) in results" 
                :key="song.id"
                class="song-item"
                @click="playSong(song)"
              >
                <div class="song-index">{{ index + 1 }}</div>
                <img :src="song.cover_url || '/default-cover.png'" class="song-cover" />
                <div class="song-info">
                  <div class="song-title">{{ song.title }}</div>
                  <div class="song-artist">{{ song.artist || '未知艺术家' }}</div>
                </div>
                <div class="song-album">{{ song.album || '未知专辑' }}</div>
                <div class="song-actions">
                  <n-button quaternary circle size="small" @click.stop="playSong(song)">
                    <template #icon><n-icon><Play /></n-icon></template>
                  </n-button>
                  <n-button quaternary circle size="small" @click.stop="addToPlaylist(song)">
                    <template #icon><n-icon><Add /></n-icon></template>
                  </n-button>
                </div>
              </div>
            </div>
          </n-tab-pane>
          
          <n-tab-pane name="artists" tab="歌手">
            <div class="grid-4">
              <div 
                v-for="artist in artists" 
                :key="artist.id"
                class="artist-card card"
              >
                <img :src="artist.avatar_url || '/default-artist.png'" class="artist-avatar" />
                <div class="artist-name">{{ artist.name }}</div>
                <div class="artist-count">{{ artist.songCount }} 首歌曲</div>
              </div>
            </div>
          </n-tab-pane>
          
          <n-tab-pane name="albums" tab="专辑">
            <div class="grid-4">
              <div 
                v-for="album in albums" 
                :key="album.id"
                class="album-card card"
                @click="router.push(`/album/${album.id}`)"
              >
                <img :src="album.cover_url || '/default-album.png'" class="album-cover" />
                <div class="album-title">{{ album.name }}</div>
                <div class="album-artist">{{ album.artist }}</div>
              </div>
            </div>
          </n-tab-pane>
          
          <n-tab-pane name="playlists" tab="歌单">
            <div class="grid-4">
              <div 
                v-for="playlist in playlists" 
                :key="playlist.id"
                class="playlist-card card"
                @click="router.push(`/playlist/${playlist.id}`)"
              >
                <img :src="playlist.cover_url || '/default-playlist.png'" class="playlist-cover" />
                <div class="playlist-title">{{ playlist.name }}</div>
                <div class="playlist-creator">by {{ playlist.creator }}</div>
              </div>
            </div>
          </n-tab-pane>
        </n-tabs>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { usePlayerStore } from '@/stores/player'
import { Search, MusicalNote, Play, Add, SadOutline } from '@vicons/ionicons5'

const route = useRoute()
const router = useRouter()
const playerStore = usePlayerStore()

const keyword = ref(route.query.q || '')
const loading = ref(false)
const results = ref([])
const activeTab = ref('songs')
const artists = ref([])
const albums = ref([])
const playlists = ref([])

function handleSearch() {
  if (!keyword.value.trim()) return
  
  loading.value = true
  
  // TODO: 调用搜索 API
  // const data = await api.search(keyword.value)
  // results.value = data.songs
  // artists.value = data.artists
  // albums.value = data.albums
  // playlists.value = data.playlists
  
  // 模拟数据
  setTimeout(() => {
    results.value = Array.from({ length: 10 }, (_, i) => ({
      id: i + 1,
      title: `搜索结果 ${i + 1}`,
      artist: '搜索艺术家',
      album: '专辑名称',
      cover_url: null
    }))
    
    artists.value = Array.from({ length: 6 }, (_, i) => ({
      id: i + 1,
      name: `歌手 ${i + 1}`,
      avatar_url: null,
      songCount: Math.floor(Math.random() * 100) + 10
    }))
    
    albums.value = Array.from({ length: 6 }, (_, i) => ({
      id: i + 1,
      name: `专辑 ${i + 1}`,
      artist: '专辑艺术家',
      cover_url: null
    }))
    
    playlists.value = Array.from({ length: 6 }, (_, i) => ({
      id: i + 1,
      name: `歌单 ${i + 1}`,
      creator: '创建者',
      cover_url: null
    }))
    
    loading.value = false
  }, 500)
}

function playSong(song) {
  playerStore.playSong(song)
}

function addToPlaylist(song) {
  playerStore.addToPlaylist(song, 'end')
}

watch(() => route.query.q, (newVal) => {
  if (newVal) {
    keyword.value = newVal
    handleSearch()
  }
})

onMounted(() => {
  if (keyword.value) {
    handleSearch()
  }
})
</script>

<style scoped>
.search-page {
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
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--accent-primary);
  font-weight: 700;
  font-size: 18px;
}

.search-box {
  flex: 1;
  max-width: 600px;
}

.main-content {
  padding-top: 88px;
}

.search-tips, .loading, .no-results {
  text-align: center;
  padding: 80px 0;
}

.tips-icon, .results-icon {
  color: var(--text-muted);
  margin-bottom: 24px;
}

.search-tips h2, .no-results h2 {
  font-size: 24px;
  margin-bottom: 12px;
}

.search-tips p, .no-results p {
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

.song-actions {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}

.song-item:hover .song-actions {
  opacity: 1;
}

.artist-card, .album-card, .playlist-card {
  text-align: center;
  cursor: pointer;
}

.artist-avatar, .album-cover, .playlist-cover {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 16px;
}

.album-cover, .playlist-cover {
  border-radius: 12px;
}

.artist-name, .album-title, .playlist-title {
  font-weight: 600;
  margin-bottom: 4px;
}

.artist-count, .album-artist, .playlist-creator {
  font-size: 12px;
  color: var(--text-secondary);
}

@media (max-width: 768px) {
  .song-album {
    display: none;
  }
}
</style>
