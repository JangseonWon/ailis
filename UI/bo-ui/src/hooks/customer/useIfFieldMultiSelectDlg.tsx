import { IfFieldInfoResponse } from '@/core/dto/customer/ifFieldInfo.dto'
import ifFieldInfoService from '@/core/services/customer/ifFieldInfo.service'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useState } from 'react'

interface UseIfFieldMultiSelectDlgProps {
  excludedFieldIds: string[]
  onApply: (selectedFields: IfFieldInfoResponse[]) => void
  isDialogShow: boolean
}

export const useIfFieldMultiSelectDlg = ({
  excludedFieldIds,
  onApply,
  isDialogShow,
}: UseIfFieldMultiSelectDlgProps) => {
  // useDialog 훅 호출
  const { openAlert } = useDialog(DialogType.CustomDlg)

  // 필드 목록 (다이얼로그 내부에서 직접 조회)
  const [fieldList, setFieldList] = useState<IfFieldInfoResponse[]>([])

  // 검색 폼 상태
  const [values, setValues] = useState({
    ifFieldInfoId: '',
    ifFieldNm: '',
  })

  // 선택된 필드들
  const [selectedFields, setSelectedFields] = useState<IfFieldInfoResponse[]>(
    []
  )

  // 다이얼로그가 열릴 때 필드 목록 조회
  const loadFieldList = useCallback(async () => {
    try {
      const response = await ifFieldInfoService.getIfFieldInfoList()
      setFieldList(response.data || [])
    } catch (error) {
      console.error('필드 목록 조회 실패:', error)
      setFieldList([])
    }
  }, [])

  // 다이얼로그가 열릴 때마다 필드 목록 조회
  useEffect(() => {
    if (isDialogShow) {
      loadFieldList()
    }
  }, [isDialogShow, loadFieldList])

  // 폼 변경 핸들러
  const handleChange = (e: any) => {
    const { name, value } = e.target
    setValues(prev => ({ ...prev, [name]: value }))
  }

  // 초기화 핸들러
  const handleReset = () => {
    setValues({
      ifFieldInfoId: '',
      ifFieldNm: '',
    })
  }

  // 필터링된 필드 목록 (검색어 적용 + 이미 추가된 필드 제외)
  const filteredFieldList = useMemo(() => {
    return fieldList.filter(field => {
      // 이미 추가된 필드 제외
      if (excludedFieldIds.includes(field.ifFieldInfoId)) {
        return false
      }

      // 검색어 필터링
      const matchesId =
        !values.ifFieldInfoId ||
        field.ifFieldInfoId
          .toLowerCase()
          .includes(values.ifFieldInfoId.toLowerCase())
      const matchesNm =
        !values.ifFieldNm ||
        field.ifFieldNm.toLowerCase().includes(values.ifFieldNm.toLowerCase())

      return matchesId && matchesNm
    })
  }, [fieldList, excludedFieldIds, values])

  // 선택 변경 핸들러
  const handleSelectionChange = (e: any) => {
    setSelectedFields(e.value || [])
  }

  // 적용 핸들러
  const handleApply = () => {
    if (selectedFields.length === 0) {
      openAlert('알림', '필드를 선택해주세요.')
      return
    }
    onApply(selectedFields)
  }

  // DataTable 컬럼 정의
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '필드ID',
        field: 'ifFieldInfoId',
        style: { width: '200px' },
      },
      {
        header: '필드명',
        field: 'ifFieldNm',
      },
      {
        header: '필드설명',
        field: 'ifFieldDesc',
      },
    ],
    []
  )

  return {
    values,
    handleChange,
    handleReset,
    filteredFieldList,
    selectedFields,
    handleSelectionChange,
    handleApply,
    dtColumns,
  }
}
