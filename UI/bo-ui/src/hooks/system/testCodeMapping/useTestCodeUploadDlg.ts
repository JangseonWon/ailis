import {useCallback, useMemo, useRef, useState} from "react";
import {ColumnProps} from "primereact/column";
import {customDefaultBadge} from "@components/shared/datatable/customTemplate";
import * as XLSX from 'xlsx'
import ExcelJS from 'exceljs'
import testCodeMappingService from "@/core/services/customer/testCodeMapping.service";
import {TestCodeMappingCommand} from "@/core/dto/customer/testCodeMapping.dto";
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'

interface ExcelRowData {
  id: number // Unique ID for selection
  custCd: string // 고객코드
  custTstCd: string // 고객검사코드
  custSubTstCd: string // 고객부속코드 (optional)
  custTstNm: string // 고객검사항목명
  tstCd: string // 지놈검사코드
  status: string // 상태 (검증 후 추가될 필드)
}

interface UseTestCodeUploadDlgProps {
    onSuccess: () => void;
}

export const useTestCodeUploadDlg = ({ onSuccess }: UseTestCodeUploadDlgProps) => {
  // useDialog 훅 호출
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const headerTemplate = '고객검사코드 일괄업로드'
  const fileInputRef = useRef<HTMLInputElement>(null)
  const [fileName, setFileName] = useState<string>('')
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [uploadedData, setUploadedData] = useState<ExcelRowData[]>([])
  const [selection, setSelection] = useState<ExcelRowData[] | null>(null);

  const uploadColumns: ColumnProps[] = [
    {
      header: '고객코드',
      field: 'custCd',
      style: { width: '120px' },
    },
    {
      header: '고객검사코드',
      field: 'custTstCd',
      style: { width: '110px' },
    },
    {
      header: '고객부속코드',
      field: 'custSubTstCd',
      style: { width: '110px' },
    },
    {
      header: '고객검사항목명',
      field: 'custTstNm',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '지놈검사코드',
      field: 'tstCd',
      style: { width: '110px' },
    },
    {
      header: '상태',
      field: 'status',
      style: { width: '100px' },
      bodyStyle: { paddingTop: '0px', paddingBottom: '0px' },
      body: customDefaultBadge,
    },
  ]

  const onSelectionChange = (e: any) => {
    setSelection(e.value);
  };
  
  const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0]
    if (file) {
      setFileName(file.name)
      setSelectedFile(file)
      setUploadedData([]) // Clear previous data when new file is selected
      setSelection(null); // Clear selection
    } else {
      setFileName('')
      setSelectedFile(null)
      setUploadedData([])
      setSelection(null);
    }
    // Reset file input value to allow re-uploading the same file
    if(event.target) {
        event.target.value = '';
    }
  }

  const parseSelectedFile = (file: File): Promise<ExcelRowData[]> => {
      return new Promise((resolve, reject) => {
          const reader = new FileReader()
          reader.onload = (e) => {
              try {
                  const data = new Uint8Array(e.target?.result as ArrayBuffer)
                  const workbook = XLSX.read(data, { type: 'array' })
                  const sheetName = workbook.SheetNames[0]
                  const worksheet = workbook.Sheets[sheetName]
                  const json: string[][] = XLSX.utils.sheet_to_json(worksheet, { header: 1 })
                  const rows = json.slice(1)

                  const parsedData: ExcelRowData[] = rows.map((rowArr, index) => ({
                      id: index,
                      custCd: rowArr[0] || '',
                      custTstCd: rowArr[1] || '',
                      custSubTstCd: rowArr[2] || '',
                      custTstNm: rowArr[3] || '',
                      tstCd: rowArr[4] || '',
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

  const handleUpload = useCallback(async () => {
    if (!selectedFile) {
        openAlert('알림', '파일을 선택해주세요.');
        return;
    }
    try {
        const parsedData = await parseSelectedFile(selectedFile);
        setUploadedData(parsedData);
        openAlert('성공', '업로드가 완료되었습니다. 데이터를 확인하고 검증을 진행해주세요.');
    } catch (error) {
        openAlert('오류', '파일을 파싱하는 중 오류가 발생했습니다.');
        console.error("File parsing error:", error);
    }
  }, [selectedFile, openAlert]);

  const handleVerify = useCallback(async () => {
    const dataToValidate = uploadedData

    if (dataToValidate.length === 0) {
      openAlert('알림', '업로드된 데이터가 없습니다.')
      return
    }

    const commands: TestCodeMappingCommand[] = dataToValidate.map(row => ({
      custCd: row.custCd,
      custTstCd: row.custTstCd,
      custSubTstCd: row.custSubTstCd,
      custTstNm: row.custTstNm,
      tstCd: row.tstCd,
    }))

    try {
      const response = await testCodeMappingService.validTestCodeMappingByExcel(commands)
      const validationResults = response.data

      const validatedData = dataToValidate.map((row, index) => {
        const result = validationResults[index]
        let status = '정상'
        if (!result) { // Handle cases where result might be undefined for an index
            status = '검증 실패'
        } else if (!result.validCustCd && !result.validTstCd) {
          status = '고객코드, 지놈코드 오류'
        } else if (!result.validCustCd) {
          status = '고객코드 오류'
        } else if (!result.validTstCd) {
          status = '지놈코드 오류'
        }
        return { ...row, status }
      })

      setUploadedData(validatedData)
      openAlert('성공', '검증이 완료되었습니다.')
    } catch (error) {
      console.error('Validation error:', error)
      openAlert('오류', '검증에 실패했습니다.')
      const failedData = dataToValidate.map(row => ({ ...row, status: '검증 실패' }))
      setUploadedData(failedData)
    }
  }, [uploadedData, openAlert])
  
  const handleExclude = useCallback(() => {
    if (!selection || selection.length === 0) {
      openAlert('알림', '제외할 항목을 선택해주세요.');
      return;
    }
    const selectionIds = new Set(selection.map(item => item.id));
    const newData = uploadedData.filter(item => !selectionIds.has(item.id));
    setUploadedData(newData);
    setSelection(null); // Clear selection after excluding
  }, [selection, uploadedData, openAlert]);

  const handleSave = useCallback(async () => {
    const validData = uploadedData.filter(row => row.status === '정상');
    if (validData.length === 0) {
      openAlert('알림', '저장할 데이터가 없습니다. 데이터를 검증해주세요.');
      return;
    }

    const commands: TestCodeMappingCommand[] = validData.map(row => ({
      custCd: row.custCd,
      custTstCd: row.custTstCd,
      custSubTstCd: row.custSubTstCd,
      custTstNm: row.custTstNm,
      tstCd: row.tstCd,
    }));

    try {
      await testCodeMappingService.createTestCodeMappingByExcel(commands);
      openAlert('성공', '저장되었습니다.');
      onSuccess();
    } catch (error) {
      console.error('Save error:', error);
      openAlert('오류', '저장에 실패했습니다.');
    }
  }, [uploadedData, onSuccess, openAlert]);

  const excelData = useMemo(() => ({
    getDtData: () => Promise.resolve(uploadedData),
  }), [uploadedData])

  const handleTemplateDownload = useCallback(async () => {
    const workbook = new ExcelJS.Workbook()
    const worksheet = workbook.addWorksheet('고객검사코드 일괄등록 양식')

    worksheet.columns = [
      { header: '고객코드', key: 'custCd', width: 15 },
      { header: '고객검사코드', key: 'custTstCd', width: 15 },
      { header: '고객부속코드(선택)', key: 'custSubTstCd', width: 20 },
      { header: '고객검사항목명', key: 'custTstNm', width: 25 },
      { header: '지놈검사코드', key: 'tstCd', width: 15 },
    ]

    const headerRow = worksheet.getRow(1)
    for (let col = 1; col <= 5; col++) {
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
      texts: [{ text: '예: C001, A123456\n고객 코드를 정확히 입력하세요.' }],
    }
    worksheet.getCell('B2').note = {
      texts: [{ text: '예: TC001\n고객사에서 사용하는 검사코드를 입력하세요.' }],
    }
    worksheet.getCell('C2').note = {
      texts: [{ text: '선택 항목입니다.\n부속코드가 있는 경우에만 입력하세요.' }],
    }
    worksheet.getCell('D2').note = {
      texts: [{ text: '예: 혈액형 검사\n고객사에서 사용하는 검사항목명을 입력하세요.' }],
    }
    worksheet.getCell('E2').note = {
      texts: [{ text: '예: N006, N007\n지놈 검사코드를 정확히 입력하세요.' }],
    }

    const buffer = await workbook.xlsx.writeBuffer()
    const blob = new Blob([buffer], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', '고객검사코드_일괄등록_양식.xlsx')
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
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
    handleUpload,
    handleVerify,
    handleExclude,
    handleSave,
    handleTemplateDownload,
    selection,
    onSelectionChange
  }
}