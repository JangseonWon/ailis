import { useCallback, useMemo, useRef, useState } from 'react'
import { ColumnProps } from 'primereact/column'
import { customDefaultBadge } from '@components/shared/datatable/customTemplate'
import * as XLSX from 'xlsx'
import ExcelJS from 'exceljs'
import tstItemService from '@/core/services/tst/tstItem.service'
import { ExcelGeneRegisterCommand, ExcelGeneValidationResponse } from '@/core/dto/tst/tstItem.dto'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'

interface GeneRowData {
  id: number
  geneCd: string
  status: string
}

interface UseGeneUploadDlgProps {
  tstCd: string
  onSuccess: () => void
}

export const useGeneUploadDlg = ({ tstCd, onSuccess }: UseGeneUploadDlgProps) => {
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const headerTemplate = '유전자 엑셀 일괄등록'
  const fileInputRef = useRef<HTMLInputElement>(null)
  const [fileName, setFileName] = useState<string>('')
  const [selectedFile, setSelectedFile] = useState<File | null>(null)
  const [uploadedData, setUploadedData] = useState<GeneRowData[]>([])
  const [selection, setSelection] = useState<GeneRowData[] | null>(null)
  const [canSave, setCanSave] = useState<boolean>(false)

  const uploadColumns: ColumnProps[] = [
    {
      header: '행번호',
      field: 'id',
      style: { width: '80px' },
      body: (rowData: GeneRowData) => String(rowData.id + 2),
    },
    {
      header: '유전자코드',
      field: 'geneCd',
      style: { width: '150px' },
    },
    {
      header: '상태',
      field: 'status',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '0px', paddingBottom: '0px' },
      body: customDefaultBadge,
    },
  ]

  const onSelectionChange = (e: any) => {
    setSelection(e.value)
  }

  const handleFileChange = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0]
    if (event.target) event.target.value = ''
    if (!file) {
      setFileName('')
      setSelectedFile(null)
      setUploadedData([])
      setSelection(null)
      setCanSave(false)
      return
    }
    const MAX_SIZE = 10 * 1024 * 1024
    if (file.size > MAX_SIZE) {
      openAlert('알림', '파일 크기는 최대 10MB까지 허용됩니다.')
      return
    }
    setFileName(file.name)
    setSelectedFile(file)
    setUploadedData([])
    setSelection(null)
    setCanSave(false)
    try {
      const parsedData = await parseSelectedFile(file)
      if (parsedData.length === 0) {
        openAlert('알림', '업로드된 데이터가 없습니다.')
        return
      }
      setUploadedData(parsedData)
    } catch (error) {
      openAlert('오류', '파일을 파싱하는 중 오류가 발생했습니다.')
    }
  }

  const parseSelectedFile = (file: File): Promise<GeneRowData[]> => {
    return new Promise((resolve, reject) => {
      const reader = new FileReader()
      reader.onload = e => {
        try {
          const data = new Uint8Array(e.target?.result as ArrayBuffer)
          const workbook = XLSX.read(data, { type: 'array' })
          const sheetName = workbook.SheetNames[0]
          const worksheet = workbook.Sheets[sheetName]
          const json: string[][] = XLSX.utils.sheet_to_json(worksheet, {
            header: 1,
          })
          const rows = json.slice(1).filter(row => row.length > 0 && (row[0] ?? '') !== '')

          const parsedData: GeneRowData[] = rows.map((rowArr, index) => ({
            id: index,
            geneCd: String(rowArr[0] ?? '').trim(),
            status: '검증 대기',
          }))
          resolve(parsedData)
        } catch (error) {
          reject(error)
        }
      }
      reader.onerror = reject
      reader.readAsArrayBuffer(file)
    })
  }

  const handleFileSelectClick = () => {
    fileInputRef.current?.click()
  }

  const handleVerify = useCallback(async () => {
    if (uploadedData.length === 0) {
      openAlert('알림', '업로드된 데이터가 없습니다.')
      return
    }
    if (!tstCd) {
      openAlert('알림', '검사종목이 선택되지 않았습니다.')
      return
    }

    const commands: ExcelGeneRegisterCommand[] = uploadedData.map(row => ({
      geneCd: row.geneCd,
    }))

    try {
      const response = await tstItemService.validateExcelGenes({
        tstCd,
        commands,
      })
      const result: ExcelGeneValidationResponse = response.data

      const errorMap = new Map<number, string>()
      result.errors.forEach(err => {
        errorMap.set(err.rowNumber - 2, err.errorMessage)
      })

      const validatedData = uploadedData.map((row, index) => ({
        ...row,
        status: errorMap.has(index) ? errorMap.get(index)! : '정상',
      }))

      setUploadedData(validatedData)
      setCanSave(result.isValid)
      openAlert(
        '검증 완료',
        `전체 ${result.totalCount}건 중 정상 ${result.validCount}건, 오류 ${result.invalidCount}건`
      )
    } catch (error) {
      openAlert('오류', '검증에 실패했습니다.')
      setCanSave(false)
    }
  }, [uploadedData, tstCd, openAlert])

  const handleExclude = useCallback(() => {
    if (!selection || selection.length === 0) {
      openAlert('알림', '제외할 항목을 선택해주세요.')
      return
    }
    const selectionIds = new Set(selection.map(item => item.id))
    const newData = uploadedData.filter(item => !selectionIds.has(item.id))
    setUploadedData(newData)
    setSelection(null)
    const allValid = newData.length > 0 && newData.every(r => r.status === '정상')
    setCanSave(allValid)
  }, [selection, uploadedData, openAlert])

  const handleSave = useCallback(async () => {
    const validData = uploadedData.filter(row => row.status === '정상')
    if (validData.length === 0) {
      openAlert('알림', '저장할 데이터가 없습니다. 검증을 먼저 진행해주세요.')
      return
    }

    const commands: ExcelGeneRegisterCommand[] = validData.map(row => ({
      geneCd: row.geneCd,
    }))

    try {
      await tstItemService.excelRegisterGenes({ tstCd, commands })
      openAlert('성공', `${validData.length}건이 등록되었습니다.`)
      onSuccess()
    } catch (error) {
      openAlert('오류', '저장에 실패했습니다.')
    }
  }, [uploadedData, tstCd, onSuccess, openAlert])

  const excelData = useMemo(
    () => ({
      getDtData: () => Promise.resolve(uploadedData),
    }),
    [uploadedData]
  )

  const handleTemplateDownload = useCallback(async () => {
    const workbook = new ExcelJS.Workbook()
    const worksheet = workbook.addWorksheet('유전자 일괄등록 양식')

    worksheet.columns = [
      { header: '유전자코드(gene_cd)', key: 'geneCd', width: 25 },
    ]

    const headerRow = worksheet.getRow(1)
    const cell = headerRow.getCell(1)
    cell.font = { bold: true, color: { argb: 'FFFFFFFF' } }
    cell.fill = {
      type: 'pattern',
      pattern: 'solid',
      fgColor: { argb: 'FF4472C4' },
    }
    cell.alignment = { vertical: 'middle', horizontal: 'center' }
    headerRow.height = 20

    worksheet.getCell('A2').note = {
      texts: [{ text: '예: BRCA1, TP53\nbbs_gene 기준테이블의 유전자코드를 입력하세요.' }],
    }

    const buffer = await workbook.xlsx.writeBuffer()
    const blob = new Blob([buffer], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', '유전자_일괄등록_양식.xlsx')
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
  }, [])

  const resetState = useCallback(() => {
    setFileName('')
    setSelectedFile(null)
    setUploadedData([])
    setSelection(null)
    setCanSave(false)
  }, [])

  return {
    headerTemplate,
    handleFileChange,
    fileName,
    excelData,
    uploadColumns,
    uploadedData,
    handleFileSelectClick,
    fileInputRef,
    handleVerify,
    handleExclude,
    handleSave,
    handleTemplateDownload,
    canSave,
    selection,
    onSelectionChange,
    resetState,
  }
}
