import { AxiosError } from 'axios'

export interface dates {
  year: string
  month: string
  day: string
  weekday: string
  hours: string
  minutes: string
  seconds: string
}

export const makeSearchParam = (param: any): string => {
  if (!param || typeof param !== 'object') return ''

  const entries: { name: string; value: any }[] = []

  // searchParams에서 제외할 page, size
  const reservedKeys = ['page', 'size']
  const reserved: Record<string, any> = {}

  for (const key of Object.keys(param)) {
    const value = param[key]

    if (reservedKeys.includes(key)) {
      reserved[key] = value
      continue
    }

    if (Array.isArray(value)) {
      for (const v of value) {
        if (v !== undefined && v !== null && v !== '') {
          entries.push({ name: key, value: v })
        }
      }
    } else if (value !== undefined && value !== null && value !== '') {
      entries.push({ name: key, value })
    }
  }

  const searchParams = entries
    .map(
      ({ name, value }) =>
        `${encodeURIComponent(name)}=${encodeURIComponent(value)}`
    )
    .join(',')

  const reservedParams =
    reserved.page !== undefined && reserved.size !== undefined
      ? `&page=${encodeURIComponent(reserved.page)}&size=${encodeURIComponent(reserved.size)}`
      : reserved.page !== undefined
        ? `&page=${encodeURIComponent(reserved.page)}`
        : reserved.size !== undefined
          ? `&size=${encodeURIComponent(reserved.size)}`
          : ''

  return [searchParams, reservedParams].filter(Boolean).join('')
}

export const newWinOpen = (
  url: string,
  winFeatures?: { width?: any; height?: any }
) => {
  if (url) {
    const calcWinFeatures = `noopener, noreferrer, popup=true, width=${winFeatures?.width ? winFeatures?.width : window.innerWidth}, height=${winFeatures?.height ? winFeatures?.height : window.innerHeight} toolbar=no,scrollbars=no,status=no,menubar=no`
    window.open(url, 'NewWindow', calcWinFeatures)
  }
}

export function formatPrice(value: number): string {
  return new Intl.NumberFormat('ko-KR').format(value)
}

export function parseKrwAmount(value: unknown): number | null {
  if (value == null || value === '') return null
  const num = Number(String(value).replace(/,/g, ''))
  return isNaN(num) ? null : num
}

export function formatKrwAmount(value?: number | string | null): string {
  if (value === undefined || value === null || value === '') return ''
  const num =
    typeof value === 'string' ? parseFloat(value.replace(/,/g, '')) : value
  if (isNaN(num)) return ''
  return num.toLocaleString('ko-KR')
}

/**
 * RFC 9457 Problem Details 표준 인터페이스
 * @see https://www.rfc-editor.org/rfc/rfc9457.html
 */
export interface ProblemDetails {
  type?: string // 문제 유형을 식별하는 URI (예: "about:blank")
  title?: string // 문제 유형에 대한 짧은 요약
  status?: number // HTTP 상태 코드
  detail?: string // 특정 발생에 대한 상세 설명
  instance?: string // 문제가 발생한 특정 인스턴스 URI
  [key: string]: any // 추가 커스텀 필드
}

/**
 * Axios 에러로부터 사용자 친화적인 메시지를 추출합니다.
 * RFC 9457 Problem Details 표준을 우선 처리하고, 레거시 형식도 지원합니다.
 *
 * @param err - AxiosError 또는 일반 에러 객체
 * @returns 사용자에게 표시할 에러 메시지
 */
export const getMessages = (err: AxiosError | any): string => {
  const status = err?.response?.status
  const data = err?.response?.data

  // HTTP 401: 인증 실패 (표준 메시지)
  if (status === 401) {
    return '장시간 미사용으로 자동 로그아웃되었습니다.\n다시 로그인하시기 바랍니다.'
  }

  // HTTP 403: 권한 없음 (표준 메시지)
  if (status === 403) {
    return '사용 권한이 없습니다. 운영자에게 권한 확인 후 이용하시기 바랍니다.'
  }

  // RFC 9457 Problem Details 형식 체크
  // Content-Type이 "application/problem+json"이거나 type, title, detail 중 하나라도 있으면 RFC 9457로 간주
  const contentType = err?.response?.headers?.['content-type'] || ''
  const isProblemDetails =
    contentType.includes('application/problem+json') ||
    (data &&
      (data.type !== undefined ||
        data.title !== undefined ||
        data.detail !== undefined))

  if (isProblemDetails && typeof data === 'object') {
    const problem = data as ProblemDetails

    // RFC 9457 우선순위: fieldErrors > detail > title > (커스텀 필드)
    // TODO Formik의 Form Field와 연동되도록 개선 필요

    // 1. fieldErrors가 있으면 포맷팅하여 반환 (Validation 에러)
    if (problem.fieldErrors && typeof problem.fieldErrors === 'object') {
      const fieldErrorMessages = Object.entries(problem.fieldErrors)
        .map(([field, message]) => String(message))
        .filter(msg => msg)
        .join('\n')

      if (fieldErrorMessages) {
        return fieldErrorMessages
      }
    }

    // 2. detail 메시지 (가장 상세한 설명)
    if (problem.detail) {
      return problem.detail
    }

    // 3. title (문제 유형 요약)
    if (problem.title) {
      return problem.title
    }

    // 4. 추가 커스텀 필드에서 메시지 추출 (확장성)
    if (problem.message) {
      return problem.message
    }
  }

  // 레거시 형식: 문자열 형태의 JSON 응답 처리
  if (typeof data === 'string') {
    try {
      const resErr = JSON.parse(data)
      if (typeof resErr.message === 'string') {
        return resErr.message
      }
      // RFC 9457 형식일 수도 있음
      if (resErr.detail) {
        return resErr.detail
      }
      if (resErr.title) {
        return resErr.title
      }
    } catch (e) {
      // JSON 파싱 실패 시 무시
    }
  }

  // 레거시 형식: 검증 에러 배열 (Spring Validation 등)
  const errorMessages = data?.errors
    ?.map((errorObj: any) => errorObj?.defaultMessage)
    ?.join('\n')

  // 레거시 형식: message 또는 msg 필드
  const message = data?.message
  const msg = data?.msg // 로그인 에러 등

  // 우선순위에 따라 메시지 반환
  return (
    errorMessages ||
    message ||
    msg ||
    '알 수 없는 문제가 발생했습니다.\n관리자에게 문의해주세요.'
  )
}

export function getDates(dateString: string | null): dates {
  const date = dateString !== null ? new Date(dateString) : new Date()
  const year = date.getFullYear().toString()
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')

  const weekdays = ['일', '월', '화', '수', '목', '금', '토']
  const weekday = weekdays[date.getDay()]

  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  const seconds = date.getSeconds().toString().padStart(2, '0')
  return {
    year,
    month,
    day,
    weekday,
    hours,
    minutes,
    seconds,
  }
}

export function isEmptyValue(v: any): boolean {
  return v === "" ||
    v === null ||
    v === undefined ||
    (Array.isArray(v) && v.length === 0) ||
    (typeof v === "object" && !Array.isArray(v) && Object.keys(v).length === 0)
}
