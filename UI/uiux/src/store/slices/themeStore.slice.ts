import { createSlice } from '@reduxjs/toolkit'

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
}

const initialState: { value: ThemeStore } = {
  value: {
    currentThemeTypeCode: 'theme-type-01',
  },
}

const themeStoreSlice = createSlice({
  name: 'themeStore',
  initialState,
  reducers: {
    setThemeTypeCode: (state, action) => {
      state.value.currentThemeTypeCode = action.payload
      document.documentElement.setAttribute('data-theme', action.payload)
    },
  },
})

export const { setThemeTypeCode } = themeStoreSlice.actions

export const { reducer } = themeStoreSlice
