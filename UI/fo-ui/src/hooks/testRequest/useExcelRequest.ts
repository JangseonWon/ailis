import dayjs from 'dayjs'
import type {
  ErrEntry,
  ExcelInfoResponse,
  ExcelReqInfoRowInfo,
  IfFieldInfoResponse,
} from '@/core/dto/excelRequest.dto'
import excelRequestService from '@/core/services/excelRequest.service'
import { DialogType } from '@/core/enums/common.enums'
import useDialog from '@/hooks/shared/useDialog'
import { useAuthStore } from '@/store/useAuthStore'
import { buildCellsFromPayload } from '@/utils/excelTransform.util'
import type { ColumnProps } from 'primereact/column'
import { InputText } from 'primereact/inputtext'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import ExcelJS from 'exceljs'

export interface ProcessedExcelRow {
  _uiKey: string
  rowNo: number
  procStatCd: string // VALID_OK | VALID_FAIL | ERROR
  errMsg?: string
  tstReqNo?: string | null
  tstReqDt?: string
  payload: string // JSON string
  cells: Record<number, any>
  excelReqInfoId?: string
  excelInfoId: string
  _isModified?: boolean
}

function resolveApiError(err: any, t: (key: string, fallback?: string) => string): string {
  const errorCode = err?.response?.data?.errorCode
  if (errorCode) {
    const translated = t(`apiError.${errorCode}`, '')
    if (translated) return translated
  }

  const status = err?.response?.status

  // 400 유효성 검증 오류: 필드별 상세 메시지를 그대로 보여줌 (그냥 "Validation failed..."만 뜨면 뭐가 문제인지 알 수 없음)
  const fieldErrors = err?.response?.data?.fieldErrors
  if (fieldErrors && typeof fieldErrors === 'object') {
    const messages = Object.entries(fieldErrors)
      .map(([field, msg]) => `${field}: ${msg}`)
      .join('\n')
    if (messages) return status ? `[${status}] ${messages}` : messages
  }

  const detail =
    err?.response?.data?.message ||
    err?.response?.data?.detail ||
    err?.message ||
    t('msg.unknownError', '알 수 없는 오류')
  return status ? `[${status}] ${detail}` : detail
}

function parseErrMsg(
  errMsg: string | undefined,
  t: (key: string, fallback?: string) => string,
): string {
  if (!errMsg) return '-'
  try {
    const entries = JSON.parse(errMsg) as ErrEntry[]
    if (!Array.isArray(entries)) return errMsg
    return entries
      .map((e) =>
        t(`errCode.${e.code}`, e.msg).replace(/\{\{args\.(\d+)\}\}/g, (_, i) => {
          const val = e.args[Number(i)] ?? ''
          // args[0]: fieldId(숫자코드)면 fieldCode로, LIMS_REQUIRED면 limsSendField로 번역
          if (Number(i) === 0) {
            if (/^\d+$/.test(val)) return t(`fieldCode.${val}`, val)
            if (e.code === 'LIMS_REQUIRED')
              return t(`page/TestRequestForm:limsSendField.${val}`, val)
          }
          return val
        }),
      )
      .join('; ')
  } catch {
    return errMsg
  }
}

// 셀 편집/붙여넣기 공통: 필드 하나의 새 값을 payload에 반영 (parsedPayload를 직접 mutate)
function applyFieldValueToPayload(
  parsedPayload: any,
  field: IfFieldInfoResponse,
  newValue: string,
): void {
  if (field.colType === 'CT_REF' && field.statDtlCd) {
    if (!parsedPayload.refItems) parsedPayload.refItems = []
    const existing = parsedPayload.refItems.find((r: any) => r.refCd === field.statDtlCd)
    if (existing) {
      existing.refCont = newValue
    } else {
      parsedPayload.refItems.push({ refCd: field.statDtlCd, refCont: newValue })
    }
  } else if (field.colType === 'CT_TST') {
    // 검사코드는 1행 = 1코드(거래처검사코드 매핑이 1:1)라서 배열이지만 실질적으로 단일값
    const existing = Array.isArray(parsedPayload.tstItems) ? parsedPayload.tstItems[0] : undefined
    const tstCd = String(newValue).trim()
    parsedPayload.tstItems = tstCd
      ? [existing ? { ...existing, tstCd } : { tstCd, spcmCd: null }]
      : []
  } else if (field.targetPath) {
    parsedPayload[field.targetPath] = newValue
  }
}

