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
import { TestRequestForm01 } from '@/mock/datatable.mock.ts'
import type { ColumnProps } from 'primereact/column'
import { useState } from 'react'

export default function TestRequestForm() {
  // 검사항목조회 모달 오픈
  const [visible, setVisible] = useState(false)

  const navigate = useNavigate()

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
      style: { maxWidth: '500px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '검체코드',
      field: 'columns03',
      style: { maxWidth: '80px' },
    },
    {
      header: '등록자',
      field: 'columns04',
      style: { maxWidth: '150px' },
    },
    {
      header: '등록일시',
      field: 'columns05',
      style: { maxWidth: '150px' },
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>의뢰등록</PageTitle>
      </PageHeader>
      <PageContent className='space-y-2.5'>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex items-center gap-6 border-b border-gray-110 px-[30px] py-5'>
            <span className='text-lg font-normal text-gray-10'>병원명 :</span>
            <FormInput className='max-w-[400px]' readOnly value='호박종합병원' />
            <span className='font-normal text-gray-90'>/</span>
            <span className='text-lg font-normal text-gray-10'>하위병원명 :</span>
            <FormSelect className='max-w-[400px]' />
          </div>
          <div className='px-[30px] py-[15px]'>
            <FormList col={4}>
              <FormField className='gap-x-2' label='의뢰일자' styleType='required'>
                <FormDate />
              </FormField>
              <FormField className='gap-x-2' label='의뢰번호' styleType='required'>
                <FormInput />
                <FormInput />
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField className='gap-x-2' label='수진자명' styleType='required'>
                <FormInput />
              </FormField>
              <FormField className='gap-x-2' label='차트번호' styleType='required'>
                <FormInput />
              </FormField>
              <FormField className='gap-x-2' label='생년월일' styleType='required'>
                <FormDate />
              </FormField>
              <FormField className='gap-x-2' label='나이/성별' styleType='required'>
                <FormInput />
                <span className='font-normal text-gray-50'>/</span>
                <FormSelect />
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField className='gap-x-2' label='검체체취일자' styleType='required'>
                <FormDate />
                <FormDate timeOnly />
              </FormField>
              <FormField className='gap-x-2' label='검체수' styleType='required'>
                <FormInput />
              </FormField>
              <FormField className='gap-x-2' label='의뢰구분' styleType='required'>
                <FormSelect />
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField className='gap-x-2' label='진료과목' styleType='default'>
                <FormInput />
              </FormField>
              <FormField className='gap-x-2' label='병동' styleType='default'>
                <FormInput />
              </FormField>
              <FormField className='gap-x-2' label='담당의사' styleType='default'>
                <FormInput />
              </FormField>
              <FormField className='gap-x-2' label='결과지' styleType='default'>
                <FormSelect />
              </FormField>
            </FormList>
            <FormList col={4}>
              <FormField className='col-span-4 gap-x-2' label='메모' styleType='default'>
                <FormTextarea rows={3} />
              </FormField>
            </FormList>
          </div>
        </div>
        <div className='rounded-lg border-gray-130 bg-white'>
          <div className='flex gap-[60px] px-[30px] pb-10 pt-[30px]'>
            <div className='w-[800px] space-y-2 desktop:w-[1200px]'>
              <div className='flex items-center justify-between'>
                <ContentTitle>의뢰검사목록</ContentTitle>
                <div className='flex gap-2.5'>
                  <Button
                    severity='secondary'
                    onClick={() => {
                      setVisible(true)
                    }}
                  >
                    등록
                  </Button>
                  <Button severity='danger'>삭제</Button>
                </div>
              </div>
              <ApiDataTable apiData={TestRequestForm01} columns={columns} />
            </div>
            <div className='flex-1 space-y-2'>
              <ContentTitle>추가정보</ContentTitle>
              <div className='pt-[15px]'>
                <FormList col={2}>
                  <FormField className='gap-x-2' label='키(cm)' styleType='default'>
                    <FormInput />
                  </FormField>
                  <FormField className='gap-x-2' label='임신주수' styleType='default'>
                    <FormInput placeholder='예: 12+2, 19+0' />
                  </FormField>
                </FormList>
                <FormList col={2}>
                  <FormField className='gap-x-2' label='무게(kg)' styleType='required'>
                    <FormInput />
                  </FormField>
                  <FormField className='gap-x-2' label='태아수' styleType='required'>
                    <FormSelect />
                  </FormField>
                </FormList>
                <FormList col={2}>
                  <FormField className='gap-x-2' label='산전 검사' styleType='default'>
                    <FormSelect />
                  </FormField>
                  <FormField className='gap-x-2' label='체외수정 시술' styleType='default'>
                    <FormInput />
                  </FormField>
                </FormList>
              </div>
            </div>
          </div>
        </div>
      </PageContent>
      <PageFooter>
        <Button severity='danger' size='large' onClick={() => navigate('/TestRequest')}>
          취소
        </Button>
        <Button size='large' onClick={() => navigate('/TestRequest')}>
          저장
        </Button>
      </PageFooter>

      {/* 검사항목조회 모달 */}
      <TestLisSearchDlg visible={visible} setVisible={setVisible} />
    </>
  )
}
