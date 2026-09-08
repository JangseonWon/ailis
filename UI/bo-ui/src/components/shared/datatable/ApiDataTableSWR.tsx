import { FormBtn } from '@/components'
import {
  EditorColumnProps,
  Page,
  SelectOpt,
} from '@/core/dto/shared/shared.dto'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import {
  CommonCheckboxEditor,
  CommonInputEditor,
  CommonSelectEditor,
} from '@components/shared/datatable/customEditor'
import {
  cstmClmnHeaderEditIcon,
  cstmTmpltDataTableBtnHeader,
  cstmTmpltHeader,
  cstmTmpltPaginator,
  customEmptyMessageThin,
} from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useSWRApi from '@hooks/shared/api/useSWRApi'
import useDialog from '@hooks/shared/useDialog'
import { getMessages } from '@utils/shared/common.utils'
import {
  Column,
  ColumnEditorOptions,
  ColumnEvent,
  ColumnProps,
} from 'primereact/column'
import {
  DataTable,
  DataTablePageEvent,
  DataTableProps,
} from 'primereact/datatable'
import React, { useCallback, useEffect, useMemo, useState } from 'react'

export const pageDefaultParams = {
  page: 0,
  size: 15,
}

interface Props {
  api?: any
  columns: ColumnProps[]
  apiData?: any
  title?: string
  params?: any
  isHideTotal?: boolean
  isPaginator?: boolean
  topBtns?: FormBtn[] | DataTableTopBtn[]
  formBtns?: FormBtn[] | DataTableTopBtn[]
  apiErrorMsg?: (e: any) => void
  dataKey?: string
  allowApiCall?: boolean
  isDataKeyEditable?: boolean
  selection?: any
  onSelectionChange?: (e: any) => void
  selectionMode?: 'multiple' | 'single' | 'checkbox'
  deleteValues?: any
  compareDataColumn?: string
  onValueChange?: (e: any) => void
  onRefreshReady?: (refresh: () => void) => void
  refreshApiData?: boolean
  buttonType?: 'form' | 'datatable'
}

