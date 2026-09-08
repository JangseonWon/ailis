import { create } from 'zustand'

export interface AiMessage {
  role: 'user' | 'assistant'
  content: string
}

interface AiAssistantStore {
  isOpen: boolean
  messages: AiMessage[]
  isLoading: boolean
  open: () => void
  close: () => void
  toggle: () => void
  addMessage: (message: AiMessage) => void
  setLoading: (loading: boolean) => void
  clearMessages: () => void
}

export const useAiAssistantStore = create<AiAssistantStore>((set) => ({
  isOpen: false,
  messages: [],
  isLoading: false,
  open: () => set({ isOpen: true }),
  close: () => set({ isOpen: false }),
  toggle: () => set((state) => ({ isOpen: !state.isOpen })),
  addMessage: (message) =>
    set((state) => ({ messages: [...state.messages, message] })),
  setLoading: (loading) => set({ isLoading: loading }),
  clearMessages: () => set({ messages: [] }),
}))
