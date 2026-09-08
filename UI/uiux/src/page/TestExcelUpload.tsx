import {
  ApiDataTable,
  ContentTitle,
  FormDate,
  FormField,
  FormSelect,
  PageContent,
  PageHeader,
  PageSearch,
  PageTitle,
  SearchBtns,
} from '@/components'
import { TestExcelUpload1, TestExcelUpload2 } from '@/mock/datatable.mock.ts'
import type { ColumnProps } from 'primereact/column'
import { Button } from 'primereact/button'

export default function TestExcelUpload() {
  const columns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '40px' },
    },
    {
      header: '의뢰여부',
      field: 'columns01',
      style: { maxWidth: '70px' },
    },
    {
      header: '전송일자',
      field: 'columns02',
      style: { maxWidth: '195px' },
    },
    {
      header: '파일명',
      field: 'columns03',
      style: { maxWidth: '195px' },
    },
    {
      header: '확장자',
      field: 'columns04',
      style: { maxWidth: '90px' },
    },
    {
      header: '등록자',
      field: 'columns05',
      style: { maxWidth: '90px' },
    },
  ]

  const columns2: ColumnProps[] = [
    {
      header: '',
      field: 'columns01',
      style: { width: '50px' },
    },
    {
      header: '수진자명',
      field: 'columns02',
    },
    {
      header: '성별',
      field: 'columns03',
    },
    {
      header: '나이',
      field: 'columns04',
    },
    {
      header: '차트번호',
      field: 'columns05',
    },
    {
      header: '검사코드',
      field: 'columns06',
    },
    {
      header: '고객검사코드',
      field: 'columns07',
    },
    {
      header: '고객검사명',
      field: 'columns08',
    },
    {
      header: '검체명',
      field: 'columns09',
    },
    {
      header: '주민번호1',
      field: 'columns10',
    },
    {
      header: '주민번호2',
      field: 'columns11',
    },
    {
      header: '주민번호3',
      field: 'columns12',
    },
    {
      header: '주민번호4',
      field: 'columns13',
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>의뢰엑셀 업로드</PageTitle>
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
              <div className='flex gap-2.5'>
                <Button severity='secondary'>엑셀 등록</Button>
                <Button severity='danger'>삭제</Button>
              </div>
            </div>
            <ApiDataTable apiData={TestExcelUpload1} columns={columns} isPaginator rows={10} />
          </div>
        </div>
        <div className='min-w-0 flex-1 rounded-lg border-gray-130 bg-white pb-5'>
          <div className='space-y-2.5 px-[30px] py-5'>
            <ContentTitle>의뢰정보</ContentTitle>
            <ApiDataTable
              showGridlines
              size='small'
              apiData={TestExcelUpload2}
              columns={columns2}
            />
          </div>
        </div>
      </PageContent>
    </>
  )
}
