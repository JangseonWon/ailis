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
import { EditorColumnProps, PageParams } from '@/core/dto/shared/shared.dto'
import custContactService from '@/core/services/customer/custContact.service'
import salsActionService from '@/core/services/customer/salsAction.service'
import salsPicInfoService from '@/core/services/customer/salsPicInfo.service'
import { ModifiedRows } from '@components/shared/datatable/DataTableTopBtns'
import FormDate from '@components/shared/form/FormDate'
import { IconSearch } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { Checkbox, CheckboxChangeEvent } from 'primereact/checkbox'
import { ColumnBodyOptions, ColumnEditorOptions } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'

interface UseTabCustomerSalesProps {
  customerData: CustResponse | null
}

export interface SalsActionRow extends Partial<SalsActionResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
  visitDtime?: string
}

export interface SalsPicInfoRow extends Partial<SalsPicInfoResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
}

export interface CustContactRow extends Partial<CustContactResponse> {
  _uiKey: string
  custMstId: string
  custCd: string
}

/** ===================== 공통 상수/헬퍼 ===================== **/

const PAGE_ALL: PageParams = { page: 0, size: 999 }
const DF_DATE = 'YYYY-MM-DD'
const DF_DATETIME = 'YYYY-MM-DD HH:mm'

const SERVER_FIELDS = [
  'creator',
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
): SalsPicInfoCommand => {
  const salsTeamCd = row.salsTeamCd?.toString().trim()
  const empUserId = row.empUserId?.toString().trim()
  const applyStartDt = row.applyStartDt ? normDate(row.applyStartDt) : null
  const applyEndDt = row.applyEndDt ? normDate(row.applyEndDt) : null

  if (!custMstId) throw new Error('고객 ID(custMstId)가 없습니다.')
  if (!custCd) throw new Error('고객 코드(custCd)가 없습니다.')
  if (!salsTeamCd) throw new Error('영업팀(salsTeamCd)을 선택하세요.')
  if (!empUserId) throw new Error('담당자(empUserId)를 선택하세요.')
  if (!applyStartDt) throw new Error('적용시작일(applyStartDt)을 입력하세요.')

  return {
    custMstId,
    custCd,
    salsTeamCd,
    empUserId,
    applyStartDt,
    applyEndDt,
  }
}
const editableCheckboxBodyTemplate = (
  rowData: any,
  options: ColumnBodyOptions
) => {
  const value = rowData[options.field]
  const isChecked = value === true

  const handleChange = (e: CheckboxChangeEvent) => {
    const newValue = e.target.checked
    if (newValue === value) return

    const newRowData = { ...rowData, [options.field]: newValue }
    const onCellEditComplete = (options as any)?.column?.props
      ?.onCellEditComplete
    if (typeof onCellEditComplete === 'function') {
      onCellEditComplete({
        originalEvent: e.originalEvent as React.SyntheticEvent,
        value,
        newValue,
        field: options.field,
        rowData,
        rowIndex: options.rowIndex,
        newRowData,
        cellIndex: -1,
        selected: false,
        column: options.column,
      })
    }
  }

  return (
    <div onClick={e => e.stopPropagation()}>
      <Checkbox checked={isChecked} onChange={handleChange} />
    </div>
  )
}

interface UserSearchEditorProps {
  value: string
  rowData: SalsPicInfoRow
  field: string
  rowIndex: number
  onCellEditComplete?: (e: any) => void
}

