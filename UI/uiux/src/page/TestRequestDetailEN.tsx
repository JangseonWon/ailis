import type { ColumnProps } from 'primereact/column'
import {
  ApiDataTable,
  ContentTitle,
  FormField,
  FormList,
  FormText,
  PageContent,
  PageFooter,
  PageHeader,
  PageTitle,
} from '@/components'
import { Button } from 'primereact/button'
import { TestRequestForm01 } from '@/mock/datatable.mock.ts'
import { useNavigate } from 'react-router-dom'

export default function TestRequestDetail() {
  const navigate = useNavigate()

  const columns: ColumnProps[] = [
    {
      header: '검사코드',
      field: 'columns01',
      style: { maxWidth: '80px' },
    },
    {
      header: '검사명',
      field: 'columns02',
      style: { maxWidth: '470px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '검체코드',
      field: 'columns03',
      style: { maxWidth: '80px' },
    },
    {
      header: '운송사',
      field: 'columns04',
      style: { maxWidth: '120px' },
    },
    {
      header: 'AWB NO.',
      field: 'columns05',
      style: { maxWidth: '150px' },
    },
    {
      header: '등록자',
      field: 'columns06',
      style: { maxWidth: '150px' },
    },
    {
      header: '등록일시',
      field: 'columns07',
      style: { maxWidth: '150px' },
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>Register</PageTitle>
      </PageHeader>
      <PageContent className='space-y-2.5'>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex items-center gap-6 border-b border-gray-110 px-[30px] py-5'>
            <span className='text-lg font-normal text-gray-10'>
              Hospital Name : <b className='font-semibold'>Singapore General Hospital</b>
            </span>
            <span className='font-normal text-gray-90'>/</span>
            <span className='text-lg font-normal text-gray-10'>
              Sub-hospital Name : <b className='font-semibold'>Singapore General Hospital A</b>
            </span>
          </div>
          <div className='px-[30px] py-[15px]'>
            <FormList col={4}>
              {/* 영문일때만 type='col' 추가 */}
              <FormField type='col' label='Oder Date' styleType='default'>
                <FormText>2025-12-03</FormText>
              </FormField>
              <FormField type='col' label='Registration No.' styleType='default'>
                <FormText>980 12345</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField type='col' label='Patient Information' styleType='default'>
                <FormText>홍길동</FormText>
              </FormField>
              <FormField type='col' label='Medical Record Number' styleType='default'>
                <FormText>1010101010</FormText>
              </FormField>
              <FormField type='col' label='Date of Birth' styleType='default'>
                <FormText>1990-10-07</FormText>
              </FormField>
              <FormField type='col' label='Age / Gender' styleType='default'>
                <FormText>35 / -</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField type='col' label='Collection Date' styleType='default'>
                <FormText>2025-1-03 12:30</FormText>
              </FormField>
              <FormField type='col' label='Sample Quantity' styleType='default'>
                <FormText>10</FormText>
              </FormField>
              <FormField type='col' label='Order Category' styleType='default'>
                <FormText>의뢰구분항목 1</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField type='col' label='Department' styleType='default'>
                <FormText>진료과목</FormText>
              </FormField>
              <FormField type='col' label='Ward' styleType='default'>
                <FormText>-</FormText>
              </FormField>
              <FormField type='col' label='Physician' styleType='default'>
                <FormText>-</FormText>
              </FormField>
              <FormField type='col' label='Test Report' styleType='default'>
                <FormText>-</FormText>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField
                type='col'
                className='col-span-4 gap-x-2'
                label='Remarks'
                styleType='default'
              >
                <FormText>-</FormText>
              </FormField>
            </FormList>
          </div>
        </div>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex gap-[60px] px-[30px] pb-10 pt-[30px]'>
            <div className='w-[800px] space-y-2 desktop:w-[1200px]'>
              <ContentTitle>Order List</ContentTitle>
              <ApiDataTable apiData={TestRequestForm01} columns={columns} />
            </div>
            <div className='flex-1 space-y-2'>
              <ContentTitle>Additional information</ContentTitle>
              <div className='pt-[15px]'>
                <FormList col={2}>
                  {/* 영문일때만 type='col' 추가 */}
                  <FormField type='col' label='키(cm)' styleType='default'>
                    <FormText>165</FormText>
                  </FormField>
                  <FormField type='col' label='임신주수' styleType='default'>
                    <FormText>12</FormText>
                  </FormField>
                </FormList>
                <FormList col={2}>
                  <FormField type='col' label='무게(kg)' styleType='default'>
                    <FormText>43</FormText>
                  </FormField>
                  <FormField type='col' label='태아수' styleType='default'>
                    <FormText>1</FormText>
                  </FormField>
                </FormList>
                <FormList col={2}>
                  <FormField type='col' label='산전 검사' styleType='default'>
                    <FormText>N</FormText>
                  </FormField>
                  <FormField type='col' label='체외수정 시술' styleType='default'>
                    <FormText>N</FormText>
                  </FormField>
                </FormList>
              </div>
            </div>
          </div>
        </div>
      </PageContent>
      <PageFooter>
        <Button severity='danger' size='large' onClick={() => navigate('/TestRequestEN')}>
          목록
        </Button>
        <Button size='large' onClick={() => navigate('/TestRequestFormEN')}>
          수정
        </Button>
      </PageFooter>
    </>
  )
}
