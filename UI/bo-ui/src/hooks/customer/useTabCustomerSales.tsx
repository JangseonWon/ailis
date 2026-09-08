import {
  CustContactCommand,
  CustContactResponse,
  CustContactSearchParam,
} from '@/core/dto/customer/custContact.dto'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import {
  SalsActionCommand,
  SalsActionResponse,
  SalsActionSearchParam,
} from '@/core/dto/customer/salsAction.dto'
import {
  SalsPicInfoCommand,
  SalsPicInfoResponse,
  SalsPicInfoSearchParam,
} from '@/core/dto/customer/salsPicInfo.dto'
import {
  EditorColumnProps,
  HeaderParams,
  PageParams,
} from '@/core/dto/shared/shared.dto'
import custContactService from '@/core/services/customer/custContact.service'
import customerService from '@/core/services/customer/customer.service'
import salsActionService from '@/core/services/customer/salsAction.service'
import salsPicInfoService from '@/core/services/customer/salsPicInfo.service'
import { ModifiedRows } from '@components/shared/datatable/DataTableTopBtns'
import FormDate from '@components/shared/form/FormDate'
import FormSelect from '@components/shared/form/FormSelect'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import useSystemCodeStore from '@store/useSystemCodeStore'
import dayjs from 'dayjs'
import { ColumnEditorOptions } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'

interface UseTabCustomerSalesProps {
  customerData: CustResponse | null
}

export interface SalsActionRow extends Partial<SalsActionResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
  visitDtime?: string
  isCreatedRow?: boolean
}

export interface SalsPicInfoRow extends Partial<SalsPicInfoResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
  isCreatedRow?: boolean
}

export interface CustContactRow extends Partial<CustContactResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
  isCreatedRow?: boolean
}

/** ===================== 공통 상수/헬퍼 ===================== **/

const PAGE_ALL: PageParams = { page: 0, size: 999 }
const DF_DATE = 'YYYY-MM-DD'

const SERVER_FIELDS = [
  'creator',
  'empNm',
  'createDtime',
  'updater',
  'updateDtime',
] as const

const omit = <T extends object, K extends keyof T>(
  obj: T,
  keys: readonly K[]
) =>
  Object.fromEntries(
    Object.entries(obj).filter(([k]) => !keys.includes(k as K))
  ) as Omit<T, K>

const parseErr = (err: any) =>
  err?.response?.data?.message ?? err?.message ?? '알 수 없는 오류'

const getPageContent = (data: any): any[] => {
  if (Array.isArray(data)) return data
  return data?.content ?? []
}

const toServerDateTime = (v?: string | null) =>
  v ? dayjs(v).toISOString() : null

const normDate = (d?: string | null) => (d ? dayjs(d).format(DF_DATE) : null)

const pickIds = <T extends Record<string, any>>(rows: T[], pk: string) =>
  rows
    .map(r => r?.[pk])
    .filter(v => v !== undefined && v !== null && `${v}`.length > 0)

const buildSalsPicInfoCommand = (
  row: Partial<SalsPicInfoRow>,
  custMstId: string,
  custCd: string
): { cmd: SalsPicInfoCommand | null; errors: string[] } => {
  const errors: string[] = []
  const salsTeamCd = row.salsTeamCd?.toString().trim()
  const empUserId = row.empUserId?.toString().trim()
  const applyStartDt = row.applyStartDt ? normDate(row.applyStartDt) : null
  const applyEndDt = row.applyEndDt ? normDate(row.applyEndDt) : null

  if (!custMstId) errors.push('고객 ID')
  if (!custCd) errors.push('고객 코드')
  if (!salsTeamCd) errors.push('영업팀')
  if (!empUserId) errors.push('담당자')
  if (!applyStartDt) errors.push('적용시작일자')

  if (errors.length > 0) {
    return { cmd: null, errors }
  }

  return {
    cmd: {
      custMstId,
      custCd,
      salsTeamCd: salsTeamCd!,
      empUserId: empUserId!,
      applyStartDt: applyStartDt!,
      applyEndDt,
    },
    errors: [],
  }
}

