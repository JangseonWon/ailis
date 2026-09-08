import { create } from 'zustand'
import { createJSONStorage, persist } from 'zustand/middleware'

interface AuthUser {
  userId: string
  custCd: string
  custNm: string
  loginNm: string
  frgnAcctYn: boolean
  natnCd: string
  useLangCd: string
  crcyCd: string
  spcmPickupMethodCd: string
  reqPossTstLimitYn: boolean
  excelReqProcCd: string
}

interface AuthStore {
  user: AuthUser | null
  isLogin: boolean
  setUser: (user: AuthUser) => void
  clearUser: () => void
}

export const useAuthStore = create<AuthStore>()(
  persist(
    (set) => ({
      user: null,
      isLogin: false,
      setUser: (user) => set({ user, isLogin: true }),
      clearUser: () => set({ user: null, isLogin: false }),
    }),
    { name: 'fo-auth', storage: createJSONStorage(() => sessionStorage) },
  ),
)
