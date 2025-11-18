import {
  ContractCommand,
  ContractResponse,
} from '@/core/dto/customer/contract.dto'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import { PageParams } from '@/core/dto/shared/shared.dto'
import contractService from '@/core/services/customer/contract.service'
import userService from '@/core/services/system/user.service'
import useSystemCodeStore from '@store/useSystemCodeStore'
import { useFormik } from 'formik'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { useSystemCode } from '../shared/useSystemCode'

interface UseTabCustomerContractProps {
  customerData: CustResponse | null
}

const initialFormValues: ContractCommand = {
  custCd: '',
  cntrNo: '',
  cntrDt: null,
  cntrStartDt: null,
  cntrEndDt: null,
  cntrType: '',
  recntrMonth: '',
  cntrNm: '',
  cntrCont: '',
  cntrPicId: '',
  atchGrupId: '',
  useYn: true,
}

export const useTabCustomerContract = ({
  customerData,
}: UseTabCustomerContractProps) => {
  const custMstId = customerData?.custMstId || ''

  // 1) 시스템코드 로딩 트리거 (요청만)
  const systemCodeUpCds = useMemo(() => ['CTTP', 'CAFT'], [])
  useSystemCode(systemCodeUpCds)

  // 2) 스토어 직접 구독해 준비 여부/옵션 계산
  const systemCodes = useSystemCodeStore(s => s.systemCodes)
  const makeCodeOptions = useSystemCodeStore(s => s.makeCodeOptions)
  const isLoaded = useSystemCodeStore(s => s.isLoaded)

  const isReady = useMemo(
    () => ['CTTP', 'CAFT'].every(cd => isLoaded(cd)),
    [isLoaded]
  )

  const cntrTypeOptions = useMemo(
    () => (isReady ? makeCodeOptions('CTTP') : []),
    [isReady, makeCodeOptions, systemCodes['CTTP']]
  )

  const caftOptions = useMemo(
    () => (isReady ? makeCodeOptions('CAFT') : []),
    [isReady, makeCodeOptions, systemCodes['CAFT']]
  )

  const [contractList, setContractList] = useState<ContractResponse[]>([])
  const [selectedContractId, setSelectedContractId] = useState<number | null>(
    null
  )
  const [isNewMode, setIsNewMode] = useState<boolean>(false)
  const [isLoading, setIsLoading] = useState<boolean>(false)
  const [error, setError] = useState<string | null>(null)

  const isEditMode = useMemo(() => !!selectedContractId, [selectedContractId])

  const fetchContracts = useCallback(async () => {
    if (!custMstId) return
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
    onSubmit: async values => {
      const command: ContractCommand = {
        ...values,
        custCd: customerData?.custCd || '',
      }

      setIsLoading(true)
      setError(null)
      try {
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
        setSelectedContractId(null) // exit edit mode
        setIsNewMode(false) // exit new mode
      } catch (err: any) {
        setError(err.message)
      } finally {
        setIsLoading(false)
      }
    },
  })

  // 계약 상세 정보를 가져와 폼에 채우기
  useEffect(() => {
    const fetchContractDetail = async () => {
      if (!selectedContractId) {
        // 선택된 계약 없으면 폼 초기화
        formik.setValues({
          ...initialFormValues,
          custCd: customerData?.custCd || '',
        })
        return
      }

      setIsLoading(true)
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
            cntrDt: detail.cntrDt || null,
            cntrStartDt: detail.cntrStartDt || null,
            cntrEndDt: detail.cntrEndDt || null,
            cntrType: detail.cntrType || '',
            recntrMonth: detail.recntrMonth || '',
            cntrNm: detail.cntrNm || '',
            cntrCont: detail.cntrCont || '',
            cntrPicId: detail.cntrPicId || '',
          })
        }
      } catch (err: any) {
        setError(err.message)
        // 에러 발생 시 폼 초기화
        formik.setValues({
          ...initialFormValues,
          custCd: customerData?.custCd || '',
        })
      } finally {
        setIsLoading(false)
      }
    }

    fetchContractDetail()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedContractId, customerData])

  useEffect(() => {
    if (custMstId) {
      fetchContracts()
    }
  }, [custMstId, fetchContracts])

  // 코드 준비된 뒤에만 첫 행 자동 선택
  useEffect(() => {
    if (
      isReady &&
      contractList.length > 0 &&
      selectedContractId === null &&
      !isNewMode
    ) {
      setSelectedContractId(contractList[0].custCntrId)
    }
  }, [isReady, contractList, selectedContractId, isNewMode])

  const handleSave = useCallback(() => {
    formik.handleSubmit()
  }, [formik])

  const handleCancel = useCallback(() => {
    setSelectedContractId(null)
    setIsNewMode(false)
  }, [])

  const handleNewContract = useCallback(() => {
    setSelectedContractId(null)
    setIsNewMode(true)
    formik.resetForm()
  }, [formik])

  const handleSelectContract = useCallback((contractId: number) => {
    setSelectedContractId(contractId)
    setIsNewMode(false)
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

  const selectedContract = useMemo(
    () => contractList.find(c => c.custCntrId === selectedContractId) || null,
    [contractList, selectedContractId]
  )

  return {
    formik,
    contractList,
    selectedContractId,
    selectedContract,
    isEditMode,
    isLoading,
    error,
    handleSave,
    handleCancel,
    handleNewContract,
    handleSelectContract,
    handleSelectCntrPic,
    resolveUserNm,
    isNewMode,
    useYnOptions,
    // 추가 반환
    isReady,
    cntrTypeOptions,
    caftOptions,
  }
}
