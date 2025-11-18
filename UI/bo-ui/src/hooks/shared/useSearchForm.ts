import { useFormik, FormikConfig } from 'formik'
import { useState } from 'react'

/**
 * 검색 폼 관리를 위한 제네릭 훅
 * 검색 파라미터 상태와 formik을 통합 관리
 *
 * @template T - 검색 파라미터의 타입
 * @param initialValues - 검색 폼의 초기값
 * @param onSubmit - 검색 실행 시 호출될 콜백 함수
 * @param formikConfig - 추가 formik 설정 (선택사항)
 * @returns 검색 관련 상태와 핸들러들
 */
export const useSearchForm = <T extends Record<string, any>>(
  initialValues: T,
  onSubmit: (values: T) => void,
  formikConfig?: Partial<FormikConfig<T>>
) => {
  const [searchParam, setSearchParam] = useState<T>(initialValues)

  const formik = useFormik<T>({
    initialValues,
    onSubmit: (values) => {
      onSubmit(values)
      setSearchParam(values)
    },
    ...formikConfig
  })

  /**
   * 검색 폼 초기화
   */
  const handleReset = () => {
    formik.setValues(initialValues)
    setSearchParam(initialValues)
  }

  /**
   * 검색 파라미터 직접 설정
   */
  const setSearchParams = (params: T) => {
    formik.setValues(params)
    setSearchParam(params)
  }

  return {
    // 검색 파라미터
    searchParam,

    // Formik 전체 객체
    formik,

    // 자주 사용되는 formik 속성들을 직접 노출
    values: formik.values,
    handleChange: formik.handleChange,
    setValues: formik.setValues,
    submitForm: formik.submitForm,

    // 커스텀 핸들러들
    handleReset,
    setSearchParams,
  }
}