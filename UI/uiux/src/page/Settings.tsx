import {
  ApiDataTable,
  FormDate,
  FormField,
  FormInput,
  FormList,
  FormRadio,
  FormText,
  PageContent,
  PageHeader,
  PageSearch,
  PageTitle,
  SearchBtns,
} from '@/components'
import { Button } from 'primereact/button'
import { Settings01 } from '@/mock/datatable.mock.ts'
import type { ColumnProps } from 'primereact/column'
import { useState } from 'react'

export default function Settings() {
  const [pageMode, setPageMode] = useState('default')

  const columns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '40px' },
    },
    {
      header: '사용자명',
      field: 'columns01',
      style: { maxWidth: '120px' },
    },
    {
      header: '사용자 ID',
      field: 'columns02',
      style: { maxWidth: '130px' },
    },
    {
      header: '부서명',
      field: 'columns03',
      style: { maxWidth: '120px' },
    },
    {
      header: '직급',
      field: 'columns04',
      style: { maxWidth: '120px' },
    },
    {
      header: '이메일',
      field: 'columns05',
      style: { maxWidth: '250px' },
    },
    {
      header: '휴대폰번호',
      field: 'columns06',
      style: { maxWidth: '120px' },
    },
    {
      header: (
        <div>
          로그인
          <br />
          가능여부
        </div>
      ),
      field: 'columns07',
      style: { maxWidth: '120px' },
      body: (rowData, options) => {
        const value = rowData[options.field]
        return value === 'Y' ? (
          <span className='text-gray-30'>가능</span>
        ) : (
          <span className='text-red-30'>불가</span>
        )
      },
    },
    {
      header: '등록일시',
      field: 'columns08',
      style: { maxWidth: '120px' },
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>사용자 설정</PageTitle>
        <PageSearch>
          <div className='flex gap-6'>
            {/* 사용자명 */}
            <FormField label='사용자명' className='gap-x-2'>
              <FormInput className='max-w-[200px]' />
            </FormField>
            {/* 사용자ID */}
            <FormField label='사용자ID' className='gap-x-2'>
              <FormInput className='max-w-[200px]' />
            </FormField>
            {/* 로그인가능여부 */}
            <FormField label='로그인가능여부' className='gap-x-2'>
              <FormRadio
                radioItems={[
                  { name: '가능', key: '1' },
                  { name: '불가', key: '2' },
                ]}
              />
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
      <PageContent className='flex gap-6'>
        <div className='w-[800px] rounded-lg border-gray-130 bg-white pb-5 desktop:w-[1200px]'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex justify-between'>
              <div className='flex gap-2'>
                <Button>가능</Button>
                <Button severity='danger'>불가</Button>
              </div>
              <Button severity='secondary' onClick={() => setPageMode('create')}>
                등록
              </Button>
            </div>
            <ApiDataTable apiData={Settings01} columns={columns} />
          </div>
        </div>
        <div className='min-h-[600px] min-w-0 flex-1 rounded-lg border-gray-130 bg-white pb-5'>
          <div className='flex h-full flex-col justify-between px-[30px] pt-5'>
            {/* 기본 */}
            {pageMode === 'default' && (
              <div>
                <FormList className='py-[8px] first:pt-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='사용자명'>
                    <FormText>홍길동</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='사용자ID'>
                    <FormText>adbdldidndk125</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='부서'>
                    <FormText>영업</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='직급'>
                    <FormText>대리</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='이메일'>
                    <FormText>bcd@hospital.com</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='휴대폰번호'>
                    <FormText>010-1234-5678</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px] last:border-b last:pb-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='비밀번호'>
                    <div>
                      <Button severity='danger'>초기화</Button>
                      <p className='mt-2 text-sm font-normal text-red-10'>
                        * 비밀번호 초기화 시 기관코드번호+휴대폰번호 뒤 4자리로 설정됩니다.
                      </p>
                    </div>
                  </FormField>
                </FormList>
              </div>
            )}

            {/* 수정 */}
            {pageMode === 'modify' && (
              <div>
                <FormList className='py-[8px] first:pt-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='사용자명'>
                    <FormText>홍길동</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='사용자ID'>
                    <FormText>adbdldidndk125</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='부서'>
                    <FormInput value='영업' />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='직급'>
                    <FormInput value='대리' />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='이메일'>
                    <FormInput value='bcd@hospital.com' />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='휴대폰번호'>
                    <FormText>010-1234-5678</FormText>
                  </FormField>
                </FormList>
                <FormList className='py-[8px] last:border-b last:pb-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='현재비밀번호'>
                    <div className='flex w-full flex-col gap-2.5'>
                      <FormInput />
                      <FormInput />
                    </div>
                  </FormField>
                </FormList>
                <FormList className='py-[8px] last:border-b last:pb-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='신규 비밀번호'>
                    <div className='flex w-full flex-col gap-2.5'>
                      <FormInput />
                      <p className='text-sm font-normal text-gray-60'>
                        * 비밀번호는 영문+숫자+특수문자 최소 6자리 이상으로 입력해 주세요.
                      </p>
                    </div>
                  </FormField>
                </FormList>
              </div>
            )}

            {/* 등록 */}
            {pageMode === 'create' && (
              <div>
                <FormList className='py-[8px] first:pt-[8px]'>
                  <FormField styleType='required' className='gap-x-[30px]' label='사용자명'>
                    <FormInput />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='required' className='gap-x-[30px]' label='사용자ID'>
                    <FormInput />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='부서'>
                    <FormInput />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='직급'>
                    <FormInput />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='required' className='gap-x-[30px]' label='이메일'>
                    <FormInput />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='required' className='gap-x-[30px]' label='휴대폰번호'>
                    <FormInput />
                  </FormField>
                </FormList>
                <FormList className='py-[8px] last:border-b last:pb-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label='비밀번호'>
                    <p className='text-sm font-normal text-red-10'>
                      * 비밀번호는 영문+숫자+특수문자 최소 6자리 이상으로 입력해 주세요.
                    </p>
                  </FormField>
                </FormList>
              </div>
            )}
            <div className='mt-5 flex justify-center'>
              {/* 기본 */}
              {pageMode === 'default' && (
                <Button onClick={() => setPageMode('modify')}>수정</Button>
              )}
              {/* 수정 */}
              {pageMode === 'modify' && (
                <Button onClick={() => setPageMode('default')}>수정</Button>
              )}
              {/* 등록 */}
              {pageMode === 'create' && (
                <Button onClick={() => setPageMode('default')}>저장</Button>
              )}
            </div>
          </div>
        </div>
      </PageContent>
    </>
  )
}
