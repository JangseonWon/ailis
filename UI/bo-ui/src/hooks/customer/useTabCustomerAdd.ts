import {
  CustAddInfoCommand,
  CustAddInfoResponse,
} from '@/core/dto/customer/custAddInfo.dto'
import {
  CustReqPossTstItemCommand,
  CustReqPossTstItemResponse,
  CustReqPossTstItemUpdateCommand,
} from '@/core/dto/customer/custReqPossTstItem.dto'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import {
  HpLoginUserCommand,
  HpLoginUserUpdateCommand,
  HpLoginUserResponse,
} from '@/core/dto/customer/hpLoginUser.dto'
import { AttachedFile } from '@/core/dto/shared/attachFile.dto'
import { PageParams } from '@/core/dto/shared/shared.dto'
import custAddInfoService from '@/core/services/customer/custAddInfo.service'
import custReqPossTstItemService from '@/core/services/customer/custReqPossTstItem.service'
import customerService from '@/core/services/customer/customer.service'
import hpLoginUserService from '@/core/services/customer/hpLoginUser.service'
import attachFileService from '@/core/services/shared/attachFile.service'
import { ModifiedRows } from '@components/shared/datatable/DataTableTopBtns'
import { DialogType } from '@enums/shared/common.enums'
import { resolveDownloadFileName } from '@utils/shared/attachFile.utils'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import * as XLSX from 'xlsx'
import useDialog from '../shared/useDialog'
import { useSystemCode } from '../shared/useSystemCode'

interface UseTabCustomerAddProps {
  customerData: CustResponse | null
}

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

export interface CustAddInfoRow extends Partial<CustAddInfoResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
}

export interface AttachedDocFileRow {
  _uiKey: string
  attachedFileId?: string
  additionalInfoCd: string
  file?: File
  orgFileName: string
  fileExtension?: string
  fileSize: number
  creator?: string
  createDtime?: string
  isExisting?: boolean
  _markedForDeletion?: boolean
}

export interface HpLoginUserRow extends Partial<HpLoginUserResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
}

export interface CustReqPossTstItemRow
  extends Partial<CustReqPossTstItemResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
  _isModified?: boolean
  tstNm?: string // UI 전용 필드 (화면 표시용)
}

