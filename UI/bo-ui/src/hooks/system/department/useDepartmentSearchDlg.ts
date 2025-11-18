import {
  DepartmentListResponse,
  DepartmentSearchParam,
} from '@/core/dto/system/department.dto'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { ColumnProps } from 'primereact/column'
import { useCallback, useMemo, useState } from 'react'

const initialSearchValues: DepartmentSearchParam = {
  deptCd: '',
  deptNm: '',
}

interface UseDepartmentSearchDlgProps {
  onApply: (department: DepartmentListResponse) => void
}

export const useDepartmentSearchDlg = ({
  onApply,
}: UseDepartmentSearchDlgProps) => {
  const [selectedDept, setSelectedDept] =
    useState<DepartmentListResponse | null>(null)

  const { values, handleChange, submitForm, searchParam, setValues } =
    useSearchForm(initialSearchValues, () => {})

  const handleInitializeSearch = () => {
    setValues(initialSearchValues)
  }

  const useYnOptions = useMemo(
    () => [
      { label: '사용', value: true },
      { label: '미사용', value: false },
    ],
    []
  )

  const getUseYnLabel = useCallback(
    (value?: boolean) => {
      if (value === undefined || value === null) return ''
      return useYnOptions.find(option => option.value === value)?.label || ''
    },
    [useYnOptions]
  )

  // 테이블 컬럼 정의
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'single',
        style: { width: '36px' },
      },
      {
        header: '부서코드',
        field: 'deptCd',
        style: { width: '150px' },
      },
      {
        header: '부서명',
        field: 'deptNm',
      },
      {
        header: '부서장',
        field: 'deptHeadNm',
        style: { width: '200px' },
      },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '100px' },
        body: (rowData: DepartmentListResponse) => getUseYnLabel(rowData.useYn),
      },
    ],
    [getUseYnLabel]
  )

  // 적용 버튼 핸들러
  const handleApply = () => {
    if (selectedDept) {
      onApply(selectedDept)
    }
  }

  // 선택 변경 핸들러
  const handleSelectionChange = (e: any) => {
    setSelectedDept(e.value)
  }

  return {
    // 검색 폼 관련
    values,
    handleChange,
    submitForm,
    searchParam,
    handleInitializeSearch,

    // 테이블 관련
    dtColumns,
    selectedDept,
    handleSelectionChange,

    // 액션
    handleApply,
  }
}
