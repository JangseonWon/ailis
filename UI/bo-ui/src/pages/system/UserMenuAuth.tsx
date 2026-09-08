import {
  ApiDataTableSWR,
  Form,
  FormField,
  FormInput,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useUserMenuAuthManagement } from '@hooks/system/userMenuAuth/useUserMenuAuthManagement'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'
import { TwDivLine, TwPgContentInner } from '@/utils/tw-list-guide'

function Page() {
  const pageTitle = '사용자 메뉴 권한 조회'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const {
    values,
    handleChange,
    submitForm,
    handleReset,
    searchParam,
    userMenuAuthService,
    dtColumns,
  } = useUserMenuAuthManagement()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='사용자명'>
                <FormInput
                  name='userNm'
                  value={values.userNm || ''}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='메뉴명'>
                <FormInput
                  name='menuNm'
                  value={values.menuNm || ''}
                  onChange={handleChange}
                />
              </FormField>
            </FormRow>
          </Form>
          {/* SearchForm e */}
          <SearchFormBtns initialize={handleReset} submitForm={submitForm} />
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTableSWR s */}
          <ApiDataTableSWR
            api={userMenuAuthService.getUserMenuAuths}
            params={searchParam}
            dataKey='rowId'
            emptyMessage={customEmptyMessageThin()}
            isPaginator
            columns={dtColumns}
          />
          {/* ApiDataTableSWR e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
