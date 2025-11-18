import { SystemCodeResponse } from '@/core/dto/system/systemCode.dto'
import { DialogType } from '@/core/enums/shared/common.enums'
import systemCodeService from '@/core/services/system/systemCode.service'
import useDialog from '@/hooks/shared/useDialog'
import { ColumnProps } from 'primereact/column'
import { useEffect, useState, useMemo } from 'react'

export const useAddRoleDlg = () => {
  const { isDialogShow, closeDialog, dialogData, actionTrigger } = useDialog(
    DialogType.AddRoleDlg
  )

  const [allRoles, setAllRoles] = useState<SystemCodeResponse[]>([])
  const [selectedRoles, setSelectedRoles] = useState<SystemCodeResponse[]>([])

  const selectedRoleCds: string = useMemo(() => dialogData.selectedRoleCds || '', [dialogData.selectedRoleCds])

  useEffect(() => {
    if (isDialogShow) {
      const fetchRoles = async () => {
        try {
          const response = await systemCodeService.getSystemCodes(['ROA'])
          const roles = response.data.ROA || []
          setAllRoles(roles)

          if (roles.length > 0) {
            const initialSelected = roles.filter(role =>
              selectedRoleCds.includes(role.cd)
            )
            setSelectedRoles(initialSelected)
          }

        } catch (error) {
          console.error('Failed to fetch roles:', error)
          setAllRoles([])
        }
      }
      fetchRoles()
    } else {
      setAllRoles([])
      setSelectedRoles([])
    }
  }, [isDialogShow, selectedRoleCds])

  const dtColumns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '추가역할명',
      field: 'cdNm',
      bodyStyle: { textAlign: 'left' },
    },
  ]

  const handleSave = () => {
    actionTrigger('onSelect', selectedRoles)
    closeDialog()
  }

  return {
    isDialogShow,
    closeDialog,
    dtColumns,
    allRoles,
    selectedRoles,
    setSelectedRoles,
    handleSave,
  }
}
