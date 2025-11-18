// ID - COMM_AUTH_ROLE
import { customEmptyMessage } from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  FormCheckboxGroups,
  PageContent,
  PageTitle,
} from '@components/index'
import { tempDtData } from '@pages/temp/temp.constants'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'


function Page() {
  const pageTitle = '역할별 권한 설정'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: '역할',
      field: 'columns01',
      style: { minWidth: '300px', width: '300px' },
      bodyStyle: { textAlign: 'left', paddingLeft: '10px' },
      bodyClassName: 'bg-layout-bg',
    },
    {
      header: '권한',
      field: 'columns02',
      bodyStyle: { textAlign: 'left', padding: '25px 0px' },
      body: (
        <FormCheckboxGroups
          inputData={[
            { txt: '시스템 권한', val: '1' },
            { txt: '거래처관리', val: '2' },
            { txt: '접수관리', val: '3' },
            { txt: '매출관리', val: '4' },
            { txt: '마감관리', val: '5' },
            { txt: '청구관리', val: '6' },
            { txt: '수금관리', val: '7' },
            { txt: '검사편람관리', val: '8' },
            { txt: '시검관리', val: '9' },
          ]}
          isFnAll
          isGrid
        />
      ),
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            apiData={tempDtData}
            columns={dtColumns}
            emptyMessage={customEmptyMessage()}
            title='관리자 역할별 권한 설정'
            topBtns={[{ key: 'save' }]}
            isHideTotal
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