// 서버에서 자동 생성되는 필드 및 UI 전용 필드
const SERVER_FIELDS = [
  'creator',
  'createDtime',
  'updater',
  'updateDtime',
  '_uiKey',
  // 'tstNm' 제거: 백엔드가 tstNm을 반환하므로 더 이상 제외하지 않음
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

  // useDialog 훅 호출
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { openDialog: openHpLoginUserDlg } = useDialog(DialogType.HpLoginUserDlg)
  const { openDialog: openCustReqPossTstItemSelectDlgFn } = useDialog(
    DialogType.CustReqPossTstItemSelectDlg
  )

  // 시스템코드 (SNDV: 특이사항 구분 코드, ED: 사용자구분, RQMT: 의뢰방식, RQIF: 연동세부유형, RITP: 수기세부유형, CAFT: 첨부파일유형)
  const systemCodeUpCds = useMemo(
    () => ['SNDV', 'ED', 'RQMT', 'RQIF', 'RITP', 'CAFT', 'ERPC'],
    []
  )
  const { useCodeOptions } = useSystemCode(systemCodeUpCds)
  const spnoteDivCdOptions = useCodeOptions('SNDV')
  const hpCustDivOptions = useCodeOptions('ED')
  const reqMethodOptions = useCodeOptions('RQMT')
  const reqIfTypeRQIFOptions = useCodeOptions('RQIF')
  const reqIfTypeRITPOptions = useCodeOptions('RITP')
  const caftOptions = useCodeOptions('CAFT')
  const excelReqProcOptions = useCodeOptions('ERPC')

  // Radio용으로 매핑된 옵션 ({ label, value } → { txt, val })
  const reqMethodRadioOptions = useMemo(
    () => reqMethodOptions.map(o => ({ val: o.value, txt: o.label })),
    [reqMethodOptions]
  )

  // Select용으로 매핑된 옵션 ({ label, value } → { txt, val })
  const reqIfTypeRQIFSelectOptions = useMemo(
    () => reqIfTypeRQIFOptions.map(o => ({ txt: o.label, val: o.value })),
    [reqIfTypeRQIFOptions]
  )
  const reqIfTypeRITPSelectOptions = useMemo(
    () => reqIfTypeRITPOptions.map(o => ({ txt: o.label, val: o.value })),
    [reqIfTypeRITPOptions]
  )

  const [custAddInfoList, setCustAddInfoList] = useState<CustAddInfoRow[]>([])
  const [custAddInfoToDelete, setCustAddInfoToDelete] = useState<
    CustAddInfoRow[]
  >([])
  const [hpLoginUserList, setHpLoginUserList] = useState<HpLoginUserRow[]>([])
  const [custReqPossTstItemList, setCustReqPossTstItemList] = useState<
    CustReqPossTstItemRow[]
  >([])
  const [custReqPossTstItemsToDelete, setCustReqPossTstItemsToDelete] =
    useState<CustReqPossTstItemRow[]>([])
  const [reqPossTstLimitYn, setReqPossTstLimitYn] = useState<boolean | null>(
    true
  )
  const [isLoading, setIsLoading] = useState<boolean>(false)
  const [error, setError] = useState<string | null>(null)

  // ✅ 별도 Map으로 tstNm 저장 (뮤테이션 없음)
  const pendingTstNmMapRef = useRef<Map<string, string>>(new Map())

  // 첨부파일 관련 상태
  const [attachedDocFiles, setAttachedDocFiles] = useState<
    AttachedDocFileRow[]
  >([])
  const fileInputRef = useRef<HTMLInputElement>(null)
  const excelFileInputRef = useRef<HTMLInputElement>(null)
  const [downloadingFileId, setDownloadingFileId] = useState<string | null>(
    null
  )

  // 표시용 파일 목록 (삭제는 즉시 처리되므로 필터링 불필요)
  const visibleFiles = useMemo(() => attachedDocFiles, [attachedDocFiles])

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

  // reqPossTstLimitYn 초기화
  useEffect(() => {
    if (customerData?.reqPossTstLimitYn !== undefined) {
      setReqPossTstLimitYn(customerData.reqPossTstLimitYn ?? true)
    }
  }, [customerData])

  const fetchCustReqPossTstItems = useCallback(async () => {
    if (!custMstId) return
    setIsLoading(true)
    setError(null)
    try {
      const pageParams: PageParams = { page: 0, size: 999 }

      // 검사코드 목록 조회
      const response =
        await custReqPossTstItemService.getCustReqPossTstItemList(
          custMstId,
          pageParams
        )
      const page = response.data
      if (page && Array.isArray(page.content)) {
        const rows: CustReqPossTstItemRow[] = page.content.map(item => ({
          ...item,
          _uiKey: String(item.custReqPossTstItemId),
          custMstId,
          custCd,
        }))
        setCustReqPossTstItemList(rows)
      } else {
        setCustReqPossTstItemList([])
      }

      // reqPossTstLimitYn 조회
      const reqPossYnResponse =
        await custReqPossTstItemService.getReqPossYn(custMstId)
      setReqPossTstLimitYn(reqPossYnResponse.data.reqPossYn ?? true)
    } catch (err: any) {
      setError(err.message)
      setCustReqPossTstItemList([])
    } finally {
      setIsLoading(false)
    }
  }, [custMstId, custCd])

  useEffect(() => {
    if (custMstId) {
      fetchCustReqPossTstItems()
    }
  }, [custMstId, fetchCustReqPossTstItems])

  const handleSave = useCallback(
    async (modified?: ModifiedRows) => {
      if (!modified) return
      const { createdRows, updatedRows } = modified
      if (!createdRows.length && !updatedRows.length) {
        openAlert('알림', '저장할 내용이 없습니다.')
        return
      }

      setIsLoading(true)
      setError(null)
      try {
        const creates = createdRows.map(r => {
          const row = r as CustAddInfoRow
          if (!row.spnoteDivCd?.trim()) {
            throw new Error('특이사항유형을 선택해주세요.')
          }
          if (!row.spnote || row.spnote == '') {
            throw new Error('특이사항을 입력해주세요.')
          }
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
          if (!row.custAddInfoId)
            throw new Error('수정할 항목의 ID가 없습니다.')
          if (!row.spnoteDivCd?.trim()) {
            throw new Error('특이사항유형을 선택해주세요.')
          }
          if (!row.spnote || row.spnote == '') {
            throw new Error('특이사항을 입력해주세요.')
          }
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
          openAlert(
            '오류',
            `총 ${results.length}건 중 ${rejected.length}건 저장 실패.\n에러: ${sampleError}`
          )
        } else {
          openAlert('성공', '저장되었습니다.')
        }

        await fetchCustAddInfos()
        setCustAddInfoToDelete([])
      } catch (err: any) {
        setError(err.message)
      } finally {
        setIsLoading(false)
      }
    },
    [custMstId, custCd, fetchCustAddInfos, openAlert]
  )

  const handleCustAddInfoCellEditComplete = useCallback((e: any) => {
    const { newRowData, rowIndex } = e
    setCustAddInfoList(prev => {
      const next = [...prev]
      next[rowIndex] = { ...newRowData }
      return next
    })
  }, [])

  const handleCustReqPossTstItemCellEditComplete = useCallback((e: any) => {
    const { newRowData, rowIndex } = e
    setCustReqPossTstItemList(prev => {
      const next = [...prev]
      next[rowIndex] = { ...newRowData, _isModified: true }
      return next
    })
  }, [])

  const handleDeleteCustAddInfo = useCallback(
    async (selected: CustAddInfoRow[]) => {
      if (selected.length === 0) {
        openAlert('알림', '삭제할 항목을 선택해주세요.')
        return
      }

      // 신규 행(custAddInfoId 없음)과 기존 행 구분
      const newRows = selected.filter(r => !r.custAddInfoId)
      const existingRows = selected.filter(r => r.custAddInfoId)

      openConfirm(
        '확인',
        `선택된 ${selected.length}개의 항목을 삭제하시겠습니까?`,
        async () => {
          setIsLoading(true)
          setError(null)
          try {
            // 기존 행만 서버 삭제 요청
            if (existingRows.length > 0) {
              const results = await Promise.allSettled(
                existingRows.map(r =>
                  custAddInfoService.deleteCustAddInfo(r.custAddInfoId!)
                )
              )
              const failedCount = results.filter(
                r => r.status === 'rejected'
              ).length
              if (failedCount > 0) {
                openAlert(
                  '오류',
                  `총 ${existingRows.length}건 중 ${failedCount}건 삭제에 실패했습니다.`
                )
              } else {
                openAlert('성공', '삭제되었습니다.')
              }
            } else {
              // 신규 행만 선택한 경우 로컬에서만 제거
              openAlert('성공', '삭제되었습니다.')
            }

            // 신규 행은 deleteValues로 전달 (ApiDataTable이 처리)
            if (newRows.length > 0) {
              setCustAddInfoToDelete(newRows)
            }

            // 기존 행 삭제했으면 재조회
            if (existingRows.length > 0) {
              await fetchCustAddInfos()
            }
          } catch (err: any) {
            setError(err.message)
            openAlert('오류', `삭제 실패: ${err.message}`)
          } finally {
            setIsLoading(false)
          }
        }
      )
    },
    [fetchCustAddInfos, openAlert, openConfirm]
  )

  const handleCreateHpLoginUserFromDlg = useCallback(
    async (formData: Partial<HpLoginUserRow>) => {
      if (!custMstId) {
        openAlert('오류', '고객 정보가 없습니다.')
        return
      }
      setIsLoading(true)
      setError(null)
      try {
        const newUuid = crypto.randomUUID()
        const command: HpLoginUserCommand = {
          hpLoginUserId: newUuid,
          custMstId,
          custCd,
          loginId: formData.loginId ?? '',
          loginPswd: formData.loginPswd ?? '',
          hpCustDiv: formData.hpCustDiv,
          loginNm: formData.loginNm,
          loginPersonContact: formData.loginPersonContact,
          useYn: formData.useYn ?? true,
        }
        await hpLoginUserService.createHpLoginUser(command)
        openAlert('성공', '저장되었습니다.')
        await fetchHpLoginUsers()
      } catch (err: any) {
        let problemDetail = err?.response?.data
        if (typeof problemDetail === 'string') {
          try {
            problemDetail = JSON.parse(problemDetail)
          } catch {
            // ignore
          }
        }
        const errorMessage =
          problemDetail?.detail ||
          problemDetail?.message ||
          err.message ||
          '저장에 실패했습니다.'
        setError(errorMessage)
        openAlert('오류', `저장 실패: ${errorMessage}`)
      } finally {
        setIsLoading(false)
      }
    },
    [custMstId, custCd, fetchHpLoginUsers, openAlert]
  )

  const handleUpdateHpLoginUserFromDlg = useCallback(
    async (hpLoginUserId: string, formData: Partial<HpLoginUserRow>) => {
      setIsLoading(true)
      setError(null)
      try {
        const command: HpLoginUserUpdateCommand = {
          hpLoginUserId,
          custMstId,
          custCd,
          loginId: formData.loginId ?? '',
          hpCustDiv: formData.hpCustDiv,
          loginNm: formData.loginNm,
          loginPersonContact: formData.loginPersonContact,
          useYn: formData.useYn ?? true,
          ...(formData.loginPswd ? { loginPswd: formData.loginPswd } : {}),
        }
        await hpLoginUserService.updateHpLoginUser(hpLoginUserId, command)
        openAlert('성공', '저장되었습니다.')
        await fetchHpLoginUsers()
      } catch (err: any) {
        let problemDetail = err?.response?.data
        if (typeof problemDetail === 'string') {
          try {
            problemDetail = JSON.parse(problemDetail)
          } catch {
            // ignore
          }
        }
        const errorMessage =
          problemDetail?.detail ||
          problemDetail?.message ||
          err.message ||
          '저장에 실패했습니다.'
        setError(errorMessage)
        openAlert('오류', `저장 실패: ${errorMessage}`)
      } finally {
        setIsLoading(false)
      }
    },
    [custMstId, custCd, fetchHpLoginUsers, openAlert]
  )

  const handleAddCustReqPossTstItemsFromDlg = useCallback(
    async (items: Array<{ tstCd: string; tstNm: string }>) => {
      if (!custMstId) {
        openAlert('오류', '고객 정보가 없습니다.')
        return
      }
      setIsLoading(true)
      setError(null)
      try {
        const results = await Promise.allSettled(
          items.map(item =>
            custReqPossTstItemService.createCustReqPossTstItem({
              custMstId,
              custCd,
              tstCd: item.tstCd,
            })
          )
        )
        const rejected = results.filter(
          r => r.status === 'rejected'
        ) as PromiseRejectedResult[]
        if (rejected.length > 0) {
          let problemDetail = rejected[0].reason?.response?.data
          if (typeof problemDetail === 'string') {
            try {
              problemDetail = JSON.parse(problemDetail)
            } catch {
              // ignore
            }
          }
          const errMsg =
            problemDetail?.detail ||
            problemDetail?.message ||
            rejected[0].reason?.message ||
            'Unknown error'
          openAlert(
            '오류',
            `총 ${results.length}건 중 ${rejected.length}건 저장 실패. 에러: ${errMsg}`
          )
        } else {
          openAlert('성공', '저장되었습니다.')
        }
        await fetchCustReqPossTstItems()
      } catch (err: any) {
        setError(err.message)
        openAlert('오류', `저장 실패: ${err.message}`)
      } finally {
        setIsLoading(false)
      }
    },
    [custMstId, custCd, fetchCustReqPossTstItems, openAlert]
  )

  const openCustReqPossTstItemSelectDlg = useCallback(() => {
    if (!custMstId) {
      openAlert('알림', '고객을 먼저 선택해주세요.')
      return
    }
    const existingTstCds = custReqPossTstItemList
      .filter(r => r.custReqPossTstItemId && r.custReqPossTstItemId > 0)
      .map(r => r.tstCd)
    openCustReqPossTstItemSelectDlgFn({
      actions: {
        onAdd: handleAddCustReqPossTstItemsFromDlg,
      },
      data: {
        existingTstCds,
      },
    })
  }, [
    custMstId,
    custReqPossTstItemList,
    openCustReqPossTstItemSelectDlgFn,
    handleAddCustReqPossTstItemsFromDlg,
    openAlert,
  ])

  // 엑셀 업로드 핸들러 (A열 row1~ 검사코드 읽기)
  const handleExcelUploadForTstItems = useCallback(
    async (event: React.ChangeEvent<HTMLInputElement>) => {
      const file = event.target.files?.[0]
      if (!file) return

      try {
        if (!custMstId) {
          openAlert('알림', '고객을 먼저 선택해주세요.')
          return
        }

        const arrayBuffer = await file.arrayBuffer()
        const workbook = XLSX.read(arrayBuffer, { type: 'array' })
        const firstSheet = workbook.Sheets[workbook.SheetNames[0]]
        const rows = XLSX.utils.sheet_to_json<any[]>(firstSheet, {
          header: 1,
          raw: false,
        })

        const tstCds = rows
          .map(row => String(row[0] ?? '').trim())
          .filter(code => code !== '')

        if (tstCds.length === 0) {
          openAlert('알림', '엑셀 A열에 검사코드가 없습니다.')
          return
        }

        // 엑셀 내 중복 제거
        const uniqueCds = [...new Set(tstCds)]

        // ① 이미 등록된 코드 프론트 필터링
        const existingCodes = new Set(
          custReqPossTstItemList
            .filter(r => r.custReqPossTstItemId && r.custReqPossTstItemId > 0)
            .map(r => r.tstCd)
        )
        const alreadyRegistered = uniqueCds.filter(cd => existingCodes.has(cd))
        const toUpload = uniqueCds.filter(cd => !existingCodes.has(cd))

        if (toUpload.length === 0) {
          openAlert(
            '알림',
            `선택한 ${uniqueCds.length}건이 모두 이미 등록된 코드입니다.`
          )
          return
        }

        setIsLoading(true)
        setError(null)

        // ② 개별 API 호출
        const results = await Promise.allSettled(
          toUpload.map(tstCd =>
            custReqPossTstItemService.createCustReqPossTstItem({
              custMstId,
              custCd,
              tstCd,
            })
          )
        )

        // ③ 실패 건 detail 취합
        const failedMessages: string[] = []
        results.forEach((result, idx) => {
          if (result.status === 'rejected') {
            let problemDetail = result.reason?.response?.data
            if (typeof problemDetail === 'string') {
              try {
                problemDetail = JSON.parse(problemDetail)
              } catch {
                // ignore
              }
            }
            const detail =
              problemDetail?.detail ||
              problemDetail?.message ||
              result.reason?.message ||
              '알 수 없는 오류'
            failedMessages.push(`${toUpload[idx]}: ${detail}`)
          }
        })

        const successCount = results.filter(
          r => r.status === 'fulfilled'
        ).length

        // ④ 결과 메시지 조합
        const lines: string[] = []
        if (successCount > 0) lines.push(`${successCount}건 등록 성공`)
        if (alreadyRegistered.length > 0)
          lines.push(`${alreadyRegistered.length}건 이미 등록됨 (skip)`)
        if (failedMessages.length > 0)
          lines.push(`${failedMessages.length}건 실패:\n${failedMessages.join('\n')}`)

        openAlert(
          failedMessages.length > 0 ? '결과' : '성공',
          lines.join('\n')
        )

        if (successCount > 0) {
          await fetchCustReqPossTstItems()
        }
      } catch (err: any) {
        openAlert('오류', `엑셀 파일 읽기 실패: ${err.message}`)
      } finally {
        setIsLoading(false)
        if (excelFileInputRef.current) {
          excelFileInputRef.current.value = ''
        }
      }
    },
    [
      custMstId,
      custCd,
      custReqPossTstItemList,
      fetchCustReqPossTstItems,
      openAlert,
    ]
  )

  const openHpLoginUserCreateDlg = useCallback(() => {
    openHpLoginUserDlg({
      actions: {
        onAdd: handleCreateHpLoginUserFromDlg,
      },
      data: {
        mode: 'add',
        hpCustDivOptions,
      },
    })
  }, [openHpLoginUserDlg, handleCreateHpLoginUserFromDlg, hpCustDivOptions])

  const openHpLoginUserEditDlg = useCallback(
    (row: HpLoginUserRow) => {
      openHpLoginUserDlg({
        actions: {
          onUpdate: (formData: Partial<HpLoginUserRow>) =>
            handleUpdateHpLoginUserFromDlg(row.hpLoginUserId!, formData),
        },
        data: {
          mode: 'edit',
          rowData: row,
          hpCustDivOptions,
        },
      })
    },
    [openHpLoginUserDlg, handleUpdateHpLoginUserFromDlg, hpCustDivOptions]
  )

  const handleDeleteHpLoginUser = useCallback(
    async (selected: HpLoginUserRow[]) => {
      if (selected.length === 0) {
        openAlert('알림', '삭제할 항목을 선택해주세요.')
        return
      }

      openConfirm(
        '확인',
        `선택된 ${selected.length}개의 항목을 삭제하시겠습니까?`,
        async () => {
          setIsLoading(true)
          setError(null)
          try {
            const results = await Promise.allSettled(
              selected.map(r =>
                hpLoginUserService.deleteHpLoginUser(r.hpLoginUserId!)
              )
            )
            const failedCount = results.filter(
              r => r.status === 'rejected'
            ).length
            if (failedCount > 0) {
              openAlert(
                '오류',
                `총 ${selected.length}건 중 ${failedCount}건 삭제에 실패했습니다.`
              )
            } else {
              openAlert('성공', '삭제되었습니다.')
            }

            await fetchHpLoginUsers()
          } catch (err: any) {
            setError(err.message)
            openAlert('오류', `삭제 실패: ${err.message}`)
          } finally {
            setIsLoading(false)
          }
        }
      )
    },
    [fetchHpLoginUsers, openAlert, openConfirm]
  )

  // 연동정보 저장
  const handleSaveReqRstIfMethod = useCallback(
    async (reqMethodCd: string, reqIfTypeCd: string | null, excelReqProcCd: string | null) => {
      setIsLoading(true)
      setError(null)
      try {
        if (!custMstId) {
          throw new Error('고객 정보가 없습니다.')
        }

        if (!reqMethodCd) {
          throw new Error('의뢰방식을 선택해주세요.')
        }

        if (!reqIfTypeCd) {
          throw new Error('연동 유형을 선택해주세요.')
        }

        await customerService.updateCustReqIfMethod(custMstId, {
          reqMethodCd,
          reqIfTypeCd,
          excelReqProcCd,
        })
        openAlert('성공', '저장되었습니다.')
      } catch (err: any) {
        setError(err.message)
      } finally {
        setIsLoading(false)
      }
    },
    [custMstId, openAlert]
  )

  // 검사코드 저장 (검사코드 목록 + reqPossYn 함께 저장)
  const handleSaveCustReqPossTstItems = useCallback(
    async (modified?: ModifiedRows) => {
      if (!modified) return

      // ApiDataTable이 추적한 createdRows, updatedRows 사용
      const createdRows = modified.createdRows as CustReqPossTstItemRow[]
      const updatedRows = modified.updatedRows as CustReqPossTstItemRow[]

      if (!createdRows.length && !updatedRows.length) {
        // 신규/수정 row 없으면 reqPossTstLimitYn만 저장
        setIsLoading(true)
        setError(null)
        try {
          await custReqPossTstItemService.updateReqPossYn(
            custMstId,
            reqPossTstLimitYn ?? false
          )
          await fetchCustReqPossTstItems()

          // ✅ 저장 성공 후 Map 정리
          pendingTstNmMapRef.current.clear()
          setCustReqPossTstItemsToDelete([])

          openAlert('성공', '저장되었습니다.')
        } catch (err: any) {
          const errorMessage =
            err?.response?.data?.detail ||
            err?.response?.data?.message ||
            err.message
          setError(errorMessage)
        } finally {
          setIsLoading(false)
        }
        return
      }

      setIsLoading(true)
      setError(null)
      try {
        // 중복 체크 (Frontend)
        const tstCodes = createdRows
          .map(row => row.tstCd?.trim())
          .filter(Boolean)
        const existingCodes = custReqPossTstItemList
          .filter(
            item => item.custReqPossTstItemId && item.custReqPossTstItemId > 0
          )
          .map(item => item.tstCd)

        const duplicates = tstCodes.filter(code => existingCodes.includes(code))
        if (duplicates.length > 0) {
          throw new Error(
            `검사코드 ${duplicates.join(', ')}는 이미 등록되어 있습니다.`
          )
        }

        // 신규 행 POST
        const creates = createdRows.map(row => {
          if (!row.tstCd?.trim()) {
            throw new Error('검사코드를 입력해주세요.')
          }
          const command: CustReqPossTstItemCommand = {
            custMstId,
            custCd,
            tstCd: row.tstCd,
          }
          return custReqPossTstItemService.createCustReqPossTstItem(command)
        })

        // 수정 행 PUT
        const updates = updatedRows.map(row => {
          if (!row.custReqPossTstItemId) {
            throw new Error('수정할 항목의 ID가 없습니다.')
          }
          if (!row.tstCd?.trim()) {
            throw new Error('검사코드를 입력해주세요.')
          }
          const command: CustReqPossTstItemUpdateCommand = {
            tstCd: row.tstCd,
          }
          return custReqPossTstItemService.updateCustReqPossTstItem(
            row.custReqPossTstItemId,
            command
          )
        })

        const results = await Promise.allSettled([...creates, ...updates])
        const rejected = results.filter(
          r => r.status === 'rejected'
        ) as PromiseRejectedResult[]

        if (rejected.length > 0) {
          let problemDetail = rejected[0].reason?.response?.data

          // JSON 문자열 파싱 처리
          if (typeof problemDetail === 'string') {
            try {
              problemDetail = JSON.parse(problemDetail)
            } catch (parseError) {
              // 파싱 실패 시 무시
            }
          }

          const sampleError =
            problemDetail?.detail ||
            problemDetail?.message ||
            rejected[0].reason?.message ||
            'Unknown error'
          throw new Error(
            `총 ${results.length}건 중 ${rejected.length}건 저장 실패. 에러: ${sampleError}`
          )
        } else {
          // reqPossTstLimitYn 저장
          await custReqPossTstItemService.updateReqPossYn(
            custMstId,
            reqPossTstLimitYn ?? false
          )
          openAlert('성공', '저장되었습니다.')
        }

        // refetch
        await fetchCustReqPossTstItems()

        // ✅ 저장 성공 후 Map 정리
        pendingTstNmMapRef.current.clear()
        setCustReqPossTstItemsToDelete([])
      } catch (err: any) {
        let problemDetail = err?.response?.data

        // JSON 문자열 파싱 처리
        if (typeof problemDetail === 'string') {
          try {
            problemDetail = JSON.parse(problemDetail)
          } catch (parseError) {
            // 파싱 실패 시 무시
          }
        }

        const errorMessage =
          problemDetail?.detail ||
          problemDetail?.message ||
          err.message ||
          '저장에 실패했습니다.'

        setError(errorMessage)
      } finally {
        setIsLoading(false)
      }
    },
    [
      custMstId,
      custCd,
      reqPossTstLimitYn,
      custReqPossTstItemList,
      fetchCustReqPossTstItems,
      openAlert,
    ]
  )

  // 검사코드 삭제
  const handleDeleteCustReqPossTstItems = useCallback(
    async (selected: CustReqPossTstItemRow[]) => {
      if (selected.length === 0) {
        openAlert('알림', '삭제할 항목을 선택해주세요.')
        return
      }

      const newRows = selected.filter(
        r => !r.custReqPossTstItemId || r.custReqPossTstItemId < 0
      )

      const existingRows = selected.filter(
        r => r.custReqPossTstItemId && r.custReqPossTstItemId > 0
      )

      openConfirm(
        '확인',
        `선택된 ${selected.length}개의 항목을 삭제하시겠습니까?`,
        async () => {
          setIsLoading(true)
          setError(null)
          try {
            // 기존 행만 서버 삭제 요청
            if (existingRows.length > 0) {
              const results = await Promise.allSettled(
                existingRows.map(r =>
                  custReqPossTstItemService.deleteCustReqPossTstItem(
                    r.custReqPossTstItemId!
                  )
                )
              )
              const failedCount = results.filter(
                r => r.status === 'rejected'
              ).length
              if (failedCount > 0) {
                openAlert(
                  '오류',
                  `총 ${existingRows.length}건 중 ${failedCount}건 삭제에 실패했습니다.`
                )
              } else {
                openAlert('성공', '삭제되었습니다.')
              }
            } else {
              openAlert('성공', '삭제되었습니다.')
            }

            // 신규 행은 deleteValues로 전달 (ApiDataTable이 처리)
            if (newRows.length > 0) {
              setCustReqPossTstItemsToDelete(newRows)
            }

            // 기존 행 삭제했으면 재조회
            if (existingRows.length > 0) {
              await fetchCustReqPossTstItems()
            }
          } catch (err: any) {
            setError(err.message)
            openAlert('오류', `삭제 실패: ${err.message}`)
          } finally {
            setIsLoading(false)
          }
        }
      )
    },
    [fetchCustReqPossTstItems, openAlert, openConfirm]
  )

  // 첨부파일 조회
  const fetchAttachedDocs = useCallback(async (groupId: string) => {
    if (!groupId) return
    try {
      const response = await attachFileService.getFilesByGroupId(groupId)
      if (response.data && Array.isArray(response.data)) {
        const files: AttachedDocFileRow[] = response.data.map(
          (file: AttachedFile) => ({
            _uiKey: `existing-${file.attachedFileId}`,
            attachedFileId: file.attachedFileId,
            additionalInfoCd: file.additionalInfoCd || '',
            orgFileName: file.orgFileName || '',
            fileExtension: file.fileExtension,
            fileSize: file.fileSize || 0,
            creator: file.creator,
            createDtime: file.createDtime,
            isExisting: true,
          })
        )
        setAttachedDocFiles(files)
      }
    } catch (err: any) {
      console.error('첨부파일 조회 실패:', err)
      setAttachedDocFiles([])
    }
  }, [])

  // customerData.atchFileGrupId로 파일 조회
  useEffect(() => {
    if (customerData?.atchFileGrupId) {
      fetchAttachedDocs(customerData.atchFileGrupId)
    }
  }, [customerData, fetchAttachedDocs])

  // 파일 선택 핸들러
  const handleFileSelect = useCallback(
    (event: React.ChangeEvent<HTMLInputElement>) => {
      const files = Array.from(event.target.files || [])
      if (files.length === 0) return

      // Check against active files (excluding marked for deletion)
      const activeFiles = attachedDocFiles.filter(f => !f._markedForDeletion)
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

      // 파일 크기 검증
      const oversized = files.filter(
        f => f.size > MAX_FILE_SIZE_MB * 1024 * 1024
      )
      if (oversized.length > 0) {
        openAlert(
          '알림',
          `파일 크기가 ${MAX_FILE_SIZE_MB}MB를 초과하는 파일이 있습니다: ${oversized.map(f => f.name).join(', ')}`
        )
        if (fileInputRef.current) {
          fileInputRef.current.value = ''
        }
        return
      }

      // Generate deterministic _uiKey with collision detection
      const existingKeys = new Set(attachedDocFiles.map(f => f._uiKey))
      const newFileRows: AttachedDocFileRow[] = files.map(file => {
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

      setAttachedDocFiles(prev => [...prev, ...newFileRows])

      // 파일 입력 초기화
      if (fileInputRef.current) {
        fileInputRef.current.value = ''
      }
    },
    [attachedDocFiles, openAlert]
  )

  // 파일 삭제 핸들러
  const handleDeleteFiles = useCallback(
    async (selected: AttachedDocFileRow[]) => {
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

        // 2. UI에서 제거 (신규 파일 + 방금 삭제한 기존 파일 모두)
        setAttachedDocFiles(prev =>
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
    async (fileRow: AttachedDocFileRow) => {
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
        console.error('파일 다운로드 실패:', err)
        openAlert('오류', '파일 다운로드에 실패했습니다.')
      } finally {
        setDownloadingFileId(null)
      }
    },
    [openAlert]
  )

  // 첨부파일 별도 저장 핸들러
  const handleSaveAttachedDocs = useCallback(async () => {
    setIsLoading(true)
    setError(null)

    try {
      let finalAtchGrupId = customerData?.atchFileGrupId

      // 1. 새 파일 업로드 및 그룹화
      const newFiles = attachedDocFiles.filter(f => !f.isExisting && f.file)

      if (newFiles.length > 0) {
        // 파일 유형 검증
        const filesWithoutType = newFiles.filter(f => !f.additionalInfoCd)
        if (filesWithoutType.length > 0) {
          openAlert('알림', '모든 파일의 첨부파일 유형을 선택해주세요.')
          setIsLoading(false)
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
          attachedFileGroupId: finalAtchGrupId || null,
          newFiles: uploadedFiles,
        })

        finalAtchGrupId = saveResult.data.attachedFileGroupId
      }

      // 3. 고객 마스터의 atchFileGrupId 업데이트
      if (finalAtchGrupId && customerData?.custMstId) {
        try {
          await customerService.updateCustAtchFile(
            customerData.custMstId,
            finalAtchGrupId
          )
        } catch (updateErr: any) {
          console.error('고객 마스터 업데이트 실패:', updateErr)
          const updateErrorMsg =
            updateErr?.response?.data?.detail ||
            updateErr?.response?.data?.message ||
            '고객 정보 업데이트에 실패했습니다.'

          openAlert(
            '경고',
            `첨부파일은 저장되었으나 고객 정보 업데이트 실패:\n${updateErrorMsg}`
          )
          // 파일은 저장되었으므로 계속 진행
        }
      }

      openAlert('성공', '첨부파일이 저장되었습니다.')

      // 3. 파일 목록 재조회
      if (finalAtchGrupId) {
        await fetchAttachedDocs(finalAtchGrupId)
      }
    } catch (err: any) {
      console.error('첨부파일 저장 실패:', err)

      const errorMessage =
        err?.response?.data?.detail ||
        err?.response?.data?.message ||
        err.message ||
        '첨부파일 저장에 실패했습니다.'

      setError(errorMessage)
      openAlert('오류', `첨부파일 저장 실패: ${errorMessage}`)
    } finally {
      setIsLoading(false)
    }
  }, [customerData, attachedDocFiles, fetchAttachedDocs, openAlert])

  return {
    custAddInfoList,
    custAddInfoToDelete,
    hpLoginUserList,
    custReqPossTstItemList,
    custReqPossTstItemsToDelete,
    reqPossTstLimitYn,
    isLoading,
    error,
    handleSave,
    handleCustAddInfoCellEditComplete,
    handleDeleteCustAddInfo,
    handleDeleteHpLoginUser,
    openHpLoginUserCreateDlg,
    openHpLoginUserEditDlg,
    openCustReqPossTstItemSelectDlg,
    excelFileInputRef,
    handleExcelUploadForTstItems,
    handleSaveReqRstIfMethod,
    handleSaveCustReqPossTstItems,
    handleCustReqPossTstItemCellEditComplete,
    handleDeleteCustReqPossTstItems,
    pendingTstNmMapRef,
    setReqPossTstLimitYn,
    setCustReqPossTstItemList,
    spnoteDivCdOptions,
    hpCustDivOptions,
    reqMethodRadioOptions,
    reqIfTypeRQIFOptions: reqIfTypeRQIFSelectOptions,
    reqIfTypeRITPOptions: reqIfTypeRITPSelectOptions,
    excelReqProcOptions,
    // 첨부파일 관련
    attachedDocFiles,
    visibleFiles,
    setAttachedDocFiles,
    fileInputRef,
    handleFileSelect,
    handleDeleteFiles,
    downloadingFileId,
    handleDownloadFile,
    handleSaveAttachedDocs,
    caftOptions,
  }
}
