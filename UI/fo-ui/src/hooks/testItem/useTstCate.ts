import { useState, useEffect } from 'react'
import { useApi } from '@/hooks/shared/api/useApi'
import tstCateService from '@/core/services/tstCate.service'
import type { TstCategoryDto } from '@/core/dto/tstCate.dto'

export function useTstCate(largeCd?: string) {
  const [mediumCateList, setMediumCateList] = useState<TstCategoryDto[]>([])

  const { callApi: fetchCategories } = useApi<{ largeCateCd?: string; useYn?: boolean }, TstCategoryDto[]>({
    api: tstCateService.getCategories,
    onSuccess: (data) => setMediumCateList(data ?? []),
    onError: () => setMediumCateList([]),
  })

  useEffect(() => {
    if (!largeCd) {
      setMediumCateList([])
      return
    }
    fetchCategories({ largeCateCd: largeCd, useYn: true })
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [largeCd])

  return { mediumCateList }
}
