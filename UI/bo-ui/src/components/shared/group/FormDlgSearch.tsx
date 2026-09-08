import { FormInput } from '@components/index'
import { IconSearch } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import React, { useCallback, useEffect, useState } from 'react'

type FormInputProps = React.ComponentProps<typeof FormInput>

interface FormDlgSearchProps
  extends Omit<FormInputProps, 'value' | 'onChange'> {
  /** 다이얼로그 타입 (필수) */
  dialogType: DialogType

  /** 폼 필드 이름 (Formik 통합 시 사용) */
  name?: string

  /** 값 (ID, 코드 등) */
  value?: any

  /**
   * 표시할 값 (3가지 방식)
   * 1. string: 직접 표시할 텍스트
   * 2. (value) => string: value를 변환해서 표시
   * 3. (value) => Promise<string>: API 조회 후 표시
   */
  displayValue?: string | ((value: any) => string | Promise<string>)

  /**
   * 다이얼로그에서 선택 시 호출되는 콜백
   * - Formik 통합 시: onChange와 함께 사용
   * - 단독 사용 시: onSelect만 사용
   */
  onSelect?: (selectedData: any) => void

  /**
   * Formik onChange 핸들러
   * name과 함께 사용하면 자동으로 Formik 이벤트 생성
   */
  onChange?: (e: React.ChangeEvent<any>) => void

  /** Formik onBlur 핸들러 */
  onBlur?: (e: React.FocusEvent<any>) => void

  /**
   * 다이얼로그에 전달할 추가 props
   * 예: { filters: { status: 'active' } }
   */
  dialogProps?: Record<string, any>

  /**
   * value를 선택된 데이터의 어떤 필드로 변환할지 지정
   * 예: 'deptCd', 'userId', 'resourceId'
   * 기본값: undefined (onSelect에서 직접 처리)
   */
  valueField?: string
}

/**
 * 범용 다이얼로그 검색 컴포넌트
 *
 * @example
 * // 1. 단순 사용 (value 직접 표시)
 * <FormDlgSearch
 *   dialogType={DialogType.UserSearchDlg}
 *   value={userId}
 *   onSelect={(user) => setUserId(user.userId)}
 * />
 *
 * @example
 * // 2. Formik 통합 (value → displayValue 변환)
 * <FormDlgSearch
 *   dialogType={DialogType.DepartmentSearchDlg}
 *   name="deptCd"
 *   value={formik.values.deptCd}
 *   displayValue={(deptCd) => getDepartmentName(deptCd)}
 *   onChange={formik.handleChange}
 *   onBlur={formik.handleBlur}
 *   valueField="deptCd"
 *   disabled
 * />
 *
 * @example
 * // 3. Formik 통합 + 커스텀 onSelect
 * <FormDlgSearch
 *   dialogType={DialogType.ResourcesSearchDlg}
 *   value={resourceId}
 *   displayValue={resourceId?.toString()}
 *   onSelect={(resource) => {
 *     setResourceId(resource.resourceId)
 *     setAuthCode(resource.authCd)
 *   }}
 * />
 */
function FormDlgSearch({
  dialogType,
  name,
  value,
  displayValue,
  onSelect,
  onChange,
  onBlur,
  dialogProps,
  valueField,
  disabled = false,
  ...inputProps
}: FormDlgSearchProps) {
  const dialog = useDialog(dialogType)
  const [displayText, setDisplayText] = useState<string>('')
  const [isLoading, setIsLoading] = useState(false)

  // displayValue 처리
  useEffect(() => {
    const loadDisplayValue = async () => {
      if (!value) {
        setDisplayText('')
        return
      }

      // displayValue가 없으면 value를 그대로 표시
      if (!displayValue) {
        setDisplayText(String(value))
        return
      }

      // displayValue가 문자열이면 그대로 사용
      if (typeof displayValue === 'string') {
        setDisplayText(displayValue)
        return
      }

      // displayValue가 함수면 실행
      if (typeof displayValue === 'function') {
        try {
          setIsLoading(true)
          const result = await Promise.resolve(displayValue(value))
          setDisplayText(result)
        } catch (error) {
          console.error('Failed to load display value:', error)
          setDisplayText(String(value)) // 에러 시 value 표시
        } finally {
          setIsLoading(false)
        }
      }
    }

    loadDisplayValue()
  }, [value, displayValue])

  // 다이얼로그 선택 핸들러
  const handleSelect = useCallback(
    (selectedData: any) => {
      // onSelect 콜백 호출
      onSelect?.(selectedData)

      // Formik 통합: name과 onChange가 있으면 자동으로 이벤트 생성
      if (name && onChange && valueField) {
        const event = {
          target: {
            name,
            value: selectedData[valueField],
          },
        } as React.ChangeEvent<any>
        onChange(event)
      }

      // displayValue가 함수가 아니면 selectedData의 name 필드를 표시
      // (Department: deptNm, User: userNm 등)
      if (typeof displayValue !== 'function' && !displayValue) {
        const nameField = Object.keys(selectedData).find(key =>
          key.toLowerCase().includes('nm')
        )
        if (nameField) {
          setDisplayText(selectedData[nameField])
        }
      }
    },
    [onSelect, name, onChange, valueField, displayValue]
  )

  // 다이얼로그 열기
  const openDialog = useCallback(() => {
    const dataToSend = {
      data: dialogProps, // ✅ dialogProps를 data 안에 넣어야 함!
      actions: {
        ...dialogProps?.actions,
        onSelect: handleSelect,
      },
    }
    dialog.openDialog(dataToSend)
  }, [dialog, dialogProps, handleSelect])

  return (
    <>
      <FormInput
        {...inputProps}
        name={name}
        value={displayText}
        onBlur={onBlur}
        disabled={disabled}
        readOnly
      />
      <button type='button' onClick={openDialog} disabled={disabled}>
        <IconSearch />
      </button>
    </>
  )
}

export default FormDlgSearch
