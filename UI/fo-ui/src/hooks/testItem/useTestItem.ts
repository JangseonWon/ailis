import { useState, useEffect, useMemo, useRef } from 'react'
import { useTranslation } from 'react-i18next'
import type { PaginatorPageChangeEvent } from 'primereact/paginator'
import testItemService from '@/core/services/testItem.service'
import attachmentService from '@/core/services/attachment.service'
import type { TestItemSimpleDto, TestItemFoDetailDto } from '@/core/dto/testItem.dto'
import type { AttachedFileDto } from '@/core/dto/attachment.dto'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import { useTstCate } from '@/hooks/testItem/useTstCate'

type TestItemListItem = {
  id: string
  title: string
  testCode: string
  insuranceCode: string
  tstDayweek: string | null
  tstTatday: number | null
  isOpenGenome: boolean
  isOpenLabs: boolean
  custTstCd: string | null
  custTstNm: string | null
}

function mapToListItem(dto: TestItemSimpleDto): TestItemListItem {
  return {
    id: dto.tstCd,
    title: dto.tstNm,
    testCode: dto.tstCd,
    insuranceCode: dto.insuCd ?? '-',
    tstDayweek: dto.tstDayweek,
    tstTatday: dto.tstTatday,
    isOpenGenome: dto.isOpenGenome,
    isOpenLabs: dto.isOpenLabs,
    custTstCd: dto.custTstCd,
    custTstNm: dto.custTstNm,
  }
}

function mapToLabsListItem(dto: TestItemSimpleDto): TestItemListItem {
  return {
    id: dto.tstCd,
    title: dto.custTstNm ?? dto.tstNm,
    testCode: dto.custTstCd ?? dto.tstCd,
    insuranceCode: dto.insuCd ?? '-',
    tstDayweek: dto.tstDayweek,
    tstTatday: dto.tstTatday,
    isOpenGenome: dto.isOpenGenome,
    isOpenLabs: dto.isOpenLabs,
    custTstCd: dto.custTstCd,
    custTstNm: dto.custTstNm,
  }
}

const KO_DAYS = ['월', '화', '수', '목', '금', '토', '일']
const EN_DAYS = ['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN']

export function formatDayweek(dayweek: string | null | undefined, isEn: boolean): string {
  if (!dayweek) return '-'
  const names = isEn ? EN_DAYS : KO_DAYS
  const sep = isEn ? ' ' : ', '

  const activeIndices = dayweek.split('').reduce<number[]>((acc, c, i) => {
    if (c === 'Y') acc.push(i)
    return acc
  }, [])

  if (activeIndices.length === 0) return '-'

  const groups: number[][] = []
  let current: number[] = [activeIndices[0]]
  for (let i = 1; i < activeIndices.length; i++) {
    if (activeIndices[i] === activeIndices[i - 1] + 1) {
      current.push(activeIndices[i])
    } else {
      groups.push(current)
      current = [activeIndices[i]]
    }
  }
  groups.push(current)

  return groups
    .map((g) => (g.length >= 2 ? `${names[g[0]]}-${names[g[g.length - 1]]}` : names[g[0]]))
    .join(sep)
}

