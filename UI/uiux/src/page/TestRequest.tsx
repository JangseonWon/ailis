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
import { testRequest01 } from '@/mock/datatable.mock'
import { classNames } from 'primereact/utils'
import { useNavigate } from 'react-router-dom'

export default function TestRequest() {
  const navigate = useNavigate()

  const columns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '80px' },
    },
    {
      header: '의뢰일자',
      field: 'columns01',
      style: { maxWidth: '240px' },
    },
    {
      header: '의뢰번호',
      field: 'columns02',
      style: { maxWidth: '80px' },
    },
    {
      header: '수진자명',
      field: 'columns03',
      style: { maxWidth: '240px' },
    },
    {
      header: '고객코드',
      field: 'columns04',
      style: { maxWidth: '240px' },
    },
    {
      header: '고객명',
      field: 'columns05',
      style: { maxWidth: '300px' },
    },
    {
      header: '생년월일',
      field: 'columns06',
      style: { maxWidth: '240px' },
    },
    {
      header: '차트번호',
      field: 'columns07',
      style: { maxWidth: '240px' },
    },
    {
      header: '접수상태',
      field: 'columns08',
      style: { maxWidth: '140px' },
      body: (rowData, options) => {
        const value = rowData[options.field]
        return (
          <div className='flex items-center justify-center'>
            {/* value 값 변경 필요 */}
            <span
              className={classNames(
                'rounded-full px-4 py-[9px] text-xs font-semibold',
                value === '검사시작' ? 'bg-blue-140 text-blue-60' : 'bg-gray-130 text-gray-50',
              )}
            >
              {value}
            </span>
          </div>
        )
      },
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>의뢰등록</PageTitle>
        <PageSearch>
          <div className='flex gap-6'>
            {/* 접수번호 */}
            <FormField label='접수번호' className='gap-x-2'>
              <FormInput className='w-[200px]' />
            </FormField>
            {/* 접수일자 */}
            <FormField label='접수일자' className='gap-x-2'>
              <div className='flex items-center gap-1'>
                <FormDate className='w-[150px]' />
                ~
                <FormDate className='w-[150px]' />
              </div>
            </FormField>
            {/* 수진자명 */}
            <FormField label='수진자명' className='gap-x-2'>
              <FormInput className='w-[200px]' />
            </FormField>
            {/* 접수상태 */}
            <FormField label='접수상태' className='gap-x-2'>
              <FormSelect className='w-[200px]' />
            </FormField>
            {/* 조회 */}
            <SearchBtns />
          </div>
        </PageSearch>
      </PageHeader>
      <PageContent>
        <div className='rounded-lg border-gray-130 bg-white pb-5'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex items-end justify-between'>
              <div className='text-sm text-gray-70'>
                <span>1/123 [총 1234 건]</span>
              </div>
              <div className='flex gap-2.5'>
                <Button severity='secondary' onClick={() => navigate('/TestRequestForm')}>
                  등록
                </Button>
                <Button severity='danger'>삭제</Button>
              </div>
            </div>
            <ApiDataTable
              apiData={testRequest01}
              columns={columns}
              isPaginator
              onRowClick={() => navigate('/TestRequestDetail')}
            />
          </div>
        </div>
      </PageContent>
    </>
  )
}