function buildReqRowsColumns(
  fieldInfos: IfFieldInfoResponse[],
  t: (key: string, fallback?: string) => string,
  isLocked = false,
  reqCreateDtime: string | null = null,
): ColumnProps[] {
  const fixedCols: ColumnProps[] = [
    { header: t('reqCol.rowNo', '행번호'), field: 'rowNo', style: { width: '50px' } },
    {
      header: t('reqCol.procStatCd', '처리상태'),
      field: 'procStatCd',
      style: { width: '90px' },
      body: (row: ProcessedExcelRow) => {
        const statusMap: Record<string, { label: string; className: string }> = {
          VALID_OK: {
            label: t('procStat.VALID_OK', '정상'),
            className: 'text-green-600 font-medium',
          },
          VALID_FAIL: {
            label: t('procStat.VALID_FAIL', '검증실패'),
            className: 'text-orange-600 font-medium',
          },
          ERROR: { label: t('procStat.ERROR', '오류'), className: 'text-red-600 font-bold' },
        }
        const statusInfo = statusMap[row.procStatCd] || {
          label: row.procStatCd || '-',
          className: '',
        }
        return React.createElement('span', { className: statusInfo.className }, statusInfo.label)
      },
    },
    {
      header: t('reqCol.errMsg', '오류메시지'),
      field: 'errMsg',
      style: { minWidth: '150px' },
      body: (row: ProcessedExcelRow) => parseErrMsg(row.errMsg, t),
    },
    {
      header: t('reqCol.tstReqDt', '의뢰일자'),
      field: 'tstReqDt',
      style: { width: '110px' },
      // 의뢰등록 전에는 값을 표시하지 않음 - 실제 등록 시점(reqCreateDtime)에만 확정된 의뢰일자로 취급
      body: () => (isLocked && reqCreateDtime ? dayjs(reqCreateDtime).format('YYYY-MM-DD') : '-'),
    },
  ]

  const sortedFieldInfos = [...fieldInfos].sort((a, b) => (a.colIdx ?? 0) - (b.colIdx ?? 0))

  const dynamicCols: ColumnProps[] = sortedFieldInfos.map((f) => {
    const column: ColumnProps = {
      header: t(
        `fieldCode.${f.ifFieldInfoId}`,
        f.ifFieldColNm ?? f.ifFieldNm ?? f.ifFieldInfoId ?? '',
      ),
      field: `cells.${f.colIdx}`,
      body: (row: ProcessedExcelRow) => row.cells[f.colIdx ?? 0] ?? '',
    }

    // 의뢰생성 완료된 파일(reqCreateYn)은 편집 자체를 막음
    if (!isLocked) {
      column.editor = (options: any) =>
        React.createElement(InputText, {
          type: 'text',
          value: options.value ?? '',
          onChange: (e: any) => options.editorCallback(e.target.value),
          onKeyDown: (e: any) => {
            if (e.key === 'Tab') e.stopPropagation()
          },
          style: { width: '100%' },
          autoFocus: true,
        })
    }

    return column
  })

  // 차트번호(hospChartNo) 컬럼 바로 왼쪽에 의뢰번호(자동채번) 컬럼 동적 삽입
  // - 거래처마다 hospChartNo의 위치(colIdx)가 달라서 고정 인덱스로 넣을 수 없음
  const hospChartNoIdx = sortedFieldInfos.findIndex((f) => f.targetPath === 'hospChartNo')
  if (hospChartNoIdx >= 0) {
    dynamicCols.splice(hospChartNoIdx, 0, {
      header: t('reqCol.tstReqNo', '의뢰번호'),
      field: 'tstReqNo',
      body: (row: ProcessedExcelRow) => row.tstReqNo ?? '-',
    })
  }

  return [...fixedCols, ...dynamicCols]
}

function rowInfoToProcessed(
  item: ExcelReqInfoRowInfo,
  fieldInfos: IfFieldInfoResponse[],
): ProcessedExcelRow {
  const parsedPayload = JSON.parse(item.payload)
  const cells = buildCellsFromPayload(parsedPayload, fieldInfos)
  return {
    _uiKey: `row-${item.excelInfoId}-${item.rowNo}`,
    rowNo: item.rowNo,
    procStatCd: item.procStatCd,
    errMsg: item.errMsg,
    tstReqNo: item.tstReqNo,
    tstReqDt: item.tstReqDt,
    payload: item.payload,
    cells,
    excelReqInfoId: item.excelReqInfoId,
    excelInfoId: item.excelInfoId,
  }
}

