import {
  TstAmendListResponse,
  TstAmendSearchParam,
} from '@/core/dto/tst/tstAmend.dto'
import tstAmendService from '@/core/services/tst/tstAmend.service'
import { useSearchForm } from '@/hooks/shared/useSearchForm'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import { useCallback, useMemo, useState } from 'react'

const initialSearchValues: TstAmendSearchParam = {
  startDt: dayjs().subtract(1, 'month').format('YYYY-MM-DD'),
  endDt: dayjs().format('YYYY-MM-DD'),
  amendStatCd: null,
  custCd: null,
  tstReqDtNo: null,
}

const STATUS_OPTIONS = [
  { label: '전체', value: '' },
  { label: '확인대기', value: 'AMST_PENDING' },
  { label: '반려', value: 'AMST_REJECTED' },
  { label: '반영완료', value: 'AMST_APPLIED' },
]

const STATUS_LABEL: Record<string, string> = {
  AMST_PENDING: '확인대기',
  AMST_REJECTED: '반려',
  AMST_APPLIED: '반영완료',
}

const STATUS_SEVERITY: Record<string, string> = {
  AMST_PENDING: 'warning',
  AMST_REJECTED: 'danger',
  AMST_APPLIED: 'success',
}

const REJECT_REASON_LABEL: Record<string, string> = {
  AMRJ_ITEM_DIFF: '아이템변화(자동)',
  AMRJ_MANUAL: '관리자반려',
  AMRJ_ITEM_DIFF_ON_CONFIRM: 'confirm시 아이템변화',
  AMRJ_STG_CANCELLED: 'stg취소',
}

export const useTstAmendManagement = () => {
  const { pageTitle } = usePageManagement('마감후수정관리')

  const {
    searchParam,
    values,
    handleChange: formikHandleChange,
    submitForm,
    formik,
  } = useSearchForm(initialSearchValues, () => {})

  const handleChange = useCallback(
    (e: any) => {
      if (e.target.value instanceof Date) {
        const formatted = dayjs(e.target.value).format('YYYY-MM-DD')
        formik.setFieldValue(e.target.name, formatted)
      } else {
        formikHandleChange(e)
      }
    },
    [formik, formikHandleChange]
  )

  const handleReset = useCallback(() => {
    formik.setValues(initialSearchValues)
  }, [formik])

  // 선택 행
  const [selectedRow, setSelectedRow] = useState<TstAmendListResponse | null>(
    null
  )

  // 다이얼로그
  const detailDlg = useDialog(DialogType.TstAmendDetailDlg)
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  // 목록 새로고침
  const refreshList = useCallback(async () => {
    await formik.setFieldValue('_t', Date.now())
    submitForm()
  }, [formik, submitForm])

  // 행 클릭 → 상세 다이얼로그
  const handleRowClick = useCallback(
    (e: any) => {
      const row = e.data as TstAmendListResponse
      detailDlg.openDialog({
        data: { amendId: row.amendId, amendStatCd: row.amendStatCd },
        actions: { refresh: refreshList },
      })
    },
    [detailDlg, refreshList]
  )

  // 의뢰번호 포맷 (tstReqDt + tstReqNo → yyyyMMdd-xxx-xxxx)
  const formatTstReqDtNo = useCallback(
    (rowData: TstAmendListResponse) => {
      const dt = rowData.tstReqDt?.replace(/-/g, '') ?? ''
      const no = String(rowData.tstReqNo)
      if (no.length > 4) {
        return `${dt}-${no.slice(0, -4)}-${no.slice(-4)}`
      }
      return `${dt}-${no}`
    },
    []
  )

  // 컬럼 정의
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        field: 'amendStatCd',
        header: '상태',
        style: { width: '100px', textAlign: 'center' },
        body: (rowData: TstAmendListResponse) => {
          const label = STATUS_LABEL[rowData.amendStatCd] ?? rowData.amendStatCd
          const severity = STATUS_SEVERITY[rowData.amendStatCd] ?? 'info'
          return (
            <span
              className={`p-tag p-tag-${severity}`}
              style={{ fontSize: '0.75rem' }}
            >
              {label}
            </span>
          )
        },
      },
      {
        field: 'tstReqDtNo',
        header: '의뢰번호',
        style: { width: '180px' },
        body: (rowData: TstAmendListResponse) => (
          <span>{formatTstReqDtNo(rowData)}</span>
        ),
      },
      {
        field: 'custCd',
        header: '거래처코드',
        style: { width: '120px' },
      },
      {
        field: 'custTstCd',
        header: '검사코드',
        style: { width: '120px' },
      },
      {
        field: 'rejectReasonCd',
        header: '반려사유',
        style: { width: '160px' },
        body: (rowData: TstAmendListResponse) => {
          if (!rowData.rejectReasonCd) return <span />
          return (
            <span>
              {REJECT_REASON_LABEL[rowData.rejectReasonCd] ??
                rowData.rejectReasonCd}
            </span>
          )
        },
      },
      {
        field: 'createDtime',
        header: '등록일시',
        style: { width: '160px' },
        body: (rowData: TstAmendListResponse) => (
          <span>{rowData.createDtime?.replace('T', ' ').slice(0, 19)}</span>
        ),
      },
      {
        field: 'confirmUser',
        header: '처리자',
        style: { width: '100px' },
      },
      {
        field: 'confirmDtime',
        header: '처리일시',
        style: { width: '160px' },
        body: (rowData: TstAmendListResponse) => (
          <span>
            {rowData.confirmDtime?.replace('T', ' ').slice(0, 19) ?? ''}
          </span>
        ),
      },
    ],
    [formatTstReqDtNo]
  )

  return {
    pageTitle,
    dtColumns,
    values,
    searchParam,
    handleChange,
    handleReset,
    submitForm,
    selectedRow,
    setSelectedRow,
    handleRowClick,
    tstAmendService,
    STATUS_OPTIONS,
    formik,
  }
}
