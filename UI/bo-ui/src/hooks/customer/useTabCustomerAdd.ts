import {
  CustAddInfoCommand,
  CustAddInfoResponse,
} from '@/core/dto/customer/custAddInfo.dto'
import {
  HpLoginUserCommand,
  HpLoginUserResponse,
} from '@/core/dto/customer/hpLoginUser.dto'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import { PageParams } from '@/core/dto/shared/shared.dto'
import custAddInfoService from '@/core/services/customer/custAddInfo.service'
import hpLoginUserService from '@/core/services/customer/hpLoginUser.service'
import { ModifiedRows } from '@components/shared/datatable/DataTableTopBtns'
import { useSystemCode } from '../shared/useSystemCode'
import { useCallback, useEffect, useMemo, useState } from 'react'

interface UseTabCustomerAddProps {
  customerData: CustResponse | null
}

export interface CustAddInfoRow extends Partial<CustAddInfoResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
}

export interface HpLoginUserRow extends Partial<HpLoginUserResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
}

// 서버에서 자동 생성되는 필드 및 UI 전용 필드
const SERVER_FIELDS = [
  'creator',
  'createDtime',
  'updater',
  'updateDtime',
  '_uiKey',
] as const

const omit = <T extends object, K extends keyof T>(
  obj: T,
  keys: readonly K[]
) =>
  Object.fromEntries(
    Object.entries(obj).filter(([k]) => !keys.includes(k as K))
  ) as Omit<T, K>

