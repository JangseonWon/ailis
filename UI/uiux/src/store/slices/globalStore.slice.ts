import { DialogType } from '@enums/common.enums'
import { OpenDialogParams } from '@hooks/useDialog'
import { createSlice } from '@reduxjs/toolkit'
import { ReducerType } from '@store/rootReducer'

export type ViewModeKind = 'detail' | 'create' | 'modify'
export type DialogActions = { [actionName: string]: (params?: any) => any }
export type DialogData = { [dataName: string]: any }
export type DialogKind = 'detail' | 'create' | 'modify'

export interface GlobalStore {
  isLnbExtend: boolean
  isLoading: boolean
  dialogs: {
    [key in DialogType]: {
      show: boolean
      dialogKind?: DialogKind
      actions: DialogActions
      data: DialogData
    }
  }
}

export interface PageViewModeProps {
  updatePageViewMode: (newMode: ViewModeKind) => void
}

const initialDialogState = {
  show: false,
  dialogKind: undefined,
  actions: {},
  data: {},
}

const initialState: { value: GlobalStore } = {
  value: {
    isLnbExtend: true,
    isLoading: false,
    dialogs: Object.fromEntries(
      Object.values(DialogType).map(type => [type, initialDialogState])
    ) as GlobalStore['dialogs'],
  },
}

const globalStoreSlice = createSlice({
  name: 'globalStore',
  initialState,
  reducers: {
    toggleLnb: state => {
      state.value.isLnbExtend = !state.value.isLnbExtend
    },
    toggleLoading: state => {
      state.value.isLoading = !state.value.isLoading
    },
    toggleDialog: (
      state,
      action: {
        payload: { dialogType: DialogType } & OpenDialogParams
      }
    ) => {
      // hide
      if (state.value.dialogs[action.payload.dialogType].show) {
        state.value.dialogs[action.payload.dialogType] = initialDialogState
      }
      // show
      else {
        state.value.dialogs[action.payload.dialogType] = {
          show: true,
          dialogKind: action.payload.dialogKind,
          actions: action.payload.actions || {},
          data: action.payload.data || {},
        }
      }
    },
  },
})

export const getDialogKind = (state: ReducerType, dialogType: DialogType) =>
  state.globalStore.value.dialogs[dialogType].dialogKind

export const getDialogData = (state: ReducerType, dialogType: DialogType) =>
  state.globalStore.value.dialogs[dialogType].data

export const { toggleLnb, toggleLoading, toggleDialog } =
  globalStoreSlice.actions

export const { reducer } = globalStoreSlice
