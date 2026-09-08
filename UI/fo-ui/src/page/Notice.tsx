import {
  ApiDataTable,
  FormDate,
  FormField,
  FormInput,
  FormSelect,
  PageContent,
  PageHeader,
  PageSearch,
  PageTitle,
  SearchBtns,
} from '@/components'
import type { Notice as NoticeDto } from '@/core/dto/notice.dto'
import noticeService from '@/core/services/notice.service'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import type { ColumnProps } from 'primereact/column'
import { Button } from 'primereact/button'
import type { DataTablePageEvent } from 'primereact/datatable'
import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'

export default function Notice() {
  const { t, i18n } = useTranslation('page/Notice')
  const navigate = useNavigate()

  const { useCodeOptions } = useSystemCode(['NT'])
  const notiTypeOptions = useCodeOptions('NT').map((o) => ({
    ...o,
    label: t(`codes.${o.value}`, { defaultValue: o.label }),
  }))

  const [notiTypeCd, setNotiTypeCd] = useState<string>('')
  const [notiTitle, setNotiTitle] = useState('')
  const [startDate, setStartDate] = useState<Date | null>(null)
  const [endDate, setEndDate] = useState<Date | null>(null)

  const [noticeList, setNoticeList] = useState<NoticeDto[]>([])
  const [totalRecords, setTotalRecords] = useState(0)
  const [loading, setLoading] = useState(false)
  const [first, setFirst] = useState(0)
  const rows = 15

  const currentPage = Math.floor(first / rows) + 1
  const totalPages = Math.ceil(totalRecords / rows)

  const formatDate = (date: Date | null) =>
    date ? date.toISOString().substring(0, 10) : undefined

  const fetchNotices = async (
    page: number,
    params?: { notiTypeCd: string; notiTitle: string; startDate: Date | null; endDate: Date | null },
  ) => {
    const p = params ?? { notiTypeCd, notiTitle, startDate, endDate }
    try {
      setLoading(true)
      const res = await noticeService.getNotices({
        notiTypeCd: p.notiTypeCd || undefined,
        notiTitle: p.notiTitle || undefined,
        startDate: formatDate(p.startDate),
        endDate: formatDate(p.endDate),
        page,
        size: rows,
      })
      setNoticeList(res.data.content)
      setTotalRecords(res.data.totalElements)
    } catch (e) {
      console.error(e)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchNotices(Math.floor(first / rows))
  }, [first])

  // 언어 전환 시 국내/해외 대상 공지가 달라지므로 목록을 다시 조회한다. 최초 마운트는 위 effect가 이미 조회하므로 건너뛴다.
  // StrictMode의 마운트 시 이펙트 이중 실행에도 안전하도록, "마운트 여부" 플래그 대신 "이전 언어값과 실제로 달라졌는지"를 비교한다.
  const prevLangRef = useRef(i18n.language)
  useEffect(() => {
    if (prevLangRef.current === i18n.language) return
    prevLangRef.current = i18n.language
    setFirst(0)
    fetchNotices(0)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [i18n.language])

  const handleSearch = () => {
    setFirst(0)
    fetchNotices(0)
  }

  const handleReset = () => {
    const empty = { notiTypeCd: '', notiTitle: '', startDate: null, endDate: null }
    setNotiTypeCd('')
    setNotiTitle('')
    setStartDate(null)
    setEndDate(null)
    setFirst(0)
    fetchNotices(0, empty)
  }

  const handlePage = (e: DataTablePageEvent) => {
    setFirst(e.first)
  }

  const columns: ColumnProps[] = [
    {
      header: t('col.no'),
      field: 'notiId',
      style: { maxWidth: '50px' },
      body: (_rowData, options) =>
        totalRecords - Math.floor(first / rows) * rows - options.rowIndex,
    },
    {
      header: t('col.category'),
      field: 'notiTypeCd',
      style: { maxWidth: '150px' },
      bodyClassName: 'text-blue-70',
      body: (rowData) =>
        notiTypeOptions.find((o) => o.value === rowData.notiTypeCd)?.label || rowData.notiTypeCd,
    },
    {
      header: t('col.title'),
      field: 'notiTitle',
      style: { maxWidth: '880px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: t('col.attachment'),
      field: 'notiAtchFileGrupId',
      style: { maxWidth: '150px' },
      body: (rowData) =>
        rowData.notiAtchFileGrupId ? (
          <Button className='!text-black' icon='pi pi-file' severity='danger' size='small' />
        ) : null,
    },
    {
      header: t('col.regDate'),
      field: 'createDtime',
      style: { maxWidth: '150px' },
      body: (rowData) => rowData.createDtime?.substring(0, 10).replace(/-/g, '.'),
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
        <PageSearch>
          <div className='flex flex-wrap gap-6'>
            <FormField className='gap-x-2' label={t('search.keyword')}>
              <FormSelect
                className='min-w-[200px]'
                options={[{ label: t('search.all'), value: '' }, ...notiTypeOptions]}
                value={notiTypeCd}
                onChange={(e) => setNotiTypeCd(e.value)}
              />
              <FormInput
                className='min-w-[400px]'
                value={notiTitle}
                onChange={(e) => setNotiTitle(e.target.value)}
              />
            </FormField>
            <FormField className='gap-x-2' label={t('search.regDate')}>
              <div className='flex items-center gap-1'>
                <FormDate
                  className='w-[150px]'
                  value={startDate}
                  onChange={(e) => setStartDate(e.value as Date | null)}
                />
                ~
                <FormDate
                  className='w-[150px]'
                  value={endDate}
                  onChange={(e) => setEndDate(e.value as Date | null)}
                />
              </div>
            </FormField>
            <SearchBtns onReset={handleReset} onSearch={handleSearch} />
          </div>
        </PageSearch>
      </PageHeader>
      <PageContent className='!max-w-[1480px]'>
        <div className='rounded-lg border-gray-130 bg-white pb-5'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='text-sm text-gray-70'>
              <span>
                {t('pagination', { currentPage, totalPages, totalRecords })}
              </span>
            </div>
            <ApiDataTable
              columns={columns}
              first={first}
              isPaginator
              lazy
              loading={loading}
              rows={rows}
              selectionMode='single'
              totalRecords={totalRecords}
              value={noticeList}
              onPage={handlePage}
              onRowClick={(e) => navigate('/NoticeDetail', { state: { notiId: e.data.notiId } })}
            />
          </div>
        </div>
      </PageContent>
    </>
  )
}
