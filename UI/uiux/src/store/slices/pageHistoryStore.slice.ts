import { PayloadAction, createSlice } from '@reduxjs/toolkit'

export interface PageHistoryStore {
  pageHistory: Array<{
    pageTitle?: string
    pathname?: string
  }>
}

const initialState: { value: PageHistoryStore } = {
  value: {
    pageHistory: [],
  },
}

const pageHistoryStoreSlice = createSlice({
  name: 'pageHistoryStore',
  initialState,
  reducers: {
    pageHistoryUpdate: (
      state,
      action: PayloadAction<{ pageTitle: string; pathname: string }>
    ) => {
      const { pageTitle, pathname } = action.payload
      const exists = state.value.pageHistory.some(
        page => page.pathname === pathname
      )
      if (!exists) {
        if (state.value.pageHistory.length >= 3) {
          state.value.pageHistory.pop()
        }
        state.value.pageHistory.unshift({ pageTitle, pathname })
      }
    },
    pageHistoryDelete: (state, action) => {
      const pathnameToDelete = action.payload
      state.value.pageHistory = state.value.pageHistory.filter(
        page => page.pathname !== pathnameToDelete
      )
    },
    storageUpdate: (state, action) => {
      state.value.pageHistory = action.payload
    },
  },
})

export const { pageHistoryUpdate, pageHistoryDelete, storageUpdate } =
  pageHistoryStoreSlice.actions

export const { reducer } = pageHistoryStoreSlice
