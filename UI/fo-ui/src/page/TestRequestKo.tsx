import { Button } from 'primereact/button'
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
import { type ColumnProps } from 'primereact/column'
import { classNames } from 'primereact/utils'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useMemo } from 'react'
import useTestRequestKo from '@/hooks/testRequest/useTestRequestKo'
import { useSystemCode } from '@/hooks/shared/useSystemCode'

export default function TestRequestKo() {
  const { t } = useTranslation('page/TestRequest')
  const navigate = useNavigate()

  const { values, dataList, selectedPatients, setSelectedPatients, handleChange, handleSubmit, handleReset, handleDelete } = useTestRequestKo()

  const systemCodeArgs = useMemo(() => ['RQST'], [])
  const { useCodeOptions } = useSystemCode(systemCodeArgs)
  const rqstOptions = useCodeOptions('RQST')

  const columns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '80px' },
    },
    {
      header: t('col.requestDate'),
      field: 'tstReqDt',
      style: { maxWidth: '240px' },
    },
    {
      header: t('col.requestNo'),
      field: 'tstReqNo',
      style: { maxWidth: '80px' },
    },
    {
      header: t('col.patientName'),
      field: 'patNm',
      style: { maxWidth: '240px' },
    },
    {
      header: t('col.customerCode'),
      field: 'custCd',
      style: { maxWidth: '240px' },
    },
    {
      header: t('col.customerName'),
      field: 'custNm',
      style: { maxWidth: '300px' },
    },
    {
      header: t('col.birthDate'),
      field: 'patBday',
      style: { maxWidth: '240px' },
    },
    {
      header: t('col.chartNo'),
      field: 'hospChartNo',
      style: { maxWidth: '240px' },
    },
    {
      header: t('col.receiptStatus'),
      field: 'tstReqStatCd',
      style: { maxWidth: '140px' },
      body: (rowData, options) => {
        const value = rowData[options.field]
        const label = rqstOptions.find((opt) => opt.value === value)?.label ?? value
        return (
          <div className='flex items-center justify-center'>
            <span
              className={classNames(
                'rounded-full px-4 py-[9px] text-xs font-semibold',
                'bg-gray-130 text-gray-50',
              )}
            >
              {label}
            </span>
          </div>
        )
      },
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
        <PageSearch>
          <div className='flex flex-wrap gap-6'>
            <FormField label={t('search.receiptNo')} className='gap-x-2'>
              <FormInput
                className='w-[200px]'
                name='tstReqNo'
                value={values.tstReqNo}
                onChange={handleChange}
              />
            </FormField>
            <FormField label={t('search.receiptDate')} className='gap-x-2'>
              <div className='flex items-center gap-1'>
                <FormDate
                  className='w-[150px]'
                  name='startTstReqDt'
                  value={values.startTstReqDt ? new Date(values.startTstReqDt) : null}
                  onChange={handleChange}
                />
                ~
                <FormDate
                  className='w-[150px]'
                  name='endTstReqDt'
                  value={values.endTstReqDt ? new Date(values.endTstReqDt) : null}
                  onChange={handleChange}
                />
              </div>
            </FormField>
            <FormField label={t('search.patientName')} className='gap-x-2'>
              <FormInput
                className='w-[200px]'
                name='patNm'
                value={values.patNm}
                onChange={handleChange}
              />
            </FormField>
            <FormField label={t('search.receiptStatus')} className='gap-x-2'>
              <FormSelect
                className='w-[200px]'
                name='tstReqStatCd'
                value={values.tstReqStatCd}
                options={rqstOptions}
                optionLabel='label'
                optionValue='value'
                onChange={handleChange}
                showClear={!!values.tstReqStatCd}
              />
            </FormField>
            <SearchBtns onSearch={handleSubmit} onReset={handleReset} />
          </div>
        </PageSearch>
      </PageHeader>
      <PageContent>
        <div className='rounded-lg border-gray-130 bg-white pb-5'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex items-end justify-between'>
              <div className='text-sm text-gray-70'>
                <span>{dataList.length} 건</span>
              </div>
              <div className='flex gap-2.5'>
                <Button severity='secondary' onClick={() => navigate('/TestRequestForm')}>
                  {t('btn.register')}
                </Button>
                {false && (
                  <Button severity='danger' onClick={handleDelete}>
                    {t('btn.delete')}
                  </Button>
                )}
              </div>
            </div>
            <ApiDataTable
              value={dataList}
              columns={columns}
              isPaginator
              selectionMode='checkbox'
              selection={selectedPatients}
              onSelectionChange={(e: any) => setSelectedPatients(e.value)}
              onRowClick={(e) => navigate(`/TestRequestDetail/${e.data.patientId}`)}
            />
          </div>
        </div>
      </PageContent>
    </>
  )
}
