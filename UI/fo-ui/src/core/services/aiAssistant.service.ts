import { api } from '@/hooks/shared/api/useApi'
import type { AxiosResponse } from 'axios'
import type { AiMessage } from '@/store/useAiAssistantStore'

export interface AiChatRequest {
  message: string
  history: AiMessage[]
  userContext?: Record<string, unknown>
}

export interface AiChatResponse {
  answer: string
}

const aiAssistantService = {
  chat: (params: AiChatRequest): Promise<AxiosResponse<AiChatResponse>> =>
    api.post('/api/ai/chat', params),
}

export default aiAssistantService