/** ===================== 인라인 에디터 컴포넌트 ===================== **/
const EmpUserEditor: React.FC<{
  options: ColumnEditorOptions
  empUserOptions: { label: string; value: string }[]
  salsTeamOptions: { label: string; value: string }[]
  fetchEmpUsers: (params: { deptCd: string }) => void
  getDeptCdFromSalsTeamCd: (salsTeamCd: string | undefined) => string | null
  empUserNames: Map<string, string>
  setEmpUserNames: React.Dispatch<React.SetStateAction<Map<string, string>>>
}> = ({
  options,
  empUserOptions,
  salsTeamOptions,
  fetchEmpUsers,
  getDeptCdFromSalsTeamCd,
  empUserNames,
  setEmpUserNames,
}) => {
  const row = options.rowData as SalsPicInfoRow
  const hasTeam = !!row.salsTeamCd

  const [localOptions, setLocalOptions] = useState<
    { label: string; value: string }[]
  >([{ label: '선택', value: '' }])

  // 현재 행의 영업팀 코드에서 dept_cd 추출
  useEffect(() => {
    const salsTeamCd = row.salsTeamCd

    if (salsTeamCd) {
      const deptCd = getDeptCdFromSalsTeamCd(salsTeamCd)
      if (deptCd) {
        customerService
          .getUsersByDepartment(deptCd, undefined)
          .then(response => {
            const users = getPageContent(response.data)

            // 현재 선택된 담당자가 이 팀 소속인지 검증
            if (row.empUserId) {
              const isValidUser = users.some(
                (user: any) => user.userId === row.empUserId
              )
              // 다른 팀 소속이면 초기화
              if (!isValidUser) {
                row.empUserId = ''
                row.empUserNm = undefined
                options.editorCallback?.('')
              }
            }

            const userOptions = users.map((user: any) => {
              const mapped = {
                label: `${user.userId} - ${user.userNm}`,
                value: user.userId,
              }
              return mapped
            })
            userOptions.sort((a: { label: string }, b: { label: string }) =>
              a.label.localeCompare(b.label)
            )
            const finalOptions = [{ label: '선택', value: '' }, ...userOptions]
            setLocalOptions(finalOptions)
          })
          .catch(error => {
            console.error('[DEBUG] API error:', error)
            setLocalOptions([{ label: '선택', value: '' }])
          })
      }
    }
  }, [row.salsTeamCd, getDeptCdFromSalsTeamCd])

  return (
    <FormSelect
      name='empUserId'
      value={row.empUserId || ''}
      onChange={e => {
        const selectedValue = e.value
        options.editorCallback?.(selectedValue)
        row.empUserId = selectedValue

        // 선택된 사용자의 이름도 저장
        const selectedOption = localOptions.find(
          opt => opt.value === selectedValue
        )
        if (selectedOption && selectedOption.value) {
          const labelParts = selectedOption.label.split(' - ')
          const userName =
            labelParts.length > 1 ? labelParts[1] : selectedOption.label
          ;(row as any).empUserNm = userName

          // 별도 Map에 저장 (salsPicInfos 건드리지 않음)
          setEmpUserNames(prev => new Map(prev).set(row._uiKey, userName))
        } else {
          ;(row as any).empUserNm = undefined
          setEmpUserNames(prev => {
            const newMap = new Map(prev)
            newMap.delete(row._uiKey)
            return newMap
          })
        }
      }}
      options={localOptions}
      optionLabel='label'
      optionValue='value'
      placeholder={hasTeam ? '담당자 선택' : '먼저 영업팀을 선택하세요'}
      disabled={!hasTeam}
      autoFocus={hasTeam}
    />
  )
}

/** ===================== 메인 훅 ===================== **/