function ApiDataTableSWR({
  api,
  title,
  isHideTotal,
  params,
  topBtns,
  formBtns,
  apiErrorMsg,
  allowApiCall = true,
  columns,
  apiData,
  isPaginator,
  rows,
  dataKey = 'id',
  isDataKeyEditable = false,
  selectionMode,
  onSelectionChange,
  selection,
  deleteValues,
  compareDataColumn,
  onValueChange,
  onRefreshReady,
  refreshApiData = false,
  buttonType = 'form',
  ...props
}: Props & Omit<DataTableProps<any>, 'data'>) {
  const [dataTableValue, setDataTableValue] = useState<any[]>([])
  const [updatedRows, setUpdatedRows] = useState<any[]>([])
  const [createdRows, setCreatedRows] = useState<any[]>([])
  const [deletedRows, setDeletedRows] = useState<any[]>([])

  // Controlled/Uncontrolled 방식 지원
  const isControlled = selection !== undefined
  const [internalSelection, setInternalSelection] = useState<any | null>(null)
  const currentSelection = isControlled ? selection : internalSelection

  const [page, setPage] = useState<Page<any>>({
    number: pageDefaultParams.page,
    size: pageDefaultParams.size,
    totalElements: 0,
    totalPages: 0,
  } as Page<any>)
  const createdRowsToSave = useMemo(
    () =>
      createdRows.map(it => {
        const copy = { ...it }
        if (!isDataKeyEditable) delete copy[dataKey]
        delete copy.isCreatedRow
        return copy
      }),
    [createdRows, dataKey, isDataKeyEditable]
  )

  // SWR 키 생성 - params나 page가 변경되면 자동으로 새로운 요청
  const swrKey = useMemo(() => {
    if (!api || !allowApiCall) return null

    // params를 안정적으로 직렬화 (key 정렬)
    const stableParams = params
      ? JSON.stringify(params, Object.keys(params).sort())
      : ''

    return isPaginator
      ? `api-datatable-${stableParams}-${page.number}-${rows || page.size}`
      : `api-datatable-${stableParams}`
  }, [api, allowApiCall, params, page.number, page.size, rows, isPaginator])

  // API 파라미터 생성
  const apiParams = useMemo(() => {
    if (isPaginator) {
      return {
        ...params,
        page: page.number ?? 0,
        size: rows || page.size || pageDefaultParams.size,
      }
    }
    return params
  }, [params, page.number, page.size, rows, isPaginator])

  const { openAlert } = useDialog(DialogType.CustomDlg)

  // useSWRApi를 사용한 데이터 fetching
  const {
    data: resData,
    error,
    mutate,
    isLoading,
  } = useSWRApi({
    key: swrKey,
    api,
    params: apiParams,
    config: {
      revalidateOnFocus: false,
      revalidateOnReconnect: true,
      shouldRetryOnError: false,
    },
    onError: err => {
      console.error(err.response?.data.message ?? err.message)
      if (apiErrorMsg) {
        apiErrorMsg(err)
      } else {
        openAlert('오류', getMessages(err))
      }
    },
  })

  const isPage = (data: any): data is Page<any> =>
    data != null &&
    typeof data === 'object' &&
    'content' in data &&
    Array.isArray(data.content) &&
    'totalElements' in data &&
    'totalPages' in data

  const onPageChange = useCallback(
    (event: DataTablePageEvent) => {
      setPage({
        ...page,
        number: event.page ?? 0,
        size: event.rows,
      })
    },
    [page]
  )

  const onCellEditComplete = useCallback(
    ({ rowIndex, newRowData, value, newValue }: ColumnEvent) => {
      if (value === newValue) return

      setDataTableValue((prev: any[]) =>
        prev.map((row, idx) => (idx === rowIndex ? newRowData : row))
      )

      if (newRowData.isCreatedRow) {
        setCreatedRows(prev =>
          prev.map(it =>
            it[dataKey] === newRowData[dataKey] ? newRowData : it
          )
        )
        return
      }

      setUpdatedRows(prev =>
        prev.some(it => it[dataKey] === newRowData[dataKey])
          ? prev.map(it =>
              it[dataKey] === newRowData[dataKey] ? newRowData : it
            )
          : [...prev, newRowData]
      )
    },
    [dataKey]
  )

  const handleAddRow = useCallback(() => {
    const uniqueKey = Math.floor(Math.random() * 1000000)
    const actualKey = dataKey === 'uniqueKey' ? 'dataTableIds' : dataKey
    setDataTableValue(prev => [
      { [actualKey]: uniqueKey, isCreatedRow: true },
      ...prev,
    ])
    setCreatedRows(prev => [...prev, { [actualKey]: uniqueKey }])
  }, [dataKey])

  const handleDeleteRows = useCallback(() => {
    if (
      !currentSelection ||
      (Array.isArray(currentSelection) && currentSelection.length === 0)
    )
      return

    const deletedRowDataKeys = deletedRows.map((it: any) => it[dataKey])
    const createdRowDataKeys = createdRows.map((it: any) => it[dataKey])
    const newlyDeletedRows: any[] = []
    const uniqueKeysForRemoveFromCreatedRows: any[] = []

    const selectionArray = Array.isArray(currentSelection)
      ? currentSelection
      : [currentSelection]

    for (const selectedRow of selectionArray) {
      if (createdRowDataKeys.includes(selectedRow[dataKey])) {
        uniqueKeysForRemoveFromCreatedRows.push(selectedRow[dataKey])
      } else if (!deletedRowDataKeys.includes(selectedRow[dataKey])) {
        newlyDeletedRows.push(selectedRow)
      }
    }
    if (newlyDeletedRows.length) {
      setDeletedRows(prev => [...prev, ...newlyDeletedRows])
    }
    if (uniqueKeysForRemoveFromCreatedRows.length) {
      setCreatedRows(prev =>
        prev.filter(
          it => !uniqueKeysForRemoveFromCreatedRows.includes(it[dataKey])
        )
      )
      setDataTableValue(prev =>
        prev.filter(
          it => !uniqueKeysForRemoveFromCreatedRows.includes(it[dataKey])
        )
      )
    }
    if (!isControlled) {
      setInternalSelection([])
    }
  }, [currentSelection, deletedRows, createdRows, dataKey, isControlled])

  const handleRefresh = useCallback(() => {
    mutate() // SWR 캐시 갱신
  }, [mutate])

  const header = useMemo(() => {
    if (buttonType === 'datatable') {
      return cstmTmpltDataTableBtnHeader({
        title,
        isHideTotal,
        total: page.totalElements || dataTableValue.length || 0,
        topBtns,
        formBtns,
        onRefresh: handleRefresh,
        onAddRow: handleAddRow,
        onDeleteRows: handleDeleteRows,
        modifiedRows: {
          updatedRows,
          createdRows: createdRowsToSave,
          deletedRows,
          selectedRows: currentSelection,
        },
      })
    }
    return cstmTmpltHeader({
      title,
      isHideTotal,
      total: page.totalElements || dataTableValue.length || 0,
      topBtns,
      formBtns,
      onRefresh: handleRefresh,
      onAddRow: handleAddRow,
      onDeleteRows: handleDeleteRows,
      modifiedRows: {
        updatedRows,
        createdRows: createdRowsToSave,
        deletedRows,
        selectedRows: currentSelection,
      },
    })
  }, [
    buttonType,
    title,
    isHideTotal,
    page.totalElements,
    dataTableValue,
    topBtns,
    formBtns,
    updatedRows,
    createdRowsToSave,
    deletedRows,
    currentSelection,
  ])

  const customizedColumns = useMemo(
    () =>
      selectionMode === 'multiple'
        ? [
            { selectionMode },
            ...columns.map(col => {
              const enhancedCol = col as EditorColumnProps
              let editor
              if (enhancedCol.editorType === 'input') {
                editor = CommonInputEditor
                enhancedCol.header = cstmClmnHeaderEditIcon(
                  typeof enhancedCol.header === 'string'
                    ? enhancedCol.header
                    : ''
                )
              } else if (
                enhancedCol.editorType === 'select' &&
                enhancedCol.editorOptions
              ) {
                enhancedCol.header = cstmClmnHeaderEditIcon(
                  typeof enhancedCol.header === 'string'
                    ? enhancedCol.header
                    : ''
                )
                const selectOptions = enhancedCol.editorOptions
                editor = (options: ColumnEditorOptions) =>
                  CommonSelectEditor(options, { options: selectOptions })
              } else if (enhancedCol.editorType === 'checkbox') {
                editor = CommonCheckboxEditor
                enhancedCol.header = cstmClmnHeaderEditIcon(
                  typeof enhancedCol.header === 'string'
                    ? enhancedCol.header
                    : ''
                )
              } else {
                editor = enhancedCol.editor
              }
              return { ...enhancedCol, onCellEditComplete, editor }
            }),
          ]
        : columns.map(col => {
            const enhancedCol = col as EditorColumnProps
            let editor
            if (enhancedCol.editorType === 'input') {
              editor = CommonInputEditor
              enhancedCol.header = cstmClmnHeaderEditIcon(
                typeof enhancedCol.header === 'string' ? enhancedCol.header : ''
              )
            } else if (
              enhancedCol.editorType === 'select' &&
              enhancedCol.editorOptions
            ) {
              const selectOptions = enhancedCol.editorOptions
              editor = (options: ColumnEditorOptions) =>
                CommonSelectEditor(options, { options: selectOptions })
              enhancedCol.header = cstmClmnHeaderEditIcon(
                typeof enhancedCol.header === 'string' ? enhancedCol.header : ''
              )
            } else if (enhancedCol.editorType === 'checkbox') {
              editor = CommonCheckboxEditor
              enhancedCol.header = cstmClmnHeaderEditIcon(
                typeof enhancedCol.header === 'string' ? enhancedCol.header : ''
              )
            } else {
              editor = enhancedCol.editor
            }
            return { ...enhancedCol, onCellEditComplete, editor }
          }),
    [columns, onCellEditComplete, selectionMode]
  ) as ColumnProps[]

  const customizedSelectionMode = useMemo(
    () => (selectionMode === 'multiple' ? 'checkbox' : selectionMode),
    [selectionMode]
  ) as any

  const rowClassName = useCallback(
    (rowData: any) => {
      if (!rowData) return undefined
      const actualKey = dataKey === 'uniqueKey' ? 'dataTableIds' : dataKey

      if (createdRows.some(it => it[actualKey] === rowData[actualKey]))
        return 'bg-[#fed7aa]'

      if (deletedRows.some(it => it[actualKey] === rowData[actualKey]))
        return 'bg-[#c8c8c8]'

      if (updatedRows.some(it => it[actualKey] === rowData[actualKey]))
        return 'bg-[#fef5d1]'

      return undefined
    },
    [createdRows, updatedRows, dataKey, deletedRows]
  )

  const handleSelectionChange = useCallback(
    (e: any) => {
      if (!isControlled) {
        setInternalSelection(e.value)
      }
      onSelectionChange?.(e)
    },
    [isControlled, onSelectionChange]
  )

  const scrollable = useMemo(
    () => props.scrollable ?? !isPaginator,
    [props.scrollable]
  )

  // resData가 변경될 때마다 dataTableValue 업데이트
  useEffect(() => {
    if (allowApiCall && resData) {
      let _dataTableValue = []
      if (isPage(resData)) {
        _dataTableValue = resData.content
        setPage(prev => ({
          ...prev,
          totalElements: resData.totalElements,
          totalPages: resData.totalPages,
        }))
      } else if (Array.isArray(resData)) {
        _dataTableValue = resData
      }

      // dataKey가 'uniqueKey'인 경우, 각 항목에 고유한 dataTableIds 필드 추가
      if (dataKey === 'uniqueKey' && _dataTableValue.length > 0) {
        _dataTableValue = _dataTableValue.map(item => ({
          ...item,
          dataTableIds: Math.floor(Math.random() * 1000000),
        }))
      }

      if (deleteValues && deleteValues.length > 0 && compareDataColumn) {
        _dataTableValue = _dataTableValue.filter(
          (val: any) =>
            !deleteValues.some(
              (e: any) =>
                e[compareDataColumn].toString() ===
                val[compareDataColumn].toString()
            )
        )
      }

      setDataTableValue(_dataTableValue)
      setUpdatedRows([])
      setCreatedRows([])
      setDeletedRows([])
      onValueChange?.(_dataTableValue)
    }
  }, [
    resData,
    allowApiCall,
    onValueChange,
    dataKey,
    deleteValues,
    compareDataColumn,
  ])

  // params가 변경되면 첫 페이지로 리셋
  useEffect(() => {
    if (isPaginator) {
      setPage(prev => ({
        ...prev,
        number: pageDefaultParams.page,
      }))
    }
  }, [params, isPaginator])

  // mutate 함수를 부모 컴포넌트에 전달
  useEffect(() => {
    if (mutate && onRefreshReady) {
      onRefreshReady(() => mutate())
    }
  }, [mutate, onRefreshReady])

  return (
    <DataTable
      className='cn-datatable-wrap'
      {...props}
      dataKey={dataKey === 'uniqueKey' ? 'dataTableIds' : dataKey}
      editMode={props.editMode || 'cell'}
      emptyMessage={props.emptyMessage || customEmptyMessageThin()}
      first={page.number * page.size}
      header={header}
      lazy={!!api && isPaginator}
      loading={isLoading}
      paginator={isPaginator}
      paginatorPosition={isPaginator ? 'bottom' : undefined}
      paginatorTemplate={isPaginator ? cstmTmpltPaginator : undefined}
      rowClassName={rowClassName}
      rows={isPaginator ? rows || 15 : undefined}
      selection={currentSelection!}
      selectionMode={customizedSelectionMode}
      totalRecords={page.totalElements}
      value={props.value ? props.value : dataTableValue}
      resizableColumns
      showGridlines
      onPage={!!api && isPaginator ? onPageChange : undefined}
      onSelectionChange={handleSelectionChange}
      scrollable={scrollable}
    >
      {props.reorderableRows ? (
        <Column style={{ width: '1vw' }} rowReorder />
      ) : null}
      {customizedColumns?.map((args, idx) => (
        <Column {...args} key={`${args.field}-${idx}`} />
      ))}
    </DataTable>
  )
}

export default React.memo(ApiDataTableSWR)
