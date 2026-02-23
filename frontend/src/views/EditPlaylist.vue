<template>
  <div class="edit-playlist-page">
    <header class="header">
      <div class="header-content">
        <router-link :to="`/playlist/${playlistId}`" class="logo">
          <n-icon size="28"><ArrowBack /></n-icon>
          返回歌单
        </router-link>
        <h1 class="page-title">编辑歌单</h1>
        <n-button type="primary" @click="savePlaylist">保存</n-button>
      </div>
    </header>
    
    <main class="main-content page-container">
      <div class="edit-form">
        <div class="cover-section">
          <n-upload
            :max="1"
            accept="image/*"
            :custom-request="handleCoverUpload"
            list-type="image-card"
            :show-file-list="false"
          >
            <div class="cover-uploader">
              <img v-if="coverUrl" :src="coverUrl" class="cover-preview" />
              <div v-else class="cover-placeholder">
                <n-icon size="48"><CloudUploadOutline /></n-icon>
                <span>上传封面</span>
              </div>
            </div>
          </n-upload>
        </div>
        
        <div class="info-section">
          <n-form-item label="歌单名称">
            <n-input v-model:value="formData.name" placeholder="请输入歌单名称" size="large" />
          </n-form-item>
          
          <n-form-item label="描述">
            <n-input 
              v-model:value="formData.description" 
              type="textarea" 
              placeholder="请输入歌单描述"
              :rows="4"
            />
          </n-form-item>
          
          <n-form-item label="可见性">
            <n-radio-group v-model:value="formData.isPublic">
              <n-radio :value="true">公开</n-radio>
              <n-radio :value="false">私密</n-radio>
            </n-radio-group>
          </n-form-item>
        </div>
      </div>
      
      <div class="songs-section">
        <div class="section-header">
          <h2>歌单歌曲</h2>
          <n-button @click="showAddSongDialog = true">
            <template #icon><n-icon><Add /></n-icon></template>
            添加歌曲
          </n-button>
        </div>
        
        <div v-if="songs.length === 0" class="empty-tip">
          <n-empty description="歌单还没有歌曲" />
        </div>
        
        <div v-else class="song-list">
          <div 
            v-for="(song, index) in songs" 
            :key="song.id"
            class="song-item"
          >
            <div class="song-drag">
              <n-icon size="20"><ReorderFour /></n-icon>
            </div>
            <div class="song-index">{{ index + 1 }}</div>
            <img :src="song.cover_url || '/default-cover.png'" class="song-cover" />
            <div class="song-info">
              <div class="song-title">{{ song.title }}</div>
              <div class="song-artist">{{ song.artist || '未知艺术家' }}</div>
            </div>
            <div class="song-actions">
              <n-button quaternary circle size="small" @click="removeSong(index)">
                <template #icon><n-icon><TrashOutline /></n-icon></template>
              </n-button>
            </div>
          </div>
        </div>
      </div>
    </main>
    
    <!-- 添加歌曲弹窗 -->
    <n-modal v-model:show="showAddSongDialog" preset="card" title="添加歌曲" style="width: 600px">
      <n-input 
        v-model:value="searchKeyword" 
        placeholder="搜索歌曲..."
        clearable
        @input="searchSongs"
      >
        <template #prefix>
          <n-icon><Search /></n-icon>
        </template>
      </n-input>
      
      <div class="search-results">
        <div 
          v-for="song in searchResults" 
          :key="song.id"
          class="song-item"
          @click="addSongToPlaylist(song)"
        >
          <img :src="song.cover_url || '/default-cover.png'" class="song-cover" />
          <div class="song-info">
            <div class="song-title">{{ song.title }}</div>
            <div class="song-artist">{{ song.artist }}</div>
          </div>
          <n-icon><Add /></n-icon>
        </div>
      </div>
    </n-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import { ArrowBack, CloudUploadOutline, Add, TrashOutline, ReorderFour, Search } from '@vicons/ionicons5'

