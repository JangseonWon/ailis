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

export function getFormattedDateInfo(dateString: string | null = null) {
  const { year, month, weekday, day } = getDates(dateString)
  const formattedNowDate = `${year}년 ${month}월 ${day}일 (${weekday})`
  const formattedCurrentWorkDate = `${year}-${month}-${day}`
  return {
    formattedNowDate,
    formattedCurrentWorkDate,
  }
}
