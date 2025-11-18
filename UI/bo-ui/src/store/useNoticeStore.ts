import commonService from '@/core/services/shared/common.service'
import { useAuthUserStore } from '@store/useAuthUserStore'
import { create } from 'zustand'

interface NoticeStore {
  unreadCount: number
  fetchUnreadCount: () => Promise<void>
  resetUnreadCount: () => void
}

export const useNoticeStore = create<NoticeStore>(set => ({
  unreadCount: 0,

  fetchUnreadCount: async () => {
    const { authEmployee } = useAuthUserStore.getState()
    if (!authEmployee?.adminId) {
      set({ unreadCount: 0 })
      return
    }
    try {
      const response = await commonService.getUnreadCount()
      set({ unreadCount: response.data })
    } catch (error) {
      console.error('Failed to fetch unread count:', error)
      set({ unreadCount: 0 })
    }
  },

  resetUnreadCount: () => set({ unreadCount: 0 }),
}))
