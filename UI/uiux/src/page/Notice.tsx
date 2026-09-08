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
import { Notice1 } from '@/mock/datatable.mock.ts'
import type { ColumnProps } from 'primereact/column'
import { Button } from 'primereact/button'
import { useNavigate } from 'react-router-dom'

export default function Notice() {
  const navigate = useNavigate()

  const columns: ColumnProps[] = [
    {
      header: 'NO',
      field: 'columns01',
      style: { maxWidth: '50px' },
    },
    {
      header: '분류',
      field: 'columns02',
      style: { maxWidth: '150px' },
      bodyClassName: 'text-blue-70',
    },
    {
      header: '제목',
      field: 'columns03',
      style: { maxWidth: '880px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '첨부파일',
      field: 'columns04',
      style: { maxWidth: '150px' },
      body: (rowData, options) => {
        const value = rowData[options.field]
        return value === 'Y' ? (
          <Button className='!text-black' severity='danger' size='small' icon='pi pi-file' />
        ) : null
      },
    },
    {
      header: '등록일',
      field: 'columns05',
      style: { maxWidth: '150px' },
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>공지사항</PageTitle>
        <PageSearch>
          <div className='flex gap-6'>
            {/* 접수번호 */}
            <FormField label='검색어' className='gap-x-2'>
              <FormSelect className='min-w-[200px]' />
              <FormInput className='min-w-[400px]' />
            </FormField>
            {/* 접수일자 */}
            <FormField label='등록일' className='gap-x-2'>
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
      <PageContent className='!max-w-[1480px]'>
        <div className='rounded-lg border-gray-130 bg-white pb-5'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='text-sm text-gray-70'>
              <span>1/123 [총 1234 건]</span>
            </div>
            <ApiDataTable
              selectionMode='single'
              onRowClick={() => navigate('/NoticeDetail')}
              apiData={Notice1}
              columns={columns}
              isPaginator
            />
          </div>
        </div>
      </PageContent>
    </>
  )
}
