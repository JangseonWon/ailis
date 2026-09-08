import {
  CustSearchParam,
  MyCustBasicResponse,
} from '@/core/dto/customer/customer.dto'
import {
  ExcelInfoResponse, // Add this import for handleUpload
  ExcelReqInfoRegisterCommand,
  ExcelReqInfoSearchParam,
  ExcelReqRow,
  IfFieldInfoResponse, // Corrected to import from tst/excelReqInfo.dto
  ProcessUploadResponse,
  TstRequestPayload,
} from '@/core/dto/tst/excelReqInfo.dto'
import { ProcessStatus } from '@/core/enums/tst/ProcessStatus'
import customerService from '@/core/services/customer/customer.service'
import attachFileService from '@/core/services/shared/attachFile.service'
import excelReqInfoService from '@/core/services/tst/excelReqInfo.service'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import * as XLSX from 'xlsx'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { convertPayloadToRawRow } from '@/utils/excelTransform.util'

// API 에러 메시지 해석 - 400 유효성 검증 오류는 fieldErrors를 그대로 보여줌(그냥 "Validation failed..."만 뜨면 뭐가 문제인지 알 수 없음)
function resolveApiError(err: any): string {
  const status = err?.response?.status

  const fieldErrors = err?.response?.data?.fieldErrors
  if (fieldErrors && typeof fieldErrors === 'object') {
    const messages = Object.entries(fieldErrors)
      .map(([field, msg]) => `${field}: ${msg}`)
      .join('\n')
    if (messages) return status ? `[${status}] ${messages}` : messages
  }

  const detail =
    err?.response?.data?.detail ||
    err?.response?.data?.message ||
    err?.message ||
    '알 수 없는 오류'
  return status ? `[${status}] ${detail}` : detail
}

// Helper function to get nested property value from an object using a path string (e.g., 'patNm', 'tstItems[0].tstCd')
const getNestedPropertyValue = (obj: any, path: string): string | undefined => {
  const parts = path.split('.')
  let current = obj
  for (const part of parts) {
    if (current === undefined || current === null) return undefined
    const match = part.match(/(\w+)\[(\d+)\]/)
    if (match) {
      const arrayName = match[1]
      const index = parseInt(match[2], 10)
      if (
        Array.isArray(current[arrayName]) &&
        current[arrayName].length > index
      ) {
        current = current[arrayName][index]
      } else {
        return undefined
      }
    } else {
      current = current[part]
    }
  }
  return current !== undefined && current !== null ? String(current) : undefined
}

// Helper function to set nested property value in an object using a path string
const setNestedPropertyValue = (obj: any, path: string, value: any): void => {
  const parts = path.split('.')
  let current = obj
  for (let i = 0; i < parts.length; i++) {
    const part = parts[i]
    const match = part.match(/(\w+)\[(\d+)\]/)

    if (match) {
      const arrayName = match[1]
      const index = parseInt(match[2], 10)

      if (!Array.isArray(current[arrayName])) {
        current[arrayName] = []
      }
      // Ensure array has enough elements
      while (current[arrayName].length <= index) {
        current[arrayName].push({})
      }
      if (i === parts.length - 1) {
        current[arrayName][index] = value
      } else {
        current = current[arrayName][index]
      }
    } else {
      if (i === parts.length - 1) {
        current[part] = value
      } else {
        if (typeof current[part] !== 'object' || current[part] === null) {
          current[part] = {}
        }
        current = current[part]
      }
    }
  }
}

// 셀 편집/붙여넣기 공통: 필드 하나의 새 값을 payload에 반영 (parsedPayload를 직접 mutate)
const applyFieldValueToPayload = (
  parsedPayload: any,
  field: IfFieldInfoResponse,
  newValue: string
): void => {
  if (field.colType === 'CT_REF' && field.statDtlCd) {
    const refItems = Array.isArray(parsedPayload.refItems)
      ? [...parsedPayload.refItems]
      : []
    const existingIdx = refItems.findIndex(
      (r: any) => r.refCd === field.statDtlCd
    )
    if (existingIdx >= 0) {
      refItems[existingIdx] = { ...refItems[existingIdx], refCont: newValue }
    } else {
      refItems.push({ refCd: field.statDtlCd, refCont: newValue })
    }
    parsedPayload.refItems = refItems
  } else if (field.colType === 'CT_TST') {
    // 검사코드는 1행 = 1코드(거래처검사코드 매핑이 1:1)라서 배열이지만 실질적으로 단일값
    const existing = Array.isArray(parsedPayload.tstItems)
      ? parsedPayload.tstItems[0]
      : undefined
    const tstCd = String(newValue).trim()
    parsedPayload.tstItems = tstCd
      ? [existing ? { ...existing, tstCd } : { tstCd, spcmCd: null }]
      : []
  } else if (field.targetPath) {
    setNestedPropertyValue(parsedPayload, field.targetPath, newValue)
  }
}

// 검색창 DTO
interface SearchFormValues {
  transStartDt?: string | null
  transEndDt?: string | null
  custCdNm?: string
  reqYn?: 'Y' | 'N' | 'A' // A: All
}

// 검색창 초기값
const initialSearchValues: SearchFormValues = {
  transStartDt: dayjs().subtract(2, 'week').format('YYYY-MM-DD'), // 2주 전
  transEndDt: dayjs().format('YYYY-MM-DD'), // 오늘
  custCdNm: '',
  reqYn: 'A',
}

// Define the type for a processed Excel row in the UI
export interface ProcessedExcelRow extends ExcelReqRow {
  // Extend existing ExcelReqRow
  _uiKey: string // Unique key for UI rendering
  reqNo: string // Request number for grouping (ensure it's always available)
  procStatCd: ProcessStatus // Override procStatCd to use enum
  errMsg?: string
  originalData: any // Original data from Excel row
  payload: any // Transformed payload to send to backend (JSON object, not string)
  cells: { [key: number]: any } // Intermediate storage for cell values by colIdx
}

// Props for the useExcelRequest hook
interface UseExcelRequestProps {
  searchValues: SearchFormValues
  selectedCust: MyCustBasicResponse | null
  // Add other props from ExcelRequest.tsx that useExcelRequest needs
}

