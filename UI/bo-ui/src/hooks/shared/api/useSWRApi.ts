import { HeaderParams } from '@/core/dto/shared/shared.dto'
import { AxiosError, AxiosResponse } from 'axios'
import useSWR, { SWRConfiguration } from 'swr'
import { useMemo } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'

type ErrorMessage = {
  errCode: string
  errType: string
  message: string
}

export interface UseSWRApiProps<T, D> {
  key: string | null
  api: (params: T, headerParams?: HeaderParams) => Promise<AxiosResponse<D>>
  params?: T
  config?: SWRConfiguration<D, AxiosError<ErrorMessage>>
  onSuccess?: (data: D) => void
  onError?: (err: AxiosError<ErrorMessage>) => void
}

/**
 * SWR을 useApi 처럼 비슷하게 사용하기 위한 Hooks
 * Header도 기존 useApi와 동일하게 보내줌
 *
 *   사용 예시:
 *   const { data, error, isLoading, mutate } = useSWRApi({
 *     key: '/api/users',
 *     api: systemService.getUserList,
 *     params: {
 *       search: 'john',
 *       page: 0,
 *       size: 20
 *     },
 *   })
 *
 * @param key
 * @param api
 * @param params
 * @param config
 * @param onSuccess
 * @param onError
 *
 * @returns
 * */

const useSWRApi = <T, D>({
  key,
  api,
  params,
  config,
  onSuccess,
  onError,
}: UseSWRApiProps<T, D>) => {
  const navigate = useNavigate()
  const location = useLocation()

  const headerParams: HeaderParams = useMemo(
    () => ({
      pageUrl: location.pathname || '/',
    }),
    [location]
  )

  const fetcher = async () => {
    try {
      const response = await api(params as T, headerParams)
      const data = response.data
      if (onSuccess) onSuccess(data)
      return data
    } catch (err) {
      const error = err as AxiosError<ErrorMessage>
      console.error('SWR fetch error: ', error)

      if (error.response?.status === 401) {
        navigate(
          `/login${
            ['/', '/login'].includes(location.pathname)
              ? ''
              : `?returnUrl=${location.pathname}`
          }`
        )
      } else if (error.response?.status === 403) {
        // 권한 없음 처리 (필요시 alert 처리 추가)
      }

      if (onError) onError(error)
      throw error
    }
  }

  const swrResult = useSWR<D, AxiosError<ErrorMessage>>(
    key,
    key ? fetcher : null,
    config
  )

  return {
    ...swrResult,
    data: swrResult.data,
    error: swrResult.error,
    isLoading: swrResult.isLoading,
    mutate: swrResult.mutate,
  }
}

export default useSWRApi
