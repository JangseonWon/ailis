import { ApiDataTableSWR } from '@/components'
import {
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useTstAmendManagement } from '@hooks/tst/useTstAmendManagement'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'

function Page() {
  const {
    pageTitle,
    dtColumns,
    values,
    searchParam,
    handleChange,
    handleReset,
    submitForm,
    selectedRow,
    setSelectedRow,
    handleRowClick,
    tstAmendService,
    STATUS_OPTIONS,
  } = useTstAmendManagement()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent className='[zoom:0.92]' type='list'>
        <TwPgContentInner>
          <Form>
            <FormRow rowType='half'>
              <FormField label='등록일'>
                <FormDate
                  name='startDt'
                  onChange={e =>
                    handleChange({
                      target: { name: 'startDt', value: e.value },
                    })
                  }
                  value={values.startDt ? new Date(values.startDt) : null}
                />
                ~
                <FormDate
                  name='endDt'
                  onChange={e =>
                    handleChange({
                      target: { name: 'endDt', value: e.value },
                    })
                  }
                  value={values.endDt ? new Date(values.endDt) : null}
                />
              </FormField>
              <FormField label='상태'>
                <FormSelect
                  name='amendStatCd'
                  onChange={e =>
                    handleChange({
                      target: { name: 'amendStatCd', value: e.value },
                    })
                  }
                  optionLabel='label'
                  optionValue='value'
                  options={STATUS_OPTIONS}
                  value={values.amendStatCd ?? ''}
                />
              </FormField>
            </FormRow>
            <FormRow rowType='half'>
              <FormField label='거래처코드'>
                <FormInput
                  name='custCd'
                  onChange={handleChange}
                  value={values.custCd ?? ''}
                />
              </FormField>
              <FormField label='의뢰번호'>
                <FormInput
                  name='tstReqDtNo'
                  onChange={handleChange}
                  value={values.tstReqDtNo ?? ''}
                />
              </FormField>
            </FormRow>
          </Form>
          <SearchFormBtns initialize={handleReset} submitForm={submitForm} />
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <ApiDataTableSWR
            api={tstAmendService.getList}
            columns={dtColumns}
            dataKey='amendId'
            emptyMessage={customEmptyMessageThin()}
            isPaginator
            onRowClick={handleRowClick}
            onSelectionChange={e => setSelectedRow(e.value)}
            params={searchParam}
            selection={selectedRow}
            selectionMode='single'
          />
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
