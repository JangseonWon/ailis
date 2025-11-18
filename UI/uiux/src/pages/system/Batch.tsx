// ID - COMM_BATCH
import { customEmptyMessage } from '@components/datatable/customTemplate'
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
  const pageTitle = '배치작업관리'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  const BatchDetailDlg = useDialog(DialogType.BatchDetailDlg)

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '배치번호',
      field: 'columns01',
      style: { width: '80px' },
    },
    {
      header: '작업명',
      field: 'columns02',
    },
    {
      header: '작업설명',
      field: 'columns03',
    },
    {
      header: '업무구분',
      field: 'columns04',
      style: { width: '180px' },
    },
    {
      header: '사용여부',
      field: 'columns05',
      style: { width: '120px' },
    },
    {
      header: '중복실행여부',
      field: 'columns06',
      style: { width: '200px' },
    },
    {
      header: '담당자',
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
            <FormRow rowType='half'>
              <FormField label='작업종류'>
                <FormSelect />
              </FormField>
              <FormField label='사용여부'>
                <FormSelect />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='작업명'>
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
                  BatchDetailDlg.openDialog({
                    dialogKind: 'create',
                  })
                },
              },
              { key: 'edit' },
            ]}
            isPaginator
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
