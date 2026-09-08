import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import {
  BusinessCodeResponse,
  BzStndConfType,
  BzValCreateCommand,
  BzValResponse,
  BzValUpdateCommand,
} from '@/core/dto/system/businessCode.dto'
import businessCodeService from '@/core/services/system/businessCode.service'
import { FormSelect } from '@components/index'
import {
  DataTableTopBtn,
  ModifiedRows,
} from '@components/shared/datatable/DataTableTopBtns'
import {
  cstmClmnRowIndex,
  customEmptyMessageThin,
} from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useReferenceData } from '@hooks/shared/useReferenceData'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import useSystemCodeStore from '@store/useSystemCodeStore'
import { getMessages } from '@utils/shared/common.utils'
import { Checkbox } from 'primereact/checkbox'
import { ColumnEditorOptions } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useState } from 'react'

function convertRowToBzValCommand(
  row: any,
  cateCd: string
): Omit<BzValCreateCommand, 'cateCd'> & { cateCd: string } {
  const { dataTableIds, originalData, ...cleanRow } = row
  return {
    cateCd,
    itemVal01: cleanRow.itemVal01 || null,
    itemVal02: cleanRow.itemVal02 || null,
    itemVal03: cleanRow.itemVal03 || null,
    itemVal04: cleanRow.itemVal04 || null,
    itemVal05: cleanRow.itemVal05 || null,
    itemVal06: cleanRow.itemVal06 || null,
    itemVal07: cleanRow.itemVal07 || null,
    itemVal08: cleanRow.itemVal08 || null,
    itemVal09: cleanRow.itemVal09 || null,
    itemVal10: cleanRow.itemVal10 || null,
  }
}

function hasChanges(modifiedRows: ModifiedRows): boolean {
  const { createdRows, updatedRows, deletedRows } = modifiedRows
  return (
    createdRows.length > 0 || updatedRows.length > 0 || deletedRows.length > 0
  )
}

function createDynamicColumns(
  activeColumns: BzStndConfType[],
  makeCodeOptions: (type: string) => any[]
): EditorColumnProps[] {
  const columns: EditorColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
  ]

  activeColumns.forEach((col, index) => {
    const itemValKey =
      `itemVal${String(index + 1).padStart(2, '0')}` as keyof BzValResponse

    const columnDef: EditorColumnProps = {
      header: col.colName,
      field: itemValKey,
      style: { width: `${col.size || 200}px` },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
    }

    if (col.type === 'BSDT_NO') {
      columnDef.editorType = 'input'
      columnDef.editor = (options: ColumnEditorOptions) => (
        <input
          type='number'
          className='p-inputtext p-component'
          value={options.value || ''}
          onChange={e => options.editorCallback?.(e.target.value)}
          placeholder='숫자 입력'
        />
      )
      columnDef.body = (rowData: BzValResponse) => rowData[itemValKey]
    } else if (col.type === 'BSDT_DT') {
      columnDef.editor = (options: ColumnEditorOptions) => (
        <input
          type='date'
          className='p-inputtext p-component'
          value={options.value || ''}
          onChange={e => options.editorCallback?.(e.target.value)}
        />
      )
      columnDef.body = (rowData: BzValResponse) => rowData[itemValKey] || ''
    } else if (col.type === 'BSDT_CB') {
      columnDef.editor = (options: ColumnEditorOptions) => {
        const checked = options.value === 'true' || options.value === true
        return (
          <div className='px-4' onClick={e => e.stopPropagation()}>
            <Checkbox
              checked={checked}
              onChange={e => options.editorCallback?.(e.checked ?? false)}
            />
          </div>
        )
      }
      columnDef.body = (rowData: BzValResponse) => {
        const value = rowData[itemValKey]
        return value === 'true' || value === true
      }
    } else if (col.type.startsWith('BSDT_SC') || col.type.startsWith('BSDT_SI')) {
      const codeOptions = makeCodeOptions(col.type)
      columnDef.editor = (options: ColumnEditorOptions) => (
        <FormSelect
          value={options.value}
          options={codeOptions}
          onChange={e => options.editorCallback?.(e.value)}
          optionLabel='label'
          optionValue='value'
          showClear
          placeholder='선택하세요'
        />
      )
      columnDef.body = (rowData: BzValResponse) => {
        const value = rowData[itemValKey]
        const option = codeOptions.find(opt => opt.value === value)
        return option ? option.label : value
      }
    } else {
      columnDef.editorType = 'input'
      columnDef.body = (rowData: BzValResponse) => rowData[itemValKey]
    }

    columns.push(columnDef)
  })

  columns.push({
    header: '사용여부',
    field: 'useYn',
    style: { width: '100px' },
    editorType: 'checkbox',
  })

  return columns
}

