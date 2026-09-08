import customerService from '@/core/services/customer/customer.service'
import departmentService from '@/core/services/system/department.service'
import userService from '@/core/services/system/user.service'
import useApi from '@hooks/shared/api/useApi'
import { useCallback, useEffect, useState } from 'react'

/**
 * 기준정보 옵션 타입
 * - label: 표시할 텍스트
 * - value: 실제 값
 */
interface ReferenceOption {
  label: string
  value: string
}

/**
 * 기준정보 데이터 캐시
 * - 각 타입별로 한 번만 로드하여 캐싱
 */
interface ReferenceDataCache {
  BSDT_SI_US?: ReferenceOption[] // 사용자
  BSDT_SI_DT?: ReferenceOption[] // 부서
  BSDT_SI_CS?: ReferenceOption[] // 고객
}

/**
 * 기준정보(BSDT_SI_*) 데이터를 관리하는 커스텀 훅
 *
 * @description
 * - 사용자(BSDT_SI_US), 부서(BSDT_SI_DT), 고객(BSDT_SI_CS) 데이터를 API에서 가져와 옵션 형태로 제공
 * - 한 번 로드한 데이터는 캐싱하여 재사용
 * - makeReferenceOptions(type) 함수로 특정 타입의 옵션 반환
 *
 * @example
 * const { makeReferenceOptions, loadReferenceData } = useReferenceData()
 *
 * // 필요한 타입들 사전 로드
 * useEffect(() => {
 *   loadReferenceData(['BSDT_SI_US', 'BSDT_SI_DT'])
 * }, [])
 *
 * // 옵션 사용
 * const userOptions = makeReferenceOptions('BSDT_SI_US')
 * // [{ label: '홍길동', value: 'USER001' }, ...]
 */
export const useReferenceData = () => {
  const [cache, setCache] = useState<ReferenceDataCache>({})
  const [loading, setLoading] = useState<Record<string, boolean>>({})

  /**
   * 사용자 목록 조회 API
   */
  const { callApi: fetchUsers } = useApi({
    api: userService.searchUsers,
    onSuccess: response => {
      const users = response || []
      const options: ReferenceOption[] = users.map(user => ({
        label: `${user.userNm} (${user.userId})`,
        value: user.userId,
      }))
      setCache(prev => ({ ...prev, BSDT_SI_US: options }))
      setLoading(prev => ({ ...prev, BSDT_SI_US: false }))
    },
    onError: error => {
      console.error('사용자 목록 조회 실패:', error)
      setCache(prev => ({ ...prev, BSDT_SI_US: [] }))
      setLoading(prev => ({ ...prev, BSDT_SI_US: false }))
    },
  })

  /**
   * 부서 목록 조회 API
   */
  const { callApi: fetchDepartments } = useApi({
    api: departmentService.searchDepartments,
    onSuccess: response => {
      const departments = response || []
      const options: ReferenceOption[] = departments.map(dept => ({
        label: dept.deptNm,
        value: dept.deptCd,
      }))
      setCache(prev => ({ ...prev, BSDT_SI_DT: options }))
      setLoading(prev => ({ ...prev, BSDT_SI_DT: false }))
    },
    onError: error => {
      console.error('부서 목록 조회 실패:', error)
      setCache(prev => ({ ...prev, BSDT_SI_DT: [] }))
      setLoading(prev => ({ ...prev, BSDT_SI_DT: false }))
    },
  })

  /**
   * 고객 목록 조회 API
   */
  const { callApi: fetchCustomers } = useApi({
    api: customerService.getCustCdNmAutoCompleteList,
    onSuccess: response => {
      const customers = response || []
      const options: ReferenceOption[] = customers.map(cust => ({
        label: `${cust.custNm} (${cust.custCd})`,
        value: cust.custCd || '',
      }))
      setCache(prev => ({ ...prev, BSDT_SI_CS: options }))
      setLoading(prev => ({ ...prev, BSDT_SI_CS: false }))
    },
    onError: error => {
      console.error('고객 목록 조회 실패:', error)
      setCache(prev => ({ ...prev, BSDT_SI_CS: [] }))
      setLoading(prev => ({ ...prev, BSDT_SI_CS: false }))
    },
  })

  /**
   * 특정 타입의 기준정보 데이터 로드
   */
  const loadReferenceDataByType = useCallback(
    async (type: string): Promise<void> => {
      // 이미 로드 중이거나 캐시에 있으면 스킵
      if (loading[type] || cache[type as keyof ReferenceDataCache]) {
        return
      }

      setLoading(prev => ({ ...prev, [type]: true }))

      switch (type) {
        case 'BSDT_SI_US':
          await fetchUsers({})
          break
        case 'BSDT_SI_DT':
          await fetchDepartments({})
          break
        case 'BSDT_SI_CS':
          await fetchCustomers({})
          break
        default:
          console.warn(`알 수 없는 기준정보 타입: ${type}`)
          setLoading(prev => ({ ...prev, [type]: false }))
      }
    },
    [cache, loading, fetchUsers, fetchDepartments, fetchCustomers]
  )

  /**
   * 여러 타입의 기준정보 데이터를 한 번에 로드
   * @param types - 로드할 타입 배열 (예: ['BSDT_SI_US', 'BSDT_SI_DT'])
   */
  const loadReferenceData = useCallback(
    async (types: string[]): Promise<void> => {
      const loadPromises = types.map(type => loadReferenceDataByType(type))
      await Promise.all(loadPromises)
    },
    [loadReferenceDataByType]
  )

  /**
   * 특정 타입의 옵션 반환
   * - 캐시에 없으면 빈 배열 반환
   * @param type - 기준정보 타입 (BSDT_SI_US, BSDT_SI_DT, BSDT_SI_CS)
   * @returns 옵션 배열
   */
  const makeReferenceOptions = useCallback(
    (type: string): ReferenceOption[] => {
      return cache[type as keyof ReferenceDataCache] || []
    },
    [cache]
  )

  /**
   * 캐시 초기화
   */
  const clearCache = useCallback(() => {
    setCache({})
    setLoading({})
  }, [])

  return {
    /**
     * 기준정보 옵션 생성 함수
     * @param type - BSDT_SI_US | BSDT_SI_DT | BSDT_SI_CS
     */
    makeReferenceOptions,

    /**
     * 기준정보 데이터 로드 함수
     * @param types - 로드할 타입 배열
     */
    loadReferenceData,

    /**
     * 로딩 상태
     */
    loading,

    /**
     * 캐시 초기화
     */
    clearCache,
  }
}
