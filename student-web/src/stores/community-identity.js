import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  getUserProfiles,
  getDefaultProfile,
  createProfile,
  updateProfile,
  deleteProfile,
  setDefaultProfile,
  validateNickname as apiValidateNickname,
  getProfileStats,
  setProfileActive
} from '@/api/community-identity'

/**
 * 社区身份状态管理
 */
export const useCommunityIdentityStore = defineStore('community-identity', () => {
  // 状态
  const profiles = ref([]) // 用户的所有社区身份
  const currentIdentity = ref({ type: 'real' }) // 当前选中的身份
  const loading = ref(false)
  const stats = ref({}) // 统计信息
  
  // 计算属性
  const defaultProfile = computed(() => {
    return profiles.value.find(profile => profile.isDefault)
  })
  
  const activeProfiles = computed(() => {
    return profiles.value.filter(profile => profile.isActive)
  })
  
  const profilesCount = computed(() => {
    return profiles.value.length
  })
  
  // 获取用户的所有社区身份
  const loadProfiles = async () => {
    try {
      loading.value = true
      const response = await getUserProfiles()
      if (response.success) {
        profiles.value = response.data || []
      } else {
        console.error('获取社区身份列表失败:', response.message)
      }
    } catch (error) {
      console.error('获取社区身份列表异常:', error)
    } finally {
      loading.value = false
    }
  }
  
  // 创建新的社区身份
  const createNewProfile = async (profileData) => {
    try {
      loading.value = true
      const response = await createProfile(profileData)
      if (response.success) {
        // 添加到本地状态
        profiles.value.push(response.data)
        return response.data
      } else {
        throw new Error(response.message || '创建社区身份失败')
      }
    } catch (error) {
      console.error('创建社区身份失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  // 更新社区身份
  const updateProfileById = async (profileId, updateData) => {
    try {
      loading.value = true
      const response = await updateProfile(profileId, updateData)
      if (response.success) {
        // 更新本地状态
        const index = profiles.value.findIndex(p => p.id === profileId)
        if (index !== -1) {
          profiles.value[index] = { ...profiles.value[index], ...response.data }
        }
        return response.data
      } else {
        throw new Error(response.message || '更新社区身份失败')
      }
    } catch (error) {
      console.error('更新社区身份失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  // 删除社区身份
  const deleteProfileById = async (profileId) => {
    try {
      loading.value = true
      const response = await deleteProfile(profileId)
      if (response.success) {
        // 从本地状态移除
        profiles.value = profiles.value.filter(p => p.id !== profileId)
        
        // 如果删除的是当前选中的身份，切换到真实身份
        if (currentIdentity.value.type === 'community' && 
            currentIdentity.value.id === profileId) {
          currentIdentity.value = { type: 'real' }
        }
        
        return true
      } else {
        throw new Error(response.message || '删除社区身份失败')
      }
    } catch (error) {
      console.error('删除社区身份失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  // 设置默认身份
  const setProfileAsDefault = async (profileId) => {
    try {
      loading.value = true
      const response = await setDefaultProfile(profileId)
      if (response.success) {
        // 更新本地状态
        profiles.value.forEach(profile => {
          profile.isDefault = profile.id === profileId
        })
        return true
      } else {
        throw new Error(response.message || '设置默认身份失败')
      }
    } catch (error) {
      console.error('设置默认身份失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  // 检查昵称是否可用
  const validateNickname = async (nickname, excludeProfileId = null) => {
    try {
      const response = await apiValidateNickname(nickname, excludeProfileId)
      if (response.success) {
        return response.data // true表示可用，false表示已存在
      } else {
        return false
      }
    } catch (error) {
      console.error('检查昵称可用性失败:', error)
      return false
    }
  }
  
  // 获取身份统计信息
  const loadStats = async () => {
    try {
      const response = await getProfileStats()
      if (response.success) {
        stats.value = response.data || {}
      } else {
        console.error('获取统计信息失败:', response.message)
      }
    } catch (error) {
      console.error('获取统计信息异常:', error)
    }
  }
  
  // 设置当前身份
  const setCurrentIdentity = (identity) => {
    currentIdentity.value = { ...identity }
    
    // 持久化到 localStorage
    try {
      localStorage.setItem('community_current_identity', JSON.stringify(identity))
    } catch (error) {
      console.warn('保存当前身份到本地存储失败:', error)
    }
  }
  
  // 从本地存储恢复当前身份
  const restoreCurrentIdentity = () => {
    try {
      const saved = localStorage.getItem('community_current_identity')
      if (saved) {
        const identity = JSON.parse(saved)
        // 验证身份是否仍然有效
        if (identity.type === 'real') {
          currentIdentity.value = identity
        } else if (identity.type === 'community' && identity.id) {
          // 等待profiles加载后再验证
          const profile = profiles.value.find(p => p.id === identity.id && p.isActive)
          if (profile) {
            currentIdentity.value = identity
          } else {
            // 身份无效，使用默认身份
            useDefaultIdentity()
          }
        }
      } else {
        useDefaultIdentity()
      }
    } catch (error) {
      console.warn('恢复当前身份失败:', error)
      useDefaultIdentity()
    }
  }
  
  // 使用默认身份
  const useDefaultIdentity = () => {
    const defaultProf = defaultProfile.value
    if (defaultProf) {
      setCurrentIdentity({
        type: 'community',
        id: defaultProf.id
      })
    } else {
      setCurrentIdentity({ type: 'real' })
    }
  }
  
  // 根据ID获取身份信息
  const getProfileById = (profileId) => {
    return profiles.value.find(p => p.id === profileId)
  }
  
  // 获取当前身份的详细信息
  const getCurrentIdentityDetail = computed(() => {
    if (currentIdentity.value.type === 'real') {
      return {
        type: 'real',
        name: '真实身份',
        avatar: null,
        backgroundColor: '#409eff'
      }
    } else if (currentIdentity.value.type === 'community' && currentIdentity.value.id) {
      const profile = getProfileById(currentIdentity.value.id)
      return {
        type: 'community',
        id: profile?.id,
        name: profile?.communityNickname || '社区身份',
        avatar: profile?.communityAvatar,
        backgroundColor: profile?.backgroundColor || '#409eff',
        bio: profile?.bio,
        personalityTags: profile?.personalityTags
      }
    }
    return null
  })
  
  // 清空状态
  const clearStore = () => {
    profiles.value = []
    currentIdentity.value = { type: 'real' }
    stats.value = {}
    localStorage.removeItem('community_current_identity')
  }
  
  // 初始化store
  const initialize = async () => {
    await loadProfiles()
    restoreCurrentIdentity()
    await loadStats()
  }
  
  return {
    // 状态
    profiles,
    currentIdentity,
    loading,
    stats,
    
    // 计算属性
    defaultProfile,
    activeProfiles,
    profilesCount,
    getCurrentIdentityDetail,
    
    // 方法
    loadProfiles,
    createProfile: createNewProfile,
    updateProfile: updateProfileById,
    deleteProfile: deleteProfileById,
    setDefaultProfile: setProfileAsDefault,
    validateNickname,
    loadStats,
    setCurrentIdentity,
    restoreCurrentIdentity,
    useDefaultIdentity,
    getProfileById,
    clearStore,
    initialize
  }
})

// 用于外部访问的快捷方法
export const useCommunityIdentity = () => {
  const store = useCommunityIdentityStore()
  
  // 确保store已初始化
  if (store.profiles.length === 0 && !store.loading) {
    store.initialize()
  }
  
  return store
} 