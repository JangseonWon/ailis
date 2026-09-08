import { create } from 'zustand'
import { persist, createJSONStorage } from 'zustand/middleware'

export interface PageHistoryItem {
  pageTitle?: string
  pathname?: string
}

interface PageHistoryStore {
  pageHistory: PageHistoryItem[]
  pageHistoryUpdate: (params: { pageTitle: string; pathname: string }) => void
  pageHistoryDelete: (pathname: string) => void
  storageUpdate: (pageHistory: PageHistoryItem[]) => void
}

export const usePageHistoryStore = create<PageHistoryStore>()(
  persist(
    (set, get) => ({
      pageHistory: [],

      pageHistoryUpdate: ({ pageTitle, pathname }) => {
        const currentHistory = get().pageHistory
        const exists = currentHistory.some(page => page.pathname === pathname)

        if (!exists) {
          const newHistory = [...currentHistory]
          if (newHistory.length >= 40) {
            newHistory.pop()
          }
          newHistory.unshift({ pageTitle, pathname })
          set({ pageHistory: newHistory })
        }
      },

      pageHistoryDelete: (pathname) => {
        const currentHistory = get().pageHistory
        const filteredHistory = currentHistory.filter(
          page => page.pathname !== pathname
        )
        set({ pageHistory: filteredHistory })
      },

      storageUpdate: (pageHistory) => {
        set({ pageHistory })
      },
    }),
    {
      name: 'page-history-storage',
      storage: createJSONStorage(() => localStorage),
    }
  )
)