const TMPLMGMT_CATE_CD = 'TMPLMGMT'
// TMPLMGMT confVal 기준: itemVal01=템플릿유형, itemVal04=고객코드
const TMPLMGMT_TMPL_DIV_IDX = 'itemVal01' as keyof BzValResponse
const TMPLMGMT_CUST_CD_IDX = 'itemVal04' as keyof BzValResponse

function validateTmplmgmt(
  currentRows: BzValResponse[],
  modifiedRows: ModifiedRows
): string | null {
  const { createdRows, updatedRows, deletedRows } = modifiedRows
  const deletedIds = new Set(deletedRows.filter(r => r.bzValId).map(r => r.bzValId))

  const finalRows: any[] = [
    ...currentRows
      .filter(r => !deletedIds.has(r.bzValId))
      .map(r => updatedRows.find((u: any) => u.bzValId === r.bzValId) ?? r),
    ...createdRows,
  ]

  const defaultsByTmplDiv = new Map<string, number>()
  for (const row of finalRows) {
    if (!row[TMPLMGMT_TMPL_DIV_IDX]) continue
    const tmplDiv = String(row[TMPLMGMT_TMPL_DIV_IDX])
    const custCd = row[TMPLMGMT_CUST_CD_IDX]
    if (!custCd) {
      defaultsByTmplDiv.set(tmplDiv, (defaultsByTmplDiv.get(tmplDiv) ?? 0) + 1)
    }
  }

  for (const [tmplDiv, count] of defaultsByTmplDiv.entries()) {
    if (count > 1) {
      return `[${tmplDiv}] 템플릿유형의 전체 기본값(고객코드 빈값) 행이 ${count}개입니다. 1개만 허용됩니다.`
    }
  }
  return null
}

