import { useState, useEffect } from 'react'
import testItemGeneService from '@/core/services/testItemGene.service'
import type { TestItemGeneDto } from '@/core/dto/testItemGene.dto'

export function useTestItemGene(tstCd: string | null, lang: string) {
  const [genes, setGenes] = useState<TestItemGeneDto[]>([])
  const [isGeneLoading, setIsGeneLoading] = useState(false)

  useEffect(() => {
    if (!tstCd) {
      setGenes([])
      setIsGeneLoading(false)
      return
    }
    const load = async () => {
      setIsGeneLoading(true)
      try {
        const res = await testItemGeneService.getSimpleGenesByTest(tstCd, lang)
        setGenes(res.data ?? [])
      } catch {
        setGenes([])
      } finally {
        setIsGeneLoading(false)
      }
    }
    load()
  }, [tstCd, lang])

  return { genes, isGeneLoading }
}
