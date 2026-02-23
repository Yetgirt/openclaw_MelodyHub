<template>
  <div class="my-playlists-page">
    <header class="header">
      <div class="header-content">
        <router-link to="/" class="logo">
          <n-icon size="28"><ArrowBack /></n-icon>
          返回
        </router-link>
        <h1 class="page-title">我的歌单</h1>
        <n-button type="primary" @click="showCreateDialog = true">
          <template #icon><n-icon><Add /></n-icon></template>
          创建歌单
        </n-button>
      </div>
    </header>
    
    <main class="main-content page-container">
      <div class="page-header">
        <h1 class="page-title">我的歌单</h1>
        <p class="playlist-count">共 {{ playlists.length }} 个歌单</p>
      </div>
      
      <div v-if="playlists.length === 0" class="empty-state">
        <n-empty description="还没有创建歌单">
          <template #extra>
            <n-button type="primary" @click="showCreateDialog = true">创建第一个歌单</n-button>
          </template>
        </n-empty>
      </div>
      
      <div v-else class="playlist-grid">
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
            <p class="card-meta">{{ playlist.songCount }} 首歌曲</p>
          </div>
          <div class="card-actions">
            <n-button quaternary circle size="small" @click.stop="editPlaylist(playlist)">
              <template #icon><n-icon><Create /></n-icon></template>
            </n-button>
            <n-button quaternary circle size="small" @click.stop="deletePlaylist(playlist.id)">
              <template #icon><n-icon><TrashOutline /></n-icon></template>
            </n-button>
          </div>
        </div>
      </div>
    </main>
    
    <!-- 创建/编辑歌单弹窗 -->
    <n-modal v-model:show="showCreateDialog" preset="card" :title="editingPlaylist ? '编辑歌单' : '创建歌单'">
      <n-form ref="formRef" :model="formData" :rules="rules">
        <n-form-item label="歌单名称" path="name">
          <n-input v-model:value="formData.name" placeholder="请输入歌单名称" />
        </n-form-item>
        
        <n-form-item label="描述" path="description">
          <n-input 
            v-model:value="formData.description" 
            type="textarea" 
            placeholder="请输入歌单描述"
            :rows="3"
          />
        </n-form-item>
        
        <n-form-item label="封面图片" path="cover">
          <n-upload
            :max="1"
            accept="image/*"
            :custom-request="handleCoverUpload"
            list-type="image-card"
          >
            <n-upload-dragger>
              <div style="margin-bottom: 12px">
                <n-icon size="48" :depth="3"><CloudUploadOutline /></n-icon>
              </div>
              <n-text style="font-size: 16px">点击或拖拽上传封面</n-text>
            </n-upload-dragger>
          </n-upload>
        </n-form-item>
      </n-form>
      
      <template #footer>
        <div class="modal-footer">
          <n-button @click="showCreateDialog = false">取消</n-button>
          <n-button type="primary" @click="savePlaylist">
            {{ editingPlaylist ? '保存' : '创建' }}
          </n-button>
        </div>
      </template>
    </n-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import { ArrowBack, Add, Play, Create, TrashOutline, CloudUploadOutline } from '@vicons/ionicons5'

const router = useRouter()
const message = useMessage()

const playlists = ref([])
const showCreateDialog = ref(false)
const editingPlaylist = ref(null)
const formRef = ref(null)
const coverFile = ref(null)

const formData = reactive({
  name: '',
  description: ''
})

const rules = {
  name: [
    { required: true, message: '请输入歌单名称', trigger: 'blur' },
    { min: 1, max: 50, message: '歌单名称长度在 1-50 个字符', trigger: 'blur' }
  ]
}

function editPlaylist(playlist) {
  editingPlaylist.value = playlist
  formData.name = playlist.name
  formData.description = playlist.description || ''
  showCreateDialog.value = true
}

async function savePlaylist() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  
  if (editingPlaylist.value) {
    // TODO: 调用 API 更新歌单
    const index = playlists.value.findIndex(p => p.id === editingPlaylist.value.id)
    if (index > -1) {
      playlists.value[index].name = formData.name
      playlists.value[index].description = formData.description
    }
    message.success('歌单更新成功')
  } else {
    // TODO: 调用 API 创建歌单
    playlists.value.push({
      id: Date.now(),
      name: formData.name,
      description: formData.description,
      cover_url: null,
      songCount: 0
    })
    message.success('歌单创建成功')
  }
  
  showCreateDialog.value = false
  resetForm()
}

function deletePlaylist(id) {
  message.warning('确定要删除这个歌单吗？')
  // TODO: 调用 API 删除歌单
  const index = playlists.value.findIndex(p => p.id === id)
  if (index > -1) {
    playlists.value.splice(index, 1)
  }
}

function handleCoverUpload(options) {
  coverFile.value = options.file.file
}

function resetForm() {
  editingPlaylist.value = null
  formData.name = ''
  formData.description = ''
  coverFile.value = null
}

onMounted(() => {
  // TODO: 调用 API 获取我的歌单
  // playlists.value = await api.getMyPlaylists()
  
  // 模拟数据
  playlists.value = [
    { id: 1, name: '我喜欢的音乐', description: '收藏的歌曲', songCount: 15, cover_url: null },
    { id: 2, name: '工作学习', description: '提高专注力的背景音乐', songCount: 8, cover_url: null },
    { id: 3, name: '运动健身', description: '跑步时的动感音乐', songCount: 12, cover_url: null }
  ]
})
</script>

<style scoped>
.my-playlists-page {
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

.page-header {
  margin-bottom: 32px;
}

.page-header .page-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
}

.playlist-count {
  color: var(--text-secondary);
}

.empty-state {
  padding: 80px 0;
}

.playlist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 24px;
}

.playlist-card {
  position: relative;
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

.playlist-card:hover .card-overlay {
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

.card-meta {
  font-size: 12px;
  color: var(--text-secondary);
}

.card-actions {
  position: absolute;
  top: 8px;
  right: 8px;
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}

.playlist-card:hover .card-actions {
  opacity: 1;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
