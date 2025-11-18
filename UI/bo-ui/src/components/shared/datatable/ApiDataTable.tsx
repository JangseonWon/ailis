import { FormBtn } from '@/components'
import {
  EditorColumnProps,
  Page,
  SelectOpt,
} from '@/core/dto/shared/shared.dto'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import {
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
import useApi from '@hooks/shared/api/useApi'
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
  size: 20,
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
  refreshApiData?: boolean
  buttonType?: 'form' | 'datatable'
}

function ApiDataTable({
  api,
  title,
  isHideTotal,
  params,
  topBtns,
  apiErrorMsg,
  allowApiCall = true,
  deleteValues,
  formBtns,
  columns,
  apiData,
  isPaginator,
  compareDataColumn,
  rows,
  dataKey = 'id',
  isDataKeyEditable = false,
  selection,
  selectionMode,
  onSelectionChange,
  onValueChange,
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

  const isPage = (data: Page<any> | any[]): data is Page<any> =>
    (data as Page<any>)?.content !== undefined &&
    Array.isArray((data as Page<any>).content)

  const { callApi, data: resData } = useApi<any, any>({
    api,
    onSuccess: res => {
      console.log(res)
    },
    onError: err => {
      console.log(err.response?.data.message ?? err.message)
      if (apiErrorMsg) {
        apiErrorMsg(err)
      } else {
        alert(getMessages(err))
      }
    },
  })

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
    if (!currentSelection || (Array.isArray(currentSelection) && currentSelection.length === 0)) return

    const deletedRowDataKeys = deletedRows.map((it: any) => it[dataKey])
    const createdRowDataKeys = createdRows.map((it: any) => it[dataKey])
    const newlyDeletedRows: any[] = []
    const uniqueKeysForRemoveFromCreatedRows: any[] = []

    const selectionArray = Array.isArray(currentSelection) ? currentSelection : [currentSelection]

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

  const searchParams = useMemo(() => {
    if (isPaginator) {
      setPage({
        ...page,
        number: pageDefaultParams.page,
      })
    }
    return params
  }, [params, pageDefaultParams.page, isPaginator])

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

  const handleFetchApi = useCallback(() => {
    if (allowApiCall && !!api) {
      if (isPaginator) {
        callApi({
          ...searchParams,
          page: page.number,
          size: rows ?? page.size,
        })
      } else {
        callApi(searchParams)
      }
    }
  }, [searchParams, allowApiCall, page.number, page.size])

  const header = useMemo(() => {
    if (buttonType === 'datatable') {
      return cstmTmpltDataTableBtnHeader({
        title,
        isHideTotal,
        total: page.totalElements || dataTableValue.length || 0,
        topBtns,
        formBtns,
        onRefresh: handleFetchApi,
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
      onRefresh: handleFetchApi,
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
                // 단순한 함수로 editor 생성 (useCallback 제거)
                const selectOptions = enhancedCol.editorOptions
                editor = (options: ColumnEditorOptions) =>
                  CommonSelectEditor(options, { options: selectOptions })
              } else {
                editor = enhancedCol.editor // 기존 editor 유지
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
              // 단순한 함수로 editor 생성 (useCallback 제거)
              const selectOptions = enhancedCol.editorOptions
              editor = (options: ColumnEditorOptions) =>
                CommonSelectEditor(options, { options: selectOptions })
              enhancedCol.header = cstmClmnHeaderEditIcon(
                typeof enhancedCol.header === 'string' ? enhancedCol.header : ''
              )
            } else {
              editor = enhancedCol.editor // 기존 editor 유지
            }
            return { ...enhancedCol, onCellEditComplete, editor }
          }),
    [columns, onCellEditComplete, selectionMode]
  ) as ColumnProps[]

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

  const customizedSelectionMode = useMemo(
    () => (selectionMode === 'multiple' ? 'checkbox' : selectionMode),
    [selectionMode]
  ) as any

  const handleSelectionChange = useCallback(
    (e: any) => {
      if (!isControlled) {
        setInternalSelection(e.value)
      }
      onSelectionChange?.(e)
    },
    [isControlled, onSelectionChange]
  )

  useEffect(() => {
    handleFetchApi()
  }, [searchParams, allowApiCall, page.number, page.size])

  useEffect(() => {
    if (apiData && (!allowApiCall || !api)) {
      console.log('apiData', apiData)
      let _dataTableValue = []

      if (Array.isArray(apiData)) {
        _dataTableValue = apiData
      } else if (isPage(apiData)) {
        // Spring Boot Page 객체 처리
        _dataTableValue = apiData.content
        setPage({
          ...page,
          totalElements: apiData.totalElements,
          totalPages: apiData.totalPages,
        })
      } else if (apiData.getDtData && typeof apiData.getDtData === 'function') {
        // 기존 getDtData 방식 처리
        apiData.getDtData().then((it: any) => {
          // dataKey가 'uniqueKey'인 경우, 각 항목에 고유한 dataTableIds 필드 추가
          if (dataKey === 'uniqueKey' && Array.isArray(it) && it.length > 0) {
            const dataWithIds = it.map(item => ({
              ...item,
              dataTableIds: Math.floor(Math.random() * 1000000),
            }))
            setDataTableValue(dataWithIds)
          } else {
            setDataTableValue(it)
          }
        })
        return // 비동기 처리를 위해 여기서 종료
      }

      // 배열인 경우에도 'uniqueKey' 처리
      if (dataKey === 'uniqueKey' && _dataTableValue.length > 0) {
        _dataTableValue = _dataTableValue.map(item => ({
          ...item,
          dataTableIds: Math.floor(Math.random() * 1000000),
        }))
      }

      setDataTableValue(_dataTableValue)
    }
  }, [apiData, dataKey])

  useEffect(() => {
    if (allowApiCall) {
      let _dataTableValue = []
      if (isPage(resData)) {
        _dataTableValue = resData.content
        setPage({
          ...page,
          totalElements: resData.totalElements,
          totalPages: resData.totalPages,
        })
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
        setDataTableValue(_dataTableValue)
      } else {
        setDataTableValue(_dataTableValue)
      }
      if (!isControlled) {
        setInternalSelection([])
      }
      setUpdatedRows([])
      setCreatedRows([])
      setDeletedRows([])
      onValueChange?.(_dataTableValue)
    }
  }, [resData, allowApiCall, dataKey, isControlled])

  useEffect(() => {
    if (deleteValues) {
      const updateTableValues = () => {
        const _dataTableValue = dataTableValue.filter(
          value => !deleteValues.includes(value)
        )
        setDataTableValue(_dataTableValue)
        if (!isControlled) {
          setInternalSelection([])
        }
      }

      if (refreshApiData && allowApiCall) {
        callApi(searchParams)
      } else {
        updateTableValues()
      }
    }
  }, [deleteValues, allowApiCall, isControlled])

  useEffect(() => {
    if (!isControlled) {
      setInternalSelection([])
    }
    setUpdatedRows([])
    setCreatedRows([])
    setDeletedRows([])
  }, [apiData, isControlled])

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
      paginator={isPaginator}
      paginatorTemplate={isPaginator ? cstmTmpltPaginator : undefined}
      rowClassName={rowClassName}
      rows={isPaginator ? rows || 10 : undefined}
      selection={currentSelection!}
      selectionMode={customizedSelectionMode}
      totalRecords={page.totalElements}
      value={props.value ? props.value : dataTableValue}
      // header={cstmTmpltHeader({ title, isHideTotal, topBtns, formBtns })}
      paginatorPosition={isPaginator ? 'bottom' : undefined}
      resizableColumns
      // eslint-disable-next-line
      showGridlines
      onPage={!!api && isPaginator ? onPageChange : undefined}
      // eslint-disable-next-line
      onSelectionChange={handleSelectionChange}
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

export default ApiDataTable
