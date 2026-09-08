// ID - COMM_SYSCODE
import { ApiDataTable } from '@/components'
import cateCodeService from '@/core/services/system/cateCode.service'
import systemCodeService from '@/core/services/system/systemCode.service'
import {
  Form,
  FormBtn,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import ApiDataTableSWR from '@components/shared/datatable/ApiDataTableSWR'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useCodeManagements } from '@hooks/system/code/useCodeManagements'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useEffect, useMemo } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const {
    values,
    searchParam,
    cateColumns,
    systemColumns,
    useYnOptions,
    selectedCate,
    selectedSystem,
    systemCodeParams,
    handleChange,
    handleSearchDeptChange,
    handleSearchYnTypeChange,
    handleInitializeSearch,
    handleCateSelect,
    handleCateLoaded,
    handleSystemRowSelect,
    submitForm,
    refreshCateCodeTable,
    refreshSystemCodeTable,
    handleModifyAction,
  } = useCodeManagements()

  const pageTitle = '시스템코드관리'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const CodeDetailDlg = useDialog(DialogType.CodeDetailDlg)

  const categoryCodeTopBtns: DataTableTopBtn[] = useMemo(
    () => [
      { key: 'add', txt: '+ 행 추가', authorities: ['AU_SMM'] },
      { key: 'save', action: handleModifyAction, authorities: ['AU_SMM'] },
    ],
    [handleModifyAction]
  )

  const systemCodeTopBtns: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        action: () => {
          CodeDetailDlg.openDialog({
            dialogKind: 'create',
            data: {
              cateCd: selectedCate?.cateCd,
              refreshSystemCodeTable,
            },
          })
        },
        authorities: ['AU_SMM'],
      },
      {
        key: 'edit',
        action: () => {
          CodeDetailDlg.openDialog({
            dialogKind: 'modify',
            data: { ...selectedSystem[0], refreshSystemCodeTable },
          })
        },
        authorities: ['AU_SMM'],
      },
    ],
    [selectedSystem, refreshSystemCodeTable]
  )

  const { useCodeOptions } = useSystemCode(['BD'])

  const bizTypeOptions = useCodeOptions('BD')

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
              <FormField label='업무구분'>
                <FormSelect
                  name='bizType'
                  value={values.bizType}
                  onChange={e => handleSearchDeptChange(e)}
                  options={bizTypeOptions}
                  optionLabel='label'
                  optionValue='value'
                />
                {/*<FormInput />*/}
              </FormField>
              <FormField label='사용여부'>
                <FormSelect
                  name='useYN'
                  value={values.useYn}
                  options={useYnOptions}
                  onChange={e => handleSearchYnTypeChange(e)}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='검색어'>
                <FormInput
                  name='cateNm'
                  value={values.cateNm}
                  onChange={handleChange}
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
          <div className='w-full gap-x-8 md:grid md:grid-cols-[400px_minmax(300px,1fr)]'>
            {/* ApiDataTable s */}
            <ApiDataTableSWR
              api={cateCodeService.getCateCodesPage}
              columns={cateColumns}
              dataKey='uniqueKey'
              params={searchParam}
              selection={selectedCate}
              onSelectionChange={handleCateSelect}
              onValueChange={handleCateLoaded}
              emptyMessage={customEmptyMessageThin()}
              selectionMode='single'
              title='분류코드'
              topBtns={categoryCodeTopBtns}
              buttonType={'datatable'}
              onRefreshReady={refreshCateCodeTable}
              isPaginator
              scrollable
            />
            {/* ApiDataTable e */}

            {/* ApiDataTable s */}
            <ApiDataTable
              api={systemCodeService.getSystemCodePage}
              columns={systemColumns}
              dataKey='cd'
              selection={selectedSystem}
              params={systemCodeParams}
              emptyMessage={customEmptyMessageThin()}
              selectionMode='single'
              onSelectionChange={handleSystemRowSelect}
              title='시스템코드'
              topBtns={systemCodeTopBtns}
              isHideTotal
              isPaginator
              scrollable
            />
            {/* ApiDataTable e */}
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
