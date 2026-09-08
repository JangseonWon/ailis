import dayjs from 'dayjs'
import { addLocale } from 'primereact/api'
import { Calendar, CalendarProps } from 'primereact/calendar'
import React from 'react'

addLocale('ko', {
  firstDayOfWeek: 1,
  dayNames: [
    '일요일',
    '월요일',
    '화요일',
    '수요일',
    '목요일',
    '금요일',
    '토요일',
  ],
  dayNamesShort: ['일', '월', '화', '수', '목', '금', '토'],
  dayNamesMin: ['일', '월', '화', '수', '목', '금', '토'],
  monthNames: [
    '1월',
    '2월',
    '3월',
    '4월',
    '5월',
    '6월',
    '7월',
    '8월',
    '9월',
    '10월',
    '11월',
    '12월',
  ],
  monthNamesShort: [
    '1월',
    '2월',
    '3월',
    '4월',
    '5월',
    '6월',
    '7월',
    '8월',
    '9월',
    '10월',
    '11월',
    '12월',
  ],
  today: '오늘', // 기본적으로 보여주는 버튼이 today버튼임
  clear: '취소',
})

interface Props extends CalendarProps {
  error?: string
}

/**
 * PrimeReact dateFormat을 dayjs format으로 변환
 * @param primeFormat PrimeReact 날짜 포맷 (예: 'yy-mm-dd', 'dd/mm/yy')
 * @returns dayjs 포맷 (예: 'YYYY-MM-DD', 'DD/MM/YYYY')
 */
const convertToDayjsFormat = (primeFormat: string): string => {
  return primeFormat
    .replace(/yy/g, 'YYYY')
    .replace(/mm/g, 'MM')
    .replace(/dd/g, 'DD')
}

function FormDate({
  error,
  dateFormat = 'yy-mm-dd',
  view = 'date',
  className,
  onChange,
  showTime,
  ...props
}: Props) {
  const dateValue = props.value ? new Date(props.value as any) : null

  const handleChange = (e: any) => {
    if (onChange) {
      // Date 객체를 dateFormat에 맞춰 문자열로 변환
      if (e.value) {
        let formattedDate: string

        if (showTime) {
          // showTime이 true일 때는 시간까지 포함된 ISO 문자열로 변환
          formattedDate = dayjs(e.value).format('YYYY-MM-DDTHH:mm:ss')
        } else {
          // showTime이 false일 때는 날짜만 포맷팅
          const dayjsFormat = convertToDayjsFormat(dateFormat)
          formattedDate = dayjs(e.value).format(dayjsFormat)
        }

        onChange({ ...e, value: formattedDate })
      } else {
        onChange(e)
      }
    }
  }

  return (
    <div className={`flex-1 ${className}`}>
      <Calendar
        {...props}
        dateFormat={dateFormat}
        locale='ko'
        value={dateValue}
        view={view}
        showTime={showTime}
        showButtonBar
        onChange={handleChange}
      />
      {error && <span className='text-xs text-red-500'>{error}</span>}
    </div>
  )
}

export default FormDate
