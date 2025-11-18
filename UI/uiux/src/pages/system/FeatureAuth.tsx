// ID - COMM_AUTH_RSRC
import {
  cstmClmnRowIndex,
  customEmptyMessage,
} from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'


function Page() {
  const pageTitle = '기능별 권한 설정'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  const FeatureAuthDetailDlg = useDialog(DialogType.FeatureAuthDetailDlg)

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '리소스명',
      field: 'columns01',
      style: { width: '300px' },
    },
    {
      header: '유형',
      field: 'columns02',
      style: { width: '150px' },
    },
    {
      header: '경로',
      field: 'columns03',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '메서드',
      field: 'columns04',
      style: { width: '150px' },
    },
    {
      header: '권한',
      field: 'columns05',
      style: { width: '180px' },
    },
    {
      header: '계층',
      field: 'columns06',
      style: { width: '100px' },
    },
    {
      header: '등록자',
      field: 'columns07',
      style: { width: '100px' },
    },
    {
      header: '등록일시',
      field: 'columns08',
      style: { width: '150px' },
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
              <FormField label='검색어'>
                <FormSelect className='max-w-[130px]' />
                <FormInput />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            apiData={tempDtData}
            columns={dtColumns}
            emptyMessage={customEmptyMessage()}
            topBtns={[
              {
                key: 'add',
                action: () => {
                  FeatureAuthDetailDlg.openDialog({
                    dialogKind: 'create',
                  })
                },
              },
            ]}
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