const UserSearchEditor: React.FC<UserSearchEditorProps> = ({
  value,
  rowData,
  field,
  rowIndex,
  onCellEditComplete,
}) => {
  const { openDialog } = useDialog(DialogType.UserSearchDlg)

  const handleOpenUserSearch = (e: React.MouseEvent) => {
    e.stopPropagation()
    openDialog({
      actions: {
        onSelect: (selectedUser: { userId: string; userNm: string }) => {
          if (rowData.empUserId === selectedUser.userId) return
          const newRowData = {
            ...rowData,
            empUserId: selectedUser.userId,
            empNm: selectedUser.userNm,
          }
          onCellEditComplete?.({
            originalEvent: e,
            value,
            newValue: selectedUser.userId,
            field,
            rowData,
            rowIndex,
            newRowData,
            cellIndex: -1,
            selected: false,
            column: { props: { field, onCellEditComplete } },
          })
        },
      },
    })
  }

  return (
    <div className='flex items-center gap-2' onClick={e => e.stopPropagation()}>
      <span className='flex-grow'>
        {rowData.empNm || rowData.empUserId || ''}
      </span>
      <Button
        type='button'
        className='p-button-sm p-button-text'
        aria-label='사용자 검색'
        onClick={handleOpenUserSearch}
      >
        <IconSearch size={16} className='text-gray-600' />
      </Button>
    </div>
  )
}

/** ===================== 메인 훅 ===================== **/

