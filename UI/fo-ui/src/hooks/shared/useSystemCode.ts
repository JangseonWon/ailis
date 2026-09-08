import useSystemCodeStore from '@/store/useSystemCodeStore'
import { useEffect, useMemo } from 'react'

/**
 * 시스템 코드를 자동으로 로드하는 커스텀 훅
 * @param cateCds 로드할 카테고리 코드 배열 (예: ['ED', 'DT'])
 *
 * @example
 * const { getSystemCodeName } = useSystemCode(['ED'])
 * getSystemCodeName('ED', 'ED_RE') // → '정규'
 *
 * @example
 * const { useCodeOptions } = useSystemCode(['ED'])
 * const edOptions = useCodeOptions('ED')
 * // [{ label: '정규', value: 'ED_RE' }, ...]
 */
export const useSystemCode = (cateCds: string[]) => {
  const { getSystemCodes, systemCodes, getSystemCodeName, makeCodeOptions } = useSystemCodeStore()

  const cateCdsKey = cateCds.join(',')

  useEffect(() => {
    if (cateCds.length > 0) {
      getSystemCodes(cateCds)
    }
    // cateCds는 배열이라 매 렌더마다 새 참조 → cateCdsKey(문자열)로 변경 감지
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [cateCdsKey, getSystemCodes])

  const useCodeOptions = (cateCd: string) =>
    // eslint-disable-next-line react-hooks/rules-of-hooks
    useMemo(() => makeCodeOptions(cateCd), [systemCodes[cateCd]])

  return {
    systemCodes,
    getSystemCodeName,
    useCodeOptions,
  }
}
