// ID - COMM_BZ_STND
import businessCodeService from '@/core/services/system/businessCode.service'
import { ApiDataTable, PageContent, PageTitle } from '@components/index'
import DynamicSearchForm from '@components/system/DynamicSearchForm'
import { useBusinessCodeDetail } from '@hooks/system/businessCode/useBusinessCodeDetail'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useEffect } from 'react'
import { useLocation, useParams } from 'react-router-dom'

function Page() {
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const { businessCd } = useParams<{ businessCd?: string }>()

  // 모든 비즈니스 로직을 hook에서 가져옴
  const {
    selectedCode,
    isLoading,
    mergedSearchParam,
    dtColumns,
    topBtns,
    gridEmptyMessage,
    handleSearch,
    handleReset,
  } = useBusinessCodeDetail(businessCd)

  const pageTitle = selectedCode?.cateNm || '업무기준 데이터관리'

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname, pageTitle])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* 동적 검색 폼 */}
          <DynamicSearchForm
            confVal={selectedCode?.confVal}
            onSearch={handleSearch}
            onReset={handleReset}
          />
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* businessCd는 있지만 데이터를 찾지 못했을 때 */}
          {!isLoading && businessCd && !selectedCode && (
            <div
              style={{ textAlign: 'center', padding: '40px', color: '#f00' }}
            >
              해당 분류코드({businessCd})를 찾을 수 없습니다.
            </div>
          )}

          {/* 데이터가 있을 때 테이블 표시 */}
          {!isLoading && selectedCode && mergedSearchParam && (
            <ApiDataTable
              api={businessCodeService.getBzValList}
              columns={dtColumns}
              params={mergedSearchParam}
              dataKey='bzValId'
              emptyMessage={gridEmptyMessage}
              topBtns={topBtns}
              buttonType='datatable'
              isPaginator
              scrollable
            />
          )}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
