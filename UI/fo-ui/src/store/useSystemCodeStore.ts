import type { SystemCodeMap } from '@/core/dto/systemCode.dto'
import systemCodeService from '@/core/services/systemCode.service'
import { create } from 'zustand'

interface SystemCodeState {
  systemCodes: SystemCodeMap
  loadedCds: string[]
  loadingCds: string[]
  getSystemCodes: (cateCds: string[]) => Promise<void>
  getSystemCodeName: (cateCd: string, cd?: string) => string
  makeCodeOptions: (cateCd: string) => { label: string; value: string }[]
}

const useSystemCodeStore = create<SystemCodeState>((set, get) => ({
  systemCodes: {},
  loadedCds: [],
  loadingCds: [],

  getSystemCodes: async (cateCds: string[]) => {
    const { loadedCds, loadingCds } = get()

    const toLoad = cateCds.filter(
      (cd) =>
        !loadedCds.includes(cd) &&
        !loadingCds.includes(cd)
    )

    if (toLoad.length === 0) return

    set((state) => ({ loadingCds: [...state.loadingCds, ...toLoad] }))

    try {
      const res = await systemCodeService.getSystemCodesByCates(toLoad)
      const newCodes = res.data

      set((state) => ({
        systemCodes: { ...state.systemCodes, ...newCodes },
        loadedCds: Array.from(
          new Set([...state.loadedCds, ...Object.keys(newCodes)])
        ),
        loadingCds: state.loadingCds.filter((cd) => !toLoad.includes(cd)),
      }))
    } catch {
      set((state) => ({
        loadingCds: state.loadingCds.filter((cd) => !toLoad.includes(cd)),
      }))
    }
  },

  getSystemCodeName: (cateCd: string, cd?: string) => {
    if (!cd) return ''
    const codes = get().systemCodes[cateCd] || []
    return codes.find((c) => c.cd === cd)?.cdNm || cd
  },

  makeCodeOptions: (cateCd: string) => {
    const codes = get().systemCodes[cateCd] || []
    return codes.map((c) => ({ label: c.cdNm, value: c.cd }))
  },
}))

export default useSystemCodeStore
