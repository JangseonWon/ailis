import type { DialogType } from '@/core/enums/common.enums'
import type { DialogActions, DialogData, DialogKind } from '@/store/useGlobalStore'
import { useGlobalStore } from '@/store/useGlobalStore'
import { confirmDialog } from 'primereact/confirmdialog'
import { useTranslation } from 'react-i18next'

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
  const { t } = useTranslation('component/CustomDlg')
  const toggleDialog = useGlobalStore(state => state.toggleDialog)
  const isDialogShow = useGlobalStore(state => state.dialogs[dialogType].show)
  const dialogKind = useGlobalStore(
    state => state.dialogs[dialogType].dialogKind || 'create'
  )
  const dialogData = useGlobalStore(
    state => state.dialogs[dialogType].data || {}
  )

  const openDialog = ({
    dialogKind: kind,
    actions = {},
    data = {},
  }: OpenDialogParams = defaultDialogParams) => {
    toggleDialog({ dialogType, dialogKind: kind, actions, data })
  }

  const openAlert = (
    header: string,
    content: string,
    close: string = t('close'),
    onClose?: () => void
  ) => {
    openDialog({
      data: {
        header,
        content,
        footer: {
          close: { txt: close, onClose },
        },
      },
    })
  }

  const openConfirm = (
    header: string,
    message: string,
    onAccept: () => void | Promise<void>,
    onReject?: () => void | Promise<void>
  ) => {
    confirmDialog({
      header,
      message,
      icon: 'pi pi-question-circle',
      acceptLabel: t('yes'),
      rejectLabel: t('no'),
      style: { width: '500px' },
      accept: async () => await onAccept(),
      reject: async () => onReject && (await onReject()),
    })
  }

  const closeDialog = (onReset?: () => void) => {
    if (onReset) {
      onReset()
    }
    toggleDialog({ dialogType })
  }

  return {
    openDialog,
    closeDialog,
    isDialogShow,
    dialogKind,
    dialogData,
    openAlert,
    openConfirm,
  }
}

export default useDialog
