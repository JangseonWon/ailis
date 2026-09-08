import { FormDate, FormSelectBtns } from '@components/index'
import dayjs from 'dayjs'
import React, { useCallback } from 'react'

interface FormTermProps {
  /** 시작일 필드명 */
  startName: string
  /** 종료일 필드명 */
  endName: string
  /** 시작일 값 (YYYY-MM-DD 형식) */
  startValue: string | null | undefined
  /** 종료일 값 (YYYY-MM-DD 형식) */
  endValue: string | null | undefined
  /** 값 변경 핸들러 */
  onChange: (e: { target: { name: string; value: string | undefined } }) => void
  /** 프리셋 옵션 배열 (기본값: ['1주일', '2주일']) */
  presets?: string[]
  /** 현재 선택된 프리셋 */
  selectedPreset?: string
  /** 프리셋 변경 핸들러 */
  onPresetChange?: (preset: string) => void
}

function FormTerm({
  startName,
  endName,
  startValue,
  endValue,
  onChange,
  presets = ['1주일', '2주일'],
  selectedPreset,
  onPresetChange,
}: FormTermProps) {
  const handlePresetChange = useCallback(
    (e: { value: string }) => {
      const preset = e.value
      if (onPresetChange) {
        onPresetChange(preset)
      }

      // "전체" 선택 시 날짜를 undefined로 설정 (파라미터 제외)
      if (preset === '전체') {
        onChange({
          target: {
            name: startName,
            value: undefined,
          },
        })
        onChange({
          target: {
            name: endName,
            value: undefined,
          },
        })
        return
      }

      const today = dayjs()
      let pastDate = dayjs()

      // 프리셋에 따라 과거 날짜 계산
      if (preset === '1주일') {
        pastDate = today.subtract(1, 'week')
      } else if (preset === '2주일') {
        pastDate = today.subtract(2, 'week')
      } else if (preset === '1개월') {
        pastDate = today.subtract(1, 'month')
      } else if (preset === '3개월') {
        pastDate = today.subtract(3, 'month')
      } else if (preset === '6개월') {
        pastDate = today.subtract(6, 'month')
      } else if (preset === '1년') {
        pastDate = today.subtract(1, 'year')
      }

      // 시작일 변경
      onChange({
        target: {
          name: startName,
          value: pastDate.format('YYYY-MM-DD'),
        },
      })

      // 종료일 변경
      onChange({
        target: {
          name: endName,
          value: today.format('YYYY-MM-DD'),
        },
      })
    },
    [startName, endName, onChange, onPresetChange]
  )

  const handleStartDateChange = useCallback(
    (e: any) => {
      onChange({
        target: {
          name: startName,
          value: e.value, // FormDate에서 이미 포맷팅됨
        },
      })
    },
    [startName, onChange]
  )

  const handleEndDateChange = useCallback(
    (e: any) => {
      onChange({
        target: {
          name: endName,
          value: e.value, // FormDate에서 이미 포맷팅됨
        },
      })
    },
    [endName, onChange]
  )

  return (
    <>
      <FormSelectBtns
        value={selectedPreset}
        options={presets}
        onChange={handlePresetChange}
      />
      <FormDate
        dateFormat='mm/yy'
        view='month'
        name={startName}
        value={startValue ? dayjs(startValue).toDate() : null}
        onChange={handleStartDateChange}
      />
      ~
      <FormDate
        dateFormat='mm/yy'
        view='month'
        name={endName}
        value={endValue ? dayjs(endValue).toDate() : null}
        onChange={handleEndDateChange}
      />
    </>
  )
}

export default FormTerm
