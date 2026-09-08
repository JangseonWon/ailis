import FormSelect from '@components/shared/form/FormSelect'
import { DropdownChangeEvent } from 'primereact/dropdown'
import dayjs from 'dayjs'
import { Calendar, dayjsLocalizer, SlotInfo, Views } from 'react-big-calendar'
import React, { useEffect, useMemo, useState } from 'react'
import 'react-big-calendar/lib/css/react-big-calendar.css'

const localizer = dayjsLocalizer(dayjs)

// react-big-calendar ships its own nested @types/react (v19) that conflicts
// with this project's @types/react (v18), which makes the class component
// fail the JSX ElementClass check. Cast through ComponentType to bypass it.
const TypedCalendar = Calendar as unknown as React.ComponentType<any>

const messages = {
  today: '오늘',
  previous: '이전',
  next: '다음',
  month: '월',
  noEventsInRange: '등록된 공휴일이 없습니다.',
}

type HolyYearEvent = {
  title: string
  start: Date
  end: Date
  allDay: boolean
  resource: HolyYearResponse
}

type YearOption = { label: string; value: string }

interface Props {
  holyYears: HolyYearResponse[]
  applyYear: string
  yearOptions: YearOption[]
  onApplyYearChange: (applyYear: string) => void
  onSelectDate: (date: Date) => void
  onSelectHoliday: (holy: HolyYearResponse) => void
  toolbarExtra?: React.ReactNode
}

const monthOptions = Array.from({ length: 12 }, (_, i) => ({
  label: `${i + 1}월`,
  value: i,
}))

function createCalendarToolbar(
  yearOptions: YearOption[],
  onApplyYearChange: (applyYear: string) => void
) {
  return function CalendarToolbar({ date, localizer, onNavigate }: any) {
    const { messages } = localizer
    const isCurrentMonth = dayjs(date).isSame(dayjs(), 'month')

    const handleMonthChange = (e: DropdownChangeEvent) => {
      onNavigate('DATE', dayjs(date).month(e.value).date(1).toDate())
    }

    const handleYearChange = (e: DropdownChangeEvent) => {
      onApplyYearChange(e.value)
    }

    return (
      <div className='rbc-toolbar'>
        <span className='rbc-btn-group'>
          <button
            className={isCurrentMonth ? 'rbc-active' : undefined}
            type='button'
            onClick={() => onNavigate('TODAY')}
          >
            {messages.today}
          </button>
          <button type='button' onClick={() => onNavigate('PREV')}>
            {messages.previous}
          </button>
          <button type='button' onClick={() => onNavigate('NEXT')}>
            {messages.next}
          </button>
        </span>
        <span className='rbc-toolbar-label flex justify-center gap-2'>
          <FormSelect
            className='!flex-none w-[76px]'
            optionLabel='label'
            optionValue='value'
            options={yearOptions}
            value={dayjs(date).format('YYYY')}
            onChange={handleYearChange}
          />
          <FormSelect
            className='!flex-none w-[72px]'
            optionLabel='label'
            optionValue='value'
            options={monthOptions}
            value={dayjs(date).month()}
            onChange={handleMonthChange}
          />
        </span>
      </div>
    )
  }
}

const getInitialDate = (applyYear: string) => {
  const today = dayjs()
  if (applyYear === today.format('YYYY')) {
    return today.toDate()
  }
  return dayjs(`${applyYear}-01-01`).toDate()
}

function HolyYearCalendar({
  holyYears,
  applyYear,
  yearOptions,
  onApplyYearChange,
  onSelectDate,
  onSelectHoliday,
  toolbarExtra,
}: Props) {
  const [date, setDate] = useState<Date>(() => getInitialDate(applyYear))

  useEffect(() => {
    if (!applyYear) return
    // 연도만 바꾸고 현재 보고 있던 월은 유지한다.
    setDate(prev => dayjs(prev).year(Number(applyYear)).toDate())
  }, [applyYear])

  const CalendarToolbar = useMemo(
    () => createCalendarToolbar(yearOptions, onApplyYearChange),
    [yearOptions, onApplyYearChange]
  )

  const events: HolyYearEvent[] = useMemo(
    () =>
      holyYears.map(holy => {
        const start = dayjs(holy.holyDt).toDate()
        return {
          title: holy.holyNm,
          start,
          end: start,
          allDay: true,
          resource: holy,
        }
      }),
    [holyYears]
  )

  return (
    <div className='relative' style={{ height: 600 }}>
      {toolbarExtra && (
        <div className='absolute right-0 top-0 z-10'>{toolbarExtra}</div>
      )}
      <TypedCalendar
        components={{ toolbar: CalendarToolbar }}
        date={date}
        defaultView={Views.MONTH}
        endAccessor='end'
        eventPropGetter={(event: HolyYearEvent) => ({
          style: {
            opacity: event.resource.useYn ? 1 : 0.4,
            textDecoration: event.resource.useYn ? 'none' : 'line-through',
          },
        })}
        events={events}
        localizer={localizer}
        messages={messages}
        selectable
        startAccessor='start'
        views={[Views.MONTH]}
        onNavigate={(newDate: Date) => {
          setDate(newDate)
          const newYear = dayjs(newDate).format('YYYY')
          if (newYear !== applyYear) {
            onApplyYearChange(newYear)
          }
        }}
        onSelectEvent={(event: HolyYearEvent) =>
          onSelectHoliday(event.resource)
        }
        onSelectSlot={(slotInfo: SlotInfo) => onSelectDate(slotInfo.start)}
      />
    </div>
  )
}

export default HolyYearCalendar
