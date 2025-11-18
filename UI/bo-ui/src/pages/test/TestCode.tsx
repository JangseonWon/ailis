// ID -
import {
  ApiDataTable,
  FormBtns,
  FormRadioGroups,
  PageContent,
  PageSubTitle,
  PageTitle,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { tempDtData } from '@pages/temp/temp.constants'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '검사코드 분류'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: '대분류 코드',
      field: 'columns01',
    },
    {
      header: '대분류 명',
      field: 'columns02',
      bodyStyle: { textAlign: 'left' },
    },
  ]

  const dtColumns2: ColumnProps[] = [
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
      <PageContent>
        <TwPgContentInner>
          <div className='grid grid-cols-[40%_1fr] gap-8'>
            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns}
              emptyMessage={customEmptyMessage()}
              title='검사 대분류'
              isHideTotal
            />
            {/* ApiDataTable e */}
            <div className='space-y-4'>
              <div className='flex h-[28px] w-full items-end justify-between'>
                <div className='flex gap-4'>
                  <PageSubTitle>검사 중분류</PageSubTitle>
                </div>
                <div className='flex items-center gap-4'>
                  <FormRadioGroups
                    inputData={[
                      { val: '1', txt: '전체' },
                      { val: '2', txt: '사용중' },
                      { val: '3', txt: '미사용' },
                    ]}
                    name={''}
                  />
                  <FormBtns
                    btnsList={[
                      { key: 'add', txt: '+ 행 추가' },
                      { key: 'del', txt: '- 행 삭제' },
                      { key: 'save' },
                    ]}
                  />
                </div>
              </div>

              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={tempDtData}
                columns={dtColumns2}
                emptyMessage={customEmptyMessage()}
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