export function useTestItem(selectListItem: string | null, lang: string) {
  const { t } = useTranslation('page/TestManual')
  const [rows] = useState(10)

  // --- genome list state ---
  const [list, setList] = useState<TestItemListItem[]>([])
  const [total, setTotal] = useState(0)
  const [first, setFirst] = useState(0)
  const [isLoading, setIsLoading] = useState(false)
  const [isLoaded, setIsLoaded] = useState(false)

  // --- labs list state ---
  const [labsList, setLabsList] = useState<TestItemListItem[]>([])
  const [labsTotal, setLabsTotal] = useState(0)
  const [labsFirst, setLabsFirst] = useState(0)
  const [isLabsLoading, setIsLabsLoading] = useState(false)
  const [isLabsLoaded, setIsLabsLoaded] = useState(false)

  const [selectedLargeCd, setSelectedLargeCd] = useState('')
  const [selectedMediumCd, setSelectedMediumCd] = useState('')
  const [selectedKeyword, setSelectedKeyword] = useState('')

  const [appliedLargeCd, setAppliedLargeCd] = useState('')
  const [appliedMediumCd, setAppliedMediumCd] = useState('')
  const [appliedKeyword, setAppliedKeyword] = useState('')

  const { useCodeOptions, getSystemCodeName } = useSystemCode(['TC', 'TM'])
  const tcOptions = useCodeOptions('TC')
  const largeCateOptions = useMemo(
    () => [{ label: t('filter.all'), value: '' }, ...tcOptions],
    [tcOptions, t],
  )

  const { mediumCateList } = useTstCate(selectedLargeCd || undefined)
  const mediumCateOptions = useMemo(
    () => [
      { label: t('filter.all'), value: '' },
      ...mediumCateList.map((c) => ({ label: c.cateNm, value: c.tstMediumCateCd })),
    ],
    [mediumCateList, t],
  )

  useEffect(() => {
    const page = Math.floor(first / rows)
    setIsLoading(true)
    testItemService
      .getSimpleList({
        page,
        size: rows,
        tstLargeCateCd: appliedLargeCd || undefined,
        tstMediumCateCd: appliedMediumCd || undefined,
        keyword: appliedKeyword || undefined,
        useYn: true,
      })
      .then((res) => {
        setList((res.data.content ?? []).map(mapToListItem))
        setTotal(res.data.totalElements)
        setIsLoaded(true)
      })
      .finally(() => setIsLoading(false))
  }, [first, rows, appliedLargeCd, appliedMediumCd, appliedKeyword])

  useEffect(() => {
    const page = Math.floor(labsFirst / rows)
    setIsLabsLoading(true)
    testItemService
      .getLabsSimpleList({
        page,
        size: rows,
        tstLargeCateCd: appliedLargeCd || undefined,
        tstMediumCateCd: appliedMediumCd || undefined,
        keyword: appliedKeyword || undefined,
      })
      .then((res) => {
        setLabsList((res.data.content ?? []).map(mapToLabsListItem))
        setLabsTotal(res.data.totalElements)
        setIsLabsLoaded(true)
      })
      .finally(() => setIsLabsLoading(false))
  }, [labsFirst, rows, appliedLargeCd, appliedMediumCd, appliedKeyword])

  const onPageChange = (event: PaginatorPageChangeEvent) => {
    setFirst(event.first)
  }

  const onLabsPageChange = (event: PaginatorPageChangeEvent) => {
    setLabsFirst(event.first)
  }

  const handleLargeCdChange = (value: string) => {
    setSelectedLargeCd(value)
    setSelectedMediumCd('')
  }

  const handleSearch = () => {
    setAppliedLargeCd(selectedLargeCd)
    setAppliedMediumCd(selectedMediumCd)
    setAppliedKeyword(selectedKeyword)
    setFirst(0)
    setLabsFirst(0)
  }

  const handleSearchWithKeyword = (kw: string) => {
    setSelectedKeyword(kw)
    setAppliedLargeCd(selectedLargeCd)
    setAppliedMediumCd(selectedMediumCd)
    setAppliedKeyword(kw)
    setFirst(0)
    setLabsFirst(0)
  }

  const handleReset = () => {
    setSelectedLargeCd('')
    setSelectedMediumCd('')
    setSelectedKeyword('')
    setAppliedLargeCd('')
    setAppliedMediumCd('')
    setAppliedKeyword('')
    setFirst(0)
    setLabsFirst(0)
  }

  // --- detail state ---
  const [detail, setDetail] = useState<TestItemFoDetailDto | null>(null)
  const [cntnAttachments, setCntnAttachments] = useState<AttachedFileDto[]>([])
  const [containerImageUrl, setContainerImageUrl] = useState<string | null>(null)
  const [isDetailLoading, setIsDetailLoading] = useState(false)
  const blobUrlRef = useRef<string | null>(null)

  useEffect(() => {
    if (!selectListItem) {
      setDetail(null)
      setCntnAttachments([])
      setContainerImageUrl(null)
      return
    }

    const load = async () => {
      setIsDetailLoading(true)
      try {
        const res = await testItemService.getDetail(selectListItem, lang)
        const data = res.data
        setDetail(data)
        setCntnAttachments([])

        if (data.cntnFileId) {
          const atchRes = await attachmentService.getByGroupId(data.cntnFileId)
          setCntnAttachments(atchRes.data)
          const first = atchRes.data?.[0]
          if (first?.attachedFileId) {
            await handleDownload(first.attachedFileId)
          }
        }
      } catch (e) {
        console.error(e)
      } finally {
        setIsDetailLoading(false)
      }
    }

    load()
  }, [selectListItem, lang])

  const handleDownload = async (attachedFileId: string) => {
    if (blobUrlRef.current) {
      URL.revokeObjectURL(blobUrlRef.current)
      blobUrlRef.current = null
    }
    setContainerImageUrl(null)
    try {
      const dlRes = await attachmentService.downloadFile(attachedFileId)
      const url = URL.createObjectURL(dlRes.data)
      blobUrlRef.current = url
      setContainerImageUrl(url)
    } catch {
      setContainerImageUrl(null)
    }
  }

  useEffect(() => {
    return () => {
      if (blobUrlRef.current) {
        URL.revokeObjectURL(blobUrlRef.current)
      }
    }
  }, [])

  return {
    // genome list
    list,
    total,
    first,
    rows,
    onPageChange,
    isLoading,
    isLoaded,
    // labs list
    labsList,
    labsTotal,
    labsFirst,
    onLabsPageChange,
    isLabsLoading,
    isLabsLoaded,
    largeCateOptions,
    mediumCateOptions,
    selectedLargeCd,
    selectedMediumCd,
    selectedKeyword,
    setSelectedKeyword,
    handleLargeCdChange,
    setSelectedMediumCd,
    handleSearch,
    handleSearchWithKeyword,
    handleReset,
    // detail
    detail,
    cntnAttachments,
    containerImageUrl,
    isDetailLoading,
    getSystemCodeName,
  }
}
