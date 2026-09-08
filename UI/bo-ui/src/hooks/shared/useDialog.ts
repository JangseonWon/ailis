import { DialogType } from '@enums/shared/common.enums'
import { DialogActions, DialogData, DialogKind } from '@store/useGlobalStore'
import { useGlobalStore } from '@store/useGlobalStore'
import { confirmDialog } from 'primereact/confirmdialog'

export type OpenDialogParams = {
  dialogKind?: DialogKind
  actions?: DialogActions
  data?: DialogData
}

const defaultDialogParams: OpenDialogParams = {
  dialogKind: 'create',
  actions: {},
  data: {},
}

const useDialog = (dialogType: DialogType) => {
  const storeOpenDialog = useGlobalStore(state => state.openDialog)
  const storeCloseDialog = useGlobalStore(state => state.closeDialog)
  const isDialogShow = useGlobalStore(state => state.dialogs[dialogType].show)
  const dialogKind = useGlobalStore(
    state => state.dialogs[dialogType].dialogKind || 'create'
  )
  const dialogData = useGlobalStore(
    state => state.dialogs[dialogType].data || {}
  )
  const dialogActions = useGlobalStore(
    state => state.dialogs[dialogType].actions
  )

  const openDialog = ({
    dialogKind,
    actions = {},
    data = {},
  }: OpenDialogParams = defaultDialogParams) => {
    storeOpenDialog({ dialogType, dialogKind, actions, data })
  }

  const openAlert = (
    header: string,
    content: string,
    close: string = '확인'
  ) => {
    openDialog({
      data: {
        header,
        content,
        footer: {
          close: { txt: close },
        },
      },
    })
  }

  const openConfirm = (
    header: string,
    message: string,
    onAccept?: () => void | Promise<void>,
    onReject?: () => void | Promise<void>
  ): Promise<boolean> => {
    return new Promise(resolve => {
      confirmDialog({
        header,
        message,
        icon: 'pi pi-question-circle',
        acceptLabel: '예',
        rejectLabel: '아니오',
        accept: async () => {
          if (onAccept) await onAccept()
          resolve(true)
        },
        reject: async () => {
          if (onReject) await onReject()
          resolve(false)
        },
      })
    })
  }

  const closeDialog = (onReset?: () => void) => {
    if (onReset) {
      onReset()
    }
    storeCloseDialog(dialogType)
  }

  const actionTrigger = (actionName: string, params?: any) => {
    const action = dialogActions[actionName]
    if (action) action(params)
  }

  return {
    openDialog,
    closeDialog,
    isDialogShow,
    actionTrigger,
    dialogKind,
    dialogData,
    openAlert,
    openConfirm,
  }
}

export default useDialog
