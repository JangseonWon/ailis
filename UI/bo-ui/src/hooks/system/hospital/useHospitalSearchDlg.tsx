import {
  HospitalMstResponse,
  HospitalSearchParam,
} from '@/core/dto/customer/hospital.dto'
import { pageDefaultParams } from '@components/shared/datatable/ApiDataTableSWR'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { ColumnProps } from 'primereact/column'
import { useState } from 'react'

const initialSearchValues: HospitalSearchParam = {
  page: pageDefaultParams.page,
  size: pageDefaultParams.size,
  careInstNm: undefined,
}

interface UseHospitalSearchDlgProps {
  onApply: (hospital: HospitalMstResponse) => void
}

export const useHospitalSearchDlg = ({
  onApply,
}: UseHospitalSearchDlgProps) => {
  const [selectedHospital, setSelectedHospital] =
    useState<HospitalMstResponse | null>(null)

  const { values, handleChange, handleReset, searchParam, submitForm } =
    useSearchForm(initialSearchValues, () => {})

  const hospitalColumn: ColumnProps[] = [
    {
      header: '병원명',
      field: 'careInstNm',
      style: { width: '200px' },
    },
    {
      header: '주소',
      field: 'addr',
    },
    {
      header: '전화번호',
      field: 'telno',
      style: { width: '160px' },
    },
  ]

  // 적용 버튼 핸들러
  const handleApply = () => {
    if (selectedHospital) {
      onApply(selectedHospital)
    }
  }

  // 선택 변경 핸들러
  const handleSelectionChange = (e: any) => {
    setSelectedHospital(e.value)
  }

  return {
    values,
    handleChange,
    submitForm,
    handleReset,
    searchParam,
    selectedHospital,
    handleSelectionChange,
    hospitalColumn,
    handleApply,
  }
}