export const useBusinessCodeData = () => {
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const [selectedCate, setSelectedCate] = useState<BusinessCodeResponse | null>(null)
  const [refreshKey, setRefreshKey] = useState(0)
  const [currentBzValRows, setCurrentBzValRows] = useState<BzValResponse[]>([])

  // BD 시스템코드 (업무구분 표시용)
  const { systemCodes } = useSystemCode(['BD'])
  const bzTypeOptions = useMemo(() => {
    const codes = systemCodes['BD'] || []
    return codes
      .filter((c: any) => !c.upCd)
      .map((c: any) => ({ val: c.cd, txt: c.cdNm }))
  }, [systemCodes])

  // 동적 컬럼용 시스템코드
  const { getSystemCodes, makeCodeOptions: makeSystemCodeOptions } = useSystemCodeStore()
  const { loadReferenceData, makeReferenceOptions } = useReferenceData()

  const requiredSystemCodes = useMemo(() => {
    const confVal = selectedCate?.confVal || []
    return [...new Set(
      confVal.filter(col => col.type.startsWith('BSDT_SC')).map(col => col.type)
    )]
  }, [selectedCate?.confVal])

  const requiredReferenceTypes = useMemo(() => {
    const confVal = selectedCate?.confVal || []
    return [...new Set(
      confVal.filter(col => col.type.startsWith('BSDT_SI')).map(col => col.type)
    )]
  }, [selectedCate?.confVal])

  useEffect(() => {
    if (requiredSystemCodes.length > 0) {
      getSystemCodes(['BSDT', ...requiredSystemCodes])
    }
  }, [requiredSystemCodes, getSystemCodes])

  useEffect(() => {
    if (requiredReferenceTypes.length > 0) {
      loadReferenceData(requiredReferenceTypes)
    }
  }, [requiredReferenceTypes, loadReferenceData])

  const makeCodeOptions = useCallback(
    (type: string) => {
      if (type.startsWith('BSDT_SC')) return makeSystemCodeOptions(type)
      if (type.startsWith('BSDT_SI')) return makeReferenceOptions(type)
      return []
    },
    [makeSystemCodeOptions, makeReferenceOptions]
  )

  // 카테고리 선택 핸들러
  const handleCateSelect = useCallback((e: any) => {
    setSelectedCate(e.value)
    setRefreshKey(0)
    setCurrentBzValRows([])
  }, [])

  const handleBzValLoaded = useCallback((rows: BzValResponse[]) => {
    setCurrentBzValRows(rows)
  }, [])

  // 첫 번째 항목 자동 선택
  const handleCateLoaded = useCallback((dataList: BusinessCodeResponse[]) => {
    if (dataList.length > 0) {
      setSelectedCate(dataList[0])
    }
  }, [])

  // 카테고리 리스트 컬럼 (표시 전용)
  const bzCateColumns: EditorColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '36px', minWidth: '36px' },
        body: cstmClmnRowIndex,
      },
      {
        header: '업무구분',
        field: 'bzDivCd',
        style: { minWidth: '80px' },
        body: (rowData: any) => {
          const opt = bzTypeOptions.find(o => o.val === rowData.bzDivCd)
          return opt ? opt.txt : rowData.bzDivCd
        },
      },
      {
        header: '분류코드',
        field: 'cateCd',
        style: { minWidth: '100px' },
      },
      {
        header: '코드명',
        field: 'cateNm',
        style: { minWidth: '150px' },
      },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '60px', minWidth: '60px' },
        body: (rowData: BusinessCodeResponse) => (rowData.useYn ? 'Y' : 'N'),
      },
    ],
    [bzTypeOptions]
  )

  // bz_val 동적 컬럼
  const activeColumns = useMemo(() => {
    return (selectedCate?.confVal || [])
      .filter(col => col.useYn)
      .sort((a, b) => a.orderNum - b.orderNum)
  }, [selectedCate?.confVal])

  const dtColumns = useMemo(
    () => createDynamicColumns(activeColumns, makeCodeOptions),
    [activeColumns, makeCodeOptions]
  )

  // bz_val 검색 파라미터
  const mergedSearchParam = useMemo(() => {
    if (!selectedCate?.cateCd) return null
    return { cateCd: selectedCate.cateCd, _refreshKey: refreshKey }
  }, [selectedCate?.cateCd, refreshKey])

  // CRUD API
  const { callApi: callCreateBzVal } = useApi<BzValCreateCommand, BzValResponse>({
    api: businessCodeService.createBzVal,
    onError: error =>
      openAlert('오류', `데이터 생성에 실패했습니다.\n${getMessages(error)}`),
  })

  const { callApi: callUpdateBzVal } = useApi<
    { bzValId: string; data: BzValUpdateCommand },
    BzValResponse
  >({
    api: businessCodeService.updateBzVal,
    onError: error =>
      openAlert('오류', `데이터 수정에 실패했습니다.\n${getMessages(error)}`),
  })

  const { callApi: callDeleteBzVal } = useApi<string, boolean>({
    api: businessCodeService.deleteBzVal,
    onError: error =>
      openAlert('오류', `데이터 삭제에 실패했습니다.\n${getMessages(error)}`),
  })

  const handleSave = useCallback(
    async (modifiedRows?: ModifiedRows) => {
      if (!modifiedRows || !selectedCate?.cateCd) {
        openAlert('알림', '저장할 데이터가 없습니다.')
        return
      }
      if (!hasChanges(modifiedRows)) {
        openAlert('알림', '변경된 내용이 없습니다.')
        return
      }

      if (selectedCate.cateCd === TMPLMGMT_CATE_CD) {
        const validationError = validateTmplmgmt(currentBzValRows, modifiedRows)
        if (validationError) {
          openAlert('알림', validationError)
          return
        }
      }

      const { createdRows, updatedRows, deletedRows } = modifiedRows

      try {
        if (createdRows.length > 0) {
          await Promise.all(
            createdRows.map(row =>
              callCreateBzVal(convertRowToBzValCommand(row, selectedCate.cateCd))
            )
          )
        }
        if (updatedRows.length > 0) {
          await Promise.all(
            updatedRows.map(row => {
              const { dataTableIds, originalData, ...cleanRow } = row
              if (!cleanRow.bzValId) return Promise.resolve()
              return callUpdateBzVal({
                bzValId: cleanRow.bzValId,
                data: convertRowToBzValCommand(row, selectedCate.cateCd),
              })
            })
          )
        }
        if (deletedRows.length > 0) {
          await Promise.all(
            deletedRows
              .filter(row => row.bzValId)
              .map(row => callDeleteBzVal(row.bzValId))
          )
        }

        openAlert('성공', '저장되었습니다.')
        setRefreshKey(prev => prev + 1)
      } catch (error) {
        console.error('저장 중 오류 발생:', error)
      }
    },
    [selectedCate, currentBzValRows, callCreateBzVal, callUpdateBzVal, callDeleteBzVal, openAlert]
  )

  const topBtns: DataTableTopBtn[] = useMemo(
    () => [
      { key: 'add', txt: '+ 행 추가', authorities: ['AU_SMM'] },
      { key: 'save', action: handleSave, authorities: ['AU_SMM'] },
    ],
    [handleSave]
  )

  const gridEmptyMessage = useCallback(() => customEmptyMessageThin(), [])

  return {
    selectedCate,
    handleCateSelect,
    handleCateLoaded,
    handleBzValLoaded,
    bzCateColumns,
    dtColumns,
    mergedSearchParam,
    topBtns,
    gridEmptyMessage,
  }
}
