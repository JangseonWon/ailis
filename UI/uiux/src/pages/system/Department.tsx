// ID - COMM_DEPT
import {
  cstmClmnRowIndex,
  customEmptyMessage,
} from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormText,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
  TreeMenu,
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
  const pageTitle = '부서관리'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  const DepartmentDetailDlg = useDialog(DialogType.DepartmentDetailDlg)

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '40px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '사용자명',
      field: 'columns01',
      style: { width: '80px' },
    },
    {
      header: '직급',
      field: 'columns02',
      style: { width: '80px' },
    },
    {
      header: '사원번호',
      field: 'columns03',
      style: { width: '100px' },
    },
    {
      header: '부서명',
      field: 'columns04',
      style: { width: '100px' },
    },
    {
      header: '직책',
      field: 'columns05',
      style: { width: '80px' },
    },
    {
      header: '휴대폰 번호',
      field: 'columns06',
      style: { width: '110px' },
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
              <FormField label='검색어'>
                <div className='min-w-[130px]'>
                  <FormSelect />
                </div>
                <FormInput />
              </FormField>
              <FormField label='퇴사여부'>
                <FormSelect />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='w-full gap-x-8 md:grid md:grid-cols-[400px_minmax(300px,1fr)_600px]'>
            {/* treeArea s */}
            <div className='flex h-full flex-col space-y-4'>
              <div className='flex h-[28px] w-full items-end justify-between'>
                <div className='flex gap-4'>
                  <PageSubTitle>조직도</PageSubTitle>
                </div>
                <FormBtns
                  btnsList={[
                    {
                      key: 'add',
                      action: () => {
                        DepartmentDetailDlg.openDialog({
                          dialogKind: 'create',
                        })
                      },
                    },
                    { key: 'edit' },
                  ]}
                />
              </div>
              <div className='flex-1'>
                <TreeMenu />
              </div>
            </div>
            {/* treeArea e */}

            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns}
              emptyMessage={customEmptyMessage()}
              selectionMode='single'
              title='경영관리부분'
              isPaginator
              scrollable
            />
            {/* ApiDataTable e */}

            {/* formArea s */}
            <div className='space-y-4 md:mt-[38px]'>
              <Form>
                <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
                  <FormField label='사용자명'>
                    <FormText>김운영</FormText>
                  </FormField>
                  <FormField label='직원구분'>
                    <FormText>정직원</FormText>
                  </FormField>
                  <FormField label='부서명'>
                    <FormText>경영지원팀</FormText>
                  </FormField>
                  <FormField label='직책'>
                    <FormText>팀장</FormText>
                  </FormField>
                  <FormField label='사용자 아이디'>
                    <FormText>aabbcc</FormText>
                  </FormField>
                  <FormField label='이메일'>
                    <FormText>admin@gc.co.kr</FormText>
                  </FormField>
                  <FormField label='업무용 휴대폰'>
                    <FormText>010-1234-1234</FormText>
                  </FormField>
                  <FormField label='휴대폰 번호'>
                    <FormText>010-3456-7890</FormText>
                  </FormField>
                  <FormField label='사무실 전화번호'>
                    <FormText>02-1234-1234</FormText>
                  </FormField>
                  <FormField label='내선 번호'>
                    <FormText>1234</FormText>
                  </FormField>
                </FormRow>
              </Form>

              <Form>
                <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
                  <FormField label='사용 여부'>
                    <FormText>Y</FormText>
                  </FormField>
                  <FormField label='상태'>
                    <FormText>재직</FormText>
                  </FormField>
                  <FormField label='입사일'>
                    <FormText>2025.08.08</FormText>
                  </FormField>
                  <FormField label='퇴사일'>
                    <FormText>-</FormText>
                  </FormField>
                </FormRow>
              </Form>
            </div>
            {/* formArea e */}
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
