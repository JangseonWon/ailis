import { NoticeResponse, NoticeSearchParam } from '@/core/dto/system/notice.dto'
import noticeService from '@/core/services/system/notice.service'
import { pageDefaultParams } from '@components/shared/datatable/ApiDataTableSWR'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useNavigate } from 'react-router-dom'

const today = dayjs()
const oneWeekAgo = today.subtract(1, 'week')

const initialSearchValues: NoticeSearchParam = {
  page: pageDefaultParams.page,
  size: pageDefaultParams.size,
  notiTypeCd: undefined,
  startDate: oneWeekAgo.format('YYYY-MM-DD'),
  endDate: today.format('YYYY-MM-DD'),
  creator: undefined,
  notiTitle: undefined,
  putupYn: undefined,
}

export const useNoticeManagement = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: NoticeSearchParam
    searchParam: NoticeSearchParam
  }>({ version: 1 })

  const navigate = useNavigate()
  const [selectedNotice, setSelectedNotice] = useState<NoticeResponse | null>(
    null
  )
  const { useCodeOptions, getSystemCodeName } = useSystemCode(['NT'])
  const noticeTypeOptions = useCodeOptions('NT')

  const [dateRange, setDateRange] = useState<string>('1주일')

  const {
    values,
    handleChange,
    handleReset,
    searchParam,
    formik,
    setSearchParams,
    setValues,
  } = useSearchForm(initialSearchValues, submitValues => {
    setSearchParams(submitValues)
  })

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setValues(draft.values)
      setSearchParams(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam })
  }, [values, searchParam, saveDraft])

  const handleSearch = useCallback(async () => {
    await formik.submitForm()
  }, [formik])

  const handleDateRangeChange = useCallback(
    (e: { value: string }) => {
      const option = e.value
      setDateRange(option)

      const today = dayjs()
      let pastDate = today
      if (option === '1주일') pastDate = today.subtract(1, 'week')
      else if (option === '2주일') pastDate = today.subtract(2, 'week')

      formik.setFieldValue('startDate', pastDate.format('YYYY-MM-DD'))
      formik.setFieldValue('endDate', today.format('YYYY-MM-DD'))
    },
    [formik.setFieldValue]
  )

  useEffect(() => {
    handleDateRangeChange({ value: '1주일' })
  }, [handleDateRangeChange])

  const handleAddNotice = () => {
    navigate('/system/NoticeDetail')
  }

  const handleTitleClick = useCallback(
    (noticeId: string | number) => {
      navigate(`/system/NoticeView/${noticeId}`)
    },
    [navigate]
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '40px' },
        body: cstmClmnRowIndex,
      },
      {
        header: '공지유형',
        field: 'notiTypeCd',
        style: { width: '120px' },
        body: (rowData: NoticeResponse) =>
          getSystemCodeName('NT', rowData.notiTypeCd),
      },
      {
        field: 'notiTitle',
        header: '제목',
        style: { width: 'auto', textAlign: 'left' },
        body: (rowData: NoticeResponse) => (
          <span
            className='cursor-pointer text-blue-600 hover:underline'
            onClick={() => handleTitleClick(rowData.notiId)}
          >
            {rowData.notiTitle}
          </span>
        ),
      },
      {
        header: '게시여부',
        field: 'putupYn',
        style: { width: '100px' },
        body: (rowData: NoticeResponse) =>
          rowData.putupYn ? '게시' : '미게시',
      },
      {
        header: '등록일시',
        field: 'createDtime',
        style: { width: '150px' },
        body: (rowData: NoticeResponse) =>
          rowData.createDtime?.replace('T', ' ').split('.')[0] ?? '',
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '100px' },
      },
      {
        header: '조회수',
        field: 'readCnt',
        style: { width: '125px' },
        body: (rowData: NoticeResponse) => rowData.readCnt ?? 0,
      },
    ],
    [getSystemCodeName, handleTitleClick]
  )

  return {
    formik,
    values,
    handleChange,
    submitForm: handleSearch,
    handleReset,
    searchParam,
    noticeService,
    selectedNotice,
    setSelectedNotice,
    handleAddNotice,
    dtColumns,
    noticeTypeOptions,
    dateRange,
    handleDateRangeChange,
    getSystemCodeName,
    handleTitleClick, // Add handleTitleClick to the returned object
  }
}
