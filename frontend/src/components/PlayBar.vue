<template>
  <div class="play-bar">
    <!-- 进度条 -->
    <div class="progress-bar" @click="seekTo">
      <div
        class="progress-current"
        :style="{ width: progressPercent + '%' }"
      ></div>
    </div>

    <div class="play-bar-content">
      <!-- 当前播放信息 -->
      <div class="song-info" v-if="playerStore.currentSong">
        <img
          :src="playerStore.currentSong.cover_url || '/default-cover.png'"
          class="song-cover"
          :class="{ rotating: playerStore.isPlaying }"
        />
        <div class="song-details">
          <div class="song-title">
            {{ playerStore.currentSong.title }}
          </div>
          <div class="song-artist">
            {{ playerStore.currentSong.artist || '未知艺术家' }}
          </div>
        </div>

        <!-- 点赞 -->
        <n-button quaternary circle @click="toggleLike">
          <template #icon>
            <template v-if="!isLiked">
              <n-icon><HeartOutline /></n-icon>
            </template>
            <template v-else>
              <n-icon><Heart /></n-icon>
            </template>
          </template>
        </n-button>
      </div>

      <!-- 播放控制 -->
      <div class="play-controls">
        <!-- 播放模式 -->
        <n-button
          quaternary
          circle
          class="mode-btn"
          @click="playerStore.setPlayMode(nextMode)"
        >
          <template #icon>
            <template v-if="playerStore.playMode === 'list循环'">
              <n-icon><Repeat /></n-icon>
            </template>
            <template v-else-if="playerStore.playMode === '单曲循环'">
              <n-icon><PlayCircle /></n-icon>
            </template>
            <template v-else>
              <n-icon><Shuffle /></n-icon>
            </template>
          </template>
        </n-button>

        <!-- 上一首 -->
        <n-button
          quaternary
          circle
          @click="playerStore.playPrev"
          :disabled="!playerStore.hasPrev"
        >
          <template #icon>
            <n-icon><PlaySkipBack /></n-icon>
          </template>
        </n-button>

        <!-- 播放 / 暂停 -->
        <n-button
          circle
          size="large"
          class="play-btn"
          @click="playerStore.togglePlay"
        >
          <template #icon>
            <template v-if="playerStore.isPlaying">
              <n-icon size="28"><Pause /></n-icon>
            </template>
            <template v-else>
              <n-icon size="28"><Play /></n-icon>
            </template>
          </template>
        </n-button>

        <!-- 下一首 -->
        <n-button
          quaternary
          circle
          @click="playerStore.playNext"
          :disabled="!playerStore.hasNext"
        >
          <template #icon>
            <n-icon><PlaySkipForward /></n-icon>
          </template>
        </n-button>

        <!-- 播放列表 -->
        <n-button quaternary circle @click="showPlaylist = true">
          <template #icon>
            <n-icon><ListOutline /></n-icon>
          </template>
        </n-button>
      </div>

      <!-- 音量控制 -->
      <div class="volume-control">
        <n-button quaternary circle @click="playerStore.toggleMute">
          <template #icon>
            <template
              v-if="!playerStore.isMuted && playerStore.volume > 50"
            >
              <n-icon><VolumeHigh /></n-icon>
            </template>
            <template v-else-if="!playerStore.isMuted">
              <n-icon><VolumeMedium /></n-icon>
            </template>
            <template v-else>
              <n-icon><VolumeLow /></n-icon>
            </template>
          </template>
        </n-button>

        <n-slider
          v-model:value="volumeValue"
          :step="1"
          :max="100"
          style="width: 100px"
          @update:value="playerStore.setVolume"
        />
      </div>

      <!-- 时间 -->
      <div class="time-display">
        {{ formatTime(playerStore.currentTime) }} /
        {{ formatTime(playerStore.duration) }}
      </div>
    </div>

    <!-- 播放列表 -->
    <n-drawer v-model:show="showPlaylist" placement="right" :width="400">
      <n-drawer-content title="播放列表" closable>
        <div class="playlist-content">
          <div
            v-for="(song, index) in playerStore.playlist"
            :key="song.id"
            class="playlist-item"
            :class="{ active: index === playerStore.currentIndex }"
            @click="playerStore.playSong(song, index)"
          >
            <img
              :src="song.cover_url || '/default-cover.png'"
              class="item-cover"
            />
            <div class="item-info">
              <div class="item-title">{{ song.title }}</div>
              <div class="item-artist">
                {{ song.artist || '未知艺术家' }}
              </div>
            </div>

            <n-icon
              v-if="index === playerStore.currentIndex"
              class="playing-icon"
            >
              <MusicalNotes />
            </n-icon>

            <n-button
              quaternary
              circle
              size="small"
              @click.stop="playerStore.removeFromPlaylist(index)"
            >
              <template #icon>
                <n-icon><Close /></n-icon>
              </template>
            </n-button>
          </div>

          <div
            v-if="playerStore.playlist.length === 0"
            class="empty-tip"
          >
            播放列表为空，快去添加歌曲吧！
          </div>
        </div>
      </n-drawer-content>
    </n-drawer>

    <!-- audio -->
    <audio
      ref="audioRef"
      :src="playerStore.currentSong?.file_path"
      @timeupdate="onTimeUpdate"
      @loadedmetadata="onLoadedMetadata"
      @ended="onEnded"
      @error="onError"
    ></audio>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { usePlayerStore } from '@/stores/player'
