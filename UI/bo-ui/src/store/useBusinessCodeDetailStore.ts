import {
  BusinessCodeResponse,
  BzStndConfType,
} from '@/core/dto/system/businessCode.dto'
import { create } from 'zustand'

/**
 * BusinessCode Store
 * - useBusinessCode 훅과 함께 사용되는 전역 캐시 스토어
 * - 데이터 페칭은 useBusinessCode(SWR)가 담당
 * - Store는 데이터 저장 및 선택 상태 관리만 담당
 */
interface BusinessCodeStore {
  // 전체 BusinessCode 데이터 (useBusinessCode가 자동으로 채움)
  allBusinessCodes: BusinessCodeResponse[]

  // 선택된 분류코드
  selectedBzDivCd: string | null

  // 마지막 fetch 시간 (30분 주기 갱신용, useBusinessCode가 참조)
  lastFetchTime: number | null

  // Actions
  setAllBusinessCodes: (codes: BusinessCodeResponse[]) => void
  selectBusinessCode: (bzDivCd: string | null) => void
  clearBusinessCode: () => void
  invalidateCache: () => void  // 캐시 무효화 (lastFetchTime을 null로)

  // Selectors
  getSelectedCodeData: () => BusinessCodeResponse | null
  getSelectedConfVal: () => BzStndConfType[]
}

export const useBusinessCodeStore = create<BusinessCodeStore>((set, get) => ({
  allBusinessCodes: [],
  selectedBzDivCd: null,
  lastFetchTime: null,

  setAllBusinessCodes: codes =>
    set({
      allBusinessCodes: codes,
      lastFetchTime: Date.now(),
    }),

  selectBusinessCode: bzDivCd =>
    set({
      selectedBzDivCd: bzDivCd,
    }),

  clearBusinessCode: () =>
    set({
      allBusinessCodes: [],
      selectedBzDivCd: null,
      lastFetchTime: null,
    }),

  // 캐시 무효화 (useBusinessCode가 다시 fetch하도록)
  invalidateCache: () =>
    set({
      lastFetchTime: null,
    }),

  getSelectedCodeData: () => {
    const { allBusinessCodes, selectedBzDivCd } = get()
    if (!selectedBzDivCd) return null
    return (
      allBusinessCodes.find(code => code.cateCd === selectedBzDivCd) || null
    )
  },

  getSelectedConfVal: () => {
    const { allBusinessCodes, selectedBzDivCd } = get()
    if (!selectedBzDivCd) return []
    const selected = allBusinessCodes.find(
      code => code.cateCd === selectedBzDivCd
    )
    return selected?.confVal || []
  },
}))

// 하위 호환성을 위한 alias
export const useBusinessCodeDetailStore = useBusinessCodeStore
