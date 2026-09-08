// ID - RECP_DELETE_LIST
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { usePatientDeleteList } from '@hooks/tst/patient/usePatientDeleteList'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const {
    pageTitle,
    values,
    searchParam,
    handleChange,
    submitForm,
    handleInitialize,
    dtColumns,
    patientService,
  } = usePatientDeleteList()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname, pageHistoryUpdate, pageTitle])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent className='[zoom:0.92]' type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='의뢰일자'>
                <FormDate
                  name='startTstReqDt'
                  onChange={handleChange}
                  value={
                    values.startTstReqDt ? new Date(values.startTstReqDt) : null
                  }
                />
                ~
                <FormDate
                  name='endTstReqDt'
                  onChange={handleChange}
                  value={
                    values.endTstReqDt ? new Date(values.endTstReqDt) : null
                  }
                />
              </FormField>
              <FormField label='삭제일자'>
                <FormDate
                  name='startWorkDt'
                  onChange={handleChange}
                  value={
                    values.startWorkDt ? new Date(values.startWorkDt) : null
                  }
                />
                ~
                <FormDate
                  name='endWorkDt'
                  onChange={handleChange}
                  value={values.endWorkDt ? new Date(values.endWorkDt) : null}
                />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='의뢰번호'>
                <FormInput
                  className='max-w-[200px]'
                  name='startTstReqNo'
                  onChange={handleChange}
                  type='number'
                  value={values.startTstReqNo?.toString() || ''}
                />
                ~
                <FormInput
                  className='max-w-[200px]'
                  name='endTstReqNo'
                  onChange={handleChange}
                  type='number'
                  value={values.endTstReqNo?.toString() || ''}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            initialize={handleInitialize}
            submitForm={submitForm}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            api={patientService.getPatientHstList}
            columns={dtColumns}
            isPaginator
            params={searchParam}
            rows={15}
            title='수진자 삭제 리스트'
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
