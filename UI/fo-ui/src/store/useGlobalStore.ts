import { DialogType } from '@/core/enums/common.enums'
import type { OpenDialogParams } from '@/hooks/shared/useDialog'
import { create } from 'zustand'

export type DialogActions = { [actionName: string]: (params?: unknown) => unknown }
export type DialogData = { [dataName: string]: unknown }
export type DialogKind = 'detail' | 'create' | 'modify'

export interface GlobalStore {
  dialogs: {
    [key in DialogType]: {
      show: boolean
      dialogKind?: DialogKind
      actions: DialogActions
      data: DialogData
    }
  }
}

const initialDialogState = {
  show: false,
  dialogKind: undefined,
  actions: {},
  data: {},
}

export const useGlobalStore = create<
  GlobalStore & {
    toggleDialog: (params: { dialogType: DialogType } & OpenDialogParams) => void
    getDialogData: (dialogType: DialogType) => DialogData
  }
>((set, get) => ({
  dialogs: Object.fromEntries(
    Object.values(DialogType).map(type => [type, { ...initialDialogState }])
  ) as GlobalStore['dialogs'],

  toggleDialog: params =>
    set(state => {
      const { dialogType, ...dialogParams } = params
      const currentDialog = state.dialogs[dialogType]

      return {
        dialogs: {
          ...state.dialogs,
          [dialogType]: currentDialog.show
            ? { ...initialDialogState }
            : {
                show: true,
                dialogKind: dialogParams.dialogKind,
                actions: dialogParams.actions || {},
                data: dialogParams.data || {},
              },
        },
      }
    }),

  getDialogData: dialogType => get().dialogs[dialogType].data,
}))
