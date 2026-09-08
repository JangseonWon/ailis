import {
  ApiDataTable,
  FormField,
  FormInput,
  FormList,
  FormRadio,
  FormText,
  PageContent,
  PageHeader,
  PageTitle,
} from '@/components'
import { Button } from 'primereact/button'
import type { ColumnProps } from 'primereact/column'
import { useState } from 'react'
import { Hospital01 } from '@/mock/datatable.mock.ts'

export default function Hospital() {
  const [pageMode, setPageMode] = useState('default')

  const columns: ColumnProps[] = [
    {
      header: '병원명',
      field: 'columns01',
      style: { maxWidth: '540px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '병원연락처',
      field: 'columns02',
      style: { maxWidth: '150px' },
    },
    {
      header: '지역',
      field: 'columns03',
      style: { maxWidth: '150px' },
    },
    {
      header: '국가',
      field: 'columns04',
      style: { maxWidth: '150px' },
    },
    {
      header: '등록일자',
      field: 'columns05',
      style: { maxWidth: '150px' },
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>병원등록</PageTitle>
      </PageHeader>
      <PageContent className='flex gap-6'>
        <div className='w-[800px] rounded-lg border-gray-130 bg-white pb-5 desktop:w-[1200px]'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex justify-end'>
              <Button severity='secondary' onClick={() => setPageMode('create')}>
                등록
              </Button>
            </div>
            <ApiDataTable apiData={Hospital01} columns={columns} />
          </div>
        </div>
        <div className='min-h-[600px] min-w-0 flex-1 rounded-lg border-gray-130 bg-white pb-5'>
          <div className='flex h-full flex-col justify-between px-[30px] pt-5'>
            {/* 기본 */}
            {pageMode === 'default' && (
              <div>
                <FormList className='py-[8px] first:pt-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='병원명'>
                    <FormText>고구마종합병원</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='병원연락처'>
                    <FormText>02-1234-0000</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='병원주소'>
                    <FormText>
                      국내
                      <br />
                      (31151) 충청남도 천안시 동남구 순천향6길 31
                    </FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='국가'>
                    <FormText>국내</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='언어'>
                    <FormText>-</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='통화'>
                    <FormText>-</FormText>
                  </FormField>
                </FormList>
              </div>
            )}

            {/* 등록 */}
            {pageMode === 'create' && (
              <div>
                <FormList className='py-[8px] first:pt-[8px]'>
                  <FormField styleType='required' className='gap-x-[30px]' label='병원명'>
                    <FormInput />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='required' className='gap-x-[30px]' label='병원연락처'>
                    <FormInput />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='required' className='gap-x-[30px]' label='병원주소'>
                    <div className='flex w-full flex-col gap-2.5'>
                      <FormRadio
                        radioItems={[
                          { name: '국내', key: '1' },
                          { name: '해외', key: '2' },
                        ]}
                      />
                      <div className='flex gap-2.5'>
                        <FormInput readOnly />
                        <Button size='large' severity='info'>
                          우편번호 찾기
                        </Button>
                      </div>
                      <FormInput readOnly />
                      <FormInput placeholder='상세주소' />
                    </div>
                  </FormField>
                </FormList>
                {/* 해외용 병원주소 */}
                {/*
                <FormList className='py-[8px]'>
                  <FormField styleType='required' className='gap-x-[30px]' label='병원주소'>
                    <div className='flex w-full flex-col gap-2.5'>
                      <FormRadio
                        radioItems={[
                          { name: '국내', key: '1' },
                          { name: '해외', key: '2' },
                        ]}
                      />
                      <FormInput placeholder='주소1' />
                      <FormInput placeholder='주소2' />
                    </div>
                  </FormField>
                </FormList>
                */}
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='국가'>
                    <FormInput />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='언어'>
                    <FormInput />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='통화'>
                    <FormInput />
                  </FormField>
                </FormList>
              </div>
            )}
            <div className='mt-5 flex justify-center gap-2'>
              {/* 기본 */}
              {pageMode === 'default' && <Button>수정</Button>}
              {/* 등록 */}
              {pageMode === 'create' && (
                <>
                  <Button severity='danger' onClick={() => setPageMode('default')}>
                    취소
                  </Button>
                  <Button onClick={() => setPageMode('default')}>저장</Button>
                </>
              )}
            </div>
          </div>
        </div>
      </PageContent>
    </>
  )
}
