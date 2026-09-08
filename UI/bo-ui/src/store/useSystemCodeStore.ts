import { SystemCodeMap } from '@/core/dto/system/systemCode.dto'
import systemCodeService from '@/core/services/system/systemCode.service'
import { create } from 'zustand'

interface SystemCodeState {
  systemCodes: SystemCodeMap
  loadedSystemCds: string[]
  loadingSystemCds: string[]
  getSystemCodes: (upCds: string[]) => Promise<void>
  isLoaded: (upCd: string) => boolean
  getSystemCodeName: (cateCd: string, cd?: string) => string
  makeCodeOptions: (cateCd: string) => { label: string; value: string }[]
}

const useSystemCodeStore = create<SystemCodeState>((set, get) => ({
  systemCodes: {} as SystemCodeMap,
  loadedSystemCds: [],
  loadingSystemCds: [],

  getSystemCodes: async (upCds: string[]) => {
    const { loadedSystemCds, loadingSystemCds } = get()

    const sysCdsToLoad = upCds.filter(
      cd =>
        !loadedSystemCds.includes(cd) &&
        !loadingSystemCds.includes(cd)
    )

    if (sysCdsToLoad.length === 0) {
      return
    }

    set(state => ({
      loadingSystemCds: [...state.loadingSystemCds, ...sysCdsToLoad],
    }))

    try {
      const response = await systemCodeService.getSystemCodes(sysCdsToLoad)
      const newSystemCodes = response.data

      const actuallyLoadedCds = Object.keys(newSystemCodes)
      const missingCds = sysCdsToLoad.filter(
        cd => !actuallyLoadedCds.includes(cd)
      )

      let retrySystemCodes = {} as SystemCodeMap
      let retryLoadedCds: string[] = []

      if (missingCds.length > 0) {
        try {
          const retryResponse =
            await systemCodeService.getSystemCodes(missingCds)
          retrySystemCodes = retryResponse.data || ({} as SystemCodeMap)
          retryLoadedCds = Object.keys(retrySystemCodes)
        } catch {
          // 재시도 실패 시 다음 마운트 때 재시도 가능하도록 차단하지 않음
        }
      }

      const finalLoadedCds = [...actuallyLoadedCds, ...retryLoadedCds]

      set(state => ({
        systemCodes: {
          ...state.systemCodes,
          ...newSystemCodes,
          ...retrySystemCodes,
        },
        loadedSystemCds: Array.from(
          new Set([...state.loadedSystemCds, ...finalLoadedCds])
        ),
        loadingSystemCds: state.loadingSystemCds.filter(
          cd => !sysCdsToLoad.includes(cd)
        ),
      }))
    } catch (error) {
      console.error('Failed to fetch system codes:', error)
      set(state => ({
        loadingSystemCds: state.loadingSystemCds.filter(
          cd => !sysCdsToLoad.includes(cd)
        ),
      }))
    }
  },

  isLoaded: (upCd: string) => {
    return get().loadedSystemCds.includes(upCd)
  },

  getSystemCodeName: (cateCd: string, cd?: string) => {
    if (!cd) return ''
    const { systemCodes } = get()
    const codes = systemCodes[cateCd] || []
    const found = codes.find(code => code.cd === cd)
    return found?.cdNm || cd
  },

  makeCodeOptions: (cateCd: string) => {
    const { systemCodes } = get()
    const codes = systemCodes[cateCd] || []
    return codes
      .filter(code => code.useYn === true)
      .map(code => ({
        label: code.cdNm,
        value: code.cd,
      }))
  },
}))

export default useSystemCodeStore
