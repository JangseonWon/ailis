import dashboardService from '@/core/services/dashboard/dashboard.service';
import { PageContent, PageTitle } from '@components/index';
import useApi from '@hooks/shared/api/useApi';
import { useAuthUserStore } from '@store/useAuthUserStore';
import { embedDashboard } from '@superset-ui/embedded-sdk';
import { TwPgContentInner } from '@utils/tw-list-guide';
import React, { useEffect, useRef } from 'react';


function Page() {
  const pageTitle = '대시보드'
  const containerRef = useRef<HTMLDivElement>(null)
  const { callApi: getGuestToken } = useApi({
    api: dashboardService.getGuestToken,
  })
  const { authEmployee } = useAuthUserStore()

  // authEmployee의 authorities 중 AU_STS의 존재 여부 판단 => 2026.2.14 영업통계분석(AU_SSS)으로 권한코드 변
  const hasStatisticsAuth = authEmployee?.authorities?.includes('AU_SSS')

  // superset url
  const supersetUrl =
    import.meta.env.VITE_SUPERSET_URL || 'https://superset-aris.gcgenome.com'

  const supersetMainDashboardId = import.meta.env.VITE_SUPERSET_MAIN_DASHBOARD || ''

  useEffect(() => {
    if (!hasStatisticsAuth) {
      return
    }
    const embed = async () => {
      if (containerRef.current) {
        await embedDashboard({
          id: supersetMainDashboardId, // Superset에서 복사한 Dashboard UUID
          supersetDomain: supersetUrl,
          mountPoint: containerRef.current,
          fetchGuestToken: async () => {
            // 우리 백엔드 API 호출하여 Guest Token 가져오기
            const response = await getGuestToken(supersetMainDashboardId)
            return response.token
          },
          dashboardUiConfig: {
            hideTitle: true,
            filters: { visible: true, expanded: false },
          },
        })
      }
    }
    embed()
  }, [hasStatisticsAuth])

  return (
    <>
      {/*<PageTitle pageTitle={pageTitle} />*/}
      <PageContent type='list'>
        <TwPgContentInner>
          {hasStatisticsAuth && (
            <div ref={containerRef} className='iframe-wrap' />
          )}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
