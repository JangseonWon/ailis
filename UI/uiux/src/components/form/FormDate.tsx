import { addLocale } from 'primereact/api'
import { Calendar } from 'primereact/calendar'
import React, { useState } from 'react'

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
  today: '확인',
  clear: '취소',
})

interface Props {
  className?: string
  error?: string
  dateFormat?: string
  view?: 'date' | 'month' | 'year'
}

function FormDate({
  error,
  dateFormat = 'yy-mm-dd',
  view = 'date',
  className,
  ...props
}: Props) {
  const toDay = new Date()
  const [date, setDate] = useState<Date | null>(toDay)

  const handleChange = (e: { value: Date | null | undefined }) => {
    setDate(e.value ?? null)
  }

  return (
    <div className={`flex-1 ${className}`}>
      <Calendar
        {...props}
        dateFormat={dateFormat}
        locale='ko'
        value={date}
        view={view}
        showButtonBar
        onChange={e => handleChange(e)}
      />
      {error && <span className='text-xs text-red-500'>{error}</span>}
    </div>
  )
}

export default FormDate
