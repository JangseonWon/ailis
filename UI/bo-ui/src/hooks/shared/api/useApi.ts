// import { useLoadingStore } from '@store/useLoadingStore'
// import useDialogAlertAndConfirm from '@/hooks/useDialogAlertAndConfirm'
import { HeaderParams } from '@/core/dto/shared/shared.dto'
import axios, {
  AxiosError,
  AxiosRequestConfig,
  AxiosResponse,
  CustomParamsSerializer,
  ParamEncoder,
} from 'axios'
import BigInt from 'json-bigint'
import { parse, stringify } from 'qs'
import { useMemo, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'

type ErrorMessage = {
  errCode: string
  errType: string
  message: string
}

const baseURL = import.meta.env.VITE_BO_GW_API_URL

const instance = axios.create({
  baseURL,

  headers: {
    'Content-Type': 'application/json',
  },
  paramsSerializer: {
    encode: parse as ParamEncoder,
    serialize: (params =>
      stringify(params, { arrayFormat: 'repeat' })) as CustomParamsSerializer,
  },
  transformResponse(data, headers) {
    if (
      headers['content-type'] &&
      headers['content-type'].includes('application/json')
    ) {
      // JSON 데이터만 파싱
      try {
        return BigInt().parse(data)
      } catch (error) {
        // JSON 파싱 실패 시 오류 처리
        console.error('JSON 파싱 오류:', error)
        return data
      }
    }
    // JSON이 아닌 경우 원본 데이터 반환
    return data
  },
  // transformRequest (response) {
  //   return BigInt().stringify(response);
  // },
})

instance.interceptors.request.use(async config => {
  // help to set cookies when cors
  config.withCredentials = true
  return config
})

const get = async (
  url: string,
  params?: any,
  headerParams?: HeaderParams,
  config?: AxiosRequestConfig
) =>
  instance.get(url, {
    params,
    ...config,
    headers: {
      ...config?.headers,
      ...headerParams,
    },
  })

const post = async (
  url: string,
  params?: any,
  headerParams?: HeaderParams,
  config?: AxiosRequestConfig
) =>
  instance.post(url, params, {
    ...config,
    headers: {
      ...config?.headers,
      ...headerParams,
    },
  })

const patch = async (
  url: string,
  params?: any,
  headerParams?: HeaderParams,
  config?: AxiosRequestConfig
) =>
  instance.patch(url, params, {
    ...config,
    headers: {
      ...config?.headers,
      ...headerParams,
    },
  })

const put = async (
  url: string,
  params?: any,
  headerParams?: HeaderParams,
  config?: AxiosRequestConfig
) =>
  instance.put(url, params, {
    ...config,
    headers: {
      ...config?.headers,
      ...headerParams,
    },
  })

const remove = async (
  url: string,
  params?: any,
  headerParams?: HeaderParams,
  config?: AxiosRequestConfig
) =>
  instance.delete(url, {
    params,
    ...config,
    headers: {
      ...config?.headers,
      ...headerParams,
    },
  })

export interface UseApiProps<T, D> {
  api: (params: T, headerParams?: HeaderParams) => Promise<AxiosResponse<D>>
  onSuccess?: (data: D, params?: T) => void
  onError?: (err: AxiosError<ErrorMessage>) => void
  onComplete?: () => void
}

/*
 * T: parameter type
 * D: response data type
 * */
const useApi = <T, D>({
  api,
  onSuccess,
  onError,
  onComplete,
}: UseApiProps<T, D>) => {
  const [data, setData] = useState<D>()
  const navigate = useNavigate()
  const location = useLocation()
  // const { setIsLoading } = useLoadingStore()

  // const { openDialogAlert } = useDialogAlertAndConfirm()

  const headerParams: HeaderParams = useMemo(
    () => ({
      pageUrl: location.pathname || '/',
    }),
    [location]
  )

  const callApi = (params: T) =>
    // setIsLoading(true)
    api(params, headerParams)
      .then((res: any) => {
        setData(res.data)
        console.log('then res.data: ', res.data)
        if (onSuccess) onSuccess(res.data, params)
        return res.data
      })
      .catch(err => {
        console.log('catch err: ', err)
        if (err.response?.status === 401) {
          navigate(
            `/login${
              ['/', '/login'].includes(location.pathname)
                ? ''
                : `?returnUrl=${location.pathname}`
            }`
          )
        } else if (err.response?.status === 403) {
          // openDialogAlert('해당 api를 접근하기 위한 권한이 없습니다.')
        }
        // api 에러시 alert 이건 api 호출시 처리
        if (onError) onError(err)
      })
      .finally(() => {
        console.log('finally')
        if (onComplete) onComplete()
        // setIsLoading(false)
      })

  return {
    callApi,
    data,
  }
}

export default useApi
export const api = { get, post, patch, put, remove }
