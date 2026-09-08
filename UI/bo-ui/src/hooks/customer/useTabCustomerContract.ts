import {
  ContractCommand,
  ContractResponse,
} from '@/core/dto/customer/contract.dto'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import { AttachedFile } from '@/core/dto/shared/attachFile.dto'
import { PageParams } from '@/core/dto/shared/shared.dto'
import contractService from '@/core/services/customer/contract.service'
import attachFileService from '@/core/services/shared/attachFile.service'
import userService from '@/core/services/system/user.service'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { resolveDownloadFileName } from '@utils/shared/attachFile.utils'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

// 파일 제한 상수
const MAX_FILE_SIZE_MB = 50
const MAX_FILE_COUNT = 10

// _uiKey 생성 함수 (deterministic + 충돌 방지)
const generateUiKey = (file: File, existingKeys: Set<string>): string => {
  let baseKey = `new-${file.name}-${file.size}-${file.lastModified}`
  let key = baseKey
  let counter = 0
  while (existingKeys.has(key)) {
    key = `${baseKey}-${counter++}`
  }
  return key
}

// 첨부파일 Row 타입
export interface ContractFileRow {
  _uiKey: string
  attachedFileId?: string
  additionalInfoCd: string
  file?: File
  orgFileName: string
  fileExtension?: string
  fileSize: number
  creator?: string
  creatorNm?: string
  createDtime?: string
  isExisting?: boolean
  _markedForDeletion?: boolean
}

interface UseTabCustomerContractProps {
  customerData: CustResponse | null
}

const validationSchema = Yup.object({
  cntrNo: Yup.string().required('계약번호는 필수입니다.'),
  cntrDt: Yup.date().nullable().required('계약일자는 필수입니다.'),
  cntrStartDt: Yup.date().nullable().required('계약시작일은 필수입니다.'),
  cntrEndDt: Yup.date()
    .nullable()
    .required('계약종료일은 필수입니다.')
    .min(Yup.ref('cntrStartDt'), '종료일은 시작일보다 빠를 수 없습니다.'),
  cntrType: Yup.string().required('계약유형은 필수입니다.'),
  cntrNm: Yup.string().required('계약명은 필수입니다.'),
})

const initialFormValues: ContractCommand = {
  custCd: '',
  cntrNo: undefined,
  cntrDt: undefined,
  cntrStartDt: undefined,
  cntrEndDt: undefined,
  cntrType: undefined,
  recntrMonth: undefined,
  cntrNm: undefined,
  cntrCont: undefined,
  cntrPicId: undefined,
  atchGrupId: undefined,
  useYn: true,
}

