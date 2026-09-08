import {
  ChargeCommand,
  ExcelRegisterValidationResponse,
  ValidationError,
} from '@/core/dto/customer/charge.dto'
import { SystemCodeResponse } from '@/core/dto/system/systemCode.dto'
import chargeService from '@/core/services/customer/charge.service'
import { customDefaultBadge } from '@components/shared/datatable/customTemplate'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useFileStore } from '@store/useFileStore'
import ExcelJS from 'exceljs'
import { ColumnProps } from 'primereact/column'
import { Toast } from 'primereact/toast'
import * as XLSX from 'xlsx'
import { RefObject, useCallback, useEffect, useMemo, useState } from 'react'

interface UseChargeUploadDlgProps {
  isDialogShow: boolean
  closeDialog: () => void
  actionTrigger?: (action: string) => void
  toast: RefObject<Toast>
}

export const useChargeUploadDlg = ({
  isDialogShow,
  closeDialog,
  actionTrigger,
  toast,
}: UseChargeUploadDlgProps) => {
  const { getSystemCodeName, systemCodes } = useSystemCode(['CRCY'])
  const clearFiles = useFileStore(state => state.clearFiles)

  // State management
  const [uploadedCommands, setUploadedCommands] = useState<ChargeCommand[]>([])
  const [validationResult, setValidationResult] =
    useState<ExcelRegisterValidationResponse | null>(null)
  const [isValidating, setIsValidating] = useState(false)
  const [isSaving, setIsSaving] = useState(false)
  const [canSave, setCanSave] = useState(false)
  const [selectedRows, setSelectedRows] = useState<any[]>([])
  const [fileInputKey, setFileInputKey] = useState(0)

  // Helper: convert currency code using system codes
  const convertCurrencyCode = useCallback(
    (currencyCode: string | undefined | null): string => {
      // 공백 제거 및 빈 값 체크
      const trimmed = currencyCode?.toString().trim()
      if (!trimmed) return 'CRCY_KRW' // 기본값

      // 이미 CRCY_ prefix가 있으면 그대로 반환
      if (trimmed.startsWith('CRCY_')) return trimmed

      // 시스템 코드 데이터 가져오기
      const crcyCodes = systemCodes['CRCY'] || []

      // 1. 괄호 안의 코드 추출 (예: "달러(USD)" → "USD")
      const matchParentheses = trimmed.match(/\(([A-Z]{3})\)/i)
      if (matchParentheses) {
        const code = matchParentheses[1].toUpperCase()
        // 시스템 코드에서 해당 코드 확인
        const found = crcyCodes.find(
          (c: SystemCodeResponse) => c.cd === `CRCY_${code}`
        )
        if (found) return found.cd
        return `CRCY_${code}` // 시스템 코드에 없어도 일단 변환
      }

      // 2. 시스템 코드에서 cd 직접 매칭 (예: "USD" → "CRCY_USD")
      const directMatch = crcyCodes.find(
        (c: SystemCodeResponse) => c.cd === `CRCY_${trimmed.toUpperCase()}`
      )
      if (directMatch) return directMatch.cd

      // 3. 시스템 코드에서 cdNm 매칭 (예: "달러" → "CRCY_USD", "미국 달러" → "CRCY_USD")
      const nameMatch = crcyCodes.find(
        (c: SystemCodeResponse) =>
          c.cdNm.includes(trimmed) ||
          trimmed.includes(c.cdNm) ||
          c.cdNm.toLowerCase().includes(trimmed.toLowerCase())
      )
      if (nameMatch) return nameMatch.cd

      // 4. 매칭 실패: 그대로 prefix 추가
      return `CRCY_${trimmed.toUpperCase()}`
    },
    [systemCodes]
  )

  // Helper: format date from Excel
  const formatDate = useCallback((excelDate: any): string | null => {
    if (!excelDate) return null

    if (typeof excelDate === 'number') {
      const dateStr = String(excelDate)

      if (dateStr.length === 8) {
        const year = dateStr.substring(0, 4)
        const month = dateStr.substring(4, 6)
        const day = dateStr.substring(6, 8)
        return `${year}-${month}-${day}`
      }

      if (excelDate < 100000) {
        try {
          const date = XLSX.SSF.parse_date_code(excelDate)
          if (!date || !date.y) return null
          return `${date.y}-${String(date.m).padStart(2, '0')}-${String(date.d).padStart(2, '0')}`
        } catch (error) {
          console.error('날짜 파싱 오류:', error)
          return null
        }
      }
    }

    if (typeof excelDate === 'string') {
      if (excelDate.length === 8 && /^\d{8}$/.test(excelDate)) {
        const year = excelDate.substring(0, 4)
        const month = excelDate.substring(4, 6)
        const day = excelDate.substring(6, 8)
        return `${year}-${month}-${day}`
      }
      return excelDate.replace(/\//g, '-')
    }

    return null
  }, [])

  // Parse Excel file
  const parseExcelFile = useCallback(
    (file: File): Promise<ChargeCommand[]> => {
      return new Promise((resolve, reject) => {
        const reader = new FileReader()

        reader.onload = e => {
          try {
            const data = new Uint8Array(e.target?.result as ArrayBuffer)
            const workbook = XLSX.read(data, { type: 'array' })
            const worksheet = workbook.Sheets[workbook.SheetNames[0]]
            const jsonData = XLSX.utils.sheet_to_json(worksheet)

            if (jsonData.length === 0) {
              reject(new Error('엑셀 파일에 데이터가 없습니다.'))
              return
            }

            const commands: ChargeCommand[] = jsonData.map(
              (row: any, index: number) => {
                const startDt = formatDate(row['시작일자'])
                const endDt = formatDate(row['종료일자'])
                const addtaxValue =
                  row['부가세액'] ?? row['부가세'] ?? row['VAT'] ?? row['vat']

                // 통화코드: 여러 가능한 컬럼명 시도
                const currencyValue =
                  row['통화코드'] ??
                  row['통화'] ??
                  row['Currency'] ??
                  row['currency'] ??
                  row['CURRENCY']

                return {
                  custMstId: row['고객마스터ID'] || null,
                  custCd: row['고객코드'] || '',
                  applyStartDt: startDt || '',
                  applyEndDt: endDt || null,
                  tstCd: row['검사코드'] || '',
                  crcyCd: convertCurrencyCode(currencyValue),
                  stndPrice: row['표준가격'] || null,
                  specialCharge: Number(row['특별수가']) || 0,
                  supval: row['공급가액'] || null,
                  addtax:
                    addtaxValue !== undefined &&
                    addtaxValue !== null &&
                    addtaxValue !== ''
                      ? Number(addtaxValue)
                      : null,
                  remark: row['메모'] || null,
                  lastApprStatCd: 'LAST_C',
                }
              }
            )

            resolve(commands)
          } catch (error) {
            reject(error)
          }
        }

        reader.onerror = () => reject(reader.error)
        reader.readAsArrayBuffer(file)
      })
    },
    [formatDate, convertCurrencyCode]
  )

  // Reset state
  const resetState = useCallback(() => {
    setUploadedCommands([])
    setValidationResult(null)
    setIsValidating(false)
    setIsSaving(false)
    setCanSave(false)
    setSelectedRows([])
    clearFiles('CUST_CONTRACT')
    setFileInputKey(prev => prev + 1)
  }, [clearFiles])

  // Reset on dialog close
  useEffect(() => {
    if (!isDialogShow) {
      resetState()
    }
  }, [isDialogShow, resetState])

  // File select handler
  const handleFileSelect = useCallback(
    async (file: File | null) => {
      if (!file) {
        setUploadedCommands([])
        setValidationResult(null)
        setCanSave(false)
        return
      }

      try {
        const commands = await parseExcelFile(file)
        setUploadedCommands(commands)
        setCanSave(false)
        setValidationResult(null)
        toast.current?.show({
          severity: 'success',
          summary: '파일 업로드',
          detail: `${commands.length}건의 데이터를 불러왔습니다.`,
          life: 3000,
        })
      } catch (error: any) {
        toast.current?.show({
          severity: 'error',
          summary: '파일 오류',
          detail: error.message || 'Excel 파일 파싱에 실패했습니다.',
          life: 5000,
        })
        setUploadedCommands([])
        setValidationResult(null)
        setCanSave(false)
      }
    },
    [parseExcelFile, toast]
  )

  // Validate handler
  const handleValidate = useCallback(async () => {
    if (uploadedCommands.length === 0) {
      toast.current?.show({
        severity: 'warn',
        summary: '검증 불가',
        detail: '먼저 엑셀 파일을 업로드해주세요.',
        life: 3000,
      })
      return
    }

    setIsValidating(true)

    try {
      const response =
        await chargeService.validateExcelCharges(uploadedCommands)
      const result = response.data

      setValidationResult(result)

      if (result.isValid) {
        setCanSave(true)
        toast.current?.show({
          severity: 'success',
          summary: '검증 완료',
          detail: `${result.validCount}건 정상`,
          life: 3000,
        })
      } else {
        setCanSave(false)
        toast.current?.show({
          severity: 'warn',
          summary: '검증 실패',
          detail: `${result.invalidCount}건 오류 (${result.validCount}건 정상)`,
          life: 5000,
        })
      }
    } catch (error: any) {
      toast.current?.show({
        severity: 'error',
        summary: '검증 오류',
        detail: error.response?.data?.message || '검증 중 오류가 발생했습니다.',
        life: 5000,
      })
      setCanSave(false)
    } finally {
      setIsValidating(false)
    }
  }, [uploadedCommands, toast])

  // Save handler
  const handleSave = useCallback(async () => {
    if (!canSave || uploadedCommands.length === 0) {
      toast.current?.show({
        severity: 'warn',
        summary: '저장 불가',
        detail: '먼저 검증을 완료해주세요.',
        life: 3000,
      })
      return
    }

    setIsSaving(true)

    try {
      const response =
        await chargeService.excelRegisterCharges(uploadedCommands)
      const registeredCharges = response.data

      toast.current?.show({
        severity: 'success',
        summary: '등록 완료',
        detail: `${registeredCharges.length}건 모두 등록 완료`,
        life: 3000,
      })

      actionTrigger?.('refresh')

      setTimeout(() => {
        resetState()
        closeDialog()
      }, 500)
    } catch (error: any) {
      const errorMessage =
        error.response?.data?.message || '등록 중 오류가 발생했습니다.'
      toast.current?.show({
        severity: 'error',
        summary: '등록 실패',
        detail: `${errorMessage}\n모든 변경사항이 취소되었습니다.`,
        life: 5000,
      })
    } finally {
      setIsSaving(false)
    }
  }, [canSave, uploadedCommands, toast, actionTrigger, resetState, closeDialog])

  // Template download handler
  const handleDownloadTemplate = useCallback(async () => {
    const workbook = new ExcelJS.Workbook()
    const worksheet = workbook.addWorksheet('고객수가 일괄등록 양식')

    worksheet.columns = [
      { header: '고객코드', key: 'custCd', width: 15 },
      { header: '시작일자', key: 'startDt', width: 15 },
      { header: '종료일자', key: 'endDt', width: 15 },
      { header: '검사코드', key: 'tstCd', width: 15 },
      { header: '통화코드', key: 'currency', width: 15 },
      { header: '특별수가', key: 'specialCharge', width: 15 },
      { header: '공급가액', key: 'supval', width: 15 },
      { header: '부가세액', key: 'addtax', width: 15 },
      { header: '메모', key: 'memo', width: 30 },
    ]

    const headerRow = worksheet.getRow(1)
    for (let col = 1; col <= 9; col++) {
      const cell = headerRow.getCell(col)
      cell.font = { bold: true, color: { argb: 'FFFFFFFF' } }
      cell.fill = {
        type: 'pattern',
        pattern: 'solid',
        fgColor: { argb: 'FF4472C4' },
      }
      cell.alignment = { vertical: 'middle', horizontal: 'center' }
    }
    headerRow.height = 20

    worksheet.getCell('A2').note = {
      texts: [{ text: '예: A000000, C123456\n고객 코드를 정확히 입력하세요.' }],
    }
    worksheet.getCell('B2').note = {
      texts: [{ text: '형식: YYYY-MM-DD\n예: 2024-01-01' }],
    }
    worksheet.getCell('C2').note = {
      texts: [{ text: '형식: YYYY-MM-DD\n예: 2024-12-31' }],
    }
    worksheet.getCell('D2').note = {
      texts: [{ text: '예: N006, N007\n검사 코드를 정확히 입력하세요.' }],
    }
    worksheet.getCell('E2').note = {
      texts: [
        {
          text: '드롭다운에서 선택하세요.\n예: 원화(KRW), 달러(USD), 엔화(JPY)',
        },
      ],
    }

    const crcyCodes = systemCodes['CRCY'] || []
    const currencyNames = crcyCodes.map((c: SystemCodeResponse) => {
      const code = c.cd.replace('CRCY_', '')
      return `${c.cdNm}(${code})`
    })

    if (currencyNames.length > 0) {
      const hiddenSheet = workbook.addWorksheet('DataList')
      hiddenSheet.state = 'veryHidden'
      hiddenSheet.getColumn('A').values = currencyNames

      const listRef = `'DataList'!$A$1:$A$${currencyNames.length}`
      const validationConfig = {
        type: 'list' as const,
        allowBlank: false,
        formulae: [listRef],
        showErrorMessage: true,
        errorTitle: '입력 오류',
        error: '드롭다운 목록에서 선택해주세요.',
      }
      const MAX_ROW = 1000
      for (let i = 2; i <= MAX_ROW; i++) {
        worksheet.getCell(`E${i}`).dataValidation = validationConfig
      }
    }

    worksheet.getColumn('specialCharge').numFmt = '#,##0'
    worksheet.getColumn('supval').numFmt = '#,##0'
    worksheet.getColumn('addtax').numFmt = '#,##0'

    const buffer = await workbook.xlsx.writeBuffer()
    const blob = new Blob([buffer], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', '고객수가_일괄등록_양식.xlsx')
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
  }, [systemCodes])

  // Remove selected rows handler
  const handleRemoveSelectedRows = useCallback(() => {
    if (selectedRows.length === 0) {
      toast.current?.show({
        severity: 'warn',
        summary: '제외 불가',
        detail: '제외할 행을 선택해주세요.',
        life: 3000,
      })
      return
    }

    const selectedIndexes = selectedRows.map(row => row._index)
    const newCommands = uploadedCommands.filter(
      (_, index) => !selectedIndexes.includes(index)
    )

    setUploadedCommands(newCommands)
    setSelectedRows([])
    setValidationResult(null)
    setCanSave(false)

    toast.current?.show({
      severity: 'info',
      summary: '제외 완료',
      detail: `${selectedRows.length}건이 제외되었습니다. 검증을 다시 실행해주세요.`,
      life: 3000,
    })
  }, [selectedRows, uploadedCommands, toast])

  // Table data transformation
  const tableData = useMemo(
    () =>
      uploadedCommands.map((cmd, index) => {
        const isNotValidated = validationResult === null
        const error = validationResult?.errors.find(
          (e: ValidationError) => e.rowNumber === index + 2
        )

        let status = '검증미완료'
        if (!isNotValidated) {
          status = error ? error.errorMessage : '정상'
        }

        return {
          id: index.toString(),
          _index: index,
          columns01: cmd.custCd,
          columns02: cmd.applyStartDt,
          columns03: cmd.applyEndDt || '9999-12-31',
          columns04: cmd.tstCd,
          columns05: getSystemCodeName('CRCY', cmd.crcyCd) || cmd.crcyCd,
          columns06: cmd.specialCharge?.toLocaleString() || '0',
          columns07: cmd.supval?.toLocaleString() || '',
          columns08: cmd.addtax?.toLocaleString() || '',
          columns09: cmd.remark || '',
          columns10: status,
          _hasError: !!error,
        }
      }),
    [uploadedCommands, validationResult, getSystemCodeName]
  )

  // DataTable data provider
  const tempDtData = useMemo(
    () => ({
      getData() {
        return tableData
      },
      getDtData() {
        return Promise.resolve(tableData)
      },
    }),
    [tableData]
  )

  // DataTable columns
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '고객코드',
        field: 'columns01',
        style: { width: '120px' },
      },
      {
        header: '시작일자',
        field: 'columns02',
        style: { width: '130px' },
      },
      {
        header: '종료일자',
        field: 'columns03',
        style: { width: '130px' },
      },
      {
        header: '검사코드',
        field: 'columns04',
        style: { width: '90px' },
      },
      {
        header: '통화코드',
        field: 'columns05',
        style: { width: '90px' },
      },
      {
        header: '특별수가',
        field: 'columns06',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '공급가액',
        field: 'columns07',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '부가세액',
        field: 'columns08',
        style: { width: '100px' },
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '메모',
        field: 'columns09',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '상태',
        field: 'columns10',
        bodyStyle: { paddingTop: '0px', paddingBottom: '0px' },
        body: customDefaultBadge,
      },
    ],
    []
  )

  return {
    // State
    isValidating,
    isSaving,
    canSave,
    selectedRows,
    setSelectedRows,
    fileInputKey,

    // Handlers
    handleFileSelect,
    handleValidate,
    handleSave,
    handleRemoveSelectedRows,
    handleDownloadTemplate,
    resetState,

    // Data
    dtColumns,
    tempDtData,
  }
}
