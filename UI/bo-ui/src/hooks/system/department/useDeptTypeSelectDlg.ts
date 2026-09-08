import systemCodeService from '@/core/services/system/systemCode.service'
import { DialogType } from '@enums/shared/common.enums'
import useSWRApi from '@hooks/shared/api/useSWRApi'
import useDialog from '@hooks/shared/useDialog'
import { ColumnProps } from 'primereact/column'
import { useEffect, useMemo, useRef, useState } from 'react'

interface UseDeptTypeSelectDlgProps {
  onApply: (
    selectedDeptTypes: Array<{ deptTypeCd: string; deptTypeNm: string }>
  ) => void
  initialSelection?:
    | Array<{ deptTypeCd: string; deptTypeNm: string }>
    | string[]
  isDialogShow?: boolean
}

export const useDeptTypeSelectDlg = ({
  onApply,
  initialSelection = [],
  isDialogShow = false,
}: UseDeptTypeSelectDlgProps) => {
  const { openAlert } = useDialog(DialogType.CustomDlg)

  // 부서유형 체크박스 팝업 열릴 때 조회
  const { data: systemCodesResponse } = useSWRApi({
    key: '/api/base/system-codes/by-cates?cateCds=DT',
    api: systemCodeService.getSystemCodes,
    params: ['DT'],
  })

  // API response 를 options format으로 치환
  const deptTypeOptions = useMemo(() => {
    if (!systemCodesResponse) {
      return []
    }
    const dtCodes = systemCodesResponse.DT || []
    const options = dtCodes.map((code: { cd: string; cdNm: string }) => ({
      value: code.cd,
      label: code.cdNm,
    }))
    return options
  }, [systemCodesResponse])

  // State: 선택한 옵션
  const [selectedDeptTypes, setSelectedDeptTypes] = useState<
    Array<{ value: string; label: string }>
  >([])

  // 팝업 열릴 때 선택 값 있으면 세팅
  useEffect(() => {
    // Only process when dialog is shown and options are loaded
    if (!isDialogShow || deptTypeOptions.length === 0) {
      return
    }

    if (initialSelection.length > 0) {
      // Handle both array of objects and array of strings
      const codes =
        typeof initialSelection[0] === 'object'
          ? (
              initialSelection as Array<{
                deptTypeCd: string
                deptTypeNm: string
              }>
            ).map(item => item.deptTypeCd)
          : (initialSelection as string[])

      const preSelected = deptTypeOptions.filter((opt: { value: string }) =>
        codes.includes(opt.value)
      )

      if (preSelected.length > 0) {
        setSelectedDeptTypes(preSelected)
      } else {
        setSelectedDeptTypes([])
      }
    } else {
      // Reset selection when no initialSelection
      setSelectedDeptTypes([])
    }
  }, [isDialogShow, deptTypeOptions.length, JSON.stringify(initialSelection)])

  const [searchValue, setSearchValue] = useState('')

  // Filter by search text
  const filteredDeptTypes = useMemo(() => {
    if (!searchValue) {
      return deptTypeOptions
    }
    const lower = searchValue.toLowerCase()
    const filtered = deptTypeOptions.filter(
      (opt: { label: string; value: string }) =>
        opt.label.toLowerCase().includes(lower) ||
        opt.value.toLowerCase().includes(lower)
    )
    return filtered
  }, [deptTypeOptions, searchValue])

  // Handle checkbox selection change
  const handleSelectionChange = (e: any) => {
    setSelectedDeptTypes(e.value || [])
  }

  // Handle apply button
  const handleApply = () => {
    if (selectedDeptTypes.length === 0) {
      openAlert('확인', '부서유형을 최소 1개 이상 선택해주세요.')
      return
    }
    // Transform to backend format: { deptTypeCd, deptTypeNm }
    const deptTypes = selectedDeptTypes.map(item => ({
      deptTypeCd: item.value,
      deptTypeNm: item.label,
    }))
    onApply(deptTypes)
  }

  // DataTable columns with checkbox
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple', // Checkbox column
        headerStyle: { width: '3rem' },
      },
      {
        header: '부서유형코드',
        field: 'value',
        style: { width: '150px' },
      },
      {
        header: '부서유형명',
        field: 'label',
      },
    ],
    []
  )

  return {
    filteredDeptTypes,
    selectedDeptTypes,
    handleSelectionChange,
    handleApply,
    searchValue,
    setSearchValue,
    dtColumns,
  }
}
