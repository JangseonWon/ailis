import { useAuthStore } from '@/store/useAuthStore'
import { useGlobalStore } from '@/store/useGlobalStore'
import { DialogType } from '@/core/enums/common.enums'
import { globalNavigate } from '@/utils/navigationRef'
import i18n from '@/i18n'

// 로그인 세션이 더 이상 유효하지 않을 때(토큰 손상/만료 등) 공통으로 처리:
// 로그인 상태 초기화 + 안내 알림 + 로그인 화면 이동. axios 인터셉터처럼 컴포넌트가 아닌
// 곳에서도 호출되므로 useDialog() 훅 대신 useGlobalStore를 직접 사용한다.
export const handleSessionExpired = () => {
  sessionStorage.removeItem('timeLeftToken')
  useAuthStore.getState().clearUser()
  useGlobalStore.getState().toggleDialog({
    dialogType: DialogType.CustomDlg,
    data: {
      header: i18n.t('sessionExpiredHeader', { ns: 'component/LoginExtension' }),
      content: i18n.t('sessionExpiredMsg', { ns: 'component/LoginExtension' }),
    },
  })
  if (window.location.pathname !== '/') {
    globalNavigate('/', { replace: true })
  }
}