const route = useRoute()
const router = useRouter()
const message = useMessage()

const playlistId = route.params.id
const coverUrl = ref(null)
const showAddSongDialog = ref(false)
const searchKeyword = ref('')
const searchResults = ref([])
const songs = ref([])

const formData = reactive({
  name: '',
  description: '',
  isPublic: true
})

function handleCoverUpload(options) {
  const file = options.file.file
  const reader = new FileReader()
  reader.onload = (e) => {
    coverUrl.value = e.target.result
  }
  reader.readAsDataURL(file)
}

function savePlaylist() {
  // TODO: 调用 API 保存歌单信息
  message.success('保存成功')
  router.push(`/playlist/${playlistId}`)
}

function removeSong(index) {
  songs.value.splice(index, 1)
}

function searchSongs() {
  // TODO: 调用搜索 API
  // searchResults.value = await api.searchSongs(searchKeyword.value)
  
  // 模拟数据
  searchResults.value = Array.from({ length: 10 }, (_, i) => ({
    id: i + 1000,
    title: `搜索结果 ${i + 1}`,
    artist: '搜索艺术家',
    cover_url: null
  }))
}

function addSongToPlaylist(song) {
  const existIndex = songs.value.findIndex(s => s.id === song.id)
  if (existIndex > -1) {
    message.warning('歌曲已在歌单中')
    return
  }
  
  songs.value.push(song)
  message.success('添加成功')
  showAddSongDialog.value = false
}

onMounted(() => {
  // TODO: 调用 API 获取歌单信息
  // const playlist = await api.getPlaylist(playlistId)
  // formData.name = playlist.name
  // formData.description = playlist.description
  // formData.isPublic = playlist.isPublic
  // songs.value = await api.getPlaylistSongs(playlistId)
  
  // 模拟数据
  formData.name = '我的歌单'
  formData.description = '这是一个测试歌单'
  formData.isPublic = true
  
  songs.value = Array.from({ length: 5 }, (_, i) => ({
    id: i + 1,
    title: `歌曲 ${i + 1}`,
    artist: '歌手',
    cover_url: null
  }))
})
</script>

<style scoped>
.edit-playlist-page {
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
  padding-top: 88px;
}

.edit-form {
  display: flex;
  gap: 40px;
  margin-bottom: 40px;
}

.cover-section {
  flex-shrink: 0;
}

.cover-uploader {
  width: 200px;
  height: 200px;
  border: 2px dashed var(--border-color);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.3s;
  overflow: hidden;
}

.cover-uploader:hover {
  border-color: var(--accent-primary);
}

.cover-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  color: var(--text-secondary);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.info-section {
  flex: 1;
}

.songs-section {
  margin-top: 40px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 20px;
  font-weight: 600;
}

.empty-tip {
  padding: 40px 0;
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
}

.song-drag {
  cursor: move;
  color: var(--text-muted);
}

.song-index {
  width: 30px;
  font-size: 14px;
  color: var(--text-secondary);
}

.song-cover {
  width: 48px;
  height: 48px;
  border-radius: 6px;
  object-fit: cover;
}

.song-info {
  flex: 1;
  min-width: 0;
}

.song-title {
  font-weight: 500;
}

.song-artist {
  font-size: 12px;
  color: var(--text-secondary);
}

.search-results {
  margin-top: 16px;
  max-height: 400px;
  overflow-y: auto;
}

.search-results .song-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}

.search-results .song-item:hover {
  background: var(--bg-glass);
}

.search-results .song-cover {
  width: 48px;
  height: 48px;
}

.search-results .song-info {
  flex: 1;
}

.search-results .song-title {
  font-size: 14px;
}

.search-results .song-artist {
  font-size: 12px;
}

@media (max-width: 768px) {
  .edit-form {
    flex-direction: column;
    align-items: center;
  }
}
</style>
