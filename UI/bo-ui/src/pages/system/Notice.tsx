// ID - COMM_NOTI
import {
  ApiDataTableSWR,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormSelectBtns,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useNoticeManagement } from '@hooks/system/notice/useNoticeManagement'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '공지사항관리'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const {
    formik,
    values,
    handleChange,
    submitForm,
    handleReset,
    searchParam,
    noticeService,
    selectedNotice,
    setSelectedNotice,
    handleAddNotice,
    dtColumns,
    noticeTypeOptions,
    dateRange,
    handleDateRangeChange,
  } = useNoticeManagement()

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
              <FormField label='공지유형'>
                <FormSelect
                  name='notiTypeCd'
                  value={values.notiTypeCd}
                  onChange={handleChange}
                  options={noticeTypeOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
              <FormField label='등록일자'>
                <FormSelectBtns
                  value={dateRange}
                  options={['1주일', '2주일']}
                  onChange={handleDateRangeChange}
                />
                <FormDate
                  name='startDate'
                  value={values.startDate ? dayjs(values.startDate).toDate() : null}
                  onChange={e =>
                    formik.setFieldValue(
                      'startDate',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : undefined
                    )
                  }
                />
                ~
                <FormDate
                  name='endDate'
                  value={values.endDate ? dayjs(values.endDate).toDate() : null}
                  onChange={e =>
                    formik.setFieldValue(
                      'endDate',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : undefined
                    )
                  }
                />
              </FormField>
              <FormField label='등록자'>
                <FormInput
                  name='creator'
                  value={values.creator || ''}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='제목'>
                <FormInput
                  name='notiTitle'
                  value={values.notiTitle || ''}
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
            api={noticeService.getNotices}
            params={searchParam}
            dataKey='notiId'
            selection={selectedNotice}
            onSelectionChange={e => setSelectedNotice(e.value)}
            // onRowClick={handleRowClick}
            emptyMessage={customEmptyMessageThin()}
            topBtns={[{ key: 'add', action: handleAddNotice, authorities: ['AU_CTM'] }]}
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
