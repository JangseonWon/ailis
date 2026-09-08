import { PageContent, PageTitle } from '@components/index'
import AuthButton from '@components/shared/button/AuthButton'
import HolyYearCalendar from '@components/shared/calendar/HolyYearCalendar'
import ApiDataTableSWR from '@components/shared/datatable/ApiDataTableSWR'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import holyYearService from '@/core/services/system/holyYear.service'
import { useHolyYearManagement } from '@hooks/system/holyYear/useHolyYearManagement'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '공휴일관리'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const {
    searchParam,
    holyYears,
    selected,
    setSelected,
    columns,
    yearOptions,
    handleApplyYearChange,
    handleDeleteAction,
    onGridRefreshReady,
    handleCalendarSelectDate,
    handleCalendarSelectEvent,
    isImporting,
    handleImportHolidays,
  } = useHolyYearManagement()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          <div className='grid grid-cols-[70%_1fr] gap-8'>
            <TwGridBox>
              <HolyYearCalendar
                applyYear={searchParam.applyYear ?? ''}
                holyYears={holyYears}
                toolbarExtra={
                  <AuthButton
                    authorities={['AU_CTM']}
                    icon={
                      <i className='pi pi-cloud-download text-green-500' />
                    }
                    label='공휴일 가져오기'
                    loading={isImporting}
                    severity='danger'
                    outlined
                    onClick={handleImportHolidays}
                  />
                }
                yearOptions={yearOptions}
                onApplyYearChange={handleApplyYearChange}
                onSelectDate={handleCalendarSelectDate}
                onSelectHoliday={handleCalendarSelectEvent}
              />
            </TwGridBox>

            <TwGridBox>
              <ApiDataTableSWR
                api={holyYearService.getHolyYearPage}
                params={searchParam}
                columns={columns}
                dataKey='holyId'
                title='공휴일 목록'
                selection={selected}
                onSelectionChange={e => setSelected(e.value)}
                selectionMode='multiple'
                emptyMessage={customEmptyMessageThin()}
                topBtns={[
                  {
                    key: 'del',
                    action: () => handleDeleteAction(),
                    authorities: ['AU_CTM'],
                  },
                ]}
                onRefreshReady={onGridRefreshReady}
                isPaginator
                scrollable
              />
            </TwGridBox>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