export const useTabCustomerSales = ({
  customerData,
}: UseTabCustomerSalesProps) => {
  const custMstId = customerData?.custMstId || ''
  const custCd = customerData?.custCd || ''

  // useDialog 훅 호출
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  // 데이터
  const [custContacts, setCustContacts] = useState<CustContactRow[]>([])
  const [custContactsToDelete, setCustContactsToDelete] = useState<
    CustContactRow[]
  >([])
  const [salsActions, setSalsActions] = useState<SalsActionRow[]>([])
  const [salsActionsToDelete, setSalsActionsToDelete] = useState<
    SalsActionRow[]
  >([])
  const [salsPicInfos, setSalsPicInfos] = useState<SalsPicInfoRow[]>([])
  const [salsPicInfosToDelete, setSalsPicInfosToDelete] = useState<
    SalsPicInfoRow[]
  >([])
  const [deletedRowKeys, setDeletedRowKeys] = useState(new Set<string>())

  // 담당자 이름 매핑 (행 ID → 사용자 이름)
  const [empUserNames, setEmpUserNames] = useState<Map<string, string>>(
    new Map()
  )

  // 로딩/에러
  const [loadingCount, setLoadingCount] = useState(0)
  const [error, setError] = useState<string | null>(null)
  const begin = () => setLoadingCount(c => c + 1)
  const end = () => setLoadingCount(c => Math.max(0, c - 1))
  const isLoading = loadingCount > 0

  // 코드
  const systemCodeArgs = useMemo(() => ['SLTM', 'OP', 'VSPP'], [])
  const { useCodeOptions } = useSystemCode(systemCodeArgs)
  const sltmOptions = useCodeOptions('SLTM')
  const vsppOptions = useCodeOptions('VSPP')
  const opOptions = useCodeOptions('OP')
  const salsTeamOptions = useMemo(() => [...sltmOptions], [sltmOptions])

  // 요청 레이스 가드: 마지막 응답만 반영
  const seqPic = useRef(0)
  const seqContact = useRef(0)
  const seqAction = useRef(0)

  // 담당자 선택박스 옵션
  const [empUserOptions, setEmpUserOptions] = useState<
    { label: string; value: string }[]
  >([{ label: '선택', value: '' }])

  // 초기 로드 플래그 (각 row별로 관리하기 위해 WeakMap 사용 불가, 단일 플래그 사용)
  const isInitialEmpUserLoad = useRef(true)

  // Fetchers
  const fetchSalsPicInfos = useCallback(async () => {
    if (!custMstId) return
    const seq = ++seqPic.current
    begin()
    setError(null)
    try {
      const searchParam: SalsPicInfoSearchParam = { custMstId }
      const response = await salsPicInfoService.getSalsPicInfos({
        ...PAGE_ALL,
        ...searchParam,
      })
      const rows: SalsPicInfoRow[] = (response.data.content ?? []).map(
        (item: SalsPicInfoResponse) => ({
          ...item,
          _uiKey: String(item.gcgnSalsPicInfoId),
          custMstId,
          custCd,
        })
      )
      if (seq === seqPic.current) setSalsPicInfos(rows)
    } catch (err: any) {
      setError(parseErr(err))
      setSalsPicInfos([])
    } finally {
      end()
    }
  }, [custMstId, custCd])

  const fetchCustContacts = useCallback(async () => {
    if (!custMstId) return
    const seq = ++seqContact.current
    begin()
    setError(null)
    try {
      const response = await custContactService.getCustContacts(custMstId, {
        ...PAGE_ALL,
      } as CustContactSearchParam & PageParams)
      const rows: CustContactRow[] = (response.data.content ?? []).map(
        (item: CustContactResponse) => ({
          ...item,
          _uiKey: String(item.custContactId),
          custMstId,
          custCd,
          useYn: !!item.useYn,
        })
      )
      if (seq === seqContact.current) setCustContacts(rows)
    } catch (err: any) {
      setError(parseErr(err))
      setCustContacts([])
    } finally {
      end()
    }
  }, [custMstId, custCd])

  const fetchSalsActions = useCallback(async () => {
    if (!custMstId) return
    const seq = ++seqAction.current
    begin()
    setError(null)
    try {
      const response = await salsActionService.getSalsActions(custMstId, {
        ...PAGE_ALL,
      } as SalsActionSearchParam & PageParams)
      const rows: SalsActionRow[] = (response.data.content ?? []).map(
        (item: SalsActionResponse) => ({
          ...item,
          _uiKey: String(item.salsActionId),
          custMstId,
          custCd,
          useYn: !!item.useYn,
        })
      )
      if (seq === seqAction.current) setSalsActions(rows)
    } catch (err: any) {
      setError(parseErr(err))
      setSalsActions([])
    } finally {
      end()
    }
  }, [custMstId, custCd])

  // 담당자 조회 API (by department)
  const { callApi: fetchEmpUsers } = useApi({
    api: (params: { deptCd: string }, headerParams?: HeaderParams) => {
      return customerService.getUsersByDepartment(
        params.deptCd,
        undefined,
        headerParams
      )
    },
    onSuccess: (data: any) => {
      const users = getPageContent(data)
      const options = users.map((user: any) => ({
        label: user.userNm,
        value: user.userId,
      }))
      options.sort((a: { label: string }, b: { label: string }) =>
        a.label.localeCompare(b.label)
      )
      const finalOptions = [{ label: '선택', value: '' }, ...options]
      setEmpUserOptions(finalOptions)
    },
    onError: (error: any) => {
      console.error('[DEBUG] Failed to fetch emp users:', error)
      setEmpUserOptions([{ label: '선택', value: '' }])
    },
  })

  // SLTM 시스템 코드의 etc1 값(dept_cd) 가져오기
  const getDeptCdFromSalsTeamCd = useCallback(
    (salsTeamCd: string | undefined): string | null => {
      if (!salsTeamCd) return null
      const { systemCodes } = useSystemCodeStore.getState()
      const sltmCodes = systemCodes['SLTM'] || []
      const found = sltmCodes.find(code => code.cd === salsTeamCd)
      return found?.etc1 || null
    },
    []
  )

  // 초기 로드
  useEffect(() => {
    if (custMstId) {
      fetchSalsPicInfos()
      fetchCustContacts()
      fetchSalsActions()
      setDeletedRowKeys(new Set())
    } else {
      setSalsPicInfos([])
      setCustContacts([])
      setSalsActions([])
      setDeletedRowKeys(new Set())
    }
  }, [custMstId, fetchSalsPicInfos, fetchCustContacts, fetchSalsActions])

  /** 부분 실패를 요약 알림하는 saver */
  const saveWithAllSettled = async (
    promises: Promise<any>[],
    onSuccess: () => Promise<void>,
    okMsg: string
  ) => {
    const results = await Promise.allSettled(promises)
    const rejected = results.filter(
      r => r.status === 'rejected'
    ) as PromiseRejectedResult[]

    if (rejected.length) {
      const httpErr = rejected.find(r => {
        const reason = r.reason
        return reason?.status === 400 || reason?.response?.status === 400
      })

      if (httpErr) {
        openAlert(
          '오류',
          '목록에 없는 담당자입니다.\n목록에서 담당자를 선택해주세요.'
        )
        return
      }

      const sample =
        (rejected[0].reason &&
          (rejected[0].reason.message ?? rejected[0].reason)) ||
        '에러'
      openAlert(
        '오류',
        `일부 실패(${rejected.length}/${results.length})\n예: ${sample}`
      )
    } else {
      openAlert('성공', okMsg)
    }
    await onSuccess()
  }

  // ------- Save -------
  const handleSaveSalsPicInfos = useCallback(
    async (modified?: ModifiedRows) => {
      if (!modified) return

      const createdRows = modified.createdRows.filter(
        r => !deletedRowKeys.has(r._uiKey)
      )
      const updatedRows = modified.updatedRows.filter(
        r => !deletedRowKeys.has(r._uiKey)
      )

      if (!createdRows.length && !updatedRows.length) {
        openAlert('알림', '저장할 내용이 없습니다.')
        return
      }

      let potentialGrid = [...salsPicInfos]

      updatedRows.forEach(updatedRow => {
        const index = potentialGrid.findIndex(
          r => r._uiKey === updatedRow._uiKey
        )
        if (index !== -1) {
          potentialGrid[index] = updatedRow as SalsPicInfoRow
        } else {
          potentialGrid.push(updatedRow as SalsPicInfoRow)
        }
      })

      potentialGrid = [...potentialGrid, ...(createdRows as SalsPicInfoRow[])]

      const allIds = potentialGrid.map(row => row.empUserId).filter(id => id)
      const idSet = new Set(allIds)

      if (idSet.size !== allIds.length) {
        openAlert('알림', '동일한 담당자를 중복으로 저장할 수 없습니다.')
        return
      }

      const createCmds: SalsPicInfoCommand[] = []
      const updatePayloads: { id: number; cmd: SalsPicInfoCommand }[] = []

      let hasValidationError = false

      createdRows.forEach(r => {
        if (hasValidationError) return
        const row = r as SalsPicInfoRow
        const cleaned = omit(row as any, SERVER_FIELDS)
        const { cmd, errors } = buildSalsPicInfoCommand(
          cleaned,
          custMstId,
          custCd
        )

        if (errors.length > 0) {
          openAlert('알림', `입력이 필요합니다.\n\n${errors}`)
          hasValidationError = true
        } else if (cmd) {
          createCmds.push(cmd)
        }
      })

      if (hasValidationError) {
        return
      }

      updatedRows.forEach(r => {
        if (hasValidationError) return
        const row = r as SalsPicInfoRow

        const cleaned = omit(row as any, SERVER_FIELDS)
        const { cmd, errors } = buildSalsPicInfoCommand(
          cleaned,
          custMstId,
          custCd
        )

        if (errors.length > 0) {
          openAlert('알림', `입력이 필요합니다.\n\n${errors}`)
          hasValidationError = true
        } else if (cmd) {
          updatePayloads.push({ id: row.gcgnSalsPicInfoId as number, cmd })
        }
      })

      if (hasValidationError) {
        return
      }

      begin()
      setError(null)
      try {
        const creates = createCmds.map(cmd =>
          salsPicInfoService.createSalsPicInfo(cmd)
        )
        const updates = updatePayloads.map(({ id, cmd }) =>
          salsPicInfoService.updateSalsPicInfo(id, cmd)
        )
        await saveWithAllSettled(
          [...creates, ...updates],
          fetchSalsPicInfos,
          '영업담당자 정보가 저장되었습니다.'
        )
      } catch (err: any) {
        setError(parseErr(err))
      } finally {
        end()
      }
    },
    [
      custMstId,
      custCd,
      fetchSalsPicInfos,
      salsPicInfos,
      deletedRowKeys,
      openAlert,
    ]
  )

  const handleSaveCustContacts = useCallback(
    async (modified?: ModifiedRows) => {
      if (!modified) return
      const createdRows = modified.createdRows.filter(
        r => !deletedRowKeys.has(r._uiKey)
      )
      const updatedRows = modified.updatedRows.filter(
        r => !deletedRowKeys.has(r._uiKey)
      )

      if (!createdRows.length && !updatedRows.length) {
        openAlert('알림', '저장할 내용이 없습니다.')
        return
      }

      const invalidCreated = createdRows.find(
        (r: any) => !r.acctChargeNm?.trim()
      )
      if (invalidCreated) {
        openAlert('알림', '담당자명은 필수입니다.')
        return
      }

      const invalidUpdated = updatedRows.find(
        (r: any) => !r.acctChargeNm?.trim()
      )
      if (invalidUpdated) {
        openAlert('알림', '담당자명은 필수입니다.')
        return
      }

      const modifiedByKey = new Map(
        [...createdRows, ...updatedRows].map(r => [r._uiKey, r])
      )
      const smsRecvCount = [
        ...custContacts.map(r => modifiedByKey.get(r._uiKey) ?? r),
        ...createdRows.filter(
          r => !custContacts.some(c => c._uiKey === r._uiKey)
        ),
      ].filter((r: any) => !deletedRowKeys.has(r._uiKey) && r.smsRecvYn).length

      if (smsRecvCount > 1) {
        openAlert('알림', 'SMS 대표수신은 1명만 지정할 수 있습니다.')
        return
      }

      begin()
      setError(null)

      try {
        const creates = createdRows.map(r => {
          const row = r as CustContactRow
          const cleaned = omit(row as any, SERVER_FIELDS)
          const command: CustContactCommand = {
            ...(cleaned as any),
            custMstId,
            custCd,
            useYn: true,
          }
          return custContactService.createCustContact(command)
        })

        const updates = updatedRows.map(r => {
          const row = r as CustContactRow
          const cleaned = omit(row as any, SERVER_FIELDS)
          const command: CustContactCommand = {
            ...(cleaned as any),
            custMstId,
            custCd,
            useYn: !!row.useYn,
          }
          return custContactService.updateCustContact(
            row.custContactId!,
            command
          )
        })

        await saveWithAllSettled(
          [...creates, ...updates],
          fetchCustContacts,
          '연락처 정보가 저장되었습니다.'
        )
      } catch (err: any) {
        const parsed = parseErr(err)

        if (parsed?.status === 400 || parsed?.status === 404) {
          openAlert(
            '오류',
            '목록에 없는 담당자입니다.\n목록에서 담당자를 선택해주세요.'
          )
          return
        }

        setError(parseErr(err))
      } finally {
        end()
      }
    },
    [custMstId, custCd, custContacts, deletedRowKeys, openAlert]
  )

  const handleSaveSalsActions = useCallback(
    async (modified?: ModifiedRows) => {
      if (!modified) return

      const createdRows = modified.createdRows.filter(
        r => !deletedRowKeys.has(r._uiKey)
      )
      const updatedRows = modified.updatedRows.filter(
        r => !deletedRowKeys.has(r._uiKey)
      )

      if (!createdRows.length && !updatedRows.length) {
        openAlert('알림', '저장할 내용이 없습니다.')
        return
      }

      const invalidCreated = createdRows.find(
        (r: any) => !r.visitDtime || !r.visitPrpsCd?.trim()
      )

      if (invalidCreated) {
        openAlert('알림', '방문일과 방문목적은 필수입니다.')
        return
      }

      const invalidUpdated = updatedRows.find(
        (r: any) => !r.visitDtime || !r.visitPrpsCd?.trim()
      )

      if (invalidUpdated) {
        openAlert('알림', '방문일과 방문목적은 필수입니다.')
        return
      }

      begin()
      setError(null)

      try {
        const creates = createdRows.map(r => {
          const row = r as SalsActionRow
          const cleaned = omit(row as any, SERVER_FIELDS)
          const command: SalsActionCommand = {
            ...(cleaned as any),
            custMstId,
            custCd,
            visitDtime: toServerDateTime(row.visitDtime),
            visitPrpsCd: row.visitPrpsCd,
            useYn: true,
          }
          return salsActionService.createSalsAction(command)
        })

        const updates = updatedRows.map(r => {
          const row = r as SalsActionRow
          if (!row.salsActionId) throw new Error('Updated row missing ID.')

          const cleaned = omit(row as any, SERVER_FIELDS)
          const command: SalsActionCommand = {
            ...(cleaned as any),
            custMstId,
            custCd,
            visitDtime: toServerDateTime(row.visitDtime),
            visitPrpsCd: row.visitPrpsCd,
            useYn: !!row.useYn,
          }
          return salsActionService.updateSalsAction(row.salsActionId, command)
        })

        await saveWithAllSettled(
          [...creates, ...updates],
          fetchSalsActions,
          '영업활동 정보가 저장되었습니다.'
        )
      } catch (err: any) {
        setError(parseErr(err))
      } finally {
        end()
      }
    },
    [custMstId, custCd, salsActions, deletedRowKeys, openAlert]
  )

  // ------- Delete -------
  const handleDeleteSalsPicInfos = useCallback(
    async (selected: SalsPicInfoRow[]) => {
      if (!selected.length) {
        openAlert('알림', '삭제할 항목을 선택하세요.')
        return
      }

      openConfirm(
        '확인',
        `선택된 영업담당자 ${selected.length}건을 삭제하시겠습니까?`,
        async () => {
          const uiKeysToDelete = new Set(selected.map(r => r._uiKey))
          setDeletedRowKeys(
            prev =>
              new Set([...Array.from(prev), ...Array.from(uiKeysToDelete)])
          )

          const rowsToDeleteOnServer = selected.filter(r => !r.isCreatedRow)
          const rowsToRemoveFromState = selected.filter(r => r.isCreatedRow)

          if (rowsToRemoveFromState.length > 0) {
            setSalsPicInfosToDelete(rowsToRemoveFromState)
          }

          if (rowsToDeleteOnServer.length > 0) {
            const idsToDelete = pickIds(
              rowsToDeleteOnServer,
              'gcgnSalsPicInfoId'
            )
            if (idsToDelete.length > 0) {
              begin()
              setError(null)
              try {
                const results = await Promise.allSettled(
                  idsToDelete.map(id =>
                    salsPicInfoService.deleteSalsPicInfo(id)
                  )
                )
                const failed = results.filter(
                  r => r.status === 'rejected'
                ).length
                if (failed) {
                  openAlert(
                    '오류',
                    `일부 삭제 실패(${failed}/${results.length})`
                  )
                } else {
                  openAlert('성공', '삭제되었습니다.')
                }
              } catch (err: any) {
                setError(parseErr(err))
              } finally {
                end()
                await fetchSalsPicInfos()
              }
            }
          }
        }
      )
    },
    [fetchSalsPicInfos, salsPicInfos, openAlert, openConfirm]
  )

  const handleDeleteCustContacts = useCallback(
    async (selected: CustContactRow[]) => {
      if (!selected.length) {
        openAlert('알림', '삭제할 항목을 선택하세요.')
        return
      }

      openConfirm(
        '확인',
        `선택된 연락처 ${selected.length}건을 삭제하시겠습니까?`,
        async () => {
          const uiKeysToDelete = new Set(selected.map(r => r._uiKey))
          setDeletedRowKeys(
            prev =>
              new Set([...Array.from(prev), ...Array.from(uiKeysToDelete)])
          )

          const rowsToDeleteOnServer = selected.filter(r => !r.isCreatedRow)
          const rowsToRemoveFromState = selected.filter(r => r.isCreatedRow)

          if (rowsToRemoveFromState.length > 0) {
            setCustContactsToDelete(rowsToRemoveFromState)
          }

          if (rowsToDeleteOnServer.length > 0) {
            const idsToDelete = pickIds(rowsToDeleteOnServer, 'custContactId')
            if (idsToDelete.length > 0) {
              begin()
              setError(null)
              try {
                const results = await Promise.allSettled(
                  idsToDelete.map(id =>
                    custContactService.deleteCustContact(id)
                  )
                )
                const failed = results.filter(
                  r => r.status === 'rejected'
                ).length
                if (failed) {
                  openAlert(
                    '오류',
                    `일부 삭제 실패(${failed}/${results.length})`
                  )
                } else {
                  openAlert('성공', '삭제되었습니다.')
                }
              } catch (err: any) {
                setError(parseErr(err))
              } finally {
                end()
                await fetchCustContacts()
              }
            }
          }
        }
      )
    },
    [fetchCustContacts, custContacts, openAlert, openConfirm]
  )

  const handleDeleteSalsActions = useCallback(
    async (selected: SalsActionRow[]) => {
      if (!selected.length) {
        openAlert('알림', '삭제할 항목을 선택하세요.')
        return
      }

      openConfirm(
        '확인',
        `선택된 영업활동 ${selected.length}건을 삭제하시겠습니까?`,
        async () => {
          const uiKeysToDelete = new Set(selected.map(r => r._uiKey))
          setDeletedRowKeys(
            prev =>
              new Set([...Array.from(prev), ...Array.from(uiKeysToDelete)])
          )

          const rowsToDeleteOnServer = selected.filter(r => !r.isCreatedRow)
          const rowsToRemoveFromState = selected.filter(r => r.isCreatedRow)

          if (rowsToRemoveFromState.length > 0) {
            setSalsActionsToDelete(rowsToRemoveFromState)
          }

          if (rowsToDeleteOnServer.length > 0) {
            const idsToDelete = pickIds(rowsToDeleteOnServer, 'salsActionId')
            if (idsToDelete.length > 0) {
              begin()
              setError(null)
              try {
                const results = await Promise.allSettled(
                  idsToDelete.map(id => salsActionService.deleteSalsAction(id))
                )
                const failed = results.filter(
                  r => r.status === 'rejected'
                ).length
                if (failed) {
                  openAlert(
                    '오류',
                    `일부 삭제 실패(${failed}/${results.length})`
                  )
                } else {
                  openAlert('성공', '삭제되었습니다.')
                }
              } catch (err: any) {
                setError(parseErr(err))
              } finally {
                end()
                await fetchSalsActions()
              }
            }
          }
        }
      )
    },
    [fetchSalsActions, salsActions, openAlert, openConfirm]
  )

  // --- Columns ---
  const salsPicInfoColumns: EditorColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '영업팀',
        field: 'salsTeamCd',
        style: { width: '240px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editor: (options: ColumnEditorOptions) => {
          const row = options.rowData as SalsPicInfoRow
          return (
            <FormSelect
              name='salsTeamCd'
              value={row.salsTeamCd || ''}
              onChange={e => {
                const newTeam = e.value
                const oldTeam = row.salsTeamCd

                // 팀 변경 시 담당자 데이터 클리어
                if (oldTeam && oldTeam !== newTeam && row.empUserId) {
                  row.empUserId = ''
                  row.empUserNm = undefined
                }

                options.editorCallback?.(newTeam)
              }}
              options={salsTeamOptions}
              optionLabel='label'
              optionValue='value'
            />
          )
        },
        body: (row: SalsPicInfoRow) =>
          salsTeamOptions.find(o => o.value === row.salsTeamCd)?.label ??
          row.salsTeamCd ??
          '',
      },
      {
        header: '담당자',
        field: 'empUserId',
        style: { width: '240px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editor: (options: ColumnEditorOptions) => (
          <EmpUserEditor
            options={options}
            empUserOptions={empUserOptions}
            salsTeamOptions={salsTeamOptions}
            fetchEmpUsers={fetchEmpUsers}
            getDeptCdFromSalsTeamCd={getDeptCdFromSalsTeamCd}
            empUserNames={empUserNames}
            setEmpUserNames={setEmpUserNames}
          />
        ),
        body: (row: SalsPicInfoRow) => {
          const id = row.empUserId
          // Map에서 이름 조회 (없으면 row에서)
          const name = empUserNames.get(row._uiKey) || (row as any).empUserNm

          if (!id && !name) return '-'
          if (id && name) return `${id} - ${name}`
          return id || '-'
        },
      },
      {
        header: '적용시작일자',
        field: 'applyStartDt',
        style: { width: '225px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editor: (options: ColumnEditorOptions) => (
          <FormDate
            value={options.value ? dayjs(options.value).toDate() : null}
            onChange={e => options.editorCallback?.(e.value)}
            dateFormat='yy-mm-dd'
          />
        ),
        body: (row: SalsPicInfoRow) =>
          row.applyStartDt ? dayjs(row.applyStartDt).format(DF_DATE) : '',
      },
      {
        header: '적용종료일자',
        field: 'applyEndDt',
        style: { width: '225px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        editor: (options: ColumnEditorOptions) => {
          const rowData = options.rowData as SalsPicInfoRow
          const applyStartDt = rowData.applyStartDt

          return (
            <FormDate
              value={options.value ? dayjs(options.value).toDate() : null}
              onChange={e => {
                const newApplyEndDt = e.value ? dayjs(e.value) : null
                if (
                  applyStartDt &&
                  newApplyEndDt &&
                  newApplyEndDt.isBefore(dayjs(applyStartDt))
                ) {
                  openAlert(
                    '알림',
                    '적용종료일은 적용시작일보다 빠를 수 없습니다.'
                  )
                  options.editorCallback?.(null)
                } else {
                  options.editorCallback?.(e.value)
                }
              }}
              dateFormat='yy-mm-dd'
            />
          )
        },
        body: (row: SalsPicInfoRow) =>
          row.applyEndDt ? dayjs(row.applyEndDt).format(DF_DATE) : '',
      },
      {
        header: '등록자',
        field: 'creator',
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        style: { width: '300px' },
      },
      {
        header: '등록일자',
        field: 'createDtime',
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        style: { width: '300px' },
        body: (row: SalsPicInfoResponse) =>
          row.createDtime ? dayjs(row.createDtime).format(DF_DATE) : '',
      },
    ],
    [
      salsTeamOptions,
      empUserOptions,
      fetchEmpUsers,
      getDeptCdFromSalsTeamCd,
      openAlert,
      empUserNames,
      setEmpUserNames,
    ]
  )

  const custContactColumns: EditorColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '담당자명',
        field: 'acctChargeNm',
        editorType: 'input',
        style: { width: '180px' },
      },
      {
        header: '직위/직책',
        field: 'ofpoJbpo',
        style: { width: '180px' },
        editorType: 'select',
        editorOptions: opOptions.map(o => ({ txt: o.label, val: o.value })),
        body: (row: CustContactRow) =>
          opOptions.find(o => o.value === row.ofpoJbpo)?.label ??
          row.ofpoJbpo ??
          '',
      },
      {
        header: '전화번호',
        field: 'telno',
        editorType: 'input',
        style: { width: '210px' },
      },
      {
        header: '휴대폰번호',
        field: 'phno',
        editorType: 'input',
        style: { width: '200px' },
      },
      {
        header: 'SMS 대표수신',
        field: 'smsRecvYn',
        editorType: 'checkbox',
        style: { width: '110px', textAlign: 'center' },
        body: (row: CustContactRow) => (row.smsRecvYn ? 'Y' : ''),
      },
      {
        header: '이메일',
        field: 'email',
        editorType: 'input',
        style: { width: '240px' },
      },
      {
        header: '비고',
        field: 'remark',
        editorType: 'input',
        style: { width: '240px' },
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '180px' },
        body: (row: CustContactRow) =>
          row.creator && row.empNm
            ? `${row.creator} - ${row.empNm}`
            : row.creator || '',
      },
      {
        header: '등록일자',
        field: 'createDtime',
        style: { width: '160px' },
        body: (row: CustContactRow) =>
          row.createDtime ? dayjs(row.createDtime).format(DF_DATE) : '',
      },
    ],
    [opOptions]
  )

  const salsActionColumns: EditorColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '방문일자',
        field: 'visitDtime',
        style: { width: '160px' },
        editor: (options: ColumnEditorOptions) => (
          <FormDate
            value={options.value ? dayjs(options.value).toDate() : null}
            onChange={e => {
              const d = (e as any)?.value as Date | null
              const iso = d ? dayjs(d).toISOString() : null
              options.editorCallback?.(iso)
            }}
            dateFormat='yy-mm-dd'
          />
        ),
        body: (row: SalsActionRow) =>
          row.visitDtime ? dayjs(row.visitDtime).format(DF_DATE) : '',
      },
      {
        header: '방문목적',
        field: 'visitPrpsCd',
        style: { width: '270px' },
        editorType: 'select',
        editorOptions: vsppOptions.map(o => ({ txt: o.label, val: o.value })),
        body: (row: SalsActionRow) =>
          vsppOptions.find(o => o.value === row.visitPrpsCd)?.label ??
          row.visitPrpsCd ??
          '',
      },
      {
        header: '방문대상자',
        field: 'visitTargetPersonNm',
        style: { width: '120px' },
        editorType: 'input',
      },
      {
        header: '방문대상자 연락처',
        field: 'visitTargetPersonContact',
        style: { width: '200px' },
        editorType: 'input',
      },
      {
        header: '협의사항',
        field: 'memo',
        editorType: 'input',
        style: { width: '500px' },
      },
      { header: '등록자', field: 'creator', style: { width: '120px' } },
      {
        header: '등록일자',
        field: 'createDtime',
        style: { width: '160px' },
        body: (row: SalsActionRow) =>
          row.createDtime ? dayjs(row.createDtime).format(DF_DATE) : '',
      },
    ],
    [vsppOptions]
  )

  return {
    // state
    isLoading,
    error,
    salsPicInfos,
    salsPicInfosToDelete,
    custContacts,
    custContactsToDelete,
    salsActions,
    salsActionsToDelete,
    // handlers
    handleSaveSalsPicInfos,
    handleSaveCustContacts,
    handleSaveSalsActions,
    handleDeleteSalsPicInfos,
    handleDeleteCustContacts,
    handleDeleteSalsActions,
    // options
    salsTeamOptions,
    empUserOptions,
    // columns
    salsPicInfoColumns,
    custContactColumns,
    salsActionColumns,
  }
}
