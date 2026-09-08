import { create } from 'zustand'
import { createJSONStorage, persist } from 'zustand/middleware'

export interface PageDraftEnvelope<T = unknown> {
  version: number
  updatedAt: number
  data: T
}

interface PageDraftStore {
  drafts: Record<string, PageDraftEnvelope>
  saveDraft: <T>(key: string, draft: PageDraftEnvelope<T>) => void
  loadDraft: <T>(key: string) => PageDraftEnvelope<T> | null
  clearDraft: (key: string) => void
  clearAllDrafts: () => void
}

export const usePageDraftStore = create<PageDraftStore>()(
  persist(
    (set, get) => ({
      drafts: {},

      saveDraft: (key, draft) => {
        set(state => ({
          drafts: {
            ...state.drafts,
            [key]: draft,
          },
        }))
      },

      loadDraft: (key) => {
        const draft = get().drafts[key]
        return (draft ?? null) as PageDraftEnvelope<any> | null
      },

      clearDraft: (key) => {
        set(state => {
          const nextDrafts = { ...state.drafts }
          delete nextDrafts[key]
          return { drafts: nextDrafts }
        })
      },

      clearAllDrafts: () => {
        set({ drafts: {} })
      },
    }),
    {
      name: 'page-draft-storage',
      storage: createJSONStorage(() => sessionStorage),
    }
  )
)
