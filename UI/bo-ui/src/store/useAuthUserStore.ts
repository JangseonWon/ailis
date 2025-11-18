import { AdminInfoDto } from '@/core/dto/shared/auth.dto'
import { create } from 'zustand'

export const useAuthUserStore = create<{
  authEmployee: AdminInfoDto | undefined
  hasSalesOfficeAuth: () => boolean
  hasSalesTeamAuth: () => boolean
  hasSalesMngAuth: () => boolean
  hasMarketingAuth: () => boolean
  hasBusinessMngAuth: () => boolean
  hasTestTeamAuth: () => boolean
  hasPickupAuth: () => boolean
  hasDataProcessAuth: () => boolean
  setAuthEmployee: (authEmployee?: AdminInfoDto) => void
}>((set, get) => {
  // 헬퍼 함수: 요구되는 모든 권한을 가지고 있는지 체크
  const hasAllAuthorities = (requiredAuths: string[]): boolean => {
    const authorities = get()?.authEmployee?.authorities ?? []
    return requiredAuths.every(auth => authorities.includes(auth))
  }

  return {
    authEmployee: undefined,
    // 영업소 담당자: 기본권한 + 거래처관리 + 접수관리
    hasSalesOfficeAuth: () => hasAllAuthorities(['AU_BS', 'AU_CSM', 'AU_RM']),
    // 영업팀 담당자: 기본권한 + 거래처관리 + 접수관리 + 매출관리 + 청구관리 + 수금관리
    hasSalesTeamAuth: () =>
      hasAllAuthorities([
        'AU_BS',
        'AU_CSM',
        'AU_RM',
        'AU_SM',
        'AU_CHM',
        'AU_CMM',
      ]),
    // 영업관리 담당자: 기본권한 + 거래처관리 + 접수관리 + 매출관리 + 마감관리 + 청구관리 + 수금관리 + 시검관리
    hasSalesMngAuth: () =>
      hasAllAuthorities([
        'AU_BS',
        'AU_CSM',
        'AU_RM',
        'AU_SM',
        'AU_DM',
        'AU_CHM',
        'AU_CMM',
        'AU_TTM',
      ]),
    // 마케팅 담당자: 기본권한 + 거래처관리 + 매출관리
    hasMarketingAuth: () => hasAllAuthorities(['AU_BS', 'AU_CSM', 'AU_SM']),
    // 경영관리 담당자: 기본권한 + 거래처관리 + 매출관리 + 마감관리 + 청구관리
    hasBusinessMngAuth: () =>
      hasAllAuthorities(['AU_BS', 'AU_CSM', 'AU_SM', 'AU_DM', 'AU_CHM']),
    // 검사팀 담당자: 기본권한 + 거래처관리 + 접수관리
    hasTestTeamAuth: () => hasAllAuthorities(['AU_BS', 'AU_CSM', 'AU_RM']),
    // 수거 담당자: 기본권한만
    hasPickupAuth: () => hasAllAuthorities(['AU_BS']),
    // 전산(시스템) 담당자: 모든 권한
    hasDataProcessAuth: () =>
      hasAllAuthorities([
        'AU_BS',
        'AU_SY',
        'AU_CSM',
        'AU_RM',
        'AU_SM',
        'AU_DM',
        'AU_CHM',
        'AU_CMM',
        'AU_GM',
        'AU_TTM',
      ]),
    setAuthEmployee: (authEmployee?: AdminInfoDto) =>
      set(() => ({ authEmployee })),
  }
})
