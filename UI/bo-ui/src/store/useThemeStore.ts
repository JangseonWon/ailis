import { create } from 'zustand'
import { createJSONStorage, persist } from 'zustand/middleware'

export type ThemeTypeCode =
  | 'theme-type-01'
  | 'theme-type-02'
  | 'theme-type-03'
  | 'theme-type-04'
  | 'theme-type-05'
  | 'theme-type-06'
  | 'theme-type-07'
  | 'theme-type-08'
  | 'theme-type-09'
  | 'theme-type-10'
  | 'theme-type-11'
  | 'theme-type-12'
  | 'theme-type-13'
  | 'theme-type-14'
  | 'theme-type-15'

interface ThemeStore {
  currentThemeTypeCode: ThemeTypeCode
  setThemeTypeCode: (themeCode: ThemeTypeCode) => void
  initThemeTypeCode: () => void
}

export const useThemeStore = create(
  persist<ThemeStore>(
    (set, get) => ({
      currentThemeTypeCode: 'theme-type-01',

      setThemeTypeCode: themeCode => {
        document.documentElement.setAttribute('data-theme', themeCode)
        set({ currentThemeTypeCode: themeCode })
      },
      initThemeTypeCode: () => {
        // localStorage에 없으면 초기값으로 저장
        if (!localStorage.getItem('theme-storage')) {
          set({ currentThemeTypeCode: 'theme-type-01' })
        } else {
          console.log('localStorage 있음, skip')
        }
      },
    }),
    {
      name: 'theme-storage',
      storage: createJSONStorage(() => localStorage),
    }
  )
)
