import { FormBtn } from '@/components'
import { EditorColumnProps, Page } from '@/core/dto/shared/shared.dto'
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
import useApi from '@hooks/shared/api/useApi'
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
  DataTableSortEvent,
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
  refreshApiData?: boolean
  buttonType?: 'form' | 'datatable'
  onRowClick?: (e: { data: any; originalEvent?: any }) => void
  selectedRowKey?: string | number
  selectedRowClassName?: string
  serverSideSort?: boolean
  onCellEditComplete?: (event: ColumnEvent) => void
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
  onRowClick,
  selectedRowKey,
  selectedRowClassName = 'bg-green-100',
  serverSideSort = false,
  onCellEditComplete: externalOnCellEditComplete,
  rowClassName: externalRowClassName,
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
  const [sortField, setSortField] = useState<string | undefined>(undefined)
  const [sortOrder, setSortOrder] = useState<1 | -1 | 0 | null>(null)

  const isPage = (data: Page<any> | any[]): data is Page<any> =>
    (data as Page<any>)?.content !== undefined &&
    Array.isArray((data as Page<any>).content)

  const { openAlert } = useDialog(DialogType.CustomDlg)

  const { callApi, data: resData } = useApi<any, any>({
    api,
    onError: err => {
      console.error(err.response?.data.message ?? err.message)
      if (apiErrorMsg) {
        apiErrorMsg(err)
      } else {
        openAlert('오류', getMessages(err))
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
    (event: ColumnEvent) => {
      const { rowIndex, newRowData, value, newValue } = event
      if (value === newValue) return
      // Tab into a cell that has no editor fires onCellEditComplete with
      // newValue=undefined. Guard here to prevent corrupting row data.
      if (newValue === undefined) return

      // dataTableValue에서 기존 행 데이터를 가져와서 isCreatedRow 필드 확인
      setDataTableValue((prev: any[]) => {
        const oldRow = prev[rowIndex]
        const updatedRow = {
          ...newRowData,
          isCreatedRow: oldRow?.isCreatedRow || newRowData.isCreatedRow, // 기존 값 유지
        }
        return prev.map((row, idx) => (idx === rowIndex ? updatedRow : row))
      })

      // dataTableValue에서 isCreatedRow 상태를 다시 확인
      const actualKey = dataKey === 'uniqueKey' ? 'dataTableIds' : dataKey
      const isNewRow = createdRows.some(
        it => it[actualKey] === newRowData[actualKey]
      )

      if (isNewRow) {
        setCreatedRows(prev =>
          prev.map(it =>
            it[actualKey] === newRowData[actualKey]
              ? { ...it, ...newRowData }
              : it
          )
        )
        externalOnCellEditComplete?.(event)
        return
      }

      setUpdatedRows(prev =>
        prev.some(it => it[actualKey] === newRowData[actualKey])
          ? prev.map(it =>
              it[actualKey] === newRowData[actualKey] ? newRowData : it
            )
          : [...prev, newRowData]
      )
      externalOnCellEditComplete?.(event)
    },
    [dataKey, createdRows, externalOnCellEditComplete]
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

    const actualKey = dataKey === 'uniqueKey' ? 'dataTableIds' : dataKey
    const selectionArray = Array.isArray(currentSelection)
      ? currentSelection
      : [currentSelection]
    const selectionKeys = selectionArray.map(row => row[actualKey])
    const createdRowKeys = createdRows.map(row => row[actualKey])
    const existingRowsToDelete = selectionArray.filter(
      row => !createdRowKeys.includes(row[actualKey])
    )

    if (existingRowsToDelete.length > 0) {
      setDeletedRows(prev => {
        const prevKeys = prev.map(row => row[actualKey])
        const trulyNew = existingRowsToDelete.filter(
          row => !prevKeys.includes(row[actualKey])
        )
        return [...prev, ...trulyNew]
      })
    }

    setCreatedRows(prev =>
      prev.filter(row => !selectionKeys.includes(row[actualKey]))
    )

    setDataTableValue(prev =>
      prev.filter(row => !selectionKeys.includes(row[actualKey]))
    )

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

  const onSort = useCallback((event: DataTableSortEvent) => {
    setSortField(event.sortField)
    setSortOrder(event.sortOrder ?? null)
    setPage(prev => ({ ...prev, number: 0 }))
  }, [])

  const handleFetchApi = useCallback(() => {
    if (allowApiCall && !!api) {
      if (isPaginator) {
        callApi({
          ...searchParams,
          page: page.number,
          size: rows ?? page.size,
          ...(serverSideSort && sortField && sortOrder
            ? { sort: `${sortField},${sortOrder === 1 ? 'asc' : 'desc'}` }
            : undefined),
        })
      } else {
        callApi(searchParams)
      }
    }
  }, [searchParams, allowApiCall, page.number, page.size, serverSideSort, sortField, sortOrder])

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
            { selectionMode, style: { width: '3rem', minWidth: '3rem' } },
            ...columns.map(col => {
              const enhancedCol = col as EditorColumnProps
              let editor
              let header = enhancedCol.header

              if (enhancedCol.editorType === 'input') {
                editor = CommonInputEditor
                header = cstmClmnHeaderEditIcon(
                  typeof enhancedCol.header === 'string'
                    ? enhancedCol.header
                    : ''
                )
              } else if (
                enhancedCol.editorType === 'select' &&
                enhancedCol.editorOptions
              ) {
                header = cstmClmnHeaderEditIcon(
                  typeof enhancedCol.header === 'string'
                    ? enhancedCol.header
                    : ''
                )
                const selectOptions = enhancedCol.editorOptions
                editor = (options: ColumnEditorOptions) =>
                  CommonSelectEditor(options, { options: selectOptions })
              } else if (enhancedCol.editorType === 'checkbox') {
                editor = CommonCheckboxEditor
                header = cstmClmnHeaderEditIcon(
                  typeof enhancedCol.header === 'string'
                    ? enhancedCol.header
                    : ''
                )
              } else {
                editor = enhancedCol.editor // 기존 editor 유지
                // custom editor를 쓰는 경우에도 header 변환 적용
                if (
                  enhancedCol.editor &&
                  typeof enhancedCol.header === 'string'
                ) {
                  header = cstmClmnHeaderEditIcon(enhancedCol.header)
                }
              }
              return { ...enhancedCol, header, onCellEditComplete, editor }
            }),
          ]
        : columns.map(col => {
            const enhancedCol = col as EditorColumnProps
            let editor
            let header = enhancedCol.header

            if (enhancedCol.editorType === 'input') {
              editor = CommonInputEditor
              header = cstmClmnHeaderEditIcon(
                typeof enhancedCol.header === 'string' ? enhancedCol.header : ''
              )
            } else if (
              enhancedCol.editorType === 'select' &&
              enhancedCol.editorOptions
            ) {
              const selectOptions = enhancedCol.editorOptions
              editor = (options: ColumnEditorOptions) =>
                CommonSelectEditor(options, { options: selectOptions })
              header = cstmClmnHeaderEditIcon(
                typeof enhancedCol.header === 'string' ? enhancedCol.header : ''
              )
            } else if (enhancedCol.editorType === 'checkbox') {
              editor = CommonCheckboxEditor
              header = cstmClmnHeaderEditIcon(
                typeof enhancedCol.header === 'string' ? enhancedCol.header : ''
              )
            } else {
              editor = enhancedCol.editor // 기존 editor 유지
              // custom editor를 쓰는 경우에도 header 변환 적용
              if (
                enhancedCol.editor &&
                typeof enhancedCol.header === 'string'
              ) {
                header = cstmClmnHeaderEditIcon(enhancedCol.header)
              }
            }
            return { ...enhancedCol, header, onCellEditComplete, editor }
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

      // 새로운 기능: row 클릭으로 선택된 row 스타일링
      if (selectedRowKey !== undefined && rowData[actualKey] === selectedRowKey)
        return `${onRowClick ? 'cursor-pointer ' : ''}${selectedRowClassName}`

      const external = externalRowClassName?.(rowData, undefined as any)
      if (external) return `${onRowClick ? 'cursor-pointer ' : ''}${external}`

      return onRowClick ? 'cursor-pointer' : undefined
    },
    [
      createdRows,
      updatedRows,
      dataKey,
      deletedRows,
      selectedRowKey,
      selectedRowClassName,
      onRowClick,
      externalRowClassName,
    ]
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

  const scrollable = useMemo(
    () => props.scrollable ?? !isPaginator,
    [props.scrollable]
  )

  useEffect(() => {
    handleFetchApi()
  }, [searchParams, allowApiCall, page.number, page.size, sortField, sortOrder])

  useEffect(() => {
    if (apiData && (!allowApiCall || !api)) {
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
    // api 모드에서만 resData 를 반영한다. `allowApiCall` 기본값이 true 라서
    // api 없이 apiData(로컬 데이터)만 쓰는 테이블도 이 effect 를 타는데,
    // 그 경우 resData 가 undefined 라 마운트마다 빈 배열로 덮어써
    // 위의 apiData 동기화를 무효화했다. (테이블이 데이터가 찬 상태로
    // 리마운트되는 경로 - 예: 검사의뢰등록 패널 접기/펼치기 - 에서
    // 목록이 비어 보이는 버그의 원인)
    if (allowApiCall && api) {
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
    if (deleteValues && deleteValues.length > 0) {
      const actualKey = dataKey === 'uniqueKey' ? 'dataTableIds' : dataKey
      const deleteKeys = new Set(
        deleteValues.map((v: Record<string, any>) => v[actualKey])
      )

      const updateTableValues = () => {
        setDataTableValue(prev =>
          prev.filter(value => !deleteKeys.has(value[actualKey]))
        )
        setCreatedRows(prev =>
          prev.filter(value => !deleteKeys.has(value[actualKey]))
        )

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
      rows={isPaginator ? rows || 15 : undefined}
      selection={currentSelection!}
      selectionMode={customizedSelectionMode}
      totalRecords={page.totalElements}
      value={props.value ? props.value : dataTableValue}
      // header={cstmTmpltHeader({ title, isHideTotal, topBtns, formBtns })}
      paginatorPosition={isPaginator ? 'bottom' : undefined}
      resizableColumns
      columnResizeMode='expand'
      // eslint-disable-next-line
      showGridlines
      onPage={!!api && isPaginator ? onPageChange : undefined}
      sortField={serverSideSort ? sortField : undefined}
      sortOrder={serverSideSort ? sortOrder : undefined}
      onSort={serverSideSort && !!api && isPaginator ? onSort : undefined}
      // eslint-disable-next-line
      onSelectionChange={handleSelectionChange}
      onRowClick={
        onRowClick
          ? e => onRowClick({ data: e.data, originalEvent: e.originalEvent })
          : undefined
      }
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

export default React.memo(ApiDataTable)
