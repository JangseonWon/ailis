import { create } from 'zustand'

import systemCodeService from '@/core/services/system/systemCode.service'
import { SystemCodeMap } from '@/core/dto/system/systemCode.dto'

interface SystemCodeState {
  systemCodes: SystemCodeMap
  loadedSystemCds: string[]
  getSystemCodes: (upCds: string[]) => Promise<void>
  isLoaded: (upCd: string) => boolean
  getSystemCodeName: (cateCd: string, cd?: string) => string
  makeCodeOptions: (cateCd: string) => { label: string; value: string }[]
}

const useSystemCodeStore = create<SystemCodeState>((set, get) => ({
  systemCodes: {} as SystemCodeMap,
  loadedSystemCds: [],

  getSystemCodes: async (upCds: string[]) => {
    const { loadedSystemCds } = get()
    const sysCdsToLoad = upCds.filter(cd => !loadedSystemCds.includes(cd))

    if (sysCdsToLoad.length === 0) {
      console.log('All system codes already loaded.')
      return
    }

    try {
      const response = await systemCodeService.getSystemCodes(sysCdsToLoad)
      const newSystemCodes = response.data

      // 실제로 응답받은 코드 그룹만 추출
      const actuallyLoadedCds = Object.keys(newSystemCodes)

      set(state => ({
        systemCodes: { ...state.systemCodes, ...newSystemCodes },
        loadedSystemCds: [...state.loadedSystemCds, ...actuallyLoadedCds],
      }))
    } catch (error) {
      console.error('Failed to fetch system codes:', error)
    }
  },

  isLoaded: (upCd: string) => {
    return get().loadedSystemCds.includes(upCd)
  },

  // 시스템코드명 조회 헬퍼 함수
  getSystemCodeName: (cateCd: string, cd?: string) => {
    if (!cd) return ''
    const { systemCodes } = get()
    const codes = systemCodes[cateCd] || []
    const found = codes.find(code => code.cd === cd)
    return found?.cdNm || cd
  },

  // 시스템코드를 PrimeReact Dropdown 옵션 형태로 변환
  makeCodeOptions: (cateCd: string) => {
    const { systemCodes } = get()
    const codes = systemCodes[cateCd] || []
    return codes.map(code => ({
      label: code.cdNm,
      value: code.cd,
    }))
  },
}))

export default useSystemCodeStore
