// React 컴포넌트 밖(axios 인터셉터 등)에서 SPA 네비게이션을 트리거하기 위한 전역 참조.
// App.tsx가 마운트 시 useNavigate() 결과를 등록해두면, 컴포넌트가 아닌 코드에서도 globalNavigate로 이동할 수 있다.
type GlobalNavigate = (to: string, options?: { replace?: boolean; state?: unknown }) => void

let navigateFn: GlobalNavigate | null = null

export const setGlobalNavigate = (fn: GlobalNavigate) => {
  navigateFn = fn
}

export const globalNavigate: GlobalNavigate = (to, options) => {
  navigateFn?.(to, options)
}
