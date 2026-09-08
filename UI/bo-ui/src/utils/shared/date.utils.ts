import { getDates } from '@utils/shared/common.utils'
import dayjs from 'dayjs'

export const DATE_FORMAT = 'YYYY-MM-DD'
export const DATE_FORMAT_02 = 'YY. MM. DD(ddd)'
export const DATETIME_FORMAT = 'YYYY-MM-DD HH:mm:ss'

export const DateFormat = {
  DATE: 'YYYY-MM-DD',
  TIME: 'HH:mm',
  FULL: 'YYYY-MM-DD HH:mm',
  DISPLAY_DATE: 'YYYY.MM.DD',
  DISPLAY_DATE_WITH_DAY: 'YYYY.MM.DD (ddd)',
} as const

export type DateFormatType = (typeof DateFormat)[keyof typeof DateFormat]

export const formatTime = (
  date: string | Date | null | undefined,
  formatTemplate: DateFormatType,
  defaultValue = ''
): string => {
  if (!date) return defaultValue

  const parsed = dayjs(date)
  return parsed.isValid() ? parsed.format(formatTemplate) : '-'
}

export const parseYmdToLocalDate = (
  value: string | Date | null | undefined
): Date | null => {
  if (!value) return null

  if (value instanceof Date) {
    return Number.isNaN(value.getTime()) ? null : value
  }

  const ymdMatch = value.match(/^(\d{4})-(\d{2})-(\d{2})$/)
  if (ymdMatch) {
    const year = Number(ymdMatch[1])
    const month = Number(ymdMatch[2]) - 1
    const day = Number(ymdMatch[3])
    const localDate = new Date(year, month, day)
    return Number.isNaN(localDate.getTime()) ? null : localDate
  }

  const parsed = dayjs(value)
  return parsed.isValid() ? parsed.toDate() : null
}

export const formatDateToYmd = (
  value: string | Date | null | undefined
): string | null => {
  if (!value) return null

  const parsed = dayjs(value)
  return parsed.isValid() ? parsed.format(DATE_FORMAT) : null
}

export function getFormattedDateInfo(dateString: string | null = null) {
  const { year, month, weekday, day } = getDates(dateString)
  const formattedNowDate = `${year}년 ${month}월 ${day}일 (${weekday})`
  const formattedCurrentWorkDate = `${year}-${month}-${day}`
  return {
    formattedNowDate,
    formattedCurrentWorkDate,
  }
}
