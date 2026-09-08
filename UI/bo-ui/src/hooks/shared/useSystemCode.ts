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
  const {
    getSystemCodes,
    systemCodes,
    getSystemCodeName,
    makeCodeOptions,
    loadedSystemCds,
    loadingSystemCds,
  } = useSystemCodeStore()

  // upCds 배열을 문자열로 변환하여 안정적인 의존성 만들기
  const upCdsKey = useMemo(() => upCds.join(','), [upCds.join(',')])

  useEffect(() => {
    if (upCds.length > 0) {
      getSystemCodes(upCds)
    }
  }, [upCdsKey])

  const useCodeOptions = (cateCd: string) => makeCodeOptions(cateCd)

  // etc2 값이 'DEFAULT'인 코드의 값을 반환
  const getDefaultValue = (cateCd: string): string => {
    const codes = systemCodes[cateCd] || []
    const defaultCode = codes.find(code => code.etc2 === 'DEFAULT')
    return defaultCode?.cd || ''
  }

  // 로딩 상태 계산
  const isLoading = useMemo(() => {
    // 요청한 코드 중 하나라도 로딩 중이면 true
    return upCds.some(cd => loadingSystemCds.includes(cd))
  }, [upCdsKey, loadingSystemCds])

  const isLoaded = useMemo(() => {
    return upCds.every(cd => loadedSystemCds.includes(cd))
  }, [upCdsKey, loadedSystemCds])

  const loadedCodes = useMemo(() => {
    return upCds.filter(cd => loadedSystemCds.includes(cd))
  }, [upCdsKey, loadedSystemCds])

  return {
    systemCodes,
    getSystemCodeName,
    useCodeOptions,
    getDefaultValue,
    isLoading,
    isLoaded,
    loadedCodes,
  }
}
