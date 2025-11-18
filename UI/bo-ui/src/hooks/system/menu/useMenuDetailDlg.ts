import { MenuDetailResponse } from '@/core/dto/system/menu.dto'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { DialogKind } from '@store/useGlobalStore'
import { useCallback, useEffect, useMemo, useState } from 'react'

interface UseMenuDetailDlgProps {
  dialogKind: DialogKind
  dialogData?: any
  isDialogShow: boolean
  onConfirm: (data: Partial<MenuDetailResponse>) => void
}

interface ValidationErrors {
  menuNm?: string
  sortOrder?: string
}

export const useMenuDetailDlg = ({
  dialogKind,
  dialogData,
  isDialogShow,
  onConfirm,
}: UseMenuDetailDlgProps) => {
  const [menuData, setMenuData] = useState<Partial<MenuDetailResponse>>({})
  const [errors, setErrors] = useState<ValidationErrors>({})
  const { getSystemCodeName } = useSystemCode(['AU'])

  const authCdName = useMemo(() => {
    return getSystemCodeName('AU', menuData.authCd) || ''
  }, [menuData.authCd, getSystemCodeName])

  useEffect(() => {
    if (isDialogShow) {
      setMenuData(dialogData || {})
    } else {
      setMenuData({})
      setErrors({})
    }
  }, [isDialogShow, dialogData, setErrors])

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target
    setMenuData(prev => ({
      ...prev,
      [name]: value,
    }))
    // 입력 시 에러 메시지 초기화 (선택 사항, 사용자 경험 개선)
    setErrors(prev => ({ ...prev, [name]: undefined }))
  }

  const handleResourceSelect = (resource: {
    resourceId: number
    authCd: string
  }) => {
    setMenuData(prev => ({
      ...prev,
      resourceId: resource.resourceId,
      authCd: resource.authCd,
    }))
  }

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files.length > 0) {
      const file = e.target.files[0]
      setMenuData(prev => ({ ...prev, menuIcon: file.name }))
    }
  }
  const validate = useCallback(() => {
    const newErrors: ValidationErrors = {}

    if (!menuData.menuNm?.trim()) {
      newErrors.menuNm = '메뉴명을 입력해주세요.'
    }

    const sortOrderValue = menuData.sortOrder
    if (
      sortOrderValue === undefined ||
      sortOrderValue === null ||
      String(sortOrderValue).trim() === ''
    ) {
      newErrors.sortOrder = '정렬순서를 입력해주세요.'
    } else if (isNaN(Number(sortOrderValue))) {
      // 값이 숫자가 아닌 경우
      newErrors.sortOrder = '숫자를 입력해주세요.'
    }

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }, [menuData])

  const handleSave = useCallback(() => {
    if (validate()) {
      // 유효성 검사 통과 시에만 저장 로직 실행
      const dataToSave = { ...menuData }
      if (dialogKind === 'create') {
        dataToSave.menuType = dataToSave.resourceId ? 'TERMINAL' : 'INTERNAL'
      }
      onConfirm(dataToSave)
    }
  }, [validate, onConfirm, menuData, dialogKind])

  return {
    errors,
    menuData,
    authCdName, // authCdName 추가
    handleChange,
    handleResourceSelect,
    handleFileChange,
    handleSave,
  }
}
