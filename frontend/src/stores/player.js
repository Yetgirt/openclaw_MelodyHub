import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const usePlayerStore = defineStore('player', () => {
  // 状态
  const currentSong = ref(null)
  const playlist = ref([])
  const currentIndex = ref(-1)
  const isPlaying = ref(false)
  const volume = ref(80)
  const currentTime = ref(0)
  const duration = ref(0)
  const playMode = ref('list循环') // list循环, 单曲循环, 随机
  const isMuted = ref(false)
  const audioElement = ref(null)

  // 计算属性
  const hasPrev = computed(() => playlist.value.length > 1 || currentIndex.value > 0)
  const hasNext = computed(() => playlist.value.length > 1 || currentIndex.value < playlist.value.length - 1)

  // 方法
  function setAudioElement(el) {
    audioElement.value = el
    if (el) {
      el.volume = volume.value / 100
    }
  }

  function playSong(song, index = -1) {
    if (index >= 0) {
      currentIndex.value = index
    } else {
      const existIndex = playlist.value.findIndex(s => s.id === song.id)
      if (existIndex >= 0) {
        currentIndex.value = existIndex
      } else {
        playlist.value.push(song)
        currentIndex.value = playlist.value.length - 1
      }
    }
    currentSong.value = playlist.value[currentIndex.value]
    isPlaying.value = true
  }

  function addToPlaylist(song, position = 'end') {
    const existIndex = playlist.value.findIndex(s => s.id === song.id)
    if (existIndex >= 0) return

    if (position === 'next') {
      const nextIndex = currentIndex.value + 1
      playlist.value.splice(nextIndex, 0, song)
    } else {
      playlist.value.push(song)
    }
  }

  function removeFromPlaylist(index) {
    playlist.value.splice(index, 1)
    if (index < currentIndex.value) {
      currentIndex.value--
    }
  }

  function clearPlaylist() {
    playlist.value = []
    currentIndex.value = -1
    currentSong.value = null
    isPlaying.value = false
  }

  function togglePlay() {
    if (!audioElement.value) return
    
    if (isPlaying.value) {
      audioElement.value.pause()
    } else {
      audioElement.value.play()
    }
    isPlaying.value = !isPlaying.value
  }

  function playPrev() {
    if (!hasPrev.value) return
    
    if (playMode.value === '随机') {
      currentIndex.value = Math.floor(Math.random() * playlist.value.length)
    } else {
      currentIndex.value = (currentIndex.value - 1 + playlist.value.length) % playlist.value.length
    }
    currentSong.value = playlist.value[currentIndex.value]
    isPlaying.value = true
  }

  function playNext() {
    if (!hasNext.value) return
    
    if (playMode.value === '随机') {
      currentIndex.value = Math.floor(Math.random() * playlist.value.length)
    } else {
      currentIndex.value = (currentIndex.value + 1) % playlist.value.length
    }
    currentSong.value = playlist.value[currentIndex.value]
    isPlaying.value = true
  }

  function setVolume(value) {
    volume.value = value
    if (audioElement.value) {
      audioElement.value.volume = value / 100
    }
    isMuted.value = value === 0
  }

  function toggleMute() {
    if (isMuted.value) {
      isMuted.value = false
      setVolume(volume.value)
    } else {
      isMuted.value = true
      if (audioElement.value) {
        audioElement.value.volume = 0
      }
    }
  }

  function setPlayMode(mode) {
    playMode.value = mode
  }

  function updateTime(time) {
    currentTime.value = time
  }

  function updateDuration(dur) {
    duration.value = dur
  }

  return {
    // 状态
    currentSong,
    playlist,
    currentIndex,
    isPlaying,
    volume,
    currentTime,
    duration,
    playMode,
    isMuted,
    audioElement,
    // 计算属性
    hasPrev,
    hasNext,
    // 方法
    setAudioElement,
    playSong,
    addToPlaylist,
    removeFromPlaylist,
    clearPlaylist,
    togglePlay,
    playPrev,
    playNext,
    setVolume,
    toggleMute,
    setPlayMode,
    updateTime,
    updateDuration
  }
})
