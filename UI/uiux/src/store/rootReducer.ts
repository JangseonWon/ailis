import { combineReducers } from '@reduxjs/toolkit'
import { reducer as globalStoreReducer } from '@store/slices/globalStore.slice'
import { reducer as pageHistoryStoreReducer } from '@store/slices/pageHistoryStore.slice'
import { reducer as tempDataStoreReducer } from '@store/slices/tempDataStore.slice'
import { reducer as themeStoreReducer } from '@store/slices/themeStore.slice'

const rootReducer = combineReducers({
  globalStore: globalStoreReducer,
  tempDataStore: tempDataStoreReducer,
  pageHistoryStore: pageHistoryStoreReducer,
  themeStore: themeStoreReducer,
})

export type ReducerType = ReturnType<typeof rootReducer>
export default rootReducer
