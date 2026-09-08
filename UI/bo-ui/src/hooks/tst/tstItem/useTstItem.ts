import { FormBtn } from '@/components'
import {
  DepartmentListSimpleResponse,
  DepartmentSimpleSearchParam,
} from '@/core/dto/system/department.dto'
import { TestItemListResponse } from '@/core/dto/tst/tstItem.dto'
import departmentService from '@/core/services/system/department.service'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useMediumCateTstCd } from '@hooks/tst/testCate/useTstCate'
import { getMessages } from '@utils/shared/common.utils'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

export const useTstItem = () => {
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: {
      tstLargeCateCd: undefined | string
      tstMediumCateCd: undefined | string
      deptCd: undefined | string
      useYn: undefined | boolean | string
      keyword: undefined | string
    }
    searchParam: {
      tstLargeCateCd: undefined | string
      tstMediumCateCd: undefined | string
      deptCd: undefined | string
      useYn: undefined | boolean | string
      keyword: undefined | string
    }
    selectedLargeCd: string
  }>({ version: 2 })

  const { useCodeOptions } = useSystemCode(['TC']) // 대분류 셋팅
  const largeCateOptions = useCodeOptions('TC')
  const [selectedLargeCd, setSelectedLargeCd] = useState<string>('') // 선택된 대분류 저장
  const { mediumCateTstCdList } = useMediumCateTstCd(
    // 선택된 대분류에 따른 중분류 저장
    selectedLargeCd,
    true
  )
  const [selectedTestItem, setSelectedTestItem] =
    useState<TestItemListResponse | null>(null)
  const [activeIndex, setActiveIndex] = useState<number>(0)
  const [copySourceTstCd, setCopySourceTstCd] = useState<string | null>(null)

  // ===== 목록 검색 조건 데이터 =====
  const largeOptions = useMemo(
    () => [
      { label: '전체', value: '' }, // 전체 옵션
      ...largeCateOptions,
    ],
    [largeCateOptions]
  )
  const mediumOptions = useMemo(
    () => [
      { label: '전체', value: '' }, // 전체 옵션
      ...(mediumCateTstCdList ?? []).map(item => ({
        label: item.cateNm,
        value: item.tstMediumCateCd,
      })),
    ],
    [mediumCateTstCdList]
  )

  const useYnInputData = useMemo(
    () => [
      { txt: '전체', val: '' },
      { txt: '사용', val: true },
      { txt: '미사용', val: false },
    ],
    []
  )

  // ===== 검사부서 select box option 검색 =====
  const [deptOptions, setDeptOptions] = useState([{ label: '전체', value: '' }])
  const { callApi: getSimpleDepartments } = useApi<
    DepartmentSimpleSearchParam,
    DepartmentListSimpleResponse[]
  >({
    api: departmentService.getSimpleDepartments,
    onError: error => {
      console.error('검사부서 조회 실패:', getMessages(error))
      openAlert(
        '오류',
        `검사부서 조회에 실패했습니다.\n${getMessages(error) || '알 수 없는 오류'}`
      )
    },
  })

  const sortDeptTree = useCallback((items: DepartmentListSimpleResponse[]) => {
    // 1) deptCd → item 매핑
    const map = new Map<string, DepartmentListSimpleResponse>()
    items.forEach(item => map.set(item.deptCd, item))

    // 2) deptCd → children 목록 매핑
    const childrenMap = new Map<string, DepartmentListSimpleResponse[]>()
    items.forEach(item => {
      if (!childrenMap.has(item.upDeptCd ?? 'root')) {
        childrenMap.set(item.upDeptCd ?? 'root', [])
      }
      childrenMap.get(item.upDeptCd ?? 'root')!.push(item)
    })

    // 3) 각 children 을 sortOrder 기준으로 정렬
    childrenMap.forEach(list => list.sort((a, b) => a.sortOrder - b.sortOrder))

    const result: DepartmentListSimpleResponse[] = []

    // 실제 root 판단 로직
    const rootNodes = items
      .filter(item => !item.upDeptCd || !map.has(item.upDeptCd))
      .sort((a, b) => a.sortOrder - b.sortOrder) // root 자체도 정렬

    // 4) DFS 로 계층 순서대로 평평하게 출력
    const dfs = (parentCd: string) => {
      const children = childrenMap.get(parentCd)
      if (!children) return

      for (const child of children) {
        result.push(child) // 부모 먼저 push
        dfs(child.deptCd) // 자식 재귀 조회
      }
    }

    rootNodes.forEach(root => {
      result.push(root)
      dfs(root.deptCd)
    })
    return result
  }, [])

  useEffect(() => {
    getSimpleDepartments({ deptTypeCd: 'DT_TS', deptLvls: [3, 4] }).then(
      (res: DepartmentListSimpleResponse[]) => {
        // 순서 정렬
        const sortedDepts = sortDeptTree(res ?? [])
        // 옵션값 세팅
        setDeptOptions([
          { label: '전체', value: '' }, // 전체 옵션
          ...sortedDepts.map(item => ({
            label:
              item.deptLvl === 4
                ? `\u00A0\u00A0\u00A0${item.deptNm}`
                : item.deptNm,
            value: item.deptCd,
          })),
        ])
      }
    )
  }, [setDeptOptions, sortDeptTree])

  // ===== 목록 검색 =====
  const initialSearchValues: {
    tstLargeCateCd: string | undefined
    tstMediumCateCd: string | undefined
    deptCd: string | undefined
    useYn: string | boolean | undefined
    keyword: string | undefined
  } = {
    // 검색 초깃값
    tstLargeCateCd: undefined,
    tstMediumCateCd: undefined,
    deptCd: undefined,
    useYn: undefined,
    keyword: undefined,
  }

  const {
    values,
    searchParam,
    setSearchParams,
    setValues,
    setFieldValue,
    submitForm,
    handleChange,
  } = useSearchForm(initialSearchValues, submitValues => {
    setSearchParams({ ...submitValues })
    setSelectedTestItem(null)
  })

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setValues(draft.values)
      setSearchParams(draft.searchParam)
      setSelectedLargeCd(draft.selectedLargeCd)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values,
      searchParam,
      selectedLargeCd,
    })
  }, [values, searchParam, selectedLargeCd, saveDraft])

  const handleTstLargeCateCdChange = useCallback(
    (e: any) => {
      const tstLargeCateCd = !!e.value ? e.value : undefined
      setFieldValue('tstLargeCateCd', tstLargeCateCd)
      setFieldValue('tstMediumCateCd', undefined) // 대분류 바뀌면 중분류 초기화
      setSelectedLargeCd(tstLargeCateCd)
    },
    [setFieldValue, setSelectedLargeCd]
  )

  const handleTstMediumCateCdChange = useCallback(
    (e: any) => {
      const tstMediumCateCd = !!e.value ? e.value : undefined
      setFieldValue('tstMediumCateCd', tstMediumCateCd)
    },
    [setFieldValue]
  )

  const handleDeptCdChange = useCallback(
    (e: any) => {
      const deptCd = !!e.value ? e.value : undefined
      setFieldValue('deptCd', deptCd)
    },
    [setFieldValue]
  )

  const handleUseYnChange = useCallback(
    (e: any) => {
      const useYn = e.target.value
      setFieldValue('useYn', useYn === '' ? undefined : useYn)
    },
    [setFieldValue]
  )

  // ===== 그리드 =====
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '코드',
        field: 'tstCd',
        style: { width: '80px' },
        sortable: true,
      },
      {
        header: '분류',
        field: 'tstLargeCateNm',
        style: { width: '80px' },
        sortable: true,
      },
      {
        header: '검사부서',
        field: 'deptNm',
        style: { width: '100px' },
        sortable: true,
      },
      {
        header: '검사명(GC)',
        field: 'tstNm',
        style: { width: '200px', textAlign: 'left' },
        sortable: true,
      },
    ],
    []
  )

  // 그리드 빈 메시지
  const gridEmptyMessage = useCallback(() => customEmptyMessageThin(), [])

  // 신규 버튼 핸들러
  const handleNew = useCallback(() => {
    setCopySourceTstCd(null)
    setSelectedTestItem(null)
    setActiveIndex(0)
  }, [setSelectedTestItem, setActiveIndex])

  // 복사 버튼 핸들러
  const handleCopy = useCallback(() => {
    if (!selectedTestItem?.tstCd) return
    setCopySourceTstCd(selectedTestItem.tstCd)
    setSelectedTestItem(null)
    setActiveIndex(0)
  }, [selectedTestItem])

  // 복사 상태 초기화
  const clearCopySource = useCallback(() => {
    setCopySourceTstCd(null)
  }, [])

  const topBtns: FormBtn[] = useMemo(
    () => [
      { key: 'add', action: handleNew, authorities: ['AU_BOM'] },
      {
        key: 'add',
        txt: '복사',
        action: handleCopy,
        disabled: !selectedTestItem,
        authorities: ['AU_BOM'],
      },
    ],
    [handleNew, handleCopy, selectedTestItem]
  )

  // 검색 폼 초기화 (검색 확정값까지 리셋해 즉시 재조회)
  const handleInitializeSearch = useCallback(() => {
    setValues(initialSearchValues)
    setSearchParams({ ...initialSearchValues })
    setSelectedLargeCd('')
    setSelectedTestItem(null)
  }, [setValues, setSearchParams])

  // ===== Tab 이벤트 =====
  const handleTabChange = useCallback(
    (e: any) => {
      setActiveIndex(e.index)
    },
    [setActiveIndex]
  )

  // 부속코드 탭(index 6)이 활성화된 상태에서 tstSubYn=false인 항목 선택 시 기본정보 탭으로 초기화
  const resetTabIndexIfNeeded = useCallback(
    (newItem: TestItemListResponse | null) => {
      if (activeIndex === 6 && !newItem?.tstSubYn) {
        setActiveIndex(0)
      }
    },
    [activeIndex]
  )

  return {
    mediumOptions,
    largeOptions,
    values,
    searchParam,
    submitForm,
    handleInitializeSearch,
    useYnInputData,
    dtColumns,
    gridEmptyMessage,
    selectedTestItem,
    topBtns,
    setSelectedTestItem,
    activeIndex,
    handleTabChange,
    resetTabIndexIfNeeded,
    handleTstLargeCateCdChange,
    handleTstMediumCateCdChange,
    deptOptions,
    handleDeptCdChange,
    handleUseYnChange,
    handleChange,
    copySourceTstCd,
    clearCopySource,
  }
}