import {
  Play,
  PlayCircle,
  Pause,
  PlaySkipBack,
  PlaySkipForward,
  VolumeHigh,
  VolumeMedium,
  VolumeLow,
  ListOutline,
  Repeat,
  Shuffle,
  Heart,
  HeartOutline,
  Close,
  MusicalNotes
} from '@vicons/ionicons5'

const playerStore = usePlayerStore()
const audioRef = ref(null)
const showPlaylist = ref(false)
const volumeValue = ref(80)
const isLiked = ref(false)

const progressPercent = computed(() => {
  if (playerStore.duration === 0) return 0
  return (playerStore.currentTime / playerStore.duration) * 100
})

const nextMode = computed(() => {
  const modes = ['list循环', '单曲循环', '随机']
  const idx = modes.indexOf(playerStore.playMode)
  return modes[(idx + 1) % modes.length]
})

function formatTime(seconds) {
  if (!seconds || isNaN(seconds)) return '0:00'
  const m = Math.floor(seconds / 60)
  const s = Math.floor(seconds % 60)
  return `${m}:${s.toString().padStart(2, '0')}`
}

function seekTo(event) {
  if (!audioRef.value || playerStore.duration === 0) return
  const rect = event.currentTarget.getBoundingClientRect()
  const percent = (event.clientX - rect.left) / rect.width
  audioRef.value.currentTime = percent * playerStore.duration
}

function toggleLike() {
  isLiked.value = !isLiked.value
}

function onTimeUpdate(e) {
  playerStore.updateTime(e.target.currentTime)
}

function onLoadedMetadata(e) {
  playerStore.updateDuration(e.target.duration)
}

function onEnded() {
  if (playerStore.playMode === '单曲循环') {
    audioRef.value.currentTime = 0
    audioRef.value.play()
  } else {
    playerStore.playNext()
  }
}

function onError() {
  console.error('音频加载失败')
}

watch(
  () => playerStore.currentSong,
  (song) => {
    if (song && audioRef.value) {
      audioRef.value.src = song.file_path
      audioRef.value.load()
      if (playerStore.isPlaying) {
        audioRef.value.play().catch(() => {})
      }
    }
  }
)

watch(
  () => playerStore.isPlaying,
  (playing) => {
    if (!audioRef.value) return
    playing
      ? audioRef.value.play().catch(() => {})
      : audioRef.value.pause()
  }
)

onMounted(() => {
  playerStore.setAudioElement(audioRef.value)
})
</script>

<style scoped>
.play-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 80px;
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
  border-top: 1px solid var(--border-color);
  z-index: 1000;
}

.progress-bar {
  position: absolute;
  top: -4px;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--bg-secondary);
  cursor: pointer;
}

.progress-current {
  height: 100%;
  background: var(--accent-gradient);
  transition: width 0.1s linear;
}

.play-bar-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 24px;
}

.song-info {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 280px;
}

.song-cover {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  object-fit: cover;
}

.song-cover.rotating {
  animation: spin 10s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.song-details {
  flex: 1;
  min-width: 0;
}

.song-title {
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-artist {
  font-size: 12px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.play-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.play-btn {
  background: var(--accent-gradient);
  color: white;
}

.mode-btn {
  color: var(--text-secondary);
}

.mode-btn:hover {
  color: var(--accent-primary);
}

.volume-control {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 180px;
}

.time-display {
  font-size: 12px;
  color: var(--text-secondary);
  width: 120px;
  text-align: center;
}

/* 播放列表 */
.playlist-content {
  padding: 16px 0;
}

.playlist-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}

.playlist-item:hover {
  background: var(--bg-glass);
}

.playlist-item.active {
  color: var(--accent-primary);
}

.item-cover {
  width: 48px;
  height: 48px;
  border-radius: 6px;
  object-fit: cover;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-title {
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-artist {
  font-size: 12px;
  color: var(--text-secondary);
}

.playing-icon {
  color: var(--accent-primary);
}

.empty-tip {
  text-align: center;
  color: var(--text-muted);
  padding: 40px 0;
}

@media (max-width: 768px) {
  .song-info {
    width: auto;
    flex: 1;
  }
  
  .volume-control {
    display: none;
  }
  
  .time-display {
    display: none;
  }
}
</style>