export function useExcelRequest() {
  const { t } = useTranslation(['page/TestExcelUpload', 'page/TestRequestForm'])
  const tStr = useCallback(
    (key: string, fallback?: string): string => t(key, { defaultValue: fallback ?? key }) as string,
    [t],
  )
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const custCd = useAuthStore((s) => s.user?.custCd ?? '')
  const frgnAcctYn = useAuthStore((s) => s.user?.frgnAcctYn ?? false)
  const excelReqProcCd = useAuthStore((s) => s.user?.excelReqProcCd ?? 'ERPC_RV')

  const fileInputRef = useRef<HTMLInputElement>(null)

  const [fieldInfos, setFieldInfos] = useState<IfFieldInfoResponse[]>([])
  const [reqRows, setReqRows] = useState<ProcessedExcelRow[]>([])
  // 붙여넣기 대상 행(들) - 편집 가능 여부와 무관하게 행 아무 곳이나 드래그하면 지정됨
  const [selectedPasteRowKeys, setSelectedPasteRowKeys] = useState<Set<string>>(new Set())
  const gridContainerRef = useRef<HTMLDivElement>(null)
  const hoveredRowIndexRef = useRef<number | null>(null)
  const dragAnchorRowIndexRef = useRef<number | null>(null)
  const isDraggingRef = useRef(false)
  const [selectedFile, setSelectedFile] = useState<ExcelInfoResponse | null>(null)
  // 의뢰생성 완료된 파일은 편집 불가
  const isReqLocked = selectedFile?.reqCreateYn === true
  const reqRowsColumns = useMemo(
    () => buildReqRowsColumns(fieldInfos, tStr, isReqLocked, selectedFile?.reqCreateDtime ?? null),
    [fieldInfos, tStr, isReqLocked, selectedFile],
  )
  const [fileListKey, setFileListKey] = useState(0) // 파일 목록 새로고침 트리거
  const [isUploading, setIsUploading] = useState(false)
  const [isSaving, setIsSaving] = useState(false) // 저장(등록) 진행 중 중복 클릭 방지
  const [isDownloading, setIsDownloading] = useState(false)
  const [searchReqCreateYn, setSearchReqCreateYn] = useState<boolean | null>(null)
  const [searchFromDt, setSearchFromDt] = useState<Date | null>(dayjs().toDate())
  const [searchToDt, setSearchToDt] = useState<Date | null>(dayjs().toDate())
  const [appliedSearch, setAppliedSearch] = useState<{
    reqCreateYn?: boolean
    fromDt?: string
    toDt?: string
  }>({
    fromDt: dayjs().format('YYYY-MM-DD'),
    toDt: dayjs().format('YYYY-MM-DD'),
  })

  const hasAnyValidationError = reqRows.some(
    (r) => r.procStatCd === 'VALID_FAIL' || r.procStatCd === 'ERROR',
  )
  const isAlreadyRegistered = reqRows.length > 0 && reqRows.every((r) => !!r.tstReqNo)

  // custCd로 필드 정보 초기 로드
  useEffect(() => {
    if (!custCd) return
    excelRequestService
      .getExcelFieldsByCustCd(custCd)
      .then((res) => {
        const fields = Array.isArray(res.data) ? res.data : []
        setFieldInfos(fields)
      })
      .catch((err) => {
        console.error('필드 설정 조회 실패:', err)
        openAlert(tStr('msg.title.error'), tStr('msg.fieldLoadFail'))
      })
  }, [custCd, tStr])

  // 파일 목록 조회 함수 (반환값으로 사용 - 컴포넌트에서 api prop으로 직접 사용)
  const getFilesByCustCd = useCallback(() => {
    return excelRequestService.getFilesByCustCd(custCd, appliedSearch)
  }, [custCd, appliedSearch])

  // 조회 버튼
  const handleSearch = useCallback(() => {
    const params: { reqCreateYn?: boolean; fromDt?: string; toDt?: string } = {}
    if (searchReqCreateYn !== null) params.reqCreateYn = searchReqCreateYn
    if (searchFromDt) params.fromDt = dayjs(searchFromDt).format('YYYY-MM-DD')
    if (searchToDt) params.toDt = dayjs(searchToDt).format('YYYY-MM-DD')
    setAppliedSearch(params)
    setFileListKey((k) => k + 1)
  }, [searchReqCreateYn, searchFromDt, searchToDt])

  // 초기화 버튼
  const handleReset = useCallback(() => {
    setSearchReqCreateYn(null)
    setSearchFromDt(dayjs().toDate())
    setSearchToDt(dayjs().toDate())
    setAppliedSearch({
      fromDt: dayjs().format('YYYY-MM-DD'),
      toDt: dayjs().format('YYYY-MM-DD'),
    })
    setFileListKey((k) => k + 1)
  }, [])

  // 파일 선택 handler
  const handleSelectFile = useCallback(
    async (file: ExcelInfoResponse | null) => {
      setSelectedFile(file)
      setReqRows([])
      if (!file?.excelInfoId) return
      try {
        const res = await excelRequestService.getRowsByExcelInfoId(file.excelInfoId)
        const rows = res.data.map((item) => rowInfoToProcessed(item, fieldInfos))
        setReqRows(rows)
      } catch (err) {
        openAlert(tStr('msg.title.error'), tStr('msg.rowLoadFail'))
      }
    },
    [fieldInfos, openAlert],
  )

  // 엑셀 등록 버튼
  const handleOpenUpload = useCallback(() => {
    fileInputRef.current?.click()
  }, [])

  // 의뢰등록 (ERPC_DR 자동등록 또는 수동 버튼 클릭 시)
  const registerRows = useCallback(
    async (rows: ProcessedExcelRow[]) => {
      // all or nothing: 전체 VALID_OK 확인
      const hasError = rows.some((r) => r.procStatCd === 'VALID_FAIL' || r.procStatCd === 'ERROR')
      if (hasError) {
        openAlert(tStr('msg.title.validFail'), tStr('msg.validationError'))
        return false
      }
      if (rows.length === 0) return false

      const headers = frgnAcctYn ? { 'X-Frgn-Acct-Yn': 'true' } : undefined

      let successCount = 0
      let failCount = 0
      const failedItems: { rowNo: number; errMsg: string }[] = []
      const registeredTstReqNos: Record<string, string> = {}

      for (const row of rows) {
        const payload = JSON.parse(row.payload)

        if (!payload.tstItems || payload.tstItems.length === 0) {
          failCount++
          failedItems.push({ rowNo: row.rowNo, errMsg: tStr('msg.testCodeRequired') })
          continue
        }
        if (!payload.patNm || payload.patNm.trim() === '') {
          failCount++
          failedItems.push({ rowNo: row.rowNo, errMsg: tStr('msg.patNmRequired') })
          continue
        }

        const command = {
          excelInfoId: row.excelInfoId,
          custCd,
          directAcctCd: custCd,
          patNm: payload.patNm || '',
          hospChartNo: payload.hospChartNo,
          patGenderCd: payload.patGenderCd,
          patRrn1: payload.patRrn1,
          patAge: payload.patAge,
          patBday: payload.patBday,
          spcmTakeDt: payload.spcmTakeDt || undefined,
          mediSbjtNm: payload.mediSbjtNm,
          drNm: payload.drNm,
          sikRoom: payload.sikRoom,
          memo: payload.memo,
          tstReqDivCd: 'RQDV_NR',
          tstReqStatCd: 'RQST_S',
          reportLanCd: 'LG_KO',
          tstItems: payload.tstItems.map((item: any) => ({
            tstCd: item.tstCd,
            spcmCd: item.spcmCd,
          })),
          refItems: payload.refItems?.map((ref: any) => ({
            refCd: ref.refCd,
            refCont: ref.refCont,
          })),
          awbCom: payload.awbCom || undefined,
          awbNo: payload.awbNo || undefined,
        }

        try {
          const res = await excelRequestService.registerExcelRequest(command, headers)
          successCount++
          registeredTstReqNos[row._uiKey] = String(res.data.tstReqNo)
        } catch (err: any) {
          failCount++
          failedItems.push({
            rowNo: row.rowNo,
            errMsg: resolveApiError(err, tStr),
          })
        }
      }

      // UI 업데이트: tstReqNo 반영
      if (successCount > 0) {
        setReqRows((prev) =>
          prev.map((row) => {
            const tstReqNo = registeredTstReqNos[row._uiKey]
            return tstReqNo ? { ...row, tstReqNo } : row
          }),
        )
        setFileListKey((k) => k + 1)
      }

      // 결과 알림
      if (failCount > 0) {
        const details = failedItems
          .map((f) => `${t('msg.submitFailRow', { rowNo: f.rowNo, errMsg: f.errMsg })}`)
          .join('\n')
        openAlert(
          tStr('msg.title.error'),
          `${t('msg.submitResult', { success: successCount, fail: failCount })}\n${details}`,
        )
        return false
      }

      openAlert(
        tStr('msg.title.success'),
        t('msg.submitResult', { success: successCount, fail: 0 }) as string,
      )
      return true
    },
    [custCd, frgnAcctYn, openAlert, tStr, t],
  )

  // 수동 의뢰등록 버튼 핸들러 (ERPC_DR — 실패 후 재시도 또는 명시적 등록)
  // 수정된 행이 있으면 먼저 재검증 → 전체 VALID_OK → 등록
  const handleRegister = useCallback(async () => {
    if (reqRows.length === 0) {
      openAlert(tStr('msg.title.notice'), tStr('msg.noDataToRequest'))
      return
    }

    const excelInfoId = selectedFile?.excelInfoId ?? reqRows[0]?.excelInfoId
    if (!excelInfoId) return

    setIsSaving(true)
    try {
      // 1. 수정된 행이 있으면 먼저 재검증
      let latestRows = reqRows
      const modifiedRows = reqRows.filter((r) => r._isModified)
      if (modifiedRows.length > 0) {
        const frgnHeaders = frgnAcctYn ? { 'X-Frgn-Acct-Yn': 'true' } : undefined
        const res = await excelRequestService.revalidateRows(
          {
            excelInfoId,
            rows: modifiedRows.map((r) => ({
              excelReqInfoId: r.excelReqInfoId ?? '',
              rowNo: r.rowNo,
              cells: r.cells,
            })),
          },
          frgnHeaders,
        )

        const updatedByRowNo = new Map(res.data.rows.map((row) => [row.rowNo, row]))
        latestRows = reqRows.map((row) => {
          const updated = updatedByRowNo.get(row.rowNo)
          if (!updated) return row
          const parsedPayload = JSON.parse(updated.payload)
          return {
            ...row,
            procStatCd: updated.procStatCd,
            errMsg: updated.errMsg ?? undefined,
            payload: updated.payload,
            cells: buildCellsFromPayload(parsedPayload, fieldInfos),
            _isModified: false,
          }
        })
        setReqRows(latestRows)

        if (res.data.summary.failRowCount > 0) {
          openAlert(
            tStr('msg.title.validFail'),
            t('msg.registerBlockedByFail', { fail: res.data.summary.failRowCount }) as string,
          )
          return
        }
      }

      // 2. 전체 VALID_OK 확인 후 등록
      await registerRows(latestRows)
    } catch (err: any) {
      const msg = resolveApiError(err, tStr)
      openAlert(tStr('msg.title.error'), msg)
    } finally {
      setIsSaving(false)
    }
  }, [reqRows, selectedFile, fieldInfos, registerRows, openAlert, tStr, t])

  // 파일 업로드 처리
  const handleUpload = useCallback(
    async (files: File[]) => {
      if (!custCd) {
        openAlert(tStr('msg.title.notice'), tStr('msg.loginCheck'))
        return
      }
      if (fieldInfos.length === 0) {
        openAlert(tStr('msg.title.notice'), tStr('msg.fieldNotLoaded'))
        return
      }
      if (files.length === 0) return
      const file = files[0]
      setIsUploading(true)
      try {
        // 1. 물리적 파일 업로드
        const uploadRes = await excelRequestService.uploadFile(file)
        const tempFileInfo = uploadRes.data

        // 2. 첨부파일 그룹 저장
        const saveRes = await excelRequestService.saveAttachedFiles({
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
        const atchFileGrupId = saveRes.data.attachedFileGroupId

        // 3. 엑셀 파싱 처리
        const frgnHeaders = frgnAcctYn ? { 'X-Frgn-Acct-Yn': 'true' } : undefined
        const processRes = await excelRequestService.processUpload(
          custCd,
          atchFileGrupId,
          frgnHeaders,
        )
        const { excelInfoId, rows: rawRows } = processRes.data

        const processedRows: ProcessedExcelRow[] = rawRows.map((rawRow) => {
          const parsedPayload = JSON.parse(rawRow.payload)
          const cells = buildCellsFromPayload(parsedPayload, fieldInfos)
          return {
            _uiKey: `processed-${excelInfoId}-${rawRow.rowNo}`,
            rowNo: rawRow.rowNo,
            procStatCd: rawRow.procStatCd,
            errMsg: rawRow.errMsg,
            payload: rawRow.payload,
            cells,
            excelInfoId,
            excelReqInfoId: rawRow.excelReqInfoId,
          }
        })

        setReqRows(processedRows)
        setSelectedFile(null)

        const failCount = processedRows.filter(
          (r) => r.procStatCd === 'VALID_FAIL' || r.procStatCd === 'ERROR',
        ).length

        // ERPC_DR: 전체 VALID_OK이면 자동 의뢰등록
        if (excelReqProcCd === 'ERPC_DR' && failCount === 0) {
          await registerRows(processedRows)
        } else if (failCount > 0) {
          openAlert(
            tStr('msg.title.validFail'),
            t('msg.uploadPartialFail', { total: processedRows.length, fail: failCount }) as string,
          )
        } else {
          openAlert(
            tStr('msg.title.success'),
            t('msg.uploadAllSuccess', { total: processedRows.length }) as string,
          )
        }

        // 파일 목록 새로고침
        setFileListKey((k) => k + 1)
      } catch (err: any) {
        const msg = resolveApiError(err, tStr)
        openAlert(tStr('msg.title.error'), t('msg.uploadFail', { msg }) as string)
      } finally {
        setIsUploading(false)
        if (fileInputRef.current) {
          fileInputRef.current.value = ''
        }
      }
    },
    [custCd, fieldInfos, openAlert, excelReqProcCd, registerRows],
  )

  // 파일 삭제
  const handleDeleteFiles = useCallback(() => {
    if (!selectedFile) {
      openAlert(tStr('msg.title.notice'), tStr('msg.selectToDelete'))
      return
    }
    if (selectedFile.reqCreateYn) {
      openAlert(tStr('msg.title.notice'), tStr('msg.alreadyRequested'))
      return
    }
    openConfirm(tStr('msg.title.confirm'), tStr('msg.deleteConfirm'), async () => {
      try {
        await excelRequestService.deleteExcelInfos([selectedFile.excelInfoId])
        openAlert(tStr('msg.title.success'), tStr('msg.deleteSuccess'))
        setSelectedFile(null)
        setReqRows([])
        setFileListKey((k) => k + 1)
      } catch (err: any) {
        const msg = resolveApiError(err, tStr)
        openAlert(tStr('msg.title.error'), t('msg.deleteFail', { msg }) as string)
      }
    })
  }, [selectedFile, openAlert, openConfirm])

  // 파일 다운로드
  const handleDownloadFile = useCallback(async () => {
    if (!selectedFile) {
      openAlert(tStr('msg.title.notice'), tStr('msg.selectToDownload'))
      return
    }
    setIsDownloading(true)
    try {
      const res = await excelRequestService.downloadExcelFile(selectedFile.excelInfoId)
      const url = URL.createObjectURL(res.data)
      const a = document.createElement('a')
      a.href = url
      a.download = selectedFile.uploadFileNm
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
    } catch (err: any) {
      openAlert(
        tStr('msg.title.error'),
        t('msg.downloadFail', { msg: resolveApiError(err, tStr) }) as string,
      )
    } finally {
      setIsDownloading(false)
    }
  }, [selectedFile, openAlert])

  // 양식 다운로드
  const handleDownloadTemplate = useCallback(async () => {
    if (fieldInfos.length === 0) {
      openAlert(tStr('msg.title.notice'), tStr('msg.noFieldSettings'))
      return
    }
    const sorted = [...fieldInfos].sort((a, b) => (a.colIdx ?? 0) - (b.colIdx ?? 0))
    const headers = sorted.map((f) =>
      tStr(`fieldCode.${f.ifFieldInfoId}`, f.ifFieldColNm ?? f.ifFieldNm ?? ''),
    )

    const wb = new ExcelJS.Workbook()
    const ws = wb.addWorksheet(tStr('btn.templateSheetName', '의뢰등록'))

    // 헤더 행
    const headerRow = ws.addRow(headers)
    headerRow.height = 28
    headerRow.eachCell((cell) => {
      cell.font = { bold: true, color: { argb: 'FFFFFFFF' }, size: 11 }
      cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF4472C4' } }
      cell.alignment = { horizontal: 'center', vertical: 'middle' }
      cell.border = {
        top: { style: 'thin', color: { argb: 'FFD9D9D9' } },
        bottom: { style: 'thin', color: { argb: 'FFD9D9D9' } },
        left: { style: 'thin', color: { argb: 'FFD9D9D9' } },
        right: { style: 'thin', color: { argb: 'FFD9D9D9' } },
      }
    })

    // 컬럼 너비 자동 조절 (한글 2, 영문/숫자 1 기준)
    headers.forEach((h, i) => {
      const col = ws.getColumn(i + 1)
      let charWidth = 0
      for (const ch of h) {
        charWidth += ch.charCodeAt(0) > 127 ? 2.2 : 1.1
      }
      col.width = Math.max(charWidth + 4, 14)
    })

    // 자동 필터
    ws.autoFilter = { from: { row: 1, column: 1 }, to: { row: 1, column: headers.length } }

    // 데이터 입력 영역 (2~101행) 테두리 + 짝수행 배경
    for (let r = 2; r <= 101; r++) {
      const row = ws.getRow(r)
      for (let c = 1; c <= headers.length; c++) {
        const cell = row.getCell(c)
        cell.border = {
          top: { style: 'thin', color: { argb: 'FFE0E0E0' } },
          bottom: { style: 'thin', color: { argb: 'FFE0E0E0' } },
          left: { style: 'thin', color: { argb: 'FFE0E0E0' } },
          right: { style: 'thin', color: { argb: 'FFE0E0E0' } },
        }
        if (r % 2 === 0) {
          cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFF5F7FA' } }
        }
      }
    }

    const buffer = await wb.xlsx.writeBuffer()
    const blob = new Blob([buffer], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${tStr('btn.templateFileName', '엑셀의뢰_양식')}_${dayjs().format('YYYYMMDD')}.xlsx`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
  }, [fieldInfos, openAlert])

  // 셀 편집 완료 핸들러
  const handleCellEdit = useCallback(
    (event: any) => {
      const { rowIndex, field, newValue } = event
      if (newValue === undefined) return

      // field: "cells.3" → colIdx = 3
      const colIdxMatch = field?.match(/^cells\.(\d+)$/)
      if (!colIdxMatch) return
      const colIdx = Number(colIdxMatch[1])

      setReqRows((prev) =>
        prev.map((row, idx) => {
          if (idx !== rowIndex) return row
          const newCells = { ...row.cells, [colIdx]: newValue }

          // payload도 동기화
          const parsedPayload = JSON.parse(row.payload)
          const matchedField = fieldInfos.find((f) => f.colIdx === colIdx)
          if (matchedField) {
            applyFieldValueToPayload(parsedPayload, matchedField, newValue)
          }

          return {
            ...row,
            cells: newCells,
            payload: JSON.stringify(parsedPayload),
            _isModified: true,
          }
        }),
      )
    },
    [fieldInfos],
  )

  // 수정된 행만 모아서 재검증 + 저장 (불필요한 API 호출 방지)
  const handleRevalidate = useCallback(async () => {
    const modifiedRows = reqRows.filter((r) => r._isModified)
    if (modifiedRows.length === 0) {
      openAlert(tStr('msg.title.notice'), tStr('msg.noModifiedRows', '수정된 행이 없습니다.'))
      return
    }

    const excelInfoId = modifiedRows[0].excelInfoId
    try {
      const frgnHeaders = frgnAcctYn ? { 'X-Frgn-Acct-Yn': 'true' } : undefined
      const res = await excelRequestService.revalidateRows(
        {
          excelInfoId,
          rows: modifiedRows.map((r) => ({
            excelReqInfoId: r.excelReqInfoId ?? '',
            rowNo: r.rowNo,
            cells: r.cells,
          })),
        },
        frgnHeaders,
      )

      const updatedByRowNo = new Map(res.data.rows.map((row) => [row.rowNo, row]))
      setReqRows((prev) =>
        prev.map((row) => {
          const updated = updatedByRowNo.get(row.rowNo)
          if (!updated) return row
          const parsedPayload = JSON.parse(updated.payload)
          return {
            ...row,
            procStatCd: updated.procStatCd,
            errMsg: updated.errMsg ?? undefined,
            payload: updated.payload,
            cells: buildCellsFromPayload(parsedPayload, fieldInfos),
            _isModified: false,
          }
        }),
      )

      const { totalRowCount, failRowCount } = res.data.summary
      openAlert(
        tStr('msg.title.success'),
        t('msg.revalidateResult', { total: totalRowCount, fail: failRowCount }) as string,
      )
    } catch (err: any) {
      const msg = resolveApiError(err, tStr)
      openAlert(tStr('msg.title.error'), t('msg.revalidateFail', { msg }) as string)
    }
  }, [reqRows, fieldInfos, openAlert, tStr, t])

  // 행에 마우스가 들어올 때: hover 위치 기록 + 드래그 중이면 범위 확장
  const handleRowMouseEnter = useCallback(
    (e: any) => {
      hoveredRowIndexRef.current = e.index
      if (!isDraggingRef.current || dragAnchorRowIndexRef.current === null) return
      const start = Math.min(dragAnchorRowIndexRef.current, e.index)
      const end = Math.max(dragAnchorRowIndexRef.current, e.index)
      setSelectedPasteRowKeys(new Set(reqRows.slice(start, end + 1).map((r) => r._uiKey)))
    },
    [reqRows],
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

  // 클립보드 paste 핸들러
  // 시작점: 클릭해서 지정한 행(초록색 강조) + 편집 가능한 첫 번째 컬럼부터. 지정된 행이 없으면 맨 위부터.
  const handlePaste = useCallback(
    (event: React.ClipboardEvent) => {
      if (isReqLocked || reqRows.length === 0 || fieldInfos.length === 0) return

      const text = event.clipboardData.getData('text/plain')
      if (!text.includes('\t') && !text.includes('\n')) return // 단일 셀은 기본 동작

      event.preventDefault()

      const pastedRows = text
        .split('\n')
        .filter((line) => line.trim())
        .map((line) => line.split('\t'))

      const sortedFields = [...fieldInfos].sort((a, b) => (a.colIdx ?? 0) - (b.colIdx ?? 0))

      const selectedIndexes = Array.from(selectedPasteRowKeys)
        .map((key) => reqRows.findIndex((r) => r._uiKey === key))
        .filter((idx) => idx >= 0)
      const anchorRowIndex = selectedIndexes.length > 0 ? Math.min(...selectedIndexes) : 0

      setReqRows((prev) => {
        const updated = [...prev]
        pastedRows.forEach((pastedCols, pasteRowOffset) => {
          const rowIdx = anchorRowIndex + pasteRowOffset
          if (rowIdx >= updated.length) return // 기존 row 수를 초과하면 무시
          const row = updated[rowIdx]
          const newCells = { ...row.cells }
          const parsedPayload = JSON.parse(row.payload)

          pastedCols.forEach((val, colOffset) => {
            const field = sortedFields[colOffset]
            if (!field || !field.colIdx) return
            newCells[field.colIdx] = val
            applyFieldValueToPayload(parsedPayload, field, val)
          })

          updated[rowIdx] = {
            ...row,
            cells: newCells,
            payload: JSON.stringify(parsedPayload),
            _isModified: true,
          }
        })
        return updated
      })
    },
    [reqRows, fieldInfos, isReqLocked, selectedPasteRowKeys],
  )

  return {
    fileInputRef,
    custCd,
    frgnAcctYn,
    fieldInfos,
    reqRows,
    reqRowsColumns,
    selectedFile,
    fileListKey,
    isUploading,
    isSaving,
    isDownloading,
    hasAnyValidationError,
    isAlreadyRegistered,
    searchReqCreateYn,
    searchFromDt,
    searchToDt,
    setSearchReqCreateYn,
    setSearchFromDt,
    setSearchToDt,
    getFilesByCustCd,
    handleOpenUpload,
    handleUpload,
    handleSelectFile,
    handleDeleteFiles,
    handleDownloadFile,
    handleDownloadTemplate,
    handleCellEdit,
    handleRevalidate,
    handlePaste,
    selectedPasteRowKeys,
    gridContainerRef,
    handleRowMouseEnter,
    handleRowMouseLeave,
    handleGridMouseDown,
    handleSearch,
    handleReset,
    excelReqProcCd,
    handleRegister,
  }
}