export const useTabCustomerSales = ({
  customerData,
}: UseTabCustomerSalesProps) => {
  const custMstId = customerData?.custMstId || ''
  const custCd = customerData?.custCd || ''

  // 데이터
  const [custContacts, setCustContacts] = useState<CustContactRow[]>([])
  const [salsActions, setSalsActions] = useState<SalsActionRow[]>([])
  const [salsPicInfos, setSalsPicInfos] = useState<SalsPicInfoRow[]>([])

  // 편집 완료
  const handleSalsPicInfoCellEditComplete = useCallback((e: any) => {
    const { newRowData, rowIndex } = e
    setSalsPicInfos(prev => {
      const next = [...prev]
      next[rowIndex] = { ...newRowData }
      return next
    })
  }, [])

  // 로딩/에러
  const [loadingCount, setLoadingCount] = useState(0)
  const [error, setError] = useState<string | null>(null)
  const begin = () => setLoadingCount(c => c + 1)
  const end = () => setLoadingCount(c => Math.max(0, c - 1))
  const isLoading = loadingCount > 0

  // 코드
  const systemCodeArgs = useMemo(() => ['SLTM'], [])
  const { useCodeOptions } = useSystemCode(systemCodeArgs)
  const sltmOptions = useCodeOptions('SLTM')
  const salsTeamOptions = useMemo(
    () => [{ label: '선택', value: '' }, ...sltmOptions],
    [sltmOptions]
  )

  // 요청 레이스 가드: 마지막 응답만 반영
  const seqPic = useRef(0)
  const seqContact = useRef(0)
  const seqAction = useRef(0)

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

  // 초기 로드
  useEffect(() => {
    if (custMstId) {
      fetchSalsPicInfos()
      fetchCustContacts()
      fetchSalsActions()
    } else {
      setSalsPicInfos([])
      setCustContacts([])
      setSalsActions([])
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
      const sample =
        (rejected[0].reason &&
          (rejected[0].reason.message ?? rejected[0].reason)) ||
        '에러'
      alert(`일부 실패(${rejected.length}/${results.length})\n예: ${sample}`)
    } else {
      alert(okMsg)
    }
    await onSuccess()
  }

  // ------- Save -------
  const handleSaveSalsPicInfos = useCallback(
    async (modified?: ModifiedRows) => {
      if (!modified) return
      const { createdRows, updatedRows } = modified
      if (!createdRows.length && !updatedRows.length) {
        alert('저장할 내용이 없습니다.')
        return
      }

      begin()
      setError(null)
      try {
        const creates = createdRows.map(r => {
          const row = r as SalsPicInfoRow
          const cleaned = omit(row as any, SERVER_FIELDS)
          const cmd = buildSalsPicInfoCommand(cleaned, custMstId, custCd)
          return salsPicInfoService.createSalsPicInfo(cmd)
        })
        const updates = updatedRows.map(r => {
          const row = r as SalsPicInfoRow
          if (!row.gcgnSalsPicInfoId) throw new Error('Updated row missing ID.')
          const cleaned = omit(row as any, SERVER_FIELDS)
          const cmd = buildSalsPicInfoCommand(cleaned, custMstId, custCd)
          return salsPicInfoService.updateSalsPicInfo(
            row.gcgnSalsPicInfoId,
            cmd
          )
        })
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
    [custMstId, custCd, fetchSalsPicInfos]
  )

  const handleSaveCustContacts = useCallback(
    async (modified?: ModifiedRows) => {
      if (!modified) return
      const { createdRows, updatedRows } = modified
      if (!createdRows.length && !updatedRows.length) {
        alert('저장할 내용이 없습니다.')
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
          if (!row.custContactId) throw new Error('Updated row missing ID.')
          const cleaned = omit(row as any, SERVER_FIELDS)
          const command: CustContactCommand = {
            ...(cleaned as any),
            custMstId,
            custCd,
            useYn: !!row.useYn,
          }
          return custContactService.updateCustContact(
            row.custContactId,
            command
          )
        })
        await saveWithAllSettled(
          [...creates, ...updates],
          fetchCustContacts,
          '연락처 정보가 저장되었습니다.'
        )
      } catch (err: any) {
        setError(parseErr(err))
      } finally {
        end()
      }
    },
    [custMstId, custCd, fetchCustContacts]
  )

  const handleSaveSalsActions = useCallback(
    async (modified?: ModifiedRows) => {
      if (!modified) return
      const { createdRows, updatedRows } = modified
      if (!createdRows.length && !updatedRows.length) {
        alert('저장할 내용이 없습니다.')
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
    [custMstId, custCd, fetchSalsActions]
  )

  // ------- Delete -------
  const handleDeleteSalsPicInfos = useCallback(
    async (selected: SalsPicInfoRow[]) => {
      const ids = pickIds(selected, 'gcgnSalsPicInfoId')
      if (!ids.length) {
        alert('삭제할 항목을 선택하세요.')
        return
      }
      if (
        !window.confirm(`선택된 영업담당자 ${ids.length}건을 삭제하시겠습니까?`)
      )
        return
      begin()
      setError(null)
      try {
        const results = await Promise.allSettled(
          ids.map(id => salsPicInfoService.deleteSalsPicInfo(id))
        )
        const failed = results.filter(r => r.status === 'rejected').length
        if (failed) alert(`일부 삭제 실패(${failed}/${results.length})`)
        await fetchSalsPicInfos()
      } catch (err: any) {
        setError(parseErr(err))
      } finally {
        end()
      }
    },
    [fetchSalsPicInfos]
  )

  const handleDeleteCustContacts = useCallback(
    async (selected: CustContactRow[]) => {
      const ids = pickIds(selected, 'custContactId')
      if (!ids.length) {
        alert('삭제할 항목을 선택하세요.')
        return
      }
      if (!window.confirm(`선택된 연락처 ${ids.length}건을 삭제하시겠습니까?`))
        return
      begin()
      setError(null)
      try {
        const results = await Promise.allSettled(
          ids.map(id => custContactService.deleteCustContact(id))
        )
        const failed = results.filter(r => r.status === 'rejected').length
        if (failed) alert(`일부 삭제 실패(${failed}/${results.length})`)
        await fetchCustContacts()
      } catch (err: any) {
        setError(parseErr(err))
      } finally {
        end()
      }
    },
    [fetchCustContacts]
  )

  const handleDeleteSalsActions = useCallback(
    async (selected: SalsActionRow[]) => {
      const ids = pickIds(selected, 'salsActionId')
      if (!ids.length) {
        alert('삭제할 항목을 선택하세요.')
        return
      }
      if (
        !window.confirm(`선택된 영업활동 ${ids.length}건을 삭제하시겠습니까?`)
      )
        return
      begin()
      setError(null)
      try {
        const results = await Promise.allSettled(
          ids.map(id => salsActionService.deleteSalsAction(id))
        )
        const failed = results.filter(r => r.status === 'rejected').length
        if (failed) alert(`일부 삭제 실패(${failed}/${results.length})`)
        await fetchSalsActions()
      } catch (err: any) {
        setError(parseErr(err))
      } finally {
        end()
      }
    },
    [fetchSalsActions]
  )

  // --- Columns ---
  const salsPicInfoColumns: EditorColumnProps[] = useMemo(
    () => [
      {
        header: '영업팀',
        field: 'salsTeamCd',
        editorType: 'select',
        editorOptions: salsTeamOptions.map(o => ({
          txt: o.label,
          val: o.value,
        })),
        body: (row: SalsPicInfoRow) =>
          salsTeamOptions.find(o => o.value === row.salsTeamCd)?.label ??
          row.salsTeamCd ??
          '',
      },
      {
        header: '담당자',
        field: 'empUserId',
        editor: options => (
          <UserSearchEditor
            value={options.value}
            rowData={options.rowData as SalsPicInfoRow}
            field={options.field}
            rowIndex={options.rowIndex}
            onCellEditComplete={options.column.props.onCellEditComplete}
          />
        ),
        body: (row: SalsPicInfoRow) => row.empNm || row.empUserId || '-',
      },
      {
        header: '적용시작일',
        field: 'applyStartDt',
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
        header: '적용종료일',
        field: 'applyEndDt',
        editor: (options: ColumnEditorOptions) => (
          <FormDate
            value={options.value ? dayjs(options.value).toDate() : null}
            onChange={e => options.editorCallback?.(e.value)}
            dateFormat='yy-mm-dd'
          />
        ),
        body: (row: SalsPicInfoRow) =>
          row.applyEndDt ? dayjs(row.applyEndDt).format(DF_DATE) : '',
      },
      { header: '등록자', field: 'creator' },
      {
        header: '등록일',
        field: 'createDtime',
        body: (row: SalsPicInfoResponse) =>
          row.createDtime ? dayjs(row.createDtime).format(DF_DATETIME) : '',
      },
    ],
    [salsTeamOptions]
  )

  const custContactColumns: EditorColumnProps[] = useMemo(
    () => [
      { header: '담당자명', field: 'acctChargeNm', editorType: 'input' },
      { header: '직위/직책', field: 'ofpoJbpo', editorType: 'input' },
      { header: '전화번호', field: 'telno', editorType: 'input' },
      { header: '휴대폰번호', field: 'phno', editorType: 'input' },
      { header: '이메일', field: 'email', editorType: 'input' },
      { header: '비고', field: 'remark', editorType: 'input' },
      { header: '등록자', field: 'creator' },
      {
        header: '등록일',
        field: 'createDtime',
        body: (row: CustContactRow) =>
          row.createDtime ? dayjs(row.createDtime).format(DF_DATETIME) : '',
      },
    ],
    []
  )

  const salsActionColumns: EditorColumnProps[] = useMemo(
    () => [
      {
        header: '방문일',
        field: 'visitDtime',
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
      { header: '방문목적', field: 'visitPrpsCd', editorType: 'input' },
      {
        header: '방문대상자',
        field: 'visitTargetPersonNm',
        editorType: 'input',
      },
      {
        header: '방문대상자 연락처',
        field: 'visitTargetPersonContact',
        editorType: 'input',
      },
      { header: '협의사항', field: 'memo', editorType: 'input' },
      { header: '등록자', field: 'creator' },
      {
        header: '등록일',
        field: 'createDtime',
        body: (row: SalsActionRow) =>
          row.createDtime ? dayjs(row.createDtime).format(DF_DATETIME) : '',
      },
    ],
    []
  )

  return {
    // state
    isLoading,
    error,
    salsPicInfos,
    custContacts,
    salsActions,
    // handlers
    handleSaveSalsPicInfos,
    handleSaveCustContacts,
    handleSaveSalsActions,
    handleDeleteSalsPicInfos,
    handleDeleteCustContacts,
    handleDeleteSalsActions,
    handleSalsPicInfoCellEditComplete,
    // options
    salsTeamOptions,
    // columns
    salsPicInfoColumns,
    custContactColumns,
    salsActionColumns,
  }
}
