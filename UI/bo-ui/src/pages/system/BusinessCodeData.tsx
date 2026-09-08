// ID - COMM_BZ_DATA
import businessCodeService from '@/core/services/system/businessCode.service'
import { ApiDataTable, PageContent, PageTitle } from '@components/index'
import ApiDataTableSWR from '@components/shared/datatable/ApiDataTableSWR'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useBusinessCodeData } from '@hooks/system/businessCode/useBusinessCodeData'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useCallback, useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '업무기준 데이터관리'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const {
    selectedCate,
    handleCateSelect,
    handleCateLoaded,
    handleBzValLoaded,
    bzCateColumns,
    dtColumns,
    mergedSearchParam,
    topBtns,
    gridEmptyMessage,
  } = useBusinessCodeData()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname, pageTitle])

  const cateEmptyMessage = useCallback(() => customEmptyMessageThin(), [])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          <div className='w-full gap-x-8 md:grid md:grid-cols-[30%_1fr]'>
            <TwGridBox>
              <ApiDataTableSWR
                api={businessCodeService.getBusinessCodesPage}
                columns={bzCateColumns}
                dataKey='cateCd'
                params={{}}
                selection={selectedCate}
                onSelectionChange={handleCateSelect}
                onValueChange={handleCateLoaded}
                emptyMessage={cateEmptyMessage}
                selectionMode='single'
                scrollable
              />
            </TwGridBox>

            <TwGridBox>
              {!selectedCate ? (
                <div className='flex h-full items-center justify-center rounded-md border border-dashed border-gray-300 bg-gray-50 p-8'>
                  <p className='text-sm text-gray-600'>
                    왼쪽 목록에서 분류코드를 선택하세요.
                  </p>
                </div>
              ) : (
                <ApiDataTable
                  api={businessCodeService.getBzValList}
                  columns={dtColumns}
                  params={mergedSearchParam}
                  dataKey='bzValId'
                  title={selectedCate.cateNm ?? selectedCate.cateCd}
                  emptyMessage={gridEmptyMessage}
                  topBtns={topBtns}
                  buttonType='datatable'
                  onValueChange={handleBzValLoaded}
                  isPaginator
                  scrollable
                />
              )}
            </TwGridBox>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
