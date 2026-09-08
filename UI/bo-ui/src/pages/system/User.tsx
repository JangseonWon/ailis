// ID - COMM_USER
import { ApiDataTableSWR } from '@/components'
import { UserResponse } from '@/core/dto/system/user.dto'
import userService from '@/core/services/system/user.service'
import { useUserManagement } from '@/hooks/system/user/useUserManagement'
import {
  Form,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'
import { DataTableRowClickEvent } from 'primereact/datatable'

function Page() {
  const {
    pageTitle,
    searchParam,
    values,
    searchTypeOptions,
    dtColumns,
    topBtns,
    selectedUser,
    handleChange,
    handleSearchTypeChange,
    handleNavigateToDetail,
    handleInitializeSearch,
    submitForm,
    setSelectedUser,
  } = useUserManagement()

  const handleRowClick = (event: DataTableRowClickEvent) => {
    const user = event.data as UserResponse
    if (user && user.userId) {
      handleNavigateToDetail(user.userId)
    }
  }

  // Enter 키 입력을 처리하는 핸들러
  const handleKeyDown = (event: React.KeyboardEvent<HTMLInputElement>) => {
    if (event.key === 'Enter') {
      submitForm()
    }
  }

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow>
              <FormField label='검색어'>
                <div className='min-w-[130px]'>
                  <FormSelect
                    name='searchType'
                    options={searchTypeOptions}
                    value={searchTypeOptions.find(
                      option => option.name === values.searchType
                    )}
                    onChange={handleSearchTypeChange}
                  />
                </div>
                <FormInput
                  name='keyword'
                  placeholder='검색어를 입력하세요'
                  value={values.keyword}
                  onChange={handleChange}
                  onKeyDown={handleKeyDown}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            initialize={handleInitializeSearch}
            submitForm={submitForm}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTableSWR
            api={userService.getUserList}
            columns={dtColumns}
            dataKey='userId'
            emptyMessage={customEmptyMessageThin()}
            params={searchParam}
            selectionMode='single'
            selection={selectedUser}
            onSelectionChange={e => setSelectedUser(e.value)}
            onRowClick={handleRowClick}
            topBtns={topBtns}
            isPaginator
            scrollable
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
