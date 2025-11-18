// ID - COMM_MENU
import {
  Form,
  FormBtns,
  FormField,
  FormRow,
  FormSelect,
  FormText,
  PageContent,
  PageSubTitle,
  PageTitle,
  TreeMenu,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import { TwPgContentInner } from '@utils/tw-list-guide'
import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '메뉴관리'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  const MenuDetailDlg = useDialog(DialogType.MenuDetailDlg)

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <div className='w-full gap-x-8 md:grid md:grid-cols-[300px_minmax(300px,1fr)]'>
            {/* treeArea s */}
            <div className='flex h-full flex-col space-y-4'>
              <div className='flex h-[28px] w-full items-end justify-between'>
                <div className='flex gap-4'>
                  <PageSubTitle>메뉴구조</PageSubTitle>
                </div>
                <FormSelect className='max-w-[120px]' />
              </div>
              <div className='flex-1 md:min-h-[700px]'>
                <TreeMenu />
              </div>
            </div>
            {/* treeArea e */}

            {/* FormArea s */}
            <div className='space-y-4'>
              <div className='flex h-[28px] w-full items-end justify-between'>
                <div className='flex gap-4'>
                  <PageSubTitle>메뉴 상세</PageSubTitle>
                </div>
                <FormBtns
                  btnsList={[
                    {
                      key: 'add',
                      txt: '상위메뉴 등록',
                      action: () => {
                        MenuDetailDlg.openDialog({ dialogKind: 'create' })
                      },
                    },
                    {
                      key: 'add',
                      txt: '하위메뉴 등록',
                      action: () => {
                        MenuDetailDlg.openDialog({ dialogKind: 'create' })
                      },
                    },
                    { key: 'del' },
                    { key: 'save' },
                  ]}
                />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                  <FormField label='메뉴번호'>
                    <FormText>200000001393 </FormText>
                  </FormField>
                  <FormField label='메뉴명'>
                    <FormText>코드</FormText>
                  </FormField>
                  <FormField label='리소스'>
                    <FormText>/ui/cide/codeinfo</FormText>
                  </FormField>
                  <FormField label='메뉴아이콘'>
                    <FormText>codeicon01.jpg</FormText>
                  </FormField>
                  <FormField label='사용권한'>
                    <FormText>코드관리권한</FormText>
                  </FormField>
                  <FormField label='메뉴설명'>
                    <FormText>코드 확인</FormText>
                  </FormField>
                </FormRow>
              </Form>
              {/* FormArea e */}
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