export const useTabCustomerAdd = ({ customerData }: UseTabCustomerAddProps) => {
  const custMstId = customerData?.custMstId || ''
  const custCd = customerData?.custCd || ''

  // 시스템코드 (SNDV: 특이사항 구분 코드)
  const systemCodeUpCds = useMemo(() => ['SNDV'], [])
  const { useCodeOptions } = useSystemCode(systemCodeUpCds)
  const spnoteDivCdOptions = useCodeOptions('SNDV')

  const [custAddInfoList, setCustAddInfoList] = useState<CustAddInfoRow[]>([])
  const [hpLoginUserList, setHpLoginUserList] = useState<HpLoginUserRow[]>([])
  const [isLoading, setIsLoading] = useState<boolean>(false)
  const [error, setError] = useState<string | null>(null)

  const fetchCustAddInfos = useCallback(async () => {
    if (!custMstId) return
    setIsLoading(true)
    setError(null)
    try {
      const pageParams: PageParams = { page: 0, size: 999 }
      const response = await custAddInfoService.getCustAddInfoList(
        custMstId,
        pageParams
      )
      const page = response.data
      if (page && Array.isArray(page.content)) {
        const rows: CustAddInfoRow[] = page.content.map(item => ({
          ...item,
          _uiKey: String(item.custAddInfoId),
          custMstId,
          custCd,
        }))
        setCustAddInfoList(rows)
      } else {
        setCustAddInfoList([])
      }
    } catch (err: any) {
      setError(err.message)
      setCustAddInfoList([])
    } finally {
      setIsLoading(false)
    }
  }, [custMstId, custCd])

  useEffect(() => {
    if (custMstId) {
      fetchCustAddInfos()
    }
  }, [custMstId, fetchCustAddInfos])

  const fetchHpLoginUsers = useCallback(async () => {
    if (!custMstId) return
    setIsLoading(true)
    setError(null)
    try {
      const pageParams: PageParams = { page: 0, size: 999 }
      const response = await hpLoginUserService.getHpLoginUserList(
        custMstId,
        pageParams
      )
      const page = response.data
      if (page && Array.isArray(page.content)) {
        const rows: HpLoginUserRow[] = page.content.map(item => ({
          ...item,
          _uiKey: String(item.hpLoginUserId),
          custMstId,
          custCd,
        }))
        setHpLoginUserList(rows)
      } else {
        setHpLoginUserList([])
      }
    } catch (err: any) {
      setError(err.message)
      setHpLoginUserList([])
    } finally {
      setIsLoading(false)
    }
  }, [custMstId, custCd])

  useEffect(() => {
    if (custMstId) {
      fetchHpLoginUsers()
    }
  }, [custMstId, fetchHpLoginUsers])

  const handleSave = useCallback(
    async (modified?: ModifiedRows) => {
      if (!modified) return
      const { createdRows, updatedRows } = modified
      if (!createdRows.length && !updatedRows.length) {
        alert('저장할 내용이 없습니다.')
        return
      }

      setIsLoading(true)
      setError(null)
      try {
        const creates = createdRows.map(r => {
          const row = r as CustAddInfoRow
          const cleaned = omit(row as any, SERVER_FIELDS)
          const command: CustAddInfoCommand = {
            ...(cleaned as any),
            custMstId,
            custCd,
            useYn: true,
          }
          return custAddInfoService.createCustAddInfo(command)
        })

        const updates = updatedRows.map(r => {
          const row = r as CustAddInfoRow
          if (!row.custAddInfoId) throw new Error('수정할 항목의 ID가 없습니다.')
          const cleaned = omit(row as any, SERVER_FIELDS)
          const command: CustAddInfoCommand = {
            ...(cleaned as any),
            custMstId,
            custCd,
            useYn: true,
          }
          return custAddInfoService.updateCustAddInfo(
            row.custAddInfoId,
            command
          )
        })

        const results = await Promise.allSettled([...creates, ...updates])
        const rejected = results.filter(
          r => r.status === 'rejected'
        ) as PromiseRejectedResult[]
        if (rejected.length > 0) {
          const sampleError =
            rejected[0].reason?.response?.data?.message ||
            rejected[0].reason?.message ||
            'Unknown error'
          alert(
            `총 ${results.length}건 중 ${rejected.length}건 저장 실패.\n에러: ${sampleError}`
          )
        } else {
          alert('저장되었습니다.')
        }

        await fetchCustAddInfos()
      } catch (err: any) {
        setError(err.message)
        alert(`저장 실패: ${err.message}`)
      } finally {
        setIsLoading(false)
      }
    },
    [custMstId, custCd, fetchCustAddInfos]
  )

  const handleCustAddInfoCellEditComplete = useCallback((e: any) => {
    const { newRowData, rowIndex } = e
    setCustAddInfoList(prev => {
      const next = [...prev]
      next[rowIndex] = { ...newRowData }
      return next
    })
  }, [])

  const handleDeleteCustAddInfo = useCallback(
    async (selected: CustAddInfoRow[]) => {
      if (selected.length === 0) {
        alert('삭제할 항목을 선택해주세요.')
        return
      }

      // 신규 행(custAddInfoId 없음)과 기존 행 구분
      const newRows = selected.filter(r => !r.custAddInfoId)
      const existingRows = selected.filter(r => r.custAddInfoId)

      if (!confirm(`선택된 ${selected.length}개의 항목을 삭제하시겠습니까?`)) {
        return
      }

      setIsLoading(true)
      setError(null)
      try {
        // 기존 행만 서버 삭제 요청
        if (existingRows.length > 0) {
          const results = await Promise.allSettled(
            existingRows.map(r => custAddInfoService.deleteCustAddInfo(r.custAddInfoId!))
          )
          const failedCount = results.filter(r => r.status === 'rejected').length
          if (failedCount > 0) {
            alert(
              `총 ${existingRows.length}건 중 ${failedCount}건 삭제에 실패했습니다.`
            )
          } else {
            alert('삭제되었습니다.')
          }
        } else {
          // 신규 행만 선택한 경우 로컬에서만 제거
          alert('삭제되었습니다.')
        }

        // 신규 행은 로컬 상태에서만 제거
        if (newRows.length > 0) {
          setCustAddInfoList(prev =>
            prev.filter(row => !newRows.some(nr => nr._uiKey === row._uiKey))
          )
        }

        // 기존 행 삭제했으면 재조회
        if (existingRows.length > 0) {
          await fetchCustAddInfos()
        }
      } catch (err: any) {
        setError(err.message)
        alert(`삭제 실패: ${err.message}`)
      } finally {
        setIsLoading(false)
      }
    },
    [fetchCustAddInfos]
  )

  const handleSaveHpLoginUser = useCallback(
    async (modified?: ModifiedRows) => {
      if (!modified) return
      const { createdRows, updatedRows } = modified
      if (!createdRows.length && !updatedRows.length) {
        alert('저장할 내용이 없습니다.')
        return
      }

      setIsLoading(true)
      setError(null)
      try {
        const creates = createdRows.map(r => {
          const row = r as HpLoginUserRow
          const cleaned = omit(row as any, SERVER_FIELDS)
          const command: HpLoginUserCommand = {
            ...(cleaned as any),
            custMstId,
            custCd,
            useYn: true,
          }
          return hpLoginUserService.createHpLoginUser(command)
        })

        const updates = updatedRows.map(r => {
          const row = r as HpLoginUserRow
          if (!row.hpLoginUserId) throw new Error('수정할 항목의 ID가 없습니다.')
          const cleaned = omit(row as any, SERVER_FIELDS)
          const command: HpLoginUserCommand = {
            ...(cleaned as any),
            custMstId,
            custCd,
            useYn: true,
          }
          return hpLoginUserService.updateHpLoginUser(
            row.hpLoginUserId,
            command
          )
        })

        const results = await Promise.allSettled([...creates, ...updates])
        const rejected = results.filter(
          r => r.status === 'rejected'
        ) as PromiseRejectedResult[]
        if (rejected.length > 0) {
          const sampleError =
            rejected[0].reason?.response?.data?.message ||
            rejected[0].reason?.message ||
            'Unknown error'
          alert(
            `총 ${results.length}건 중 ${rejected.length}건 저장 실패.\n에러: ${sampleError}`
          )
        } else {
          alert('저장되었습니다.')
        }

        await fetchHpLoginUsers()
      } catch (err: any) {
        setError(err.message)
        alert(`저장 실패: ${err.message}`)
      } finally {
        setIsLoading(false)
      }
    },
    [custMstId, custCd, fetchHpLoginUsers]
  )

  const handleHpLoginUserCellEditComplete = useCallback((e: any) => {
    const { newRowData, rowIndex } = e
    setHpLoginUserList(prev => {
      const next = [...prev]
      next[rowIndex] = { ...newRowData }
      return next
    })
  }, [])

  const handleDeleteHpLoginUser = useCallback(
    async (selected: HpLoginUserRow[]) => {
      if (selected.length === 0) {
        alert('삭제할 항목을 선택해주세요.')
        return
      }

      // 신규 행(hpLoginUserId 없음)과 기존 행 구분
      const newRows = selected.filter(r => !r.hpLoginUserId)
      const existingRows = selected.filter(r => r.hpLoginUserId)

      if (!confirm(`선택된 ${selected.length}개의 항목을 삭제하시겠습니까?`)) {
        return
      }

      setIsLoading(true)
      setError(null)
      try {
        // 기존 행만 서버 삭제 요청
        if (existingRows.length > 0) {
          const results = await Promise.allSettled(
            existingRows.map(r => hpLoginUserService.deleteHpLoginUser(r.hpLoginUserId!))
          )
          const failedCount = results.filter(r => r.status === 'rejected').length
          if (failedCount > 0) {
            alert(
              `총 ${existingRows.length}건 중 ${failedCount}건 삭제에 실패했습니다.`
            )
          } else {
            alert('삭제되었습니다.')
          }
        } else {
          // 신규 행만 선택한 경우 로컬에서만 제거
          alert('삭제되었습니다.')
        }

        // 신규 행은 로컬 상태에서만 제거
        if (newRows.length > 0) {
          setHpLoginUserList(prev =>
            prev.filter(row => !newRows.some(nr => nr._uiKey === row._uiKey))
          )
        }

        // 기존 행 삭제했으면 재조회
        if (existingRows.length > 0) {
          await fetchHpLoginUsers()
        }
      } catch (err: any) {
        setError(err.message)
        alert(`삭제 실패: ${err.message}`)
      } finally {
        setIsLoading(false)
      }
    },
    [fetchHpLoginUsers]
  )

  return {
    custAddInfoList,
    hpLoginUserList,
    isLoading,
    error,
    handleSave,
    handleCustAddInfoCellEditComplete,
    handleDeleteCustAddInfo,
    handleSaveHpLoginUser,
    handleHpLoginUserCellEditComplete,
    handleDeleteHpLoginUser,
    spnoteDivCdOptions,
  }
}
