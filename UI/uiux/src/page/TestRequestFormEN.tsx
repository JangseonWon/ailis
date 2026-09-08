import {
  ApiDataTable,
  ContentTitle,
  FormDate,
  FormField,
  FormInput,
  FormList,
  FormSelect,
  FormTextarea,
  PageContent,
  PageFooter,
  PageHeader,
  PageTitle,
  TestLisSearchDlg,
} from '@/components'
import { Button } from 'primereact/button'
import { useNavigate } from 'react-router-dom'
import { TestRequestFormEN01 } from '@/mock/datatable.mock.ts'
import type { ColumnProps } from 'primereact/column'
import { useState } from 'react'

export default function TestRequestForm() {
  // 검사항목조회 모달 오픈
  const [visible, setVisible] = useState(false)

  const navigate = useNavigate()

  const cellSelectEditor = (options: any) => {
    return (
      <FormSelect
        className='mx-auto max-w-[100px]'
        onChange={(e) => options.editorCallback(e.target.value)}
        onKeyDown={(e) => e.stopPropagation()}
      />
    )
  }

  const cellInputEditor = (options: any) => {
    return (
      <FormInput
        className='mx-auto max-w-[130px]'
        value={options.value}
        onChange={(e) => options.editorCallback(e.target.value)}
        onKeyDown={(e) => e.stopPropagation()}
      />
    )
  }

  const columns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '40px' },
    },
    {
      header: '검사코드',
      field: 'columns01',
      style: { maxWidth: '80px' },
    },
    {
      header: '검사명',
      field: 'columns02',
      style: { maxWidth: '430px' },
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
      editor: (options) => cellSelectEditor(options),
    },
    {
      header: 'AWB NO.',
      field: 'columns05',
      style: { maxWidth: '150px' },
      editor: (options) => cellInputEditor(options),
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
            <span className='text-lg font-normal text-gray-10'>Hospital Name :</span>
            <FormInput className='max-w-[400px]' readOnly value='Singapore General Hospital ' />
            <span className='font-normal text-gray-90'>/</span>
            <span className='text-lg font-normal text-gray-10'>Sub-hospital Name :</span>
            <FormSelect className='max-w-[400px]' />
          </div>
          <div className='px-[30px] py-[15px]'>
            <FormList col={4}>
              {/* 영문일때만 type='col' class='gap-y-2' 추가 */}
              <FormField type='col' className='gap-y-2' label='Oder Date' styleType='required'>
                <FormDate />
              </FormField>
              {/* 영문일때 구조 변경 */}
              <FormField
                type='col'
                className='gap-y-2'
                label='Registration No.'
                styleType='required'
              >
                <div className='flex items-center gap-x-2'>
                  <FormInput className='max-w-[100px]' value='980' readOnly />
                  <FormInput />
                </div>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField
                type='col'
                className='gap-y-2'
                label='Patient Information'
                styleType='required'
              >
                <FormInput />
              </FormField>
              <FormField
                type='col'
                className='gap-y-2'
                label='Medical Record Number'
                styleType='required'
              >
                <FormInput />
              </FormField>
              <FormField type='col' className='gap-y-2' label='Date of Birth' styleType='required'>
                <FormDate />
              </FormField>
              <FormField type='col' className='gap-y-2' label='Age / Gender' styleType='required'>
                <div className='flex items-center gap-x-2'>
                  <FormInput />
                  <span className='font-normal text-gray-50'>/</span>
                  <FormSelect />
                </div>
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField
                type='col'
                className='gap-y-2'
                label='Collection Date'
                styleType='required'
              >
                <div className='flex items-center gap-x-2'>
                  <FormDate />
                  <FormDate timeOnly />
                </div>
              </FormField>
              <FormField
                type='col'
                className='gap-y-2'
                label='Sample Quantity'
                styleType='required'
              >
                <FormInput />
              </FormField>
              <FormField type='col' className='gap-y-2' label='Order Category' styleType='required'>
                <FormSelect />
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField type='col' className='gap-y-2' label='Department' styleType='default'>
                <FormInput />
              </FormField>
              <FormField type='col' className='gap-y-2' label='Ward' styleType='default'>
                <FormInput />
              </FormField>
              <FormField type='col' className='gap-y-2' label='Physician' styleType='default'>
                <FormInput />
              </FormField>
              <FormField type='col' className='gap-y-2' label='Test Report' styleType='default'>
                <FormSelect />
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField
                type='col'
                className='col-span-4 gap-y-2'
                label='Remarks'
                styleType='default'
              >
                <FormTextarea rows={3} />
              </FormField>
            </FormList>
          </div>
        </div>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex gap-[60px] px-[30px] pb-10 pt-[30px]'>
            <div className='w-[800px] space-y-2 desktop:w-[1200px]'>
              <ContentTitle>Order List</ContentTitle>
              <div className='flex items-center justify-between'>
                <div className='flex items-center gap-2.5'>
                  <FormSelect className='min-w-[300px] desktop:min-w-[350px]' />
                  <FormSelect className='min-w-[120px] max-w-[150px] desktop:min-w-[150px]' />
                  <FormInput className='min-w-[200px]' placeholder='AWB NO를 입력해주세요.' />
                  <Button severity='secondary' size='large' icon='pi pi-plus' />
                </div>
                <Button severity='danger'>삭제</Button>
              </div>
              <ApiDataTable
                apiData={TestRequestFormEN01}
                selectionMode='checkbox'
                editMode='cell'
                columns={columns}
              />
            </div>
            <div className='flex-1 space-y-2'>
              <ContentTitle>Additional information</ContentTitle>
              <div className='pt-[15px]'>
                <FormList col={2}>
                  <FormField type='col' className='gap-y-2' label='키(cm)' styleType='default'>
                    <FormInput />
                  </FormField>
                  <FormField type='col' className='gap-y-2' label='임신주수' styleType='default'>
                    <FormInput placeholder='예: 12+2, 19+0' />
                  </FormField>
                </FormList>
                <FormList col={2}>
                  <FormField type='col' className='gap-y-2' label='무게(kg)' styleType='required'>
                    <FormInput />
                  </FormField>
                  <FormField type='col' className='gap-y-2' label='태아수' styleType='required'>
                    <FormSelect />
                  </FormField>
                </FormList>
                <FormList col={2}>
                  <FormField
                    type='col'
                    className='gap-y-2'
                    label='History of Prenatal Testing'
                    styleType='default'
                  >
                    <FormSelect />
                  </FormField>
                  <FormField
                    type='col'
                    className='gap-y-2'
                    label='체외수정 시술'
                    styleType='default'
                  >
                    <FormInput />
                  </FormField>
                </FormList>
              </div>
            </div>
          </div>
        </div>
      </PageContent>
      <PageFooter>
        <Button severity='danger' size='large' onClick={() => navigate('/TestRequestEN')}>
          취소
        </Button>
        <Button size='large' onClick={() => navigate('/TestRequestEN')}>
          저장
        </Button>
      </PageFooter>

      {/* 검사항목조회 모달 */}
      <TestLisSearchDlg visible={visible} setVisible={setVisible} />
    </>
  )
}
