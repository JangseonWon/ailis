import { RoleResponse } from '@/core/dto/system/role.dto'
import { SystemCodeMap } from '@/core/dto/system/systemCode.dto'
import { roleService } from '@/core/services/system/role.service'
import systemCodeService from '@/core/services/system/systemCode.service'
import { useEffect, useState } from 'react'

export const useRoleManagement = () => {
  const [roles, setRoles] = useState<RoleResponse[]>([])
  const [codes, setCodes] = useState<SystemCodeMap>({})

  useEffect(() => {
    fetchRoles()
    fetchCodes()
  }, [])

  const fetchRoles = async () => {
    try {
      const response = await roleService.getRoles()
      setRoles(response.data)
    } catch (error) {
      console.error('Error fetching roles:', error)
    }
  }

  const fetchCodes = async () => {
    try {
      const response = await systemCodeService.getSystemCodes(['AU', 'RO'])
      setCodes(response.data)
    } catch (error) {
      console.error('Error fetching codes:', error)
    }
  }

  const handleSave = async (updatedRoles: RoleResponse[]) => {
    try {
      for (const role of updatedRoles) {
        await roleService.registerRole({
          roleAuthMpgId: role.roleAuthMpgId,
          roleCd: role.roleCd,
          roleTypeCd: role.roleTypeCd,
          authCdList: role.authCdList,
          roleDivCd: role.roleDivCd,
        })
      }
      alert('저장되었습니다.')
      await fetchRoles() // Refresh data after save
    } catch (error) {
      console.error('Error saving roles:', error)
      alert('저장에 실패했습니다.')
    }
  }

  return {
    roles,
    setRoles,
    codes,
    handleSave,
  }
}
