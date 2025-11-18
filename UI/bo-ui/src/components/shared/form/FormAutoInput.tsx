import { HeaderParams } from '@/core/dto/shared/shared.dto'
import { AxiosResponse } from 'axios'
import {
  AutoComplete,
  AutoCompleteChangeEvent,
  AutoCompleteCompleteEvent,
  AutoCompleteProps,
} from 'primereact/autocomplete'
import React, { useCallback, useEffect, useRef, useState } from 'react'

interface FormAutoInputProps
  extends Omit<
    AutoCompleteProps,
    'onChange' | 'completeMethod' | 'suggestions'
  > {
  apiService?: (
    params: any,
    headerParams?: HeaderParams
  ) => Promise<AxiosResponse<any[]>>
  searchParamKey?: string
  onChange?: (e: { value: string; selectedItem?: any }) => void
  debounceTime?: number
  minSearchLength?: number
  additionalParams?: Record<string, any>
  displayField?: string
  itemTemplate?: (item: any) => React.ReactNode
  valueExtractor?: (displayValue: string) => string
}

function FormAutoInput({
  apiService,
  searchParamKey = 'keyword',
  onChange,
  debounceTime = 300,
  minSearchLength = 1,
  additionalParams = {},
  displayField,
  itemTemplate,
  valueExtractor,
  className,
  value,
  placeholder = '검색어를 입력하세요',
  disabled = false,
  ...other
}: FormAutoInputProps) {
  const [suggestions, setSuggestions] = useState<string[]>([])
  const [loading, setLoading] = useState(false)
  const debounceTimerRef = useRef<NodeJS.Timeout | null>(null)
  const originalDataRef = useRef<any[]>([]) // To store the original API response data

  // 컴포넌트 언마운트 시 타이머 정리
  useEffect(() => {
    return () => {
      if (debounceTimerRef.current) {
        clearTimeout(debounceTimerRef.current)
      }
    }
  }, [])

  const search = useCallback(
    (event: AutoCompleteCompleteEvent) => {
      const query = event.query.trim()

      // apiService가 없으면 더미 데이터 반환
      if (!apiService) {
        setSuggestions([...Array(10).keys()].map(item => `${query}-${item}`))
        return
      }

      // 최소 검색 길이 체크
      if (query.length < minSearchLength) {
        setSuggestions([])
        return
      }

      // 이전 타이머 취소
      if (debounceTimerRef.current) {
        clearTimeout(debounceTimerRef.current)
      }

      // 디바운싱 적용
      debounceTimerRef.current = setTimeout(async () => {
        setLoading(true)
        try {
          const params = {
            [searchParamKey]: query,
            ...additionalParams,
          }

          const response = await apiService(params)
          const data = Array.isArray(response.data) ? response.data : []

          originalDataRef.current = data // Store the original data

          const stringData =
            itemTemplate && displayField
              ? data.map(item => {
                  const result = itemTemplate(item)
                  return typeof result === 'string' ? result : String(result)
                })
              : data.map(item =>
                  displayField ? item[displayField] : String(item)
                )

          setSuggestions(stringData)
        } catch (error) {
          console.error('자동완성 API 호출 오류:', error)
          setSuggestions([])
        } finally {
          setLoading(false)
        }
      }, debounceTime)
    },
    [
      apiService,
      searchParamKey,
      additionalParams,
      debounceTime,
      minSearchLength,
      itemTemplate,
      displayField,
    ]
  )

  const handleChange = (e: AutoCompleteChangeEvent) => {
    if (onChange) {
      let finalValue = e.value || ''
      let selectedItem = null

      // If e.value is a string (from suggestions), find the original item
      if (typeof e.value === 'string') {
        // Find the original item from the stored data
        selectedItem = originalDataRef.current.find(item => {
          const itemString = itemTemplate
            ? typeof itemTemplate(item) === 'string'
              ? itemTemplate(item)
              : String(itemTemplate(item))
            : displayField
              ? item[displayField]
              : String(item)
          return itemString === e.value
        })
      } else if (typeof e.value === 'object' && e.value !== null) {
        // This case might happen if the AutoComplete component itself passes the object
        selectedItem = e.value
        if (itemTemplate) {
          const result = itemTemplate(selectedItem)
          finalValue = typeof result === 'string' ? result : String(result)
        } else if (displayField) {
          finalValue = selectedItem[displayField]
        } else {
          finalValue = String(selectedItem)
        }
      }

      // valueExtractor가 제공되면 사용
      if (valueExtractor && typeof finalValue === 'string') {
        finalValue = valueExtractor(finalValue)
      } else if (typeof finalValue === 'string' && finalValue.includes(' - ')) {
        // 기본 동작: " - " 구분자로 파싱 (하위 호환성)
        const parts = finalValue.split(' - ')
        finalValue = parts[parts.length - 1]
      }

      onChange({ value: finalValue, selectedItem: selectedItem })
    }
  }

  return (
    <div className={`flex-1 ${className}`}>
      <AutoComplete
        {...other}
        completeMethod={search}
        disabled={disabled}
        placeholder={placeholder}
        suggestions={suggestions}
        value={value}
        onChange={handleChange}
        forceSelection={false}
      />
    </div>
  )
}

export default FormAutoInput
