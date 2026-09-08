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
import { useEffect, useState } from 'react'
import { testRequestEN01 } from '@/mock/datatable.mock.ts'

export default function TestRequest() {
  const navigate = useNavigate()

  const tempData = [
    {
      title: 'Total',
      num: '2671',
    },
    {
      title: 'Pending Approval',
      num: '7',
    },
    {
      title: 'Approval',
      num: '33',
    },
    {
      title: 'In progress',
      num: '50',
    },
    {
      title: 'Delivered',
      num: '90',
    },
    {
      title: 'Completed',
      num: '2486',
    },
  ]

  const columns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '40px' },
      field: '_group_checkbox',
    },
    {
      header: '의뢰일자',
      field: '_group_col01',
      style: { maxWidth: '140px' },
      body: (r) => r.columns01,
    },
    {
      header: '의뢰번호',
      field: 'columns02',
      style: { maxWidth: '80px' },
    },
    {
      header: '수진자명',
      field: '_group_col03',
      style: { maxWidth: '100px' },
      body: (r) => r.columns03,
    },
    {
      header: '고객코드',
      field: '_group_col04',
      style: { maxWidth: '120px' },
      body: (r) => r.columns07,
    },
    {
      header: '고객명',
      field: '_group_col05',
      style: { maxWidth: '300px' },
      body: (r) => r.columns05,
    },
    {
      header: '생년월일',
      field: '_group_col06',
      style: { maxWidth: '140px' },
      body: (r) => r.columns06,
    },
    {
      header: '차트번호',
      field: '_group_col07',
      style: { maxWidth: '140px' },
      body: (r) => r.columns07,
    },
    {
      header: '접수상태',
      field: '_group_col08',
      style: { maxWidth: '140px' },
      body: (r) => {
        return (
          <div className='flex items-center justify-center'>
            {/* value 값 변경 필요 */}
            <span
              className={classNames(
                'rounded-full px-4 py-[9px] text-xs font-semibold',
                r.columns08 === '검사시작'
                  ? 'bg-blue-140 text-blue-60'
                  : 'bg-gray-130 text-gray-50',
              )}
            >
              {r.columns08}
            </span>
          </div>
        )
      },
    },
    {
      header: '검사항목',
      field: 'columns09',
      style: { maxWidth: '200px' },
    },
    {
      header: '검체',
      field: 'columns10',
      style: { maxWidth: '140px' },
    },
    {
      header: '운송사',
      field: 'columns11',
      style: { maxWidth: '140px' },
    },
    {
      header: 'AWB NO',
      field: 'columns12',
      style: { maxWidth: '140px' },
    },
  ]

  const [products, setProducts] = useState<any[]>([])

  useEffect(() => {
    const rawData = testRequestEN01.getData()

    const processedData = rawData.map((item) => ({
      ...item,
      _group_checkbox: `${item.columns02}_chk`,
      _group_col01: `${item.columns02}_${item.columns01}`, // 의뢰일자
      _group_col03: `${item.columns02}_${item.columns03}`, // 수진자명
      _group_col04: `${item.columns02}_${item.columns04}`, // 고객코드
      _group_col05: `${item.columns02}_${item.columns05}`, // 고객명
      _group_col06: `${item.columns02}_${item.columns06}`, // 생년월일
      _group_col07: `${item.columns02}_${item.columns07}`, // 차트번호
      _group_col08: `${item.columns02}_${item.columns08}`, // 접수상태
    }))

    setProducts(processedData)
  }, [])

  return (
    <>
      <PageHeader>
        <PageTitle>Register</PageTitle>
        <PageSearch>
          <div className='flex gap-6'>
            {/* 접수일자 */}
            <FormField label='Date of Receipt' className='gap-x-2'>
              <div className='flex items-center gap-1'>
                <FormDate className='w-[150px]' />
                ~
                <FormDate className='w-[150px]' />
              </div>
            </FormField>
            {/* 운송번호 */}
            <FormField label='운송번호' className='gap-x-2'>
              <FormSelect className='min-w-[200px]' />
              <FormInput className='min-w-[300px]' />
            </FormField>
            {/* 조회 */}
            <SearchBtns />
          </div>
        </PageSearch>
      </PageHeader>
      <PageContent>
        <div className='rounded-lg border-gray-130 bg-white pb-5'>
          <div className='px-[30px] pb-5 pt-[30px]'>
            <div className='flex h-[110px] rounded-lg border border-gray-60 shadow-[0_0_4px_rgba(0,0,0,0.25)]'>
              {tempData.map((item, index) => (
                <div
                  key={item.title}
                  className='flex flex-1 flex-col items-center justify-center gap-2.5 border-r border-gray-110 last:border-r-0'
                >
                  <span className={classNames(index === 0 ? 'text-blue-70' : 'text-gray-60')}>
                    {item.title}
                  </span>
                  <span className='text-[28px] leading-[36px] text-gray-10'>{item.num}</span>
                </div>
              ))}
            </div>
          </div>

          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex items-end justify-between'>
              <div className='text-sm text-gray-70'>
                <span>1/123 [총 1234 건]</span>
              </div>
              <div className='flex items-center gap-2.5'>
                <FormSelect className='min-w-[150px]' />
                <FormInput className='min-w-[300px]' placeholder='AWB NO를 입력해주세요.' />
                <Button severity='secondary' size='large' icon='pi pi-plus' />
              </div>
              <div className='flex gap-2.5'>
                <Button severity='secondary' onClick={() => navigate('/TestRequestFormEN')}>
                  Registration
                </Button>
                <Button severity='danger'>Delete</Button>
              </div>
            </div>
            <ApiDataTable
              value={products}
              columns={columns}
              onRowClick={() => navigate('/TestRequestDetailEN')}
              isPaginator
              rowGroupMode='rowspan'
              selectionMode='checkbox'
              groupRowsBy={
                [
                  '_group_checkbox',
                  '_group_col01',
                  'columns02',
                  '_group_col03',
                  '_group_col04',
                  '_group_col05',
                  '_group_col06',
                  '_group_col07',
                  '_group_col08',
                ] as any
              }
            />
          </div>
        </div>
      </PageContent>
    </>
  )
}
