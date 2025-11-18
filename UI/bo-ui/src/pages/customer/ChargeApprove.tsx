// ID - CUST_PRCE_APPR_LIST
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '고객수가 승인처리'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const ChargeApproveDetailDlg = useDialog(DialogType.ChargeApproveDetailDlg)
  const ChargeApproveDlg = useDialog(DialogType.ChargeApproveDlg)
  const ChargeApproveHistoryDlg = useDialog(DialogType.ChargeApproveHistoryDlg)

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '고객코드',
      field: 'columns01',
    },
    {
      header: '고객명',
      field: 'columns02',
    },
    {
      header: '영업소',
      field: 'columns03',
    },
    {
      header: '검사코드',
      field: 'columns04',
    },
    {
      header: '검사명',
      field: 'columns05',
    },
    {
      header: '시작일자',
      field: 'columns06',
    },
    {
      header: '종료일자',
      field: 'columns07',
    },
    {
      header: '통화코드',
      field: 'columns08',
    },
    {
      header: '공급가액',
      field: 'columns09',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '부가세',
      field: 'columns10',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '특별수가',
      field: 'columns11',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '승인상태',
      field: 'columns12',
    },
    {
      header: '승인자',
      field: 'columns13',
    },
    {
      header: '등록일자',
      field: 'columns14',
    },
    {
      header: '등록자',
      field: 'columns15',
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='quarter'>
              <FormField label='영업소'>
                <FormSelect />
              </FormField>
              <FormField label='고객코드/명'>
                <FormAutoInput />
              </FormField>
              <FormField label='검사코드'>
                <FormAutoInput />
              </FormField>
              <FormField label='승인상태'>
                <FormSelect />
              </FormField>
            </FormRow>
            <FormRow
              dlClass='grid grid-cols-[10%_40%_10%_15%_10%_15%]'
              rowType='custom'
            >
              <FormField label='일자'>
                <FormDate />
                ~
                <FormDate />
                <FormRadioGroups
                  inputData={[
                    { val: '1', txt: '시작일' },
                    { val: '2', txt: '종료일' },
                  ]}
                  name={''}
                />
              </FormField>
              <FormField label='담당사원'>
                <FormAutoInput />
              </FormField>
              <FormField label='조회기준'>
                <FormRadioGroups
                  inputData={[
                    { val: '1', txt: '이력제외' },
                    { val: '2', txt: '이력포함' },
                  ]}
                  name={''}
                />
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
            selectionMode='single'
            topBtns={[
              {
                key: 'add',
                txt: '승인',
                action: () => ChargeApproveDlg.openDialog(),
              },
              {
                key: 'add',
                txt: '승인이력',
                action: () => ChargeApproveHistoryDlg.openDialog(),
              },
              { key: 'add', action: () => ChargeApproveDetailDlg.openDialog() },
              { key: 'del' },
              {
                key: 'edit',
                action: () => ChargeApproveDetailDlg.openDialog(),
              },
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
