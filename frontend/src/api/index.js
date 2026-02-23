import axios from 'axios'

const API_BASE = '/api'

const api = axios.create({
  baseURL: API_BASE,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器
api.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// 认证相关
export const authApi = {
  login: (username, password) => api.post('/auth/login', { username, password }),
  register: (username, email, password) => api.post('/auth/register', { username, email, password })
}

// 歌曲相关
export const songApi = {
  getHotSongs: (limit = 10) => api.get(`/songs/hot?limit=${limit}`),
  getLatestSongs: (limit = 10) => api.get(`/songs/latest?limit=${limit}`),
  search: (keyword, limit = 20) => api.get(`/songs/search?keyword=${keyword}&limit=${limit}`),
  getById: (id) => api.get(`/songs/${id}`),
  upload: (formData) => api.post('/songs/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// 歌单相关
export const playlistApi = {
  getPublic: (limit = 10) => api.get(`/playlists/public?limit=${limit}`),
  getById: (id) => api.get(`/playlists/${id}`),
  getSongs: (id) => api.get(`/playlists/${id}/songs`),
  getMy: () => api.get('/playlists/my'),
  create: (name, description, cover) => {
    const formData = new FormData()
    formData.append('name', name)
    if (description) formData.append('description', description)
    if (cover) formData.append('cover', cover)
    return api.post('/playlists', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  update: (id, name, description, cover) => {
    const formData = new FormData()
    if (name) formData.append('name', name)
    if (description) formData.append('description', description)
    if (cover) formData.append('cover', cover)
    return api.put(`/playlists/${id}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  delete: (id) => api.delete(`/playlists/${id}`),
  addSong: (playlistId, songId) => api.post(`/playlists/${playlistId}/songs?songId=${songId}`),
  removeSong: (playlistId, songId) => api.delete(`/playlists/${playlistId}/songs/${songId}`)
}

// 用户相关
export const userApi = {
  getProfile: () => api.get('/user/profile'),
  updateProfile: (data) => api.put('/user/profile', data)
}

export default api
