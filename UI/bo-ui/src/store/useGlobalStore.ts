import { DialogType } from '@enums/shared/common.enums'
import { OpenDialogParams } from '@hooks/shared/useDialog'
import { create } from 'zustand'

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

export const useGlobalStore = create<
  GlobalStore & {
    toggleLnb: () => void
    toggleLoading: () => void
    openDialog: (
      params: { dialogType: DialogType } & OpenDialogParams
    ) => void
    closeDialog: (dialogType: DialogType) => void
    closeAllDialogs: () => void
    getDialogKind: (dialogType: DialogType) => DialogKind | undefined
    getDialogData: (dialogType: DialogType) => DialogData
  }
>((set, get) => ({
  isLnbExtend: true,
  isLoading: false,
  dialogs: Object.fromEntries(
    Object.values(DialogType).map(type => [type, { ...initialDialogState }])
  ) as GlobalStore['dialogs'],

  toggleLnb: () => set(state => ({ isLnbExtend: !state.isLnbExtend })),

  toggleLoading: () => set(state => ({ isLoading: !state.isLoading })),

  openDialog: params =>
    set(state => {
      const { dialogType, ...dialogParams } = params
      return {
        dialogs: {
          ...state.dialogs,
          [dialogType]: {
            show: true,
            dialogKind: dialogParams.dialogKind,
            actions: dialogParams.actions || {},
            data: dialogParams.data || {},
          },
        },
      }
    }),

  closeDialog: dialogType =>
    set(state => ({
      dialogs: {
        ...state.dialogs,
        [dialogType]: { ...initialDialogState },
      },
    })),

  closeAllDialogs: () =>
    set(() => ({
      isLoading: false,
      dialogs: Object.fromEntries(
        Object.values(DialogType).map(type => [type, { ...initialDialogState }])
      ) as GlobalStore['dialogs'],
    })),

  getDialogKind: dialogType => get().dialogs[dialogType].dialogKind,

  getDialogData: dialogType => get().dialogs[dialogType].data,
}))
