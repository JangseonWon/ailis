import type { HpLoginUserCommand, HpLoginUserResponse } from '@/core/dto/hpLoginUser.dto'
import hpLoginUserService from '@/core/services/hpLoginUser.service'
import { useCallback, useEffect, useState } from 'react'

type SearchParams = {
  loginNm?: string
  loginId?: string
  useYn?: boolean
}

const useSettings = () => {
  const [hpLoginUserList, setHpLoginUserList] = useState<HpLoginUserResponse[]>([])
  const [loading, setLoading] = useState(false)

  const fetchHpLoginUserList = useCallback(async (params?: SearchParams) => {
    try {
      setLoading(true)
      const res = await hpLoginUserService.getHpLoginUserList({ page: 0, size: 100, ...params })
      setHpLoginUserList(res.data.content)
    } catch (e) {
      console.error(e)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchHpLoginUserList({ useYn: true })
  }, [fetchHpLoginUserList])

  const handleCreate = async (form: HpLoginUserCommand) => {
    await hpLoginUserService.createHpLoginUser(form)
    await fetchHpLoginUserList()
  }

  const handleUpdate = async (hpLoginUserId: string, form: HpLoginUserCommand) => {
    await hpLoginUserService.updateHpLoginUser(hpLoginUserId, form)
    await fetchHpLoginUserList()
  }

  return {
    hpLoginUserList,
    loading,
    search: fetchHpLoginUserList,
    handleCreate,
    handleUpdate,
  }
}

export default useSettings
