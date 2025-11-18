// ID - CUST_TST_CD_MPG_LIST
import { customEmptyMessage } from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormField,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { Column, ColumnProps } from 'primereact/column'
import { ColumnGroup } from 'primereact/columngroup'
import { Row } from 'primereact/row'
import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'


function Page() {
  const pageTitle = '고객검사코드 맵핑'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  const TestCodeDetailDlg = useDialog(DialogType.TestCodeDetailDlg)
  const TestCodeUploadDlg = useDialog(DialogType.TestCodeUploadDlg)

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const headerGroup = (
    <ColumnGroup>
      <Row>
        <Column colSpan={5} header='고객' headerClassName='!py-[3px]' />
        <Column colSpan={2} header='지놈' headerClassName='!py-[3px]' />
        <Column
          field='columns08'
          header='등록일시'
          headerClassName='!py-[3px]'
          rowSpan={2}
        />
        <Column
          field='columns09'
          header='등록자'
          headerClassName='!py-[3px]'
          rowSpan={2}
        />
        <Column
          field='columns10'
          header='수정일시'
          headerClassName='!py-[3px]'
          rowSpan={2}
        />
        <Column
          field='columns11'
          header='수정자'
          headerClassName='!py-[3px]'
          rowSpan={2}
        />
      </Row>
      <Row>
        <Column
          field='columns01'
          header='고객코드'
          headerClassName='!py-[3px]'
        />
        <Column field='columns02' header='고객명' headerClassName='!py-[3px]' />
        <Column
          field='columns03'
          header='검사코드'
          headerClassName='!py-[3px]'
        />
        <Column
          field='columns04'
          header='부속코드'
          headerClassName='!py-[3px]'
        />
        <Column
          field='columns05'
          header='검사항목명'
          headerClassName='!py-[3px]'
        />
        <Column
          field='columns06'
          header='검사코드'
          headerClassName='!py-[3px]'
        />
        <Column
          field='columns07'
          header='검사항목명'
          headerClassName='!py-[3px]'
        />
      </Row>
    </ColumnGroup>
  )

  const dtColumns: ColumnProps[] = [
    {
      field: 'columns01',
      style: { width: '100px' },
    },
    {
      field: 'columns02',
      style: { width: '130px' },
    },
    {
      field: 'columns03',
      style: { width: '110px' },
    },
    {
      field: 'columns04',
      style: { width: '110px' },
    },
    {
      field: 'columns05',
      bodyStyle: { textAlign: 'left' },
    },
    {
      field: 'columns06',
      style: { width: '110px' },
    },
    {
      field: 'columns07',
      bodyStyle: { textAlign: 'left' },
    },
    {
      field: 'columns08',
      style: { width: '130px' },
    },
    {
      field: 'columns09',
      style: { width: '100px' },
    },
    {
      field: 'columns10',
      style: { width: '130px' },
    },
    {
      field: 'columns11',
      style: { width: '100px' },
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
              <FormField label='고객코드/명'>
                <FormAutoInput />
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
            headerColumnGroup={headerGroup}
            topBtns={[
              { key: 'add', action: () => TestCodeDetailDlg.openDialog() },
              {
                key: 'add',
                txt: '일괄등록',
                action: () => TestCodeUploadDlg.openDialog(),
              },
              { key: 'excel' },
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
