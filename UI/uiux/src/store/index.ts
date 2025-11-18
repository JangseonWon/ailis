import { Action, ThunkDispatch, configureStore } from '@reduxjs/toolkit'
import { persistReducer, persistStore } from 'redux-persist'
import storage from 'redux-persist/lib/storage'

// import storageSession from 'redux-persist/lib/storage/session' // sessionStorage 사용
import rootReducer, { ReducerType } from './rootReducer'

const persistConfig = {
  key: 'root', // This is the storage key. You can change it to something more specific to your app.
  storage,
  blacklist: ['globalStore', 'groupCodes', 'tempDataStore'],
}

const persistedReducer = persistReducer(persistConfig, rootReducer)

const store = configureStore({
  reducer: persistedReducer,
  middleware: getDefaultMiddleware =>
    getDefaultMiddleware({
      serializableCheck: false,
      thunk: true,
    }),
})

store.subscribe(() => {
  const state = store.getState()
  localStorage.setItem(
    'pageHistory',
    JSON.stringify(state.pageHistoryStore.value.pageHistory)
  )
  localStorage.setItem(
    'currentThemeTypeCode',
    JSON.stringify(state.themeStore.value.currentThemeTypeCode)
  )
})

export type AppThunkDispatch = ThunkDispatch<ReducerType, any, Action<string>>
export type AppDispatch = typeof store.dispatch
export default store
export const persistor = persistStore(store)
