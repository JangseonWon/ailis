// ID -
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormField,
  FormFileInput,
  FormInput,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { tempDtData } from '@pages/temp/temp.constants'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '검체용기'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: '코드',
      field: 'columns01',
    },
    {
      header: '용기명',
      field: 'columns02',
    },
    {
      header: '용기명(영문)',
      field: 'columns03',
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow>
              <FormField label='용기명'>
                <FormInput />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[60%_1fr] gap-8'>
            <div className='space-y-4'>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={tempDtData}
                columns={dtColumns}
                emptyMessage={customEmptyMessage()}
                scrollHeight='440px'
                topBtns={[{ key: 'add' }, { key: 'del' }]}
                isHideTotal
              />
              {/* ApiDataTable e */}
              <div className='flex justify-end'>
                <FormBtns btnsList={[{ key: 'save' }]} />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                  <FormField label='용기코드'>
                    <FormInput />
                  </FormField>
                  <FormField label='한글명'>
                    <FormInput />
                  </FormField>
                  <FormField label='영문명'>
                    <FormInput />
                  </FormField>
                  <FormField label='용기 이미지'>
                    <FormFileInput
                      onChange={function (
                        event: React.ChangeEvent<HTMLInputElement>
                      ): void {
                        throw new Error('Function not implemented.')
                      }}
                    />
                  </FormField>
                </FormRow>
              </Form>
            </div>
            <div className='space-y-4 p-4'>
              <div className='h-[500px] bg-gray-100'>이미지영역</div>
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
