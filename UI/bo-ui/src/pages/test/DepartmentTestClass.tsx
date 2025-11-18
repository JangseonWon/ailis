// ID -
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormCheckboxGroups,
  FormDlgSearch,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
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
  const pageTitle = '부서 검사종목 분류'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: '분류코드',
      field: 'columns01',
    },
    {
      header: '순서',
      field: 'columns02',
    },
    {
      header: '분류명',
      field: 'columns03',
    },
    {
      header: '중복허용',
      field: 'columns04',
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      header: '분류항목',
      field: 'columns01',
    },
    {
      header: '순서',
      field: 'columns02',
    },
    {
      header: '항목명',
      field: 'columns03',
    },
    {
      header: '종목수',
      field: 'columns04',
    },
  ]

  const dtColumns3: ColumnProps[] = [
    {
      header: '검사코드',
      field: 'columns01',
    },
    {
      header: '검사명',
      field: 'columns02',
    },
  ]

  const dtColumns4: ColumnProps[] = [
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
          <div className='grid grid-cols-[25%_25%_1fr] gap-8'>
            <div className='space-y-4'>
              <Form>
                <FormRow dlClass='grid-cols-[25%_75%]' rowType='custom'>
                  <FormField label='검사부서'>
                    <FormDlgSearch
                      dialogType={DialogType.DepartmentSearchDlg}
                    />
                  </FormField>
                </FormRow>
              </Form>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={tempDtData}
                columns={dtColumns}
                emptyMessage={customEmptyMessage()}
                scrollHeight='440px'
                title='부서 분류그룹'
                isHideTotal
              />
              {/* ApiDataTable e */}
              <div className='flex justify-end'>
                <FormBtns
                  btnsList={[{ key: 'add' }, { key: 'del' }, { key: 'save' }]}
                />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[25%_75%]' rowType='custom'>
                  <FormField label='분류그룹'>
                    <FormInput className='max-w-[100px]' />
                    <FormInput />
                  </FormField>
                  <FormField label='정렬순서'>
                    <FormInput />
                    <FormCheckboxGroups
                      inputData={[{ val: '1', txt: '중복항목 허용' }]}
                    />
                  </FormField>
                </FormRow>
              </Form>
            </div>

            <div className='space-y-4'>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={tempDtData}
                columns={dtColumns2}
                emptyMessage={customEmptyMessage()}
                scrollHeight='440px'
                title='부서 분류그룹 항목'
                isHideTotal
              />
              {/* ApiDataTable e */}
              <div className='flex justify-end'>
                <FormBtns
                  btnsList={[{ key: 'add' }, { key: 'del' }, { key: 'save' }]}
                />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[25%_75%]' rowType='custom'>
                  <FormField label='분류항목'>
                    <FormInput className='max-w-[100px]' />
                    <FormInput />
                  </FormField>
                  <FormField label='정렬순서'>
                    <FormInput />
                  </FormField>
                </FormRow>
              </Form>
            </div>

            <div className='grid grid-cols-[1fr_72px_1fr] gap-4'>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={tempDtData}
                columns={dtColumns3}
                emptyMessage={customEmptyMessage()}
                scrollHeight='660px'
                title='분류항목 검사종목'
                isHideTotal
              />
              {/* ApiDataTable e */}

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
                  columns={dtColumns4}
                  emptyMessage={customEmptyMessage()}
                  scrollHeight='660px'
                  title='부서 검사종목'
                  isHideTotal
                />
                {/* ApiDataTable e */}
              </div>
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
