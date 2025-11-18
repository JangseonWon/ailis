// ID - COMM_MENU
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormField,
  FormFileInput,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { tempDtData } from '@pages/temp/temp.constants'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '검사의뢰 서류'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: '중분류 코드',
      field: 'columns01',
    },
    {
      header: '순서',
      field: 'columns02',
    },
    {
      header: '이름',
      field: 'columns03',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '약어',
      field: 'columns04',
    },
    {
      header: '영문명',
      field: 'columns05',
    },
    {
      header: '영문약어',
      field: 'columns06',
    },
    {
      header: '사용여부',
      field: 'columns07',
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
              <FormField label='서류구분'>
                <FormSelect />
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
                  <FormField label='서류코드'>
                    <FormInput />
                  </FormField>
                </FormRow>
                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField label='한글명'>
                    <FormInput />
                  </FormField>
                  <FormField label='한글파일'>
                    <FormFileInput
                      onChange={function (
                        event: React.ChangeEvent<HTMLInputElement>
                      ): void {
                        throw new Error('Function not implemented.')
                      }}
                    />
                  </FormField>
                  <FormField label='영문명'>
                    <FormInput />
                  </FormField>
                  <FormField label='영문파일'>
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
            <div className='space-y-4'>
              <TabView>
                <TabPanel contentClassName='px-4' header='한글'>
                  <div className='h-[500px] bg-gray-100'>이미지영역</div>
                </TabPanel>
                <TabPanel contentClassName='px-4' header='영문'>
                  <div className='h-[500px] bg-gray-100'>이미지영역</div>
                </TabPanel>
              </TabView>
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
