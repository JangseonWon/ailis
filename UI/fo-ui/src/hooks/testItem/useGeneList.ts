import { useState, useEffect, useCallback, useRef } from 'react'
import testItemGeneService from '@/core/services/testItemGene.service'
import type { GeneDiseaseDto, GeneSimpleDto } from '@/core/dto/testItemGene.dto'
import type { TestItemSimpleDto } from '@/core/dto/testItem.dto'

const PAGE_SIZE = 4

export function useGeneList(enabled: boolean) {
  const hasLoadedRef = useRef(false)
  const [isInitialized, setIsInitialized] = useState(false)
  const [keyword, setKeyword] = useState('')
  const [appliedKeyword, setAppliedKeyword] = useState<string | undefined>(undefined)
  const [genes, setGenes] = useState<GeneSimpleDto[]>([])
  const [total, setTotal] = useState(0)
  const [first, setFirst] = useState(0)
  const [isLoading, setIsLoading] = useState(false)
  const [expandedGeneCd, setExpandedGeneCd] = useState<string | null>(null)
  const [geneTests, setGeneTests] = useState<Map<string, TestItemSimpleDto[]>>(new Map())
  const [testsLoading, setTestsLoading] = useState<Set<string>>(new Set())
  const [geneDiseases, setGeneDiseases] = useState<Map<string, GeneDiseaseDto[]>>(new Map())

  const loadGenes = useCallback(async (newPage: number, kw?: string) => {
    setIsLoading(true)
    try {
      const res = await testItemGeneService.getFoGenes({ keyword: kw, page: newPage, size: PAGE_SIZE })
      const data = res.data
      setGenes(data.content)
      setTotal(data.totalElements)
      setFirst(newPage * PAGE_SIZE)
    } catch {
      // ignore
    } finally {
      setIsLoading(false)
    }
  }, [])

  useEffect(() => {
    if (!enabled || hasLoadedRef.current) return
    hasLoadedRef.current = true
    setIsInitialized(true)
    loadGenes(0, undefined)
  }, [enabled, loadGenes])

  const handleSearch = useCallback(() => {
    const kw = keyword.trim() || undefined
    setAppliedKeyword(kw)
    setExpandedGeneCd(null)
    loadGenes(0, kw)
  }, [keyword, loadGenes])

  const searchWithKeyword = useCallback((kw: string) => {
    const trimmed = kw.trim() || undefined
    setKeyword(kw)
    setAppliedKeyword(trimmed)
    setExpandedGeneCd(null)
    loadGenes(0, trimmed)
  }, [loadGenes])

  const handleReset = useCallback(() => {
    setKeyword('')
    setAppliedKeyword(undefined)
    setExpandedGeneCd(null)
    loadGenes(0, undefined)
  }, [loadGenes])

  const onPageChange = useCallback(
    (e: { first: number; page: number }) => {
      setFirst(e.first)
      setExpandedGeneCd(null)
      loadGenes(e.page, appliedKeyword)
    },
    [appliedKeyword, loadGenes],
  )

  const toggleExpand = useCallback(
    async (geneCd: string) => {
      if (expandedGeneCd === geneCd) {
        setExpandedGeneCd(null)
        return
      }
      setExpandedGeneCd(geneCd)
      if (geneTests.has(geneCd)) return

      setTestsLoading((prev) => new Set(prev).add(geneCd))
      try {
        const [testsRes, diseasesRes] = await Promise.all([
          testItemGeneService.getTestsByGeneCd(geneCd),
          testItemGeneService.getDiseasesByGeneCd(geneCd),
        ])
        setGeneTests((prev) => new Map(prev).set(geneCd, testsRes.data))
        setGeneDiseases((prev) => new Map(prev).set(geneCd, diseasesRes.data))
      } catch {
        setGeneTests((prev) => new Map(prev).set(geneCd, []))
        setGeneDiseases((prev) => new Map(prev).set(geneCd, []))
      } finally {
        setTestsLoading((prev) => {
          const s = new Set(prev)
          s.delete(geneCd)
          return s
        })
      }
    },
    [expandedGeneCd, geneTests],
  )

  return {
    keyword,
    setKeyword,
    genes,
    total,
    first,
    rows: PAGE_SIZE,
    onPageChange,
    isLoading,
    isInitialized,
    expandedGeneCd,
    geneTests,
    geneDiseases,
    testsLoading,
    handleSearch,
    handleReset,
    searchWithKeyword,
    toggleExpand,
  }
}
