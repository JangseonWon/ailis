import axios, { type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { handleSessionExpired } from '@/utils/sessionExpired'
import type { HeaderParams } from '@/core/dto/shared.dto'

const instance = axios.create({
  baseURL: import.meta.env.VITE_FO_GW_API_URL,
  headers: { 'Content-Type': 'application/json' },
  paramsSerializer: {
    serialize: (params) => {
      const searchParams = new URLSearchParams()
      Object.entries(params).forEach(([key, value]) => {
        if (Array.isArray(value)) {
          value.forEach((v) => searchParams.append(key, String(v)))
        } else if (value !== undefined && value !== null) {
          searchParams.append(key, String(value))
        }
      })
      return searchParams.toString()
    },
  },
})

instance.interceptors.request.use(async (config) => {
  config.withCredentials = true
  return config
})

instance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      handleSessionExpired()
    }
    return Promise.reject(error)
  },
)

const get = (url: string, params?: any, headerParams?: HeaderParams, config?: AxiosRequestConfig) =>
  instance.get(url, { params, ...config, headers: { ...config?.headers, ...headerParams } })

const post = (
  url: string,
  params?: any,
  headerParams?: HeaderParams,
  config?: AxiosRequestConfig,
) => instance.post(url, params, { ...config, headers: { ...config?.headers, ...headerParams } })

const patch = (
  url: string,
  params?: any,
  headerParams?: HeaderParams,
  config?: AxiosRequestConfig,
) => instance.patch(url, params, { ...config, headers: { ...config?.headers, ...headerParams } })

const put = (url: string, params?: any, headerParams?: HeaderParams, config?: AxiosRequestConfig) =>
  instance.put(url, params, { ...config, headers: { ...config?.headers, ...headerParams } })

const remove = (
  url: string,
  params?: any,
  headerParams?: HeaderParams,
  config?: AxiosRequestConfig,
) => instance.delete(url, { params, ...config, headers: { ...config?.headers, ...headerParams } })

export const api = { get, post, patch, put, remove }

export interface UseApiProps<T, D> {
  api: (params: T) => Promise<AxiosResponse<D>>
  onSuccess?: (data: D, params?: T) => void
  onError?: (err: unknown) => void
  onComplete?: () => void
}

export const useApi = <T, D>({ api: apiFn, onSuccess, onError, onComplete }: UseApiProps<T, D>) => {
  const callApi = (params: T) =>
    apiFn(params)
      .then((res: AxiosResponse<D>) => {
        onSuccess?.(res.data, params)
        return res.data
      })
      .catch((err: unknown) => {
        onError?.(err)
      })
      .finally(() => {
        onComplete?.()
      })
  return { callApi }
}
