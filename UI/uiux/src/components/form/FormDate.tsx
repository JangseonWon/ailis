import { Calendar, type CalendarProps } from 'primereact/calendar'
import { useState } from 'react'
import { classNames } from 'primereact/utils'

export default function FormDate({ className, ...props }: CalendarProps) {
  const toDay = new Date()
  const [date, setDate] = useState<Date | null>(toDay)

  const handleChange = (e: { value: Date | null | undefined }) => {
    setDate(e.value ?? null)
  }

  return (
    <div className={classNames('flex-1', !props.timeOnly && 'cn-calendar', className)}>
      <Calendar
        {...props}
        dateFormat='yy.mm.dd'
        timeOnly={props.timeOnly}
        value={date}
        onChange={(e) => handleChange(e)}
      />
    </div>
  )
}
