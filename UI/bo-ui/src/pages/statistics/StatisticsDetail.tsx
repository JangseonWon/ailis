import dashboardService from '@/core/services/dashboard/dashboard.service';
import { PageContent, PageTitle } from '@components/index';
import useApi from '@hooks/shared/api/useApi';
import { useMenuStore } from '@store/useMenuStore';
import { embedDashboard } from '@superset-ui/embedded-sdk';
import { TwPgContentInner } from '@utils/tw-list-guide';
import React, { useEffect, useRef } from 'react';
import { useParams } from 'react-router-dom';


function Page() {
  const { menuItems, findSelectedItem } = useMenuStore()
  const { dashboardId } = useParams()
  const selectedItem = findSelectedItem(menuItems)
  const containerRef = useRef<HTMLDivElement>(null)

  const { callApi: getGuestToken } = useApi({
    api: dashboardService.getGuestToken,
  })

  // superset url
  const supersetUrl =
    import.meta.env.VITE_SUPERSET_URL || 'https://superset-aris.gcgenome.com'

  useEffect(() => {
    const embed = async () => {
      if (containerRef.current && dashboardId) {
        await embedDashboard({
          id: dashboardId, // Superset에서 복사한 Dashboard UUID
          supersetDomain: supersetUrl,
          mountPoint: containerRef.current,
          fetchGuestToken: async () => {
            // 우리 백엔드 API 호출하여 Guest Token 가져오기
            const response = await getGuestToken(dashboardId)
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
  }, [dashboardId])

  return (
    <>
      <PageTitle pageTitle={selectedItem?.label} />
      <PageContent type='list'>
        <TwPgContentInner>
          <div ref={containerRef} className='iframe-wrap' />
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
