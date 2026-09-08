import { RoleResponse } from '@/core/dto/system/role.dto'
import { SystemCodeMap } from '@/core/dto/system/systemCode.dto'
import { roleService } from '@/core/services/system/role.service'
import systemCodeService from '@/core/services/system/systemCode.service'
import useDialog from '@/hooks/shared/useDialog'
import { DialogType } from '@enums/shared/common.enums'
import { useCallback, useRef, useState } from 'react'

const toAuthKey = (authCdList: string[]) => [...authCdList].sort().join(',')

export const useRoleManagement = () => {
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const [roles, setRoles] = useState<RoleResponse[]>([])
  const [codes, setCodes] = useState<SystemCodeMap>({})
  const originalAuthKeysRef = useRef<Map<string, string>>(new Map())

  const snapshotOriginals = (fetchedRoles: RoleResponse[]) => {
    originalAuthKeysRef.current = new Map(
      fetchedRoles.map(role => [role.roleCd, toAuthKey(role.authCdList)])
    )
  }

  const fetchRoles = async () => {
    const response = await roleService.getRoles()
    setRoles(response.data)
    snapshotOriginals(response.data)
  }

  const fetchAll = useCallback(async () => {
    try {
      const [rolesRes, codesRes] = await Promise.all([
        roleService.getRoles(),
        systemCodeService.getSystemCodes(['AU', 'RO']),
      ])
      setCodes(codesRes.data)
      setRoles(rolesRes.data)
      snapshotOriginals(rolesRes.data)
    } catch (error) {
      console.error('Error fetching data:', error)
    }
  }, [])

  const addRole = useCallback((roleCd: string) => {
    setRoles(prev => {
      if (prev.some(role => role.roleCd === roleCd)) return prev
      return [
        ...prev,
        {
          roleCd,
          roleDivCd: null,
          roleTypeCd: 'BASC',
          authCdList: [],
        },
      ]
    })
  }, [])

  const handleSave = async (updatedRoles: RoleResponse[]) => {
    const changedRoles = updatedRoles.filter(
      role =>
        !role.roleAuthMpgId ||
        originalAuthKeysRef.current.get(role.roleCd) !==
          toAuthKey(role.authCdList)
    )
    if (changedRoles.length === 0) {
      openAlert('알림', '변경사항이 없습니다.')
      return
    }
    try {
      for (const role of changedRoles) {
        await roleService.registerRole({
          roleAuthMpgId: role.roleAuthMpgId,
          roleCd: role.roleCd,
          roleTypeCd: role.roleTypeCd,
          authCdList: role.authCdList,
          roleDivCd: role.roleDivCd,
        })
      }
      openAlert('성공', '저장되었습니다.')
      await fetchRoles() // Refresh data after save
    } catch (error) {
      console.error('Error saving roles:', error)
      openAlert('오류', '저장에 실패했습니다.')
    }
  }

  return {
    roles,
    setRoles,
    codes,
    addRole,
    handleSave,
    fetchAll,
  }
}
