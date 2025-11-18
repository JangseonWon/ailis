// ID -
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormCheckboxGroups,
  FormDlgSearch,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  FormTextarea,
  PageContent,
  PageTitle,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import {
  IconChevronDoubleLeft,
  IconChevronDoubleRight,
} from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import { tempDtData } from '@pages/temp/temp.constants'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '부서 검사종목'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: '대분류',
      field: 'columns01',
    },
    {
      header: '중분류',
      field: 'columns02',
    },
    {
      header: '검사코드',
      field: 'columns03',
    },
    {
      header: '검사명',
      field: 'columns04',
    },
    {
      header: '주야',
      field: 'columns05',
    },
    {
      header: '검사요일',
      field: 'columns06',
    },
    {
      header: '검사소요',
      field: 'columns07',
    },
    {
      header: '비고',
      field: 'columns08',
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      header: '검사코드',
      field: 'columns01',
    },
    {
      header: '검사명',
      field: 'columns02',
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <div className='grid grid-cols-[60%_72px_1fr] gap-4'>
            <div className='space-y-4'>
              <Form>
                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField label='검사부서'>
                    <FormDlgSearch
                      dialogType={DialogType.DepartmentSearchDlg}
                    />
                  </FormField>
                  <FormField label='검사분류'>
                    <FormSelect />
                    <FormSelect />
                  </FormField>
                </FormRow>
              </Form>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={tempDtData}
                columns={dtColumns}
                emptyMessage={customEmptyMessage()}
                scrollHeight='440px'
                title='부서 검사종목'
                isHideTotal
              />
              {/* ApiDataTable e */}
              <div className='flex justify-end'>
                <FormBtns
                  btnsList={[{ key: 'del', txt: '취소' }, { key: 'save' }]}
                />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                  <FormField label='검사코드'>
                    <FormInput className='max-w-[150px]' />
                    <FormInput />
                  </FormField>
                </FormRow>
                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField label='주야구분'>
                    <FormRadioGroups
                      inputData={[
                        { val: '1', txt: '주간' },
                        { val: '2', txt: '야간' },
                        { val: '3', txt: '주야' },
                      ]}
                      name={''}
                    />
                  </FormField>
                  <FormField label='검사소요'>
                    <FormInput />
                  </FormField>
                </FormRow>
                <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                  <FormField label='검사요일'>
                    <FormCheckboxGroups
                      inputData={[
                        { val: '1', txt: '월' },
                        { val: '2', txt: '화' },
                        { val: '3', txt: '수' },
                        { val: '4', txt: '목' },
                        { val: '5', txt: '금' },
                        { val: '6', txt: '토' },
                        { val: '7', txt: '일' },
                      ]}
                    />
                  </FormField>
                  <FormField label='비고'>
                    <FormTextarea rows={3} />
                  </FormField>
                </FormRow>
              </Form>
            </div>
            <div className='flex flex-col items-center justify-center gap-[8px]'>
              <Button severity='info' outlined>
                <IconChevronDoubleLeft />
                추가
              </Button>
              <Button severity='info' outlined>
                삭제
                <IconChevronDoubleRight />
              </Button>
            </div>
            <div className='space-y-4'>
              <Form>
                <FormRow dlClass='grid-cols-[25%_75%]' rowType='custom'>
                  <FormField label='검사분류'>
                    <FormSelect />
                    <FormSelect />
                  </FormField>
                </FormRow>
              </Form>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={tempDtData}
                columns={dtColumns2}
                emptyMessage={customEmptyMessage()}
                scrollHeight='660px'
                title='미지정 검사종목'
                isHideTotal
              />
              {/* ApiDataTable e */}
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
