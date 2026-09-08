const PHNO_PATTERNS = [
  /^01[016789][0-9]{7,8}$/,
  /^02[0-9]{7,8}$/,
  /^0(3[1-3]|4[1-4]|5[1-5]|6[1-4]|70)[0-9]{7,8}$/,
  /^1[568][0-9]{6}$/,
]

export const PHNO_MAX_LENGTH = 13

export const normalizePhno = (raw?: string): string =>
  (raw ?? '').replace(/[^0-9]/g, '')

export const formatPhno = (raw?: string): string => {
  const digits = normalizePhno(raw).slice(0, 11)
  if (!digits) return ''

  if (/^1[568]/.test(digits)) {
    return digits.length > 4
      ? `${digits.slice(0, 4)}-${digits.slice(4, 8)}`
      : digits
  }

  const headLength = digits.startsWith('02') ? 2 : 3
  if (digits.length <= headLength) return digits

  const head = digits.slice(0, headLength)
  const rest = digits.slice(headLength)
  if (rest.length <= 4) return `${head}-${rest}`

  const midLength = rest.length <= 7 ? 3 : 4
  return `${head}-${rest.slice(0, midLength)}-${rest.slice(midLength)}`
}

export const isValidPhno = (raw?: string): boolean => {
  const digits = normalizePhno(raw)
  return PHNO_PATTERNS.some(pattern => pattern.test(digits))
}
