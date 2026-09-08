import { Calendar, type CalendarProps } from 'primereact/calendar'
import { useState } from 'react'
import { classNames } from 'primereact/utils'
import { useTranslation } from 'react-i18next'

export default function FormDate({
  className,
  value: externalValue,
  onChange: externalOnChange,
  ...props
}: CalendarProps) {
  const { i18n } = useTranslation()
  const [date, setDate] = useState<Date | null>(new Date())

  const isControlled = externalValue !== undefined

  const handleChange: NonNullable<CalendarProps['onChange']> = (e) => {
    if (!isControlled) setDate(e.value as Date | null)
    externalOnChange?.(e)
  }

  return (
    <div className={classNames('flex-1', !props.timeOnly && 'cn-calendar', className)}>
      <Calendar
        locale={i18n.language}
        {...props}
        dateFormat='yy.mm.dd'
        timeOnly={props.timeOnly}
        value={isControlled ? externalValue : date}
        onChange={handleChange}
      />
    </div>
  )
}
