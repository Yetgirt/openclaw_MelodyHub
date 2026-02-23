<template>
  <n-config-provider :theme="darkTheme" :theme-overrides="themeOverrides">
    <n-message-provider>
      <n-notification-provider>
        <n-dialog-provider>
          <div class="app-container">
            <router-view />
            <PlayBar v-if="playerStore.currentSong" />
          </div>
        </n-dialog-provider>
      </n-notification-provider>
    </n-message-provider>
  </n-config-provider>
</template>

<script setup>
import { darkTheme } from 'naive-ui'
import { usePlayerStore } from '@/stores/player'
import PlayBar from '@/components/PlayBar.vue'

const playerStore = usePlayerStore()

const themeOverrides = {
  common: {
    primaryColor: '#667eea',
    primaryColorHover: '#7c8df0',
    primaryColorPressed: '#5a6fd6',
    borderRadius: '12px'
  },
  Button: {
    borderRadiusMedium: '8px'
  },
  Card: {
    borderRadius: '16px'
  }
}
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0f1a 0%, #1a1a2e 50%, #16213e 100%);
}
</style>
