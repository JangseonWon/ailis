import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

/**
 * 페이지 공통 관리 훅
 * 모든 페이지에서 반복되는 페이지 히스토리 업데이트 로직을 처리
 *
 * @param pageTitle - 페이지 제목
 * @returns pageTitle과 pathname을 포함한 객체
 */
export const usePageManagement = (pageTitle: string) => {
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    console.log('usePageManagement', pageTitle, pathname)
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname, pageTitle])

  return {
    pageTitle,
    pathname,
  }
}
