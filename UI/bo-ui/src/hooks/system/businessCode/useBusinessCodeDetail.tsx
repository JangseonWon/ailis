import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import {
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
import useApi from '@hooks/shared/api/useApi'
import { useBusinessCode } from '@hooks/shared/useBusinessCode'
import { useReferenceData } from '@hooks/shared/useReferenceData'
import useSystemCodeStore from '@store/useSystemCodeStore'
import { getMessages } from '@utils/shared/common.utils'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { Checkbox } from 'primereact/checkbox'
import { ColumnEditorOptions } from 'primereact/column'
import { useCallback, useEffect, useMemo, useState } from 'react'

/**
 * 테이블 행 데이터를 BzVal Command 형식으로 변환
 * - dataTableIds, originalData 등 불필요한 필드 제거
 * - itemVal01~10을 null로 정규화
 * @param row - 테이블 행 데이터
 * @param cateCd - 분류코드
 * @returns BzVal Command 객체 (Create/Update 공통)
 */
function convertRowToBzValCommand(
  row: any,
  cateCd: string
): Omit<BzValCreateCommand, 'cateCd'> & { cateCd: string } {
  // dataTableIds, originalData 등 불필요한 필드 제거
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

/**
 * 변경사항 유무 확인
 * @param modifiedRows - 수정된 행 데이터
 * @returns 변경사항이 있으면 true
 */
function hasChanges(modifiedRows: ModifiedRows): boolean {
  const { createdRows, updatedRows, deletedRows } = modifiedRows
  return (
    createdRows.length > 0 || updatedRows.length > 0 || deletedRows.length > 0
  )
}

/**
 * confVal 설정을 기반으로 동적 테이블 컬럼 생성
 * @param activeColumns - 사용 가능한 컬럼 목록 (useYn=true, 정렬된 상태)
 * @param makeCodeOptions - 시스템 코드 옵션 생성 함수
 * @returns 테이블에 표시할 컬럼 정의 배열
 */
function createDynamicColumns(
  activeColumns: BzStndConfType[],
  makeCodeOptions: (cateCd: string) => any[]
): EditorColumnProps[] {
  const columns: EditorColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
  ]

  // activeColumns에 따라 동적으로 컬럼 추가
  activeColumns.forEach((col, index) => {
    const itemValKey =
      `itemVal${String(index + 1).padStart(2, '0')}` as keyof BzValResponse

    const columnDef: EditorColumnProps = {
      header: col.colName,
      field: itemValKey,
      style: { width: `${col.size || 200}px` },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
    }

    // ===== 1. Number 타입 (BSDT_NO) =====
    if (col.type === 'BSDT_NO') {
      columnDef.editorType = 'input'
      columnDef.editor = (options: ColumnEditorOptions) => {
        return (
          <input
            type='number'
            className='p-inputtext p-component'
            value={options.value || ''}
            onChange={e => options.editorCallback?.(e.target.value)}
            placeholder='숫자 입력'
          />
        )
      }
      columnDef.body = (rowData: BzValResponse) => rowData[itemValKey]
    }
    // ===== 2. Date 타입 (BSDT_DT) =====
    else if (col.type === 'BSDT_DT') {
      columnDef.editor = (options: ColumnEditorOptions) => {
        return (
          <input
            type='date'
            className='p-inputtext p-component'
            value={options.value || ''}
            onChange={e => options.editorCallback?.(e.target.value)}
          />
        )
      }
      columnDef.body = (rowData: BzValResponse) => {
        const value = rowData[itemValKey]
        return value || ''
      }
    }
    // ===== 3. Checkbox 타입 (BSDT_CB) =====
    else if (col.type === 'BSDT_CB') {
      columnDef.editor = (options: ColumnEditorOptions) => {
        const checked = options.value === 'true' || options.value === true

        return (
          <div className='px-4' onClick={e => e.stopPropagation()}>
            <Checkbox
              checked={checked}
              onChange={e => {
                options.editorCallback?.(e.checked ?? false)
              }}
            />
          </div>
        )
      }
      columnDef.body = (rowData: BzValResponse) => {
        const value = rowData[itemValKey]
        return value === 'true' || value === true
      }
    }
    // ===== 4. 시스템코드 Select (BSDT_SC 및 하위 타입) =====
    else if (col.type.startsWith('BSDT_SC')) {
      const codeOptions = makeCodeOptions(col.type)

      columnDef.editor = (options: ColumnEditorOptions) => {
        return (
          <FormSelect
            value={options.value}
            options={codeOptions}
            onChange={e => {
              if (options.editorCallback) {
                options.editorCallback(e.value)
              }
            }}
            optionLabel='label'
            optionValue='value'
            showClear
            placeholder='선택하세요'
          />
        )
      }

      columnDef.body = (rowData: BzValResponse) => {
        const value = rowData[itemValKey]
        const option = codeOptions.find(opt => opt.value === value)
        return option ? option.label : value
      }
    }
    // ===== 5. 기준정보 Select (BSDT_SI 및 하위 타입) =====
    else if (col.type.startsWith('BSDT_SI')) {
      const codeOptions = makeCodeOptions(col.type)

      columnDef.editor = (options: ColumnEditorOptions) => {
        return (
          <FormSelect
            value={options.value}
            options={codeOptions}
            onChange={e => {
              if (options.editorCallback) {
                options.editorCallback(e.value)
              }
            }}
            optionLabel='label'
            optionValue='value'
            showClear
            placeholder='선택하세요'
          />
        )
      }

      columnDef.body = (rowData: BzValResponse) => {
        const value = rowData[itemValKey]
        const option = codeOptions.find(opt => opt.value === value)
        return option ? option.label : value
      }
    }
    // ===== 6. Text 타입 (BSDT_TX 및 기타) =====
    else {
      columnDef.editorType = 'input'
      columnDef.body = (rowData: BzValResponse) => rowData[itemValKey]
    }

    columns.push(columnDef)
  })

  // 기본 컬럼 추가
  columns.push({
    header: '사용여부',
    field: 'useYn',
    style: { width: '100px' },
    editorType: 'checkbox',
  })

  return columns
}

/**
 * BusinessCodeDetail 페이지의 비즈니스 로직 및 UI 로직 관리
 * - 데이터 페칭 (선택된 업무코드 조회)
 * - 동적 검색 파라미터 관리
 * - 검색 핸들러 (handleSearch, handleReset)
 * - 동적 컬럼 생성
 *
 * @param businessCd - URL에서 받은 업무코드 (cateCd)
 * @returns 모든 필요한 상태, 핸들러, UI 요소
 */
export const useBusinessCodeDetail = (businessCd?: string) => {
  // useDialog 훅 호출
  const { openAlert } = useDialog(DialogType.CustomDlg)

  // ===== 상태 관리 =====
  const [dynamicSearchParams, setDynamicSearchParams] = useState<
    Record<string, any>
  >({})
  const [refreshKey, setRefreshKey] = useState(0)

  // ===== 데이터 페칭 =====
  const { getBusinessCode, isLoading } = useBusinessCode()

  // 선택된 업무코드 데이터 조회
  const selectedCode = useMemo(() => {
    if (!businessCd) return null
    return getBusinessCode(businessCd)
  }, [businessCd, getBusinessCode])

  // ===== 시스템 코드 =====
  const { getSystemCodes, makeCodeOptions: makeSystemCodeOptions } =
    useSystemCodeStore()

  // 필요한 시스템코드 목록 추출
  const requiredSystemCodes = useMemo(() => {
    const confVal = selectedCode?.confVal || []
    return confVal
      .filter(col => col.type.startsWith('BSDT_SC')) // 시스템코드 타입만 필터링
      .map(col => col.type)
      .filter((code, index, self) => self.indexOf(code) === index) // 중복 제거
  }, [selectedCode?.confVal])

  // 시스템코드 로드
  useEffect(() => {
    if (requiredSystemCodes.length > 0) {
      getSystemCodes(['BSDT', ...requiredSystemCodes])
    }
  }, [requiredSystemCodes, getSystemCodes])

  // ===== 기준정보 데이터 =====
  const { loadReferenceData, makeReferenceOptions } = useReferenceData()

  // 필요한 기준정보 타입 추출
  const requiredReferenceTypes = useMemo(() => {
    const confVal = selectedCode?.confVal || []
    return confVal
      .filter(col => col.type.startsWith('BSDT_SI')) // 기준정보 타입만 필터링
      .map(col => col.type)
      .filter((code, index, self) => self.indexOf(code) === index) // 중복 제거
  }, [selectedCode?.confVal])

  // 기준정보 데이터 로드
  useEffect(() => {
    if (requiredReferenceTypes.length > 0) {
      loadReferenceData(requiredReferenceTypes)
    }
  }, [requiredReferenceTypes, loadReferenceData])

  // ===== 통합 옵션 생성 함수 =====
  const makeCodeOptions = useCallback(
    (type: string) => {
      // 시스템코드 타입
      if (type.startsWith('BSDT_SC')) {
        return makeSystemCodeOptions(type)
      }
      // 기준정보 타입
      else if (type.startsWith('BSDT_SI')) {
        return makeReferenceOptions(type)
      }
      // 기타
      return []
    },
    [makeSystemCodeOptions, makeReferenceOptions]
  )

  // ===== API 호출 (useApi 훅) =====
  // 생성 API
  const { callApi: createBzVal } = useApi<BzValCreateCommand, BzValResponse>({
    api: businessCodeService.createBzVal,
    onError: error => {
      console.error('생성 실패:', getMessages(error))
      openAlert(
        '오류',
        `데이터 생성에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`
      )
    },
  })

  // 수정 API
  const { callApi: updateBzVal } = useApi<
    { bzValId: string; data: BzValUpdateCommand },
    BzValResponse
  >({
    api: businessCodeService.updateBzVal,
    onError: error => {
      console.error('수정 실패:', getMessages(error))
      openAlert(
        '오류',
        `데이터 수정에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`
      )
    },
  })

  // 삭제 API
  const { callApi: deleteBzVal } = useApi<string, boolean>({
    api: businessCodeService.deleteBzVal,
    onError: error => {
      console.error('삭제 실패:', getMessages(error))
      openAlert(
        '오류',
        `데이터 삭제에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`
      )
    },
  })

  // ===== 검색 파라미터 =====
  // 기본 API 검색 파라미터
  const searchParam = useMemo(() => {
    if (!businessCd) return null

    return {
      cateCd: businessCd,
    }
  }, [businessCd])

  // 검색 파라미터 병합 (기본 파라미터 + 동적 검색 파라미터 + refreshKey)
  const mergedSearchParam = useMemo(() => {
    return {
      ...searchParam,
      ...dynamicSearchParams,
      _refreshKey: refreshKey, // ApiDataTable 재조회 트리거
    }
  }, [searchParam, dynamicSearchParams, refreshKey])

  // ===== 이벤트 핸들러 =====
  // 검색 핸들러 - 평탄화된 구조로 그대로 전달
  const handleSearch = useCallback((params: Record<string, any>) => {
    // 빈 값 제거 (선택사항)
    const filteredParams = Object.fromEntries(
      Object.entries(params).filter(
        ([_, value]) => value !== '' && value !== undefined
      )
    )

    setDynamicSearchParams(filteredParams)
    setRefreshKey(prev => prev + 1) // 테이블 재조회
  }, [])

  // 검색 초기화 핸들러
  const handleReset = useCallback(() => {
    setDynamicSearchParams({})
    setRefreshKey(prev => prev + 1) // 테이블 재조회
  }, [])

  // ===== UI 로직 =====
  // confVal에서 사용 가능한 컬럼 추출 (useYn=true, orderNum 순 정렬)
  const activeColumns = useMemo(() => {
    const confVal = selectedCode?.confVal
    return (confVal || [])
      .filter(col => col.useYn)
      .sort((a, b) => a.orderNum - b.orderNum)
  }, [selectedCode?.confVal])

  // ===== CUD 핸들러 =====
  const handleSave = useCallback(
    async (modifiedRows?: ModifiedRows) => {
      if (!modifiedRows || !businessCd) {
        openAlert('알림', '저장할 데이터가 없습니다.')
        return
      }

      // 변경사항 검증
      if (!hasChanges(modifiedRows)) {
        openAlert('알림', '변경된 내용이 없습니다.')
        return
      }

      const { createdRows, updatedRows, deletedRows } = modifiedRows

      try {
        // ===== 1. 생성 처리 =====
        if (createdRows.length > 0) {
          const createPromises = createdRows.map(row =>
            createBzVal(convertRowToBzValCommand(row, businessCd))
          )
          await Promise.all(createPromises)
        }

        // ===== 2. 수정 처리 =====
        if (updatedRows.length > 0) {
          const updatePromises = updatedRows.map(row => {
            const { dataTableIds, originalData, ...cleanRow } = row

            if (!cleanRow.bzValId) {
              console.error('bzValId가 없습니다:', row)
              return Promise.resolve()
            }

            return updateBzVal({
              bzValId: cleanRow.bzValId,
              data: convertRowToBzValCommand(row, businessCd),
            })
          })
          await Promise.all(updatePromises)
        }

        // ===== 3. 삭제 처리 =====
        if (deletedRows.length > 0) {
          const deletePromises = deletedRows
            .filter(row => {
              if (!row.bzValId) {
                console.error('bzValId가 없습니다:', row)
                return false
              }
              return true
            })
            .map(row => deleteBzVal(row.bzValId))

          await Promise.all(deletePromises)
        }

        // 모든 작업 완료 후 한 번만 refresh + 성공 alert
        openAlert('성공', '저장되었습니다.')
        setRefreshKey(prev => prev + 1)
      } catch (error) {
        console.error('저장 중 오류 발생:', error)
      }
    },
    [businessCd, createBzVal, updateBzVal, deleteBzVal, openAlert]
  )

  // 동적으로 컬럼 생성 (별도 함수로 분리하여 가독성 향상)
  const dtColumns: EditorColumnProps[] = useMemo(
    () => createDynamicColumns(activeColumns, makeCodeOptions),
    [activeColumns, makeCodeOptions]
  )

  const topBtns: DataTableTopBtn[] = useMemo(
    () => [
      { key: 'add', txt: '+ 행 추가' },
      { key: 'save', action: handleSave },
    ],
    [handleSave]
  )

  // 그리드 빈 메시지
  const gridEmptyMessage = useCallback(() => customEmptyMessageThin(), [])

  return {
    // 데이터
    selectedCode,
    isLoading,

    // 검색 파라미터
    mergedSearchParam,

    // UI 요소
    dtColumns,
    topBtns,
    gridEmptyMessage,

    // 이벤트 핸들러
    handleSearch,
    handleReset,
  }
}
