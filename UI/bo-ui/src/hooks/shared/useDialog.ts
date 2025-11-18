import { DialogType } from '@enums/shared/common.enums'
import { DialogActions, DialogData, DialogKind } from '@store/useGlobalStore'
import { useGlobalStore } from '@store/useGlobalStore'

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
  const toggleDialog = useGlobalStore(state => state.toggleDialog)
  const isDialogShow = useGlobalStore(
    state => state.dialogs[dialogType].show
  )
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
    toggleDialog({ dialogType, dialogKind, actions, data })
  }

  const closeDialog = () => {
    toggleDialog({ dialogType })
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
  }
}

export default useDialog
