import {
  ApiDataTable,
  ContentTitle,
  FormDate,
  FormField,
  FormList,
  FormRadio,
  FormSelect,
  FormText,
  PageContent,
  PageHeader,
  PageTitle,
  SearchBtns,
} from '@/components'
import { Button } from 'primereact/button'
import type { ColumnProps } from 'primereact/column'
import { InputText } from 'primereact/inputtext'
import { useTranslation } from 'react-i18next'
import useTestResult from '@/hooks/testResult/useTestResult'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import type {
  TstResultListResponse,
  TstResultMasterResponse,
  TstResultSubRstResponse,
} from '@/core/dto/testResult.dto'

const QUICK_DATES = ['today', '3days', '1week', '1month', '3months'] as const
const PAGE_SIZE_OPTIONS = [15, 30, 50, 100] as const

export default function TestResult() {
  const { t } = useTranslation('page/TestResult')
  const { getSystemCodeName } = useSystemCode(['GD', 'RQST'])

  const {
    values,
    dataList,
    totalElements,
    page,
    pageSize,
    selectedRow,
    checkedRows,
    setCheckedRows,
    detail,
    masterItems,
    selectedMasterRow,
    setSelectedMasterRow,
    subResults,
    tstItemOptions,
    isFilterOpen,
    sortField,
    sortDir,
    handleChange,
    handleSubmit,
    handleReset,
    handlePageChange,
    handleSort,
    handlePageSizeChange,
    handleQuickDate,
    toggleFilter,
    handleRowSelect,
    handleBatchDownload,
    handleCsvDownload,
    handleDownload,
  } = useTestResult()

  const columns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '40px' },
    },
    {
      header: t('col.regDate'),
      field: 'tstReqDt',
      style: { maxWidth: '100px' },
      sortable: true,
    },
    {
      header: t('col.patientName'),
      field: 'patNm',
      style: { maxWidth: '100px' },
      sortable: true,
    },
    {
      header: t('col.status'),
      field: 'tstReqStatCd',
      style: { maxWidth: '100px' },
      sortable: true,
      body: (rowData: TstResultListResponse) =>
        getSystemCodeName('RQST', rowData.tstReqStatCd),
    },
    {
      header: t('col.chartNo'),
      field: 'hospChartNo',
      style: { maxWidth: '100px' },
      sortable: true,
    },
    {
      header: t('col.birthDate'),
      field: 'patBday',
      style: { maxWidth: '100px' },
      sortable: true,
    },
    {
      header: t('col.gender'),
      field: 'patGenderCd',
      style: { maxWidth: '60px' },
      body: (rowData: TstResultListResponse) =>
        getSystemCodeName('GD', rowData.patGenderCd),
    },
    {
      header: t('col.department'),
      field: 'mediSbjtNm',
      style: { maxWidth: '100px' },
      sortable: true,
    },
  ]

  const masterColumns: ColumnProps[] = [
    { header: t('col2.tstCd'), field: 'tstCd', style: { width: '100px' } },
    { header: t('col2.tstNm'), field: 'tstNm' },
    {
      header: '',
      field: 'atchGrupId',
      style: { width: '60px' },
      body: (rowData) =>
        rowData.atchGrupId && (
          <Button
            className='!text-black'
            icon='pi pi-download'
            severity='danger'
            size='small'
            onClick={(e) => {
              e.stopPropagation()
              handleDownload(rowData.atchGrupId, rowData.custTstCd ?? rowData.tstCd)
            }}
          />
        ),
    },
  ]

  const subRstColumns: ColumnProps[] = [
    { header: t('col3.tstSubCd'), field: 'tstSubCd', style: { width: '120px' } },
    { header: t('col3.tstRst'), field: 'tstRst' },
    {
      header: t('col3.beforeTstYn'),
      field: 'beforeTstYn',
      style: { width: '80px' },
      body: (row: TstResultSubRstResponse) =>
        row.beforeTstYn == null ? '' : row.beforeTstYn ? 'Y' : 'N',
    },
    { header: t('col3.beforeTstDt'), field: 'beforeTstDt', style: { width: '100px' } },
    { header: t('col3.beforeTstRst'), field: 'beforeTstRst' },
  ]

  const totalPages = Math.ceil(totalElements / pageSize)
  const currentPageDisplay =
    totalPages > 0 ? `${page + 1}/${totalPages} [총 ${totalElements} 건]` : '0 건'

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
        <div className='rounded-lg border border-gray-130 bg-gray-160'>
          {/* 검색바 */}
          <div className='p-[14px]'>
            <div className='mx-auto w-fit'>
              <div className='flex flex-wrap items-center gap-6'>
                <FormField className='gap-x-2' label={t('search.requestStatus')}>
                  <InputText
                    className='w-[200px]'
                    name='tstReqNo'
                    placeholder={t('search.requestNoPlaceholder')}
                    value={values.tstReqNo}
                    onChange={handleChange}
                  />
                </FormField>
                <FormField className='gap-x-2'>
                  <div className='flex items-center gap-3'>
                    <FormRadio
                      name='dateType'
                      radioItems={[
                        { name: t('search.requestDate'), key: 'REQUEST' },
                        { name: t('search.resultDate'), key: 'RESULT' },
                      ]}
                      value={values.dateType}
                      onChange={handleChange}
                    />
                    <FormDate
                      className='w-[150px]'
                      maxDate={values.endDt ? new Date(values.endDt) : undefined}
                      name='startDt'
                      value={values.startDt ? new Date(values.startDt) : null}
                      onChange={handleChange}
                    />
                    ~
                    <FormDate
                      className='w-[150px]'
                      minDate={values.startDt ? new Date(values.startDt) : undefined}
                      name='endDt'
                      value={values.endDt ? new Date(values.endDt) : null}
                      onChange={handleChange}
                    />
                  </div>
                </FormField>
                <SearchBtns onReset={handleReset} onSearch={handleSubmit} />
                <Button
                  icon={`pi pi-chevron-${isFilterOpen ? 'up' : 'down'}`}
                  rounded
                  severity='secondary'
                  text
                  tooltip={t('search.expandFilter')}
                  tooltipOptions={{ position: 'bottom' }}
                  onClick={toggleFilter}
                />
              </div>
            </div>
          </div>

          {/* 확장 필터 패널 */}
          {isFilterOpen && (
            <div className='border-t border-gray-130 px-[14px] pb-4 pt-3'>
              <div className='mx-auto w-fit'>
                <div className='flex flex-col gap-3'>
                  {/* 1열: 수진자명, 차트번호, 생년월일, 검사항목 */}
                  <div className='flex flex-wrap gap-x-6 gap-y-2'>
                    <FormField className='gap-x-2' label={t('search.patNm')}>
                      <InputText
                        className='w-[130px]'
                        name='patNm'
                        value={values.patNm}
                        onChange={handleChange}
                      />
                    </FormField>
                    <FormField className='gap-x-2' label={t('search.hospChartNo')}>
                      <InputText
                        className='w-[130px]'
                        name='hospChartNo'
                        value={values.hospChartNo}
                        onChange={handleChange}
                      />
                    </FormField>
                    <FormField className='gap-x-2' label={t('search.patBday')}>
                      <FormDate
                        className='w-[140px]'
                        name='patBday'
                        value={values.patBday ? new Date(values.patBday) : null}
                        onChange={handleChange}
                      />
                    </FormField>
                    <FormField className='gap-x-2' label={t('search.testItem')}>
                      <FormSelect
                        className='w-[200px]'
                        filter
                        name='tstCd'
                        optionLabel='label'
                        optionValue='value'
                        options={[
                          { label: t('search.allItems'), value: '' },
                          ...tstItemOptions.map((opt) => ({
                            label: `${opt.custTstCd ?? opt.tstCd} ${opt.tstNm}`,
                            value: opt.tstCd,
                          })),
                        ]}
                        placeholder={t('search.allItems')}
                        value={values.tstCd}
                        onChange={handleChange}
                      />
                    </FormField>
                  </div>

                  {/* 2열: 담당의사, 보험코드, 진료과명 */}
                  <div className='flex flex-wrap gap-x-6 gap-y-2'>
                    <FormField className='gap-x-2' label={t('search.drNm')}>
                      <InputText
                        className='w-[130px]'
                        name='drNm'
                        value={values.drNm}
                        onChange={handleChange}
                      />
                    </FormField>
                    <FormField className='gap-x-2' label={t('search.insuCd')}>
                      <InputText
                        className='w-[130px]'
                        name='insuCd'
                        value={values.insuCd}
                        onChange={handleChange}
                      />
                    </FormField>
                    <FormField className='gap-x-2' label={t('search.mediSbjtNm')}>
                      <InputText
                        className='w-[130px]'
                        name='mediSbjtNm'
                        value={values.mediSbjtNm}
                        onChange={handleChange}
                      />
                    </FormField>
                  </div>

                  {/* 3열: 수진자수(페이지 크기), 기간구분 */}
                  <div className='flex flex-wrap items-center gap-x-10 gap-y-2'>
                    <FormField className='gap-x-2' label={t('search.pageSize')}>
                      <div className='flex gap-1'>
                        {PAGE_SIZE_OPTIONS.map((size) => (
                          <Button
                            key={size}
                            severity={pageSize === size ? undefined : 'secondary'}
                            size='small'
                            onClick={() => handlePageSizeChange(size)}
                          >
                            {size}
                            {t('search.pageSizeUnit')}
                          </Button>
                        ))}
                      </div>
                    </FormField>
                    <FormField className='gap-x-2' label={t('search.section.period')}>
                      <div className='flex gap-1'>
                        {QUICK_DATES.map((key) => (
                          <Button
                            key={key}
                            severity='secondary'
                            size='small'
                            onClick={() => handleQuickDate(key)}
                          >
                            {t(`search.quickDate.${key}`)}
                          </Button>
                        ))}
                      </div>
                    </FormField>
                  </div>
                </div>
              </div>
            </div>
          )}
        </div>
      </PageHeader>

      <PageContent className='flex gap-6'>
        {/* 좌측 목록 */}
        <div className='w-[600px] rounded-lg border-gray-130 bg-white pb-5 desktop:w-[740px]'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex items-end justify-between'>
              <div className='text-sm text-gray-70'>
                <span>{currentPageDisplay}</span>
              </div>
              <div className='flex gap-2'>
                <Button
                  disabled={checkedRows.length === 0}
                  severity='secondary'
                  onClick={handleBatchDownload}
                >
                  <span>{t('btn.batchDownload')}</span>
                  <span className='ml-[2px] flex h-[22px] w-[22px] items-center justify-center'>
                    <i className='pi pi-download' />
                  </span>
                </Button>
                <Button severity='secondary' onClick={handleCsvDownload}>
                  <span>{t('btn.csvDownload')}</span>
                  <span className='ml-[2px] flex h-[22px] w-[22px] items-center justify-center'>
                    <i className='pi pi-file' />
                  </span>
                </Button>
              </div>
            </div>
            <ApiDataTable
              serverSideSort
              columns={columns}
              first={page * pageSize}
              isPaginator
              lazy
              rowClassName={(data: TstResultListResponse) =>
                data.tstReqDt === selectedRow?.tstReqDt && data.tstReqNo === selectedRow?.tstReqNo
                  ? 'bg-green-50'
                  : ''
              }
              rows={pageSize}
              selection={checkedRows}
              selectionMode='checkbox'
              sortField={sortField}
              sortOrder={sortDir === 'asc' ? 1 : -1}
              totalRecords={totalElements}
              value={dataList}
              onPage={handlePageChange}
              onRowClick={(e) => handleRowSelect(e.data as TstResultListResponse)}
              onSelectionChange={(e: { value: TstResultListResponse[] }) => setCheckedRows(e.value)}
              onSort={handleSort}
            />
          </div>
        </div>

        {/* 우측 검사결과 */}
        <div className='min-w-0 flex-1 rounded-lg border-gray-130 bg-white pb-5'>
          <div className='space-y-2.5 px-[30px] py-5'>
            <div className='flex items-center justify-between'>
              <ContentTitle>{t('detail.title')}</ContentTitle>
            </div>
            <div className='border-t border-gray-50 pt-[8px]'>
              <FormList className='py-[8px]' col={4}>
                <FormField label={t('detail.customer')} styleType='default' type='col'>
                  <FormText>{detail?.custNm ?? '-'}</FormText>
                </FormField>
                <FormField label={t('detail.department')} styleType='default' type='col'>
                  <FormText>{detail?.mediSbjtNm ?? '-'}</FormText>
                </FormField>
                <FormField label={t('detail.doctor')} styleType='default' type='col'>
                  <FormText>{detail?.drNm ?? '-'}</FormText>
                </FormField>
                <FormField label={t('detail.chartNo')} styleType='default' type='col'>
                  <FormText>{detail?.hospChartNo ?? '-'}</FormText>
                </FormField>
              </FormList>
              <FormList className='border-b-0 py-[8px]' col={4}>
                <FormField label={t('detail.patientName')} styleType='default' type='col'>
                  <FormText>{detail?.patNm ?? '-'}</FormText>
                </FormField>
                <FormField label={t('detail.birthDate')} styleType='default' type='col'>
                  <FormText>{detail?.patBday ?? '-'}</FormText>
                </FormField>
                <FormField label={t('detail.regNo')} styleType='default' type='col'>
                  <FormText>
                    {detail
                      ? (() => {
                          const datePart = String(detail.tstReqDt).replace(/-/g, '')
                          const numStr = String(detail.tstReqNo).padStart(7, '0')
                          return `${datePart}-${numStr.slice(0, 3)}-${numStr.slice(3)}`
                        })()
                      : '-'}
                  </FormText>
                </FormField>
                <FormField label={t('detail.finalReport')} styleType='default' type='col'>
                  <FormText>
                    {detail?.finalReportDtime
                      ? (() => {
                          const d = new Date(detail.finalReportDtime)
                          const yyyy = d.getFullYear()
                          const mm = String(d.getMonth() + 1).padStart(2, '0')
                          const dd = String(d.getDate()).padStart(2, '0')
                          const hh = String(d.getHours()).padStart(2, '0')
                          const min = String(d.getMinutes()).padStart(2, '0')
                          return `${yyyy}-${mm}-${dd} ${hh}:${min}`
                        })()
                      : '-'}
                  </FormText>
                </FormField>
              </FormList>

              {/* Master + Detail 2-panel */}
              <div className='mt-5 flex gap-4'>
                {/* Master: 항목 리스트 */}
                <div className='min-w-0 flex-1'>
                  <ContentTitle className='mb-2'>{t('detail.masterTitle')}</ContentTitle>
                  <ApiDataTable
                    columns={masterColumns}
                    selection={selectedMasterRow}
                    selectionMode='single'
                    showGridlines
                    size='small'
                    value={masterItems}
                    onRowClick={(e) => setSelectedMasterRow(e.data as TstResultMasterResponse)}
                  />
                </div>

                {/* Detail: 스켈레톤 */}
                <div className='min-w-0 flex-1'>
                  <ContentTitle className='mb-2'>{t('detail.detailTitle')}</ContentTitle>
                  {selectedMasterRow ? (
                    <ApiDataTable
                      columns={subRstColumns}
                      showGridlines
                      size='small'
                      value={subResults}
                    />
                  ) : (
                    <div className='flex min-h-[200px] items-center justify-center text-sm text-gray-400'>
                      {t('detail.noSelected')}
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>
      </PageContent>
    </>
  )
}