export const useTabCustomerContract = ({
  customerData,
}: UseTabCustomerContractProps) => {
  const custMstId = customerData?.custMstId || ''

  // useDialog 훅 호출
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  // 시스템코드 (CTTP: 계약유형, CAFT: 첨부파일유형)
  const systemCodeUpCds = useMemo(() => ['CTTP', 'CAFT'], [])
  const { useCodeOptions } = useSystemCode(systemCodeUpCds)
  const cntrTypeOptions = useCodeOptions('CTTP')
  const caftOptions = useCodeOptions('CAFT')

  // 옵션 로드 시 컴포넌트 강제 재렌더링
  const [optionsLoadKey, setOptionsLoadKey] = useState(0)
  useEffect(() => {
    if (cntrTypeOptions.length > 0) {
      setOptionsLoadKey(prev => prev + 1)
    }
  }, [cntrTypeOptions])

  const [contractList, setContractList] = useState<ContractResponse[]>([])

  const [selectedContractId, setSelectedContractId] = useState<
    number | undefined
  >(undefined)
  const [selectedContracts, setSelectedContracts] = useState<
    ContractResponse[]
  >([])
  const [isNewMode, setIsNewMode] = useState<boolean>(false)
  const [isLoading, setIsLoading] = useState<boolean>(false) // 목록 로딩
  const [isDetailLoading, setIsDetailLoading] = useState<boolean>(false) // 상세 로딩
  const [error, setError] = useState<string | null>(null)

  // 첨부파일 관련 상태
  const [contractFiles, setContractFiles] = useState<ContractFileRow[]>([])
  const fileInputRef = useRef<HTMLInputElement>(null)
  const [downloadingFileId, setDownloadingFileId] = useState<string | null>(
    null
  )

  const isEditMode = useMemo(() => !!selectedContractId, [selectedContractId])

  // 표시용 파일 목록 (즉시 삭제 방식이므로 필터 불필요)
  const visibleFiles = useMemo(() => contractFiles, [contractFiles])

  const fetchContracts = useCallback(async () => {
    if (!custMstId) {
      return
    }
    setIsLoading(true)
    setError(null)
    try {
      const pageParams: PageParams = { page: 0, size: 999 } // Fetch all for now
      const response = await contractService.getContractList(
        custMstId,
        pageParams
      )
      const page = response.data
      if (page && Array.isArray(page.content)) {
        setContractList(page.content)
      } else {
        setContractList([])
      }
    } catch (err: any) {
      setError(err.message)
      setContractList([])
    } finally {
      setIsLoading(false)
    }
  }, [custMstId])

  const formik = useFormik<ContractCommand>({
    initialValues: initialFormValues,
    enableReinitialize: false,
    validationSchema: validationSchema,
    onSubmit: async values => {
      setIsLoading(true)
      setError(null)

      try {
        let finalAtchGrupId = values.atchGrupId

        // 1. 새 파일 업로드 및 그룹화
        const newFiles = contractFiles.filter(
          row => !row.isExisting && row.file
        )
        if (newFiles.length > 0) {
          // 파일 유형 검증
          const filesWithoutType = newFiles.filter(f => !f.additionalInfoCd)
          if (filesWithoutType.length > 0) {
            openAlert('알림', '모든 파일의 첨부파일 유형을 선택해주세요.')
            return
          }

          // 개별 파일 업로드
          const uploadResults = await Promise.all(
            newFiles.map(fileRow =>
              attachFileService.uploadFile({
                file: fileRow.file!,
                fileType: 'CUST_CONTRACT',
              })
            )
          )

          // 파일 그룹 생성/업데이트
          const uploadedFiles = uploadResults.map((result, idx) => ({
            uploadType: 'CUST_CONTRACT',
            additionalInfoCd: newFiles[idx].additionalInfoCd,
            filePath: result.data.filePath,
            orgFileName: result.data.orgFileName,
            realFileName: result.data.realFileName,
            fileExtension: result.data.fileExtension,
            fileSize: result.data.fileSize,
            mimeType: result.data.mimeType,
            useYn: true,
          }))

          const saveResult = await attachFileService.saveAttachedFiles({
            attachedFileGroupId: values.atchGrupId || null,
            newFiles: uploadedFiles,
          })

          finalAtchGrupId = saveResult.data.attachedFileGroupId
        }

        // 2. 계약 저장
        const command: ContractCommand = {
          ...values,
          atchGrupId: finalAtchGrupId,
          custCd: customerData?.custCd || '',
        }

        if (isEditMode && selectedContractId) {
          await contractService.updateContract(
            custMstId,
            selectedContractId,
            command
          )
        } else {
          await contractService.createContract(custMstId, command)
        }

        await fetchContracts()
        setSelectedContractId(undefined)
        setSelectedContracts([])
        setIsNewMode(false)
        setContractFiles([])
        openAlert('알림', '저장되었습니다.')
      } catch (err: any) {
        setError(err.message)
        openAlert('오류', `저장 실패: ${err.message}`)
      } finally {
        setIsLoading(false)
      }
    },
  })

  // 계약 상세 정보를 가져와 폼에 채우기
  useEffect(() => {
    const fetchContractDetail = async () => {
      if (isNewMode) { // If in new mode, do nothing here. handleNewContract manages the form.
        return;
      }

      if (!selectedContractId) {
        // If not in new mode AND no contract is selected,
        // this is likely initial load or after deletion/save, so reset to truly blank.
        formik.setValues({
          ...initialFormValues, // Now dates are undefined too.
          custCd: customerData?.custCd || '',
        })
        setContractFiles([])
        return
      }

      setIsDetailLoading(true)
      setError(null)
      try {
        const response =
          await contractService.getContractDetail(selectedContractId)
        const detail = response.data
        if (detail) {
          formik.setValues({
            ...initialFormValues,
            ...detail,
            cntrNo: detail.cntrNo || '',
            cntrDt: detail.cntrDt || undefined, // Use undefined for blank dates
            cntrStartDt: detail.cntrStartDt || undefined,
            cntrEndDt: detail.cntrEndDt || undefined,
            cntrType: detail.cntrType || '',
            recntrMonth: detail.recntrMonth || undefined, // Use undefined for blank
            cntrNm: detail.cntrNm || '',
            cntrCont: detail.cntrCont || '',
            cntrPicId: detail.cntrPicId || undefined, // Use undefined for blank
            atchGrupId: detail.atchGrupId || undefined, // Use undefined for blank
          })

          // Existing file loading logic
          if (detail.atchGrupId) {
            try {
              const fileResponse = await attachFileService.getFilesByGroupId(
                detail.atchGrupId
              )
              if (fileResponse.data && fileResponse.data.length > 0) {
                const existingFiles: ContractFileRow[] = fileResponse.data.map(
                  (file: AttachedFile) => ({
                    _uiKey: file.attachedFileId,
                    attachedFileId: file.attachedFileId,
                    additionalInfoCd: file.additionalInfoCd || '',
                    orgFileName: file.orgFileName,
                    fileExtension: file.fileExtension,
                    fileSize: file.fileSize,
                    creator: file.creator,
                    creatorNm: file.creatorNm,
                    createDtime: file.createDtime,
                    isExisting: true,
                  })
                )
                setContractFiles(existingFiles)
              } else {
                setContractFiles([])
              }
            } catch (fileErr) {
              console.error('첨부파일 로드 실패:', fileErr)
              setContractFiles([])
            }
          } else {
            setContractFiles([])
          }
        }
      } catch (err: any) {
        setError(err.message)
        formik.setValues({
          ...initialFormValues,
          custCd: customerData?.custCd || '',
        })
        setContractFiles([])
      } finally {
        setIsDetailLoading(false)
      }
    }

    fetchContractDetail()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedContractId, customerData, isNewMode]) // Add isNewMode to dependencies

  useEffect(() => {
    if (custMstId) {
      fetchContracts()
    }
  }, [custMstId, fetchContracts])

  // 코드 준비되고 계약목록 로드된 뒤 첫 행 자동 선택
  useEffect(() => {
    if (contractList.length === 0) {
      return
    }

    if (selectedContractId !== undefined || isNewMode) {
      return
    }

    const firstId = contractList[0].custCntrId
    setSelectedContractId(firstId)
  }, [contractList, selectedContractId, isNewMode, custMstId])

  const handleSave = useCallback(async () => {
    if (selectedContractId) {
      const contract = contractList.find(c => c.custCntrId === selectedContractId)
      if (contract && !contract.useYn) {
        openAlert('알림', '삭제된 계약은 저장할 수 없습니다.')
        return
      }
    }

    const errors = await formik.validateForm()
    if (Object.keys(errors).length > 0) {
      for (const key of Object.keys(validationSchema.fields)) {
        const errorKey = key as keyof typeof errors
        if (errors[errorKey]) {
          openAlert('알림', errors[errorKey] || 'undefined')
          return // Stop the function
        }
      }
    }
    formik.handleSubmit() // This will only call onSubmit if the form is still valid
  }, [formik, openAlert])

  const handleNewContract = useCallback(() => {
    setSelectedContractId(undefined) // This will trigger useEffect, but it will now short-circuit.
    setSelectedContracts([])
    setIsNewMode(true) // Set new mode first

    // Explicitly set the form values to the desired blank state for a new contract
    formik.setValues({
      ...initialFormValues, // All fields are undefined from here
      custCd: customerData?.custCd || '',
      cntrNo: '',
      cntrNm: '',
      cntrCont: '',
      cntrDt: dayjs().format('YYYY-MM-DD'),
      cntrStartDt: dayjs().format('YYYY-MM-DD'),
      cntrEndDt: dayjs().format('YYYY-MM-DD'),
    });
    setContractFiles([]); // Clear any attached files from the previous contract
  }, [formik, customerData])

  const handleDeleteContract = useCallback(async () => {
    if (selectedContracts.length === 0) {
      openAlert('알림', '삭제할 계약을 선택하세요.')
      return
    }

    const alreadyDeleted = selectedContracts.filter(c => !c.useYn)
    if (alreadyDeleted.length > 0) {
      openAlert('알림', '이미 삭제된 계약이 포함되어 있습니다.')
      return
    }

    openConfirm(
      '확인',
      `선택한 ${selectedContracts.length}개의 계약을 삭제하시겠습니까?`,
      async () => {
        setIsLoading(true)
        try {
          for (const contract of selectedContracts) {
            await contractService.deleteContract(custMstId, contract.custCntrId)
          }
          await fetchContracts()
          setSelectedContracts([])
          setSelectedContractId(undefined)
        } catch (err: any) {
          setError(err.message)
        } finally {
          setIsLoading(false)
        }
      }
    )
  }, [selectedContracts, custMstId, fetchContracts, openAlert, openConfirm])

  const handleRowClick = useCallback(
    (event: any) => {
      const contractId = event.data.custCntrId
      setSelectedContractId(contractId)
      setIsNewMode(false)
    },
    [custMstId]
  )

  const handleSelectionChange = useCallback((selection: ContractResponse[]) => {
    setSelectedContracts(selection)
  }, [])

  // 파일 선택 핸들러
  const handleFileSelect = useCallback(
    (event: React.ChangeEvent<HTMLInputElement>) => {
      const files = Array.from(event.target.files || [])
      if (files.length === 0) return

      // 파일 개수 제한 검증
      const activeFiles = contractFiles.filter(f => !f._markedForDeletion)
      const totalCount = activeFiles.length + files.length
      if (totalCount > MAX_FILE_COUNT) {
        openAlert(
          '알림',
          `파일은 최대 ${MAX_FILE_COUNT}개까지만 업로드할 수 있습니다.`
        )
        if (fileInputRef.current) {
          fileInputRef.current.value = ''
        }
        return
      }

      // 파일 크기 제한 검증
      const maxSizeBytes = MAX_FILE_SIZE_MB * 1024 * 1024
      const oversizedFiles = files.filter(file => file.size > maxSizeBytes)
      if (oversizedFiles.length > 0) {
        const fileNames = oversizedFiles.map(f => f.name).join(', ')
        openAlert(
          '알림',
          `다음 파일의 크기가 ${MAX_FILE_SIZE_MB}MB를 초과합니다:\n${fileNames}`
        )
        if (fileInputRef.current) {
          fileInputRef.current.value = ''
        }
        return
      }

      // 기존 _uiKey 수집 (충돌 방지)
      const existingKeys = new Set(contractFiles.map(f => f._uiKey))
      const newFileRows: ContractFileRow[] = files.map(file => {
        const uiKey = generateUiKey(file, existingKeys)
        existingKeys.add(uiKey)
        return {
          _uiKey: uiKey,
          additionalInfoCd: '',
          file,
          orgFileName: file.name,
          fileSize: file.size,
          isExisting: false,
        }
      })

      setContractFiles(prev => [...prev, ...newFileRows])

      // input 초기화
      if (fileInputRef.current) {
        fileInputRef.current.value = ''
      }
    },
    [contractFiles, openAlert]
  )

  const handleDeleteFiles = useCallback(
    async (selected: ContractFileRow[]) => {
      if (selected.length === 0) {
        openAlert('알림', '삭제할 파일을 선택하세요.')
        return
      }

      try {
        // 1. 기존 파일(백엔드에 있는 파일)만 API로 삭제
        const existingFilesToDelete = selected.filter(
          row => row.isExisting && row.attachedFileId
        )

        if (existingFilesToDelete.length > 0) {
          await Promise.all(
            existingFilesToDelete.map(row =>
              attachFileService.deleteAttachedFile(row.attachedFileId!)
            )
          )
        }

        // 2. UI에서 제거
        setContractFiles(prev =>
          prev.filter(row => !selected.find(s => s._uiKey === row._uiKey))
        )

        openAlert('성공', '정상적으로 삭제되었습니다.')
      } catch (error: any) {
        console.error('파일 삭제 실패:', error)
        const errorMessage =
          error?.response?.data?.detail ||
          error?.response?.data?.message ||
          '파일 삭제에 실패했습니다.'
        openAlert('오류', `삭제 실패: ${errorMessage}`)
      }
    },
    [openAlert]
  )

  // 파일 다운로드 핸들러
  const handleDownloadFile = useCallback(
    async (fileRow: ContractFileRow) => {
      if (!fileRow.isExisting || !fileRow.attachedFileId) {
        openAlert('알림', '다운로드할 수 없는 파일입니다.')
        return
      }

      setDownloadingFileId(fileRow.attachedFileId)

      try {
        const response = await attachFileService.downloadFile(
          fileRow.attachedFileId
        )

        // Blob URL 생성 및 다운로드
        const url = URL.createObjectURL(response.data)
        const a = document.createElement('a')
        a.href = url
        a.download = resolveDownloadFileName(fileRow.orgFileName, fileRow.fileExtension)
        document.body.appendChild(a)
        a.click()
        document.body.removeChild(a)

        // 브라우저가 다운로드를 시작할 시간 확보 후 revoke
        setTimeout(() => {
          URL.revokeObjectURL(url)
        }, 100)
      } catch (err: any) {
        openAlert('오류', `파일 다운로드 실패: ${err.message}`)
        console.error('파일 다운로드 오류:', err)
      } finally {
        setDownloadingFileId(null)
      }
    },
    [openAlert]
  )

  // 재계약월
  const renewMonthOptions = useMemo(() => {
    const options = [{ label: '1 월', value: '1' }]
    for (let i = 2; i <= 12; i++) {
      options.push({ label: `${i}월`, value: String(i) })
    }
    return options
  }, [])

  const handleSelectCntrPic = useCallback(
    (user: { userId: string; userNm: string }) => {
      formik.setFieldValue('cntrPicId', user.userId)
    },
    [formik]
  )

  const resolveUserNm = useCallback(async (userId: string): Promise<string> => {
    if (!userId) return ''
    try {
      const response = await userService.getUser(userId)
      return response.data.userNm || ''
    } catch (error) {
      console.error('Failed to resolve user name for ID:', userId, error)
      return ''
    }
  }, [])

  const useYnOptions = useMemo(
    () => [
      { val: true, txt: '사용' },
      { val: false, txt: '미사용' },
    ],
    []
  )

  const selectedContract = useMemo(() => {
    return (
      contractList.find(c => c.custCntrId === selectedContractId) || undefined
    )
  }, [contractList, selectedContractId])

  return {
    formik,
    contractList,
    selectedContractId,
    selectedContract,
    selectedContracts,
    isEditMode,
    isLoading,
    error,
    handleSave,
    handleNewContract,
    handleDeleteContract,
    handleRowClick,
    handleSelectionChange,
    handleSelectCntrPic,
    resolveUserNm,
    isNewMode,
    useYnOptions,
    cntrTypeOptions,
    caftOptions,
    optionsLoadKey,
    renewMonthOptions,
    // 파일 관련
    contractFiles,
    visibleFiles,
    setContractFiles,
    fileInputRef,
    handleFileSelect,
    handleDeleteFiles,
    downloadingFileId,
    handleDownloadFile,
  }
}
