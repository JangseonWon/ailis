import {
  ApiDataTable,
  ContentTitle,
  FormCheckbox,
  FormDate,
  FormField,
  FormList,
  FormSelect,
  FormText,
  PageContent,
  PageHeader,
  PageSearch,
  PageTitle,
  SearchBtns,
} from '@/components'
import { Button } from 'primereact/button'
import { TestResult1, TestResult2 } from '@/mock/datatable.mock.ts'
import type { ColumnProps } from 'primereact/column'

export default function TestResult() {
  const columns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '40px' },
    },
    {
      header: '등록일자',
      field: 'columns01',
      style: { maxWidth: '100px' },
    },
    {
      header: '수진자명',
      field: 'columns02',
      style: { maxWidth: '100px' },
    },
    {
      header: '상태',
      field: 'columns03',
      style: { maxWidth: '100px' },
    },
    {
      header: '차트번호',
      field: 'columns04',
      style: { maxWidth: '100px' },
    },
    {
      header: '생년월일',
      field: 'columns05',
      style: { maxWidth: '100px' },
    },
    {
      header: '성별',
      field: 'columns06',
      style: { maxWidth: '100px' },
    },
    {
      header: '진료과명',
      field: 'columns07',
      style: { maxWidth: '100px' },
    },
  ]

  const columns2: ColumnProps[] = [
    {
      header: '',
      field: 'columns01',
      style: { width: '50px' },
    },
    {
      header: '보험코드',
      field: 'columns02',
    },
    {
      header: '검사항목명',
      field: 'columns03',
      style: { maxWidth: '300px' },
      body: (rowData, options) => {
        const value = rowData[options.field]
        return (
          value && (
            <div className='flex items-center justify-between'>
              <span className='flex-1 truncate text-left'>{value}</span>
              <Button
                icon='pi pi-download'
                className='!text-black'
                size='small'
                severity='danger'
              />
            </div>
          )
        )
      },
    },
    {
      header: '상태',
      field: 'columns04',
    },
    {
      header: '검사결과',
      field: 'columns05',
    },
    {
      header: 'H/L',
      field: 'columns06',
    },
    {
      header: 'P',
      field: 'columns07',
    },
    {
      header: 'D',
      field: 'columns08',
    },
    {
      header: 'C',
      field: 'columns09',
    },
    {
      header: '참고치',
      field: 'columns10',
    },
    {
      header: '단위',
      field: 'columns11',
    },
    {
      header: '검체명',
      field: 'columns12',
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>결과조회</PageTitle>
        <PageSearch>
          <div className='flex gap-6'>
            {/* 접수번호 */}
            <FormField label='의뢰여부' className='gap-x-2'>
              <FormSelect className='w-[200px]' />
            </FormField>
            {/* 접수일자 */}
            <FormField label='전송일자' className='gap-x-2'>
              <div className='flex items-center gap-1'>
                <FormDate className='w-[150px]' />
                ~
                <FormDate className='w-[150px]' />
              </div>
            </FormField>
            {/* 조회 */}
            <SearchBtns />
          </div>
        </PageSearch>
      </PageHeader>

      <PageContent className='flex gap-6'>
        <div className='w-[600px] rounded-lg border-gray-130 bg-white pb-5 desktop:w-[740px]'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex items-end justify-between'>
              <div className='text-sm text-gray-70'>
                <span>1/123 [총 1234 건]</span>
              </div>
              <Button severity='secondary'>
                <span>결과엑셀 다운로드</span>
                <span className='ml-[2px] flex h-[22px] w-[22px] items-center justify-center'>
                  <i className='pi pi-download' />
                </span>
              </Button>
            </div>
            <ApiDataTable apiData={TestResult1} columns={columns} isPaginator rows={10} />
          </div>
        </div>
        <div className='min-w-0 flex-1 rounded-lg border-gray-130 bg-white pb-5'>
          <div className='space-y-2.5 px-[30px] py-5'>
            <div className='flex items-center justify-between'>
              <ContentTitle>검사결과</ContentTitle>
              <Button severity='secondary'>
                <span>결과 일괄 다운로드</span>
                <span className='ml-[2px] flex h-[22px] w-[22px] items-center justify-center'>
                  <i className='pi pi-download' />
                </span>
              </Button>
            </div>
            <div className='border-t border-gray-50 pt-[8px]'>
              <FormList col={4} className='py-[8px]'>
                <FormField label='거래처명' styleType='default' type='col'>
                  <FormText>호박검진센터</FormText>
                </FormField>
                <FormField label='진료과명' styleType='default' type='col'>
                  <FormText></FormText>
                </FormField>
                <FormField label='담당의사' styleType='default' type='col'>
                  <FormText></FormText>
                </FormField>
                <FormField label='차트번호' styleType='default' type='col'>
                  <FormText>1219940</FormText>
                </FormField>
              </FormList>
              <FormList col={4} className='py-[8px]'>
                <FormField label='수진자명' styleType='default' type='col'>
                  <FormText>홍*동</FormText>
                </FormField>
                <FormField label='생년월일' styleType='default' type='col'>
                  <FormText>1990-10-07</FormText>
                </FormField>
                <FormField label='등록번호' styleType='default' type='col'>
                  <FormText>20251201-9999</FormText>
                </FormField>
                <FormField label='중간보고' styleType='default' type='col'>
                  <FormText></FormText>
                </FormField>
              </FormList>
              <FormList col={4} className='border-b-0 py-[8px]'>
                <FormField label='최종보고' styleType='default' type='col'>
                  <FormText>2025-12-03 12:30</FormText>
                </FormField>
                <FormField className='col-span-3' label='출력구분' styleType='default' type='col'>
                  <FormCheckbox
                    checkItems={[
                      { name: '배경출력', key: '1' },
                      { name: '선택출력', key: '2' },
                      { name: '화면출력', key: '3' },
                    ]}
                  />
                </FormField>
              </FormList>
              <ApiDataTable
                className='mt-5'
                showGridlines
                size='small'
                apiData={TestResult2}
                columns={columns2}
              />
              <FormField className='mt-6' label='검사소견' styleType='default' type='col'>
                <FormText>데이터가 없습니다.</FormText>
              </FormField>
            </div>
          </div>
        </div>
      </PageContent>
    </>
  )
}