export function useExcelRequest(props: UseExcelRequestProps) {
  // Modified function signature
  const { selectedCust: propSelectedCust, searchValues: propSearchValues } =
    props // Destructure props
  const fileInputRef = useRef<HTMLInputElement>(null)

  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    searchValues: SearchFormValues
    selectedCust: MyCustBasicResponse | null
    custSearchParams: CustSearchParam | undefined
    fileHistoryParams: ExcelReqInfoSearchParam | undefined
  }>({ version: 1 })

  // ===================================================================================
  // Services & Dialogs
  // ===================================================================================
  const { openAlert, openConfirm, openDialog } = useDialog(DialogType.CustomDlg)
  const customerApiService = customerService
  const excelReqInfoApiService = excelReqInfoService

  // ===================================================================================
  // State
  // ===================================================================================
  // Search
  const [searchValues, setSearchValues] =
    useState<SearchFormValues>(propSearchValues) // Initialize from props
  const [custSearchParams, setCustSearchParams] = useState<
    CustSearchParam | undefined
  >(undefined)
  const [isProcessing, setIsProcessing] = useState<boolean>(false) // 엑셀 처리 로딩 상태
  const [isDownloading, setIsDownloading] = useState<boolean>(false) // 파일 다운로드 로딩 상태

  // Customer Table
  const [selectedCust, setSelectedCust] = useState<MyCustBasicResponse | null>(
    propSelectedCust // Initialize from props
  )

  // File History Table
  const [fileHistoryParams, setFileHistoryParams] = useState<
    ExcelReqInfoSearchParam | undefined
  >(undefined)
  const [selectedFile, setSelectedFile] = useState<ExcelInfoResponse | null>(
    null
  )
  const [selectedFiles, setSelectedFiles] = useState<ExcelInfoResponse[]>([])

  // Request Info Table
  const [reqRows, setReqRows] = useState<ProcessedExcelRow[]>([]) // Use ProcessedExcelRow[]
  const [selectedReqRows, setSelectedReqRows] = useState<ExcelReqRow[]>([])
  // 붙여넣기 대상 행(들) - 편집 가능 여부와 무관하게 행 아무 곳이나 드래그하면 지정됨
  const [selectedPasteRowKeys, setSelectedPasteRowKeys] = useState<Set<string>>(
    new Set()
  )
  const gridContainerRef = useRef<HTMLDivElement>(null)
  const hoveredRowIndexRef = useRef<number | null>(null)
  const dragAnchorRowIndexRef = useRef<number | null>(null)
  const isDraggingRef = useRef(false)

  // 동적 컬럼 관련
  const [fieldInfos, setFieldInfos] = useState<IfFieldInfoResponse[]>([])
  const fieldFetchSeqRef = useRef(0) // Race condition guard

  // Batch Apply
  const [batchTstReqDt, setBatchTstReqDt] = useState<Date | null>(new Date())
  const [batchSpcmCd, setBatchSpcmCd] = useState<string>('')

  // ===================================================================================
  // 동적 컬럼 생성 함수
  // ===================================================================================
  const buildRequestColumns = useCallback(
    (
      fields: IfFieldInfoResponse[],
      isLocked: boolean,
      reqCreateDtime: string | null = null
    ): ColumnProps[] => {
      // 동적 컬럼 (fieldInfos 기반) - API 호출 데이터
      const dynamicColumns: ColumnProps[] = fields.map(field => {
        const colIdx = field.colIdx ?? 0
        const column: ColumnProps = {
          header: field.ifFieldNm,
          field: field.ifFieldInfoId, // 유니크 key로 ifFieldInfoId 사용
          sortable: true,
          sortField: `cells.${colIdx}`,
          body: (rowData: ProcessedExcelRow) => {
            // Use ProcessedExcelRow
            if (colIdx <= 0) return ''
            // _rawRow에서 해당 컬럼 인덱스의 값 표시 (1-based → 0-based)
            const rawValue = rowData.cells?.[colIdx] // Use processedRow.cells for display
            return rawValue !== undefined && rawValue !== null
              ? String(rawValue)
              : ''
          },
        }

        // 의뢰생성 완료된 파일(reqCreateYn)은 편집 자체를 막음
        if (!isLocked && colIdx > 0) {
          column.editor = (options: any) => {
            // PrimeReact는 편집 중 값을 options.value(셀 로컬 편집 상태)에 누적해서 넘겨줌.
            // 아직 한 글자도 안 쳐서 options.value가 없을 때만 기존 셀 값으로 초기화.
            const currentValue =
              options.value !== undefined && options.value !== null
                ? options.value
                : ((options.rowData as ProcessedExcelRow).cells?.[colIdx] ?? '')
            return (
              <input
                className='p-inputtext p-component w-full'
                type='text'
                value={currentValue}
                onChange={e => options.editorCallback(e.target.value)}
                onInput={e => e.stopPropagation()}
                onKeyDown={e => e.stopPropagation()}
              />
            )
          }
        }

        return column
      })

      // 차트번호(hospChartNo) 컬럼 바로 왼쪽에 의뢰번호(자동채번) 컬럼 동적 삽입
      // - 거래처마다 hospChartNo의 위치(colIdx)가 달라서 고정 인덱스로 넣을 수 없음
      const hospChartNoIdx = fields.findIndex(
        f => f.targetPath === 'hospChartNo'
      )
      if (hospChartNoIdx >= 0) {
        dynamicColumns.splice(hospChartNoIdx, 0, {
          header: '의뢰번호',
          field: 'tstReqNo',
          sortable: true,
          body: (rowData: ProcessedExcelRow) => rowData.tstReqNo ?? '-',
        })
      }

      // 고정 컬럼 (행번호, 처리상태, 오류메시지)
      const fixedColumns: ColumnProps[] = [
        {
          header: '행번호',
          field: 'rowNo',
          sortable: true,
          style: { width: '60px' },
        },
        {
          header: '처리상태',
          field: 'procStatCd',
          sortable: true,
          style: { width: '80px' },
          body: (rowData: ProcessedExcelRow) => {
            // Use ProcessedExcelRow
            const status = rowData.procStatCd
            const statusMap: Record<
              ProcessStatus, // Use ProcessStatus as key type
              { label: string; className: string }
            > = {
              [ProcessStatus.VALID_OK]: {
                // Use enum member
                label: '정상',
                className: 'text-green-600 font-medium',
              },
              [ProcessStatus.VALID_FAIL]: {
                // Use enum member
                label: '검증실패',
                className: 'text-orange-600 font-medium',
              },
              [ProcessStatus.ERROR]: {
                // Use enum member
                label: '오류',
                className: 'text-red-600 font-bold',
              },
            }
            const statusInfo = statusMap[status] || {
              label: status || '-',
              className: '',
            }
            return (
              <span className={statusInfo.className}>{statusInfo.label}</span>
            )
          },
        },
        {
          header: '오류메시지',
          field: 'errMsg',
          sortable: true,
          bodyStyle: { textAlign: 'left' },
          body: (rowData: ProcessedExcelRow) => {
            // Use ProcessedExcelRow
            if (!rowData.errMsg) return '-'
            return (
              <span className='text-red-600' title={rowData.errMsg}>
                {rowData.errMsg}
              </span>
            )
          },
        },
        {
          header: '의뢰일자',
          field: 'tstReqDt',
          sortable: true,
          style: { width: '110px' },
          // 의뢰등록 전에는 값을 표시하지 않음 - 실제 등록 시점(reqCreateDtime)에만 확정된 의뢰일자로 취급
          body: () =>
            isLocked && reqCreateDtime
              ? dayjs(reqCreateDtime).format('YYYY-MM-DD')
              : '-',
        },
      ]

      // 순서: 고정 컬럼(행번호, 처리상태, 오류메시지) → 동적 컬럼(API 데이터)
      // 오류메시지를 스크롤 없이 바로 볼 수 있도록 앞에 배치 (FO와 동일한 순서)
      return [...fixedColumns, ...dynamicColumns]
    },
    []
  )

  // 의뢰생성 완료된 파일은 편집 불가
  const isReqLocked = selectedFile?.reqCreateYn === true

  const reqRowsColumns = useMemo(
    () =>
      buildRequestColumns(
        fieldInfos,
        isReqLocked,
        selectedFile?.reqCreateDtime ?? null
      ),
    [fieldInfos, isReqLocked, selectedFile, buildRequestColumns]
  )

  // ===================================================================================
  // Effect Hooks
  // ===================================================================================
  // 고객 선택 시 필드 설정 조회
  useEffect(() => {
    if (selectedCust) {
      // 요청 순서 증가 (race condition guard)
      const currentSeq = ++fieldFetchSeqRef.current

      // 필드 설정 조회
      customerService
        .getExcelFieldsByCustCd(selectedCust.custCd)
        .then(res => {
          // 최신 요청인 경우에만 상태 업데이트
          if (currentSeq === fieldFetchSeqRef.current) {
            setFieldInfos(res.data)
          }
        })
        .catch(err => {
          console.error('필드 설정 조회 실패:', err)
          // 오류 시에도 최신 요청인 경우에만 초기화
          if (currentSeq === fieldFetchSeqRef.current) {
            setFieldInfos([])
          }
        })

      // 기존 로직 유지
      setFileHistoryParams({ custCd: selectedCust.custCd })
      setSelectedFile(null) // 파일 선택 초기화
      setSelectedFiles([]) // 파일 다중 선택 초기화
      setReqRows([]) // 의뢰정보 초기화
    } else {
      setFileHistoryParams(undefined)
      setSelectedFile(null)
      setSelectedFiles([])
      setReqRows([])
      setFieldInfos([])
    }
  }, [selectedCust, excelReqInfoApiService]) // Added excelReqInfoApiService to deps

  // Note: props는 초기값으로만 사용하고, 이후에는 훅 내부에서 관리
  // 동기화 useEffect 제거 - 매 렌더링마다 새 객체가 전달되어 입력값이 초기화되는 문제 방지

  // Helper to perform regex validation and normalization
  const validateAndNormalizeField = useCallback(
    (
      value: any,
      ifFieldExps?: string,
      ifFieldNm?: string
    ): { normalizedValue: any; isValid: boolean; errorMsg?: string } => {
      if (!ifFieldExps) {
        return { normalizedValue: value, isValid: true } // No validation if regex is null/empty
      }

      try {
        // The backend sends regex directly, so we use new RegExp
        const regex = new RegExp(ifFieldExps)
        const match = String(value).match(regex)

        if (match && match[1] !== undefined) {
          // Success: return captured group for normalization
          return { normalizedValue: match[1], isValid: true }
        } else {
          // Match failed: return error message
          return {
            normalizedValue: value,
            isValid: false,
            errorMsg: `${ifFieldNm}의 데이터가 잘못되었습니다.`, // Common error message
          }
        }
      } catch (e) {
        console.error(
          'Invalid regex or regex processing error:',
          ifFieldExps,
          e
        )
        // Handle cases where ifFieldExps itself is an invalid regex (e.g., malformed)
        return {
          normalizedValue: value,
          isValid: false,
          errorMsg: `${ifFieldNm}의 데이터가 잘못되었습니다. (정규식 처리 오류)`,
        }
      }
    },
    []
  )

  // ===================================================================================
  // ===================================================================================
  // Draft restore / save
  // ===================================================================================
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setSearchValues(draft.searchValues)
      setSelectedCust(draft.selectedCust)
      setCustSearchParams(draft.custSearchParams)
      setFileHistoryParams(draft.fileHistoryParams)
    }
    isDraftReadyRef.current = true
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      searchValues,
      selectedCust,
      custSearchParams,
      fileHistoryParams,
    })
  }, [
    searchValues,
    selectedCust,
    custSearchParams,
    fileHistoryParams,
    saveDraft,
  ])

  // Handlers - Search
  // ===================================================================================

  const handleSearchChange = useCallback(
    (
      e: React.ChangeEvent<
        HTMLInputElement | HTMLSelectElement | { name?: string; value: unknown }
      >
    ) => {
      const { name, value } = e.target
      if (name) {
        setSearchValues(prev => ({ ...prev, [name]: value }))
      }
    },
    []
  )

  const handleSearch = useCallback(() => {
    setCustSearchParams({
      custCdNm: searchValues.custCdNm,
      // TODO: 전송일자, 의뢰여부 파라미터 추가
    })
  }, [searchValues])

  const handleInitialize = useCallback(() => {
    setSearchValues(initialSearchValues)
    setCustSearchParams(undefined)
  }, [])

  // ===================================================================================
  // Handlers - Tables & Main Logic
  // =======================================================  ============================

  // 고객정보 테이블 행 선택 핸들러
  const handleSelectCust = useCallback(
    (cust: MyCustBasicResponse | null) => {
      // Always set selectedCust (guarantees row highlighting)
      setSelectedCust(cust)
    },
    [] // Dependencies adjusted to match new selectedCust management
  )

  // "엑셀등록" 버튼 클릭 핸들러
  const handleOpenUpload = useCallback(() => {
    if (!selectedCust) {
      openAlert('알림', '먼저 고객을 선택해주세요.')
      return
    }
    // TODO: 파일 업로드 Dialog/UI 열기
    // 임시로 input click 처리
    fileInputRef.current?.click()
  }, [selectedCust, openAlert])

  // 파일 업로드 처리
  const handleUpload = useCallback(
    async (files: File[]) => {
      if (!selectedCust?.custCd) {
        openAlert('알림', '고객을 먼저 선택해주세요.')
        return
      }
      if (files.length === 0) return

      setIsProcessing(true)
      try {
        const file = files[0]
        const custCd = selectedCust.custCd

        // 1. base-service에 물리적 파일 업로드
        const uploadResult = await attachFileService.uploadFile({
          file: file,
          fileType: 'REQ_EXCEL',
        })
        const tempFileInfo = uploadResult.data // 임시 파일 정보

        // 2. 메타데이터 저장 및 그룹 생성 요청
        // AttachedFileCreateCommand 형식에 맞게 명시적으로 매핑
        const saveResult = await attachFileService.saveAttachedFiles({
          attachedFileGroupId: null,
          newFiles: [
            {
              uploadType: 'REQ_EXCEL',
              filePath: tempFileInfo.filePath,
              orgFileName: tempFileInfo.orgFileName,
              realFileName: tempFileInfo.realFileName,
              fileExtension: tempFileInfo.fileExtension,
              fileSize: tempFileInfo.fileSize,
              mimeType: tempFileInfo.mimeType,
              useYn: true,
            },
          ],
        })
        const atchFileGrupId = saveResult.data.attachedFileGroupId // 최종 그룹 ID

        // 3. req-service의 통합 API 호출 (엑셀 파싱 및 DB 저장)
        const processResponse = await excelReqInfoApiService.processUpload(
          custCd,
          atchFileGrupId
        )

        const {
          excelInfoId,
          summary,
          rows: rawBackendProcessedRows,
        } = processResponse.data // Renamed to avoid confusion

        const processedRows: ProcessedExcelRow[] = []
        for (const rawBackendRow of rawBackendProcessedRows) {
          const parsedPayload = JSON.parse(rawBackendRow.payload) // 백엔드에서 변환된 payload 객체

          // 백엔드에서 받은 procStatCd, errMsg 사용
          const backendProcStatCd = rawBackendRow.procStatCd as ProcessStatus
          const backendErrMsg = rawBackendRow.errMsg ?? undefined

          // cells 객체 생성: colIdx를 키로 하여 값 저장 (CT_REF 타입 특별 처리)
          const cells: { [key: number]: any } = {}
          for (const field of fieldInfos) {
            if (!field.colIdx || field.colIdx <= 0) continue

            let value: any

            if (field.colType === 'CT_REF' && field.statDtlCd) {
              // CT_REF: statDtlCd로 매칭되는 refItem의 refCont 값 추출
              const refItems = parsedPayload.refItems
              if (Array.isArray(refItems)) {
                const matchedItem = refItems.find(
                  (refItem: any) => refItem?.refCd === field.statDtlCd
                )
                value = matchedItem?.refCont
              }
            } else if (field.colType === 'CT_TST') {
              // CT_TST: 모든 tstItems의 tstCd를 join
              const tstItems = parsedPayload.tstItems
              if (Array.isArray(tstItems)) {
                value = tstItems
                  .map((tstItem: any) => tstItem?.tstCd)
                  .filter((v: any) => v !== undefined && v !== null && v !== '')
                  .join(', ')
              }
            } else if (field.targetPath) {
              // CT_DIRECT 또는 기타: targetPath로 값 추출
              value = getNestedPropertyValue(parsedPayload, field.targetPath)
            }

            if (value !== undefined) {
              cells[field.colIdx] = value
            }
          }

          const processedRow: ProcessedExcelRow = {
            excelReqInfoId: rawBackendRow.excelReqInfoId,
            excelInfoId: excelInfoId,
            tstReqDt: parsedPayload.tstReqDt || '',
            rowNo: rawBackendRow.rowNo,
            procStatCd: backendProcStatCd, // 백엔드 검증 결과 사용
            errMsg: backendErrMsg,
            tstReqNo: null,
            payload: parsedPayload, // 백엔드에서 받은 payload 그대로 사용
            creator: '',
            createDtime: '',
            updater: '',
            updateDtime: '',
            _uiKey: `processed-${excelInfoId}-${rawBackendRow.rowNo}`,
            _isNew: false,
            _parsedPayload: parsedPayload,
            _rawRow: convertPayloadToRawRow(parsedPayload, fieldInfos),
            originalData: parsedPayload,
            reqNo: parsedPayload.reqNo,
            cells,
          }

          processedRows.push(processedRow)
        }

        setReqRows(processedRows)
        setSelectedReqRows([])

        const finalFailCount = processedRows.filter(
          r =>
            r.procStatCd === ProcessStatus.VALID_FAIL ||
            r.procStatCd === ProcessStatus.ERROR
        ).length
        if (finalFailCount > 0) {
          openAlert(
            '검증 실패',
            `엑셀 처리 완료. (총 ${processedRows.length}건 중 ${finalFailCount}건 실패)\n\n의뢰 정보를 확인해주세요.`
          )
        } else {
          openAlert(
            '성공',
            `엑셀 파일이 성공적으로 처리되었습니다. (총 ${processedRows.length}건)\n\n의뢰 정보를 확인해주세요.`
          )
        }

        // 파일 이력 갱신
        setFileHistoryParams({ custCd: custCd })
        setSelectedFile(prev => (prev ? { ...prev, reqCreateYn: false } : null))
      } catch (error: any) {
        console.error('파일 업로드 및 처리 오류:', error)
        const errorMsg =
          error?.response?.data?.message || error?.message || '알 수 없는 오류'
        openAlert('오류', `파일 처리 실패: ${errorMsg}`)
      } finally {
        setIsProcessing(false)
        if (fileInputRef.current) {
          fileInputRef.current.value = ''
        }
      }
    },
    [
      selectedCust,
      openAlert,
      excelReqInfoApiService,
      attachFileService,
      setFileHistoryParams,
      fieldInfos,
    ]
  )
  // 파일의 의뢰정보 불러오기
  const handleLoadReqRowsByFile = useCallback(
    async (excelInfoId: string) => {
      try {
        const response =
          await excelReqInfoApiService.getExcelReqInfosByExcelInfoId(
            excelInfoId
          )
        // payload 객체를 fieldInfos 기준으로 배열로 변환하여 _rawRow에 저장
        const loadedRows: ProcessedExcelRow[] = response.data.map(item => {
          const parsedPayload = JSON.parse(item.payload)
          // cells 객체 생성: colIdx를 키로 하여 값 저장 (CT_REF 타입 특별 처리)
          const cells: { [key: number]: any } = {}
          for (const field of fieldInfos) {
            if (!field.colIdx || field.colIdx <= 0) continue

            let value: any

            if (field.colType === 'CT_REF' && field.statDtlCd) {
              // CT_REF: statDtlCd로 매칭되는 refItem의 refCont 값 추출
              const refItems = parsedPayload.refItems
              if (Array.isArray(refItems)) {
                const matchedItem = refItems.find(
                  (refItem: any) => refItem?.refCd === field.statDtlCd
                )
                value = matchedItem?.refCont
              }
            } else if (field.colType === 'CT_TST') {
              // CT_TST: 모든 tstItems의 tstCd를 join
              const tstItems = parsedPayload.tstItems
              if (Array.isArray(tstItems)) {
                value = tstItems
                  .map((tstItem: any) => tstItem?.tstCd)
                  .filter((v: any) => v !== undefined && v !== null && v !== '')
                  .join(', ')
              }
            } else if (field.targetPath) {
              // CT_DIRECT 또는 기타: 기존 로직 사용
              value = getNestedPropertyValue(parsedPayload, field.targetPath)
            }

            if (value !== undefined) {
              cells[field.colIdx] = value
            }
          }
          return {
            ...item,
            _uiKey: `loaded-${item.excelReqInfoId}`,
            _isNew: false,
            _parsedPayload: parsedPayload,
            _rawRow: convertPayloadToRawRow(parsedPayload, fieldInfos),
            originalData: parsedPayload, // 저장된 payload를 originalData로 사용
            reqNo: parsedPayload.reqNo,
            cells,
            procStatCd: item.procStatCd as ProcessStatus,
            errMsg: item.errMsg ?? undefined,
          }
        })
        setReqRows(loadedRows)
      } catch (error) {
        openAlert('오류', '의뢰정보를 불러오는 데 실패했습니다.')
      }
    },
    [openAlert, fieldInfos]
  )

  // 파일정보 테이블 행 선택 핸들러
  const handleSelectFile = useCallback(
    (file: ExcelInfoResponse | null) => {
      setSelectedFile(file)
      // 파일 선택 시 바로 의뢰정보 로드
      if (file?.excelInfoId) {
        handleLoadReqRowsByFile(file.excelInfoId)
      } else {
        setReqRows([])
      }
    },
    [handleLoadReqRowsByFile]
  )

  // 의뢰정보 셀 편집 완료 핸들러
  // BO의 공용 ApiDataTable은 컬럼별이 아닌 테이블 레벨 onCellEditComplete 하나로만
  // 편집 이벤트를 전달하므로, event.field(ifFieldInfoId)로 대상 필드를 역으로 찾는다.
  const handleCellEdit = useCallback(
    (event: any) => {
      const { rowIndex, field, newValue } = event
      if (newValue === undefined) return

      const matchedField = fieldInfos.find(f => f.ifFieldInfoId === field)
      if (!matchedField || !matchedField.colIdx) return
      const colIdx = matchedField.colIdx

      setReqRows(prev =>
        prev.map((row, idx) => {
          if (idx !== rowIndex) return row

          const newCells = { ...row.cells, [colIdx]: newValue }
          const parsedPayload = { ...(row._parsedPayload ?? {}) }
          applyFieldValueToPayload(parsedPayload, matchedField, newValue)

          return {
            ...row,
            cells: newCells,
            payload: parsedPayload,
            _parsedPayload: parsedPayload,
            _isModified: true,
          }
        })
      )
    },
    [fieldInfos]
  )

  // 행에 마우스가 들어올 때: hover 위치 기록 + 드래그 중이면 범위 확장
  const handleRowMouseEnter = useCallback(
    (e: any) => {
      hoveredRowIndexRef.current = e.index
      if (!isDraggingRef.current || dragAnchorRowIndexRef.current === null)
        return
      const start = Math.min(dragAnchorRowIndexRef.current, e.index)
      const end = Math.max(dragAnchorRowIndexRef.current, e.index)
      setSelectedPasteRowKeys(
        new Set(reqRows.slice(start, end + 1).map(r => r._uiKey))
      )
    },
    [reqRows]
  )

  const handleRowMouseLeave = useCallback(() => {
    hoveredRowIndexRef.current = null
  }, [])

  // 그리드 영역 mousedown: 드래그 시작점 지정 (행 아무 곳이나, 편집 가능 여부와 무관)
  const handleGridMouseDown = useCallback(() => {
    const anchor = hoveredRowIndexRef.current
    if (anchor === null || !reqRows[anchor]) {
      setSelectedPasteRowKeys(new Set())
      return
    }
    isDraggingRef.current = true
    dragAnchorRowIndexRef.current = anchor
    setSelectedPasteRowKeys(new Set([reqRows[anchor]._uiKey]))
  }, [reqRows])

  // 마우스를 그리드 밖에서 놓아도 드래그가 끝나도록 document 전체에 mouseup 감지
  useEffect(() => {
    const onMouseUp = () => {
      isDraggingRef.current = false
    }
    document.addEventListener('mouseup', onMouseUp)
    return () => document.removeEventListener('mouseup', onMouseUp)
  }, [])

  // 그리드 바깥(배경) 클릭 시 하이라이트 해제
  useEffect(() => {
    const onDocumentClick = (e: MouseEvent) => {
      if (!gridContainerRef.current) return
      if (!gridContainerRef.current.contains(e.target as Node)) {
        setSelectedPasteRowKeys(new Set())
      }
    }
    document.addEventListener('click', onDocumentClick)
    return () => document.removeEventListener('click', onDocumentClick)
  }, [])

  // 엑셀에서 복사한 데이터를 그리드에 붙여넣기
  // 시작점: 드래그로 지정한 행(들) 중 가장 위 행(초록색 강조) + 편집 가능한 첫 번째 컬럼부터. 지정된 행이 없으면 맨 위부터.
  const handlePaste = useCallback(
    (event: React.ClipboardEvent) => {
      if (isReqLocked || reqRows.length === 0 || fieldInfos.length === 0) return

      const text = event.clipboardData.getData('text/plain')
      if (!text.includes('\t') && !text.includes('\n')) return // 단일 셀은 기본 동작

      event.preventDefault()

      const pastedRows = text
        .split('\n')
        .filter(line => line.trim())
        .map(line => line.split('\t'))

      const sortedFields = [...fieldInfos].sort(
        (a, b) => (a.colIdx ?? 0) - (b.colIdx ?? 0)
      )

      const selectedIndexes = Array.from(selectedPasteRowKeys)
        .map(key => reqRows.findIndex(r => r._uiKey === key))
        .filter(idx => idx >= 0)
      const anchorRowIndex =
        selectedIndexes.length > 0 ? Math.min(...selectedIndexes) : 0

      setReqRows(prev => {
        const updated = [...prev]
        pastedRows.forEach((pastedCols, pasteRowOffset) => {
          const rowIdx = anchorRowIndex + pasteRowOffset
          if (rowIdx >= updated.length) return // 기존 row 수를 초과하면 무시
          const row = updated[rowIdx]
          const newCells = { ...row.cells }
          const parsedPayload = { ...(row._parsedPayload ?? {}) }

          pastedCols.forEach((val, colOffset) => {
            const field = sortedFields[colOffset]
            if (!field || !field.colIdx) return
            newCells[field.colIdx] = val
            applyFieldValueToPayload(parsedPayload, field, val)
          })

          updated[rowIdx] = {
            ...row,
            cells: newCells,
            payload: parsedPayload,
            _parsedPayload: parsedPayload,
            _isModified: true,
          }
        })
        return updated
      })
    },
    [reqRows, fieldInfos, isReqLocked, selectedPasteRowKeys]
  )

  // 수정된 행만 모아서 재검증 + 저장 (불필요한 API 호출 방지)
  const handleRevalidate = useCallback(async () => {
    const modifiedRows = reqRows.filter(r => r._isModified)
    if (modifiedRows.length === 0) {
      openAlert('알림', '수정된 행이 없습니다.')
      return
    }

    const excelInfoId = modifiedRows[0].excelInfoId
    try {
      const res = await excelReqInfoApiService.revalidateRows({
        excelInfoId,
        rows: modifiedRows.map(r => ({
          excelReqInfoId: r.excelReqInfoId,
          rowNo: r.rowNo,
          cells: r.cells,
        })),
      })

      const updatedByRowNo = new Map(res.data.rows.map(row => [row.rowNo, row]))
      setReqRows(prev =>
        prev.map(row => {
          const updated = updatedByRowNo.get(row.rowNo)
          if (!updated) return row
          const parsedPayload = JSON.parse(updated.payload)
          return {
            ...row,
            procStatCd: updated.procStatCd as ProcessStatus,
            errMsg: updated.errMsg ?? undefined,
            payload: parsedPayload,
            _parsedPayload: parsedPayload,
            _isModified: false,
          }
        })
      )

      const { totalRowCount, failRowCount } = res.data.summary
      openAlert(
        '검증 완료',
        `수정된 ${totalRowCount}건 중 ${failRowCount}건 실패`
      )
    } catch (error: any) {
      openAlert('오류', `검증 실패: ${resolveApiError(error)}`)
    }
  }, [reqRows, openAlert, excelReqInfoApiService])

  // 파일 다운로드
  const handleDownloadFile = useCallback(async () => {
    if (!selectedFile) {
      openAlert('알림', '다운로드할 파일을 선택해주세요.')
      return
    }
    if (!selectedFile.atchFileGrupId) {
      openAlert('알림', '파일에 연결된 그룹 ID가 없어 다운로드할 수 없습니다.')
      return
    }

    setIsDownloading(true)
    try {
      const response = await attachFileService.downloadFileByGroupId(
        selectedFile.atchFileGrupId
      )

      const url = URL.createObjectURL(response.data)
      const a = document.createElement('a')
      a.href = url
      a.download = selectedFile.uploadFileNm // 원본 파일명으로 다운로드
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
    } catch (error: any) {
      console.error('File download error:', error)
      openAlert('오류', `파일 다운로드에 실패했습니다: ${error.message}`)
    } finally {
      setIsDownloading(false)
    }
  }, [selectedFile, openAlert])

  // 엑셀 양식(템플릿) 다운로드
  const handleDownloadTemplate = useCallback(() => {
    if (!selectedCust) {
      openAlert('알림', '고객을 먼저 선택해주세요.')
      return
    }
    if (fieldInfos.length === 0) {
      openAlert('알림', '필드 설정이 없습니다.')
      return
    }

    // fieldInfos에서 헤더 추출 (고정 컬럼 제외)
    const headers = fieldInfos.map(f => f.ifFieldNm)

    // xlsx로 빈 엑셀 생성 (헤더만)
    const ws = XLSX.utils.aoa_to_sheet([headers])
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, 'Sheet1')

    // 다운로드
    const fileName = `${selectedCust.custNm}_양식_${dayjs().format('YYYYMMDD')}.xlsx`
    XLSX.writeFile(wb, fileName)
  }, [selectedCust, fieldInfos, openAlert])

  // 파일 삭제
  const handleDeleteFiles = useCallback(async () => {
    if (selectedFiles.length === 0) {
      openAlert('알림', '삭제할 파일을 선택해주세요.')
      return
    }

    openConfirm(
      '확인',
      `선택한 ${selectedFiles.length}개 파일을 삭제하시겠습니까?`,
      async () => {
        try {
          const excelInfoIds = selectedFiles.map(f => f.excelInfoId) as string[]
          const response =
            await excelReqInfoApiService.deleteExcelInfos(excelInfoIds)

          const { deletedCount, skippedCount, skippedItems } = response.data

          // 결과 메시지 생성
          let message = `${deletedCount}건 삭제 완료`
          if (skippedCount > 0) {
            const skippedReasons = skippedItems
              .map(item => `  - ${item.excelInfoId}: ${item.reason}`)
              .join('\n')
            message += `\n\n[스킵된 항목: ${skippedCount}건]\n${skippedReasons}`
          }

          openAlert('삭제 결과', message)

          // 상태 초기화 및 테이블 갱신
          setSelectedFiles([])
          setSelectedFile(null)
          setReqRows([])
          if (selectedCust) {
            setFileHistoryParams({ custCd: selectedCust.custCd })
          }
        } catch (error: any) {
          console.error('파일 삭제 오류:', error)
          openAlert(
            '오류',
            `삭제 실패: ${error.response?.data?.detail || error.message}`
          )
        }
      }
    )
  }, [
    selectedFiles,
    selectedCust,
    openAlert,
    openConfirm,
    excelReqInfoApiService,
  ])

  // 의뢰정보 행 삭제
  const handleDeleteReqRows = useCallback(async () => {
    if (selectedReqRows.length === 0) {
      openAlert('알림', '삭제할 행을 선택해주세요.')
      return
    }

    openConfirm(
      '확인',
      `선택한 ${selectedReqRows.length}개 행을 삭제하시겠습니까?`,
      async () => {
        try {
          // 서버에 저장된 행만 API 호출
          const savedRows = selectedReqRows.filter(row => row.excelReqInfoId)
          for (const row of savedRows) {
            await excelReqInfoApiService.deleteExcelReqInfo(row.excelReqInfoId)
          }

          // 선택된 행 제거
          const updatedRows = reqRows.filter(
            row =>
              !selectedReqRows.some(selected => selected._uiKey === row._uiKey)
          )
          setReqRows(updatedRows)
          setSelectedReqRows([])

          openAlert('성공', `${selectedReqRows.length}개 행이 삭제되었습니다.`)
        } catch (error: any) {
          console.error('행 삭제 오류:', error)
          openAlert(
            '오류',
            `삭제 실패: ${error.response?.data?.detail || error.message || '알 수 없는 오류'}`
          )
        }
      }
    )
  }, [selectedReqRows, reqRows, openAlert, openConfirm, excelReqInfoApiService])

  // 최종 의뢰등록 (registerExcelRequest)
  const handleSubmit = useCallback(async () => {
    // 1. 초기 상태 확인
    if (reqRows.length === 0) {
      openAlert('알림', '의뢰할 데이터가 없습니다.')
      return
    }
    if (!selectedCust) {
      openAlert('알림', '고객을 선택해주세요.')
      return
    }

    // 2. 프론트엔드 유효성 검사 (형식, 필수값) - Generalized
    const rowsToValidate: ProcessedExcelRow[] = reqRows.map(row => ({
      // Use ProcessedExcelRow
      ...row,
      errMsg: undefined, // 기존 오류 메시지 초기화
      procStatCd: ProcessStatus.VALID_OK,
    }))

    let hasValidationErrorsOnSubmit = false // Flag to track errors during this submit validation

    for (const row of rowsToValidate) {
      const payload: TstRequestPayload =
        row._parsedPayload || JSON.parse(row.payload)

      // Re-validate based on ifFieldExps for each field
      for (const field of fieldInfos) {
        if (!field.targetPath) continue // targetPath가 없으면 검증 대상 아님

        // CT_REF, CT_TST 타입은 배열 형식이라 단순 검증 불가 → 스킵
        if (field.colType === 'CT_REF' || field.colType === 'CT_TST') {
          continue
        }

        const fieldValue = getNestedPropertyValue(payload, field.targetPath)
        const trimmedValue =
          fieldValue !== undefined && fieldValue !== null
            ? String(fieldValue).trim()
            : ''

        if (!field.ifFieldExps || field.ifFieldExps.trim().length === 0) {
          continue
        }

        // 정규식 패턴에서 개행문자 등 제거
        const cleanedPattern = field.ifFieldExps.trim()

        // 키-값 매핑 형식(→)은 백엔드 업로드 시 이미 변환 완료 → 재검증 스킵
        if (cleanedPattern.includes('→')) {
          continue
        }

        let regex: RegExp
        try {
          regex = new RegExp(cleanedPattern)
        } catch (e) {
          console.error(
            `Invalid regex pattern for field '${field.ifFieldNm}' (targetPath: '${field.targetPath}'): ${cleanedPattern}`,
            e
          )
          continue
        }

        const matcher = trimmedValue.match(regex)

        if (matcher === null) {
          row.errMsg = `${field.ifFieldNm}의 데이터가 잘못되었습니다.`
          row.procStatCd = ProcessStatus.VALID_FAIL
          hasValidationErrorsOnSubmit = true
          break // Stop processing this row's fields
        } else {
          // 캡처 그룹이 정확히 1개이고 전체 매칭과 다르면 → 캡처 그룹 값 사용 (정규화 목적)
          // 캡처 그룹이 여러 개면 → 전체 매칭 값 사용 (검증 목적)
          if (matcher.length === 2 && matcher[1] !== matcher[0]) {
            const normalizedValue = matcher[1]
            setNestedPropertyValue(payload, field.targetPath, normalizedValue)
          } else if (matcher.length > 2) {
            // 다중 캡처 그룹: 전체 매칭 값 사용
            setNestedPropertyValue(payload, field.targetPath, matcher[0])
          }
        }
      }
      row.payload = JSON.stringify(payload)
      row._parsedPayload = payload
    }

    setReqRows(rowsToValidate) // Update reqRows with latest validation status

    if (hasValidationErrorsOnSubmit) {
      openAlert(
        '알림',
        '의뢰 등록 전 유효성 검사에서 오류가 발견되었습니다. 그리드를 확인해주세요.'
      )
      return
    }

    // 4. 실제 의뢰 등록 로직 실행 (서버에서 고객검사코드 → 내부검사코드 변환)
    const finalValidRows = rowsToValidate.filter(
      row => row.procStatCd === ProcessStatus.VALID_OK
    ) // Only submit fully valid rows
    if (finalValidRows.length === 0) {
      openAlert('알림', '의뢰 가능한 데이터가 없습니다.')
      return
    }

    let successCount = 0
    let failCount = 0
    const failedItems: { rowNo: number; errMsg: string }[] = []
    const registeredTstReqNos: Record<string, string> = {}

    try {
      for (const row of finalValidRows) {
        const payload: TstRequestPayload =
          row._parsedPayload || JSON.parse(row.payload)

        // tstItems 필수 검증
        if (!payload.tstItems || payload.tstItems.length === 0) {
          failCount++
          failedItems.push({
            rowNo: row.rowNo,
            errMsg: '검사코드는 필수로 등록되어야 합니다.',
          })
          continue
        }

        // patNm 필수 검증
        if (!payload.patNm || payload.patNm.trim() === '') {
          failCount++
          failedItems.push({
            rowNo: row.rowNo,
            errMsg: '수진자명은 필수 입력 항목입니다.',
          })
          continue
        }

        const command: ExcelReqInfoRegisterCommand = {
          excelInfoId: row.excelInfoId,
          excelReqInfoId: row.excelReqInfoId,
          custCd: selectedCust.custCd,
          directAcctCd: selectedCust.directAcctCd || selectedCust.custCd,
          patNm: payload.patNm || '',
          hospChartNo: payload.hospChartNo,
          patGenderCd: payload.patGenderCd,
          patRrn1: payload.patRrn1,
          patRrn2: payload.patRrn2,
          patBday: (payload as any).patBday,
          patAge: payload.patAge,
          patEmail: payload.patEmail,
          directAcctBar: payload.directAcctBar,
          tstReqDt: (payload as any).tstReqDt || undefined,
          spcmTakeDt: payload.spcmTakeDt || undefined,
          mediSbjtNm: payload.mediSbjtNm,
          drNm: payload.drNm,
          sikRoom: payload.sikRoom,
          memo: payload.memo,
          tstItems: payload.tstItems.map(item => ({
            tstCd: item.tstCd,
            spcmCd: item.spcmCd,
          })),
          refItems: payload.refItems?.map(ref => ({
            refCd: ref.refCd,
            refCont: ref.refCont,
          })),
        }

        try {
          const registerRes =
            await excelReqInfoApiService.registerExcelRequest(command)
          successCount++
          registeredTstReqNos[row._uiKey] = String(registerRes.data.tstReqNo)
        } catch (err: any) {
          failCount++
          failedItems.push({
            rowNo: row.rowNo,
            errMsg:
              err.response?.data?.message || err.message || '알 수 없는 오류',
          })
        }
      }

      // 채번된 의뢰번호를 그리드에 바로 반영 (재조회 없이도 보이도록)
      if (Object.keys(registeredTstReqNos).length > 0) {
        setReqRows(prev =>
          prev.map(r =>
            registeredTstReqNos[r._uiKey] !== undefined
              ? { ...r, tstReqNo: registeredTstReqNos[r._uiKey] }
              : r
          )
        )
      }

      // 성공/실패 메시지
      const message = `성공: ${successCount}건, 실패: ${failCount}건`
      if (failCount > 0) {
        const failedDetails = failedItems
          .map(item => `행 ${item.rowNo}: ${item.errMsg}`)
          .join('\n')
        openAlert('의뢰 완료', `${message}\n\n실패 항목:\n${failedDetails}`)
      } else {
        openAlert('성공', message)
      }

      // 파일 이력 재조회
      if (selectedCust) {
        setFileHistoryParams({ custCd: selectedCust.custCd })
      }
    } catch (error: any) {
      console.error('Submit 오류:', error)
      openAlert(
        '오류',
        `의뢰 실패: ${error.response?.data?.detail || error.message || '알 수 없는 오류'}`
      )
    }
  }, [
    reqRows,
    selectedCust,
    openAlert,
    excelReqInfoApiService,
    setFileHistoryParams,
    fieldInfos,
    validateAndNormalizeField, // Added fieldInfos and validateAndNormalizeField to dependencies
  ])

  // 일괄적용 (의뢰일자)
  const handleApplyTstReqDt = useCallback(() => {
    if (!batchTstReqDt) {
      openAlert('알림', '의뢰일자를 선택해주세요.')
      return
    }

    const tstReqDt = dayjs(batchTstReqDt).format('YYYY-MM-DD') // Format date

    // 모든 행의 tstReqDt 업데이트
    const updatedRows = reqRows.map(row => {
      const parsedPayload = row._parsedPayload || JSON.parse(row.payload)
      parsedPayload.tstReqDt = tstReqDt

      return {
        ...row,
        tstReqDt,
        payload: JSON.stringify(parsedPayload),
        _parsedPayload: parsedPayload,
      }
    })

    setReqRows(updatedRows)
    openAlert('성공', `모든 행의 의뢰일자가 ${tstReqDt}로 변경되었습니다.`)
  }, [batchTstReqDt, reqRows, openAlert])

  // 일괄적용 (검체)
  const handleApplySpcmCd = useCallback(() => {
    if (!batchSpcmCd) {
      openAlert('알림', '검체를 선택해주세요.')
      return
    }

    // 모든 행의 검사 항목에 대표검체 적용
    const updatedRows = reqRows.map(row => {
      // reqRows is already ProcessedExcelRow[]
      const parsedPayload: TstRequestPayload =
        row._parsedPayload || JSON.parse(row.payload)

      // 모든 tstItems에 spcmCd 적용
      parsedPayload.tstItems = parsedPayload.tstItems.map(item => ({
        ...item,
        spcmCd: batchSpcmCd,
      }))

      return {
        ...row,
        payload: JSON.stringify(parsedPayload),
        _parsedPayload: parsedPayload,
      }
    })

    setReqRows(updatedRows)
    openAlert(
      '성공',
      `모든 검사 항목의 검체가 ${batchSpcmCd}로 변경되었습니다.`
    )
  }, [batchSpcmCd, reqRows, openAlert])

  // ===================================================================================
  // Return
  // ===================================================================================
  return {
    // Services
    customerApiService,
    excelReqInfoApiService,

    // Refs
    fileInputRef,

    // Search
    searchValues, // Return internal searchValues
    custSearchParams,
    handleSearchChange,
    handleSearch,
    handleInitialize,

    // Customer Table
    selectedCust, // Return internal selectedCust
    handleSelectCust, // Return internal handleSelectCust
    handleDownloadTemplate,

    // File History Table
    fileHistoryParams,
    selectedFile,
    handleSelectFile,
    selectedFiles,
    setSelectedFiles,
    handleDeleteFiles,
    handleDownloadFile,
    isDownloading,

    // Request Info Table
    reqRows,
    selectedReqRows,
    setSelectedReqRows,
    handleLoadReqRowsByFile,
    handleDeleteReqRows,
    reqRowsColumns, // 동적 컬럼
    handleCellEdit,
    handlePaste,
    handleRevalidate,
    isReqLocked,
    selectedPasteRowKeys,
    gridContainerRef,
    handleRowMouseEnter,
    handleRowMouseLeave,
    handleGridMouseDown,

    // Batch Apply
    batchTstReqDt,
    setBatchTstReqDt,
    batchSpcmCd,
    setBatchSpcmCd,
    handleApplyTstReqDt,
    handleApplySpcmCd,

    // Main Actions
    handleOpenUpload,
    handleUpload,
    handleSubmit,
  }
}
