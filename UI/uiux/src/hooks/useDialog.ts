import { DialogType } from '@enums/common.enums'
import { ReducerType } from '@store/rootReducer'
import {
  DialogActions,
  DialogData,
  DialogKind,
  getDialogData,
  getDialogKind,
  toggleDialog,
} from '@store/slices/globalStore.slice'
import { useDispatch, useSelector } from 'react-redux'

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
  const dispatch = useDispatch()
  const { dialogs } = useSelector(
    (state: ReducerType) => state.globalStore.value
  )

  const openDialog = ({
    dialogKind,
    actions = {},
    data = {},
  }: OpenDialogParams = defaultDialogParams) => {
    dispatch(toggleDialog({ dialogType, dialogKind, actions, data }))
  }

  const closeDialog = () => {
    dispatch(toggleDialog({ dialogType }))
  }

  const isDialogShow = dialogs[dialogType].show

  const actionTrigger = (actionName: string, params?: any) => {
    const action = dialogs[dialogType].actions[actionName]
    if (action) action(params)
  }

  const dialogKind =
    useSelector((state: ReducerType) => getDialogKind(state, dialogType)) ||
    'create'

  const dialogData =
    useSelector((state: ReducerType) => getDialogData(state, dialogType)) || {}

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
