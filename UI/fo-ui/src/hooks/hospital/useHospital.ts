import type { HospitalCommand, HospitalResponse } from '@/core/dto/hospital.dto'
import hospitalService from '@/core/services/hospital.service'
import { useCallback, useEffect, useState } from 'react'

const useHospital = () => {
  const [hospitalList, setHospitalList] = useState<HospitalResponse[]>([])
  const [loading, setLoading] = useState(false)

  const fetchList = useCallback(async () => {
    try {
      setLoading(true)
      const res = await hospitalService.getList()
      setHospitalList(res.data)
    } catch (e) {
      console.error(e)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchList()
  }, [fetchList])

  const handleCreate = async (body: HospitalCommand) => {
    await hospitalService.create(body)
    await fetchList()
  }

  const handleUpdate = async (custMstId: string, body: HospitalCommand) => {
    await hospitalService.update(custMstId, body)
    await fetchList()
  }

  return {
    hospitalList,
    loading,
    fetchList,
    handleCreate,
    handleUpdate,
  }
}

export default useHospital
