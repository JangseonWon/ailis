import React from 'react'

interface Props {
  pageTitle: React.ReactNode
  hasUnderline?: boolean
  className?: string
}

/* 기존(bo-ui-service)의 TitleBox 컴포넌트 역할 */
/*
 * 제목 표시를 헤더(Header.tsx, 로고 옆)로 옮기면서 본문 행은 렌더링하지 않는다.
 * 제목 한 줄이 본문 한 행을 통째로 차지하는 것이 아까워서다.
 *
 * 컴포넌트를 삭제하지 않고 null 반환으로 두는 이유
 *   - 66개 페이지가 <PageTitle pageTitle={...}> 을 사용 중이라 일괄 제거는 diff 만 키운다
 *   - 헤더 제목의 원천은 각 페이지가 pageHistoryUpdate 로 등록하는 값이므로
 *     페이지 쪽 코드는 그대로 두어야 한다
 */
function PageTitle(_props: Props) {
  return null
}

export default PageTitle
