import { BusinessCodeSearchParam } from '@/core/dto/system/businessCode.dto'
import businessCodeService from '@/core/services/system/businessCode.service'
import useSWRApi from '@hooks/shared/api/useSWRApi'
import { useBusinessCodeDetailStore } from '@store/useBusinessCodeDetailStore'
import { useCallback, useEffect } from 'react'

/**
 * BusinessCode를 자동으로 로드하고 관리하는 커스텀 훅
 * - useSWR을 사용하여 데이터 캐싱 및 자동 갱신
 * - 30분 주기로 데이터 재조회
 * - store에 전체 BusinessCode 데이터 저장
 *
 * @example
 * const { businessCodes, isLoading, selectCode } = useBusinessCode()
 *
 * // 코드 선택 (cateCd만 store에 저장, confVal은 필요 시 조회)
 * selectCode('TEST_CODE')
 */
export const useBusinessCode = (searchParams?: BusinessCodeSearchParam) => {
  const { allBusinessCodes, setAllBusinessCodes, selectBusinessCode } =
    useBusinessCodeDetailStore()

  // useSWR로 BusinessCode 데이터 자동 로드
  // dedupingInterval을 사용하여 30분간 중복 요청 방지
  const { data, error, isLoading, mutate } = useSWRApi({
    key: '/api/base/business-codes-list',
    api: businessCodeService.getBusinessCodesList,
    params: {
      useYn: true,
      ...searchParams,
    },
    config: {
      revalidateOnFocus: false, // 포커스 시 재검증 비활성화
      revalidateOnReconnect: false, // 재연결 시 재검증 비활성화
      dedupingInterval: 30 * 60 * 1000, // 30분간 중복 요청 방지
    },
  })

  // API 응답 데이터를 store에 저장
  useEffect(() => {
    if (data) {
      setAllBusinessCodes(data)
    }
  }, [data, setAllBusinessCodes, isLoading, error, allBusinessCodes])

  /**
   * 선택한 코드의 cateCd를 store에 저장
   * confVal은 allBusinessCodes에서 자동으로 조회됨
   * @param cateCd - 선택할 분류코드
   */
  const selectCode = useCallback(
    (cateCd: string | null) => {
      selectBusinessCode(cateCd)
    },
    [selectBusinessCode]
  )

  /**
   * 특정 cateCd의 BusinessCode 데이터 조회
   * @param cateCd - 조회할 분류코드
   */
  const getBusinessCode = useCallback(
    (cateCd: string) => {
      return allBusinessCodes.find(code => code.cateCd === cateCd) || null
    },
    [allBusinessCodes]
  )

  /**
   * 캐시를 무효화하고 데이터 재조회
   */
  const refresh = useCallback(() => {
    mutate()
  }, [mutate])

  return {
    businessCodes: allBusinessCodes,
    isLoading,
    error,
    mutate,
    selectCode,
    getBusinessCode,
    refresh,
  }
}
