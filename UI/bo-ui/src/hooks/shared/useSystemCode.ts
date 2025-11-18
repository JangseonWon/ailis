import useSystemCodeStore from '@store/useSystemCodeStore'
import { useEffect, useMemo } from 'react'

/**
 * 시스템 코드를 자동으로 로드하는 커스텀 훅
 * @param upCds 로드할 상위 코드 배열 (예: ['DT', 'OP', 'JP'])
 * @returns systemCodes, getSystemCodeName, useCodeOptions
 *
 * @example
 * // 코드명 조회
 * const { getSystemCodeName } = useSystemCode(['DT', 'OP', 'JP', 'ED', 'ES'])
 * const deptTypeName = getSystemCodeName('DT', 'D001')
 *
 * @example
 * // Dropdown 옵션 생성 (권장 방식)
 * const { useCodeOptions } = useSystemCode(['DT', 'OP', 'JP'])
 * const deptTypeOptions = useCodeOptions('DT')
 * const positionOptions = useCodeOptions('OP')
 * // [{ label: '과장', value: 'P001' }, { label: '부장', value: 'P002' }, ...]
 *
 * @example
 * // 시스템 코드 데이터 직접 사용
 * const { systemCodes } = useSystemCode(['OP', 'JP'])
 * const positions = systemCodes['OP'] || []
 */
export const useSystemCode = (upCds: string[]) => {
  const { getSystemCodes, systemCodes, getSystemCodeName, makeCodeOptions } =
    useSystemCodeStore()

  useEffect(() => {
    if (upCds.length > 0) {
      getSystemCodes(upCds)
    }
  }, [getSystemCodes, upCds])

  // 메모이제이션된 옵션 생성 함수
  const useCodeOptions = (cateCd: string) => {
    return useMemo(() => makeCodeOptions(cateCd), [systemCodes[cateCd]])
  }

  return { systemCodes, getSystemCodeName, useCodeOptions }
}
