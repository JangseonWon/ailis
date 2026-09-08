const STORAGE_KEY = 'fo-notice-popup-dismissed'

const readDismissedIds = (): number[] => {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return []
    return JSON.parse(raw) as number[]
  } catch {
    return []
  }
}

/** 사용자가 "다시 보지 않기"로 닫은 공지인지 확인한다(로그인/비로그인 구분 없이 공지 ID 단위로 통합 관리). */
export const isNoticeDismissed = (notiId: number): boolean => readDismissedIds().includes(notiId)

/** 현재 노출 중인 공지 ID들을 "다시 보지 않기" 처리한다. 공지 자체가 노출기간 종료 등으로 팝업 대상에서
 * 빠지면 이 기록은 더 이상 의미가 없어지므로 별도로 만료시키지 않아도 된다. */
export const dismissNotices = (notiIds: number[]): void => {
  const merged = Array.from(new Set([...readDismissedIds(), ...notiIds]))
  localStorage.setItem(STORAGE_KEY, JSON.stringify(merged))
}
