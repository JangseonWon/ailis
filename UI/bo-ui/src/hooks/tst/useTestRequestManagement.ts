import { TstItemListSearchParam } from '@/core/dto/tst/testRequest.dto'
import testRequestService from '@/core/services/tst/testRequest.service'
import departmentService from '@/core/services/system/department.service'
import { DepartmentListSimpleResponse, DepartmentSimpleSearchParam } from '@/core/dto/system/department.dto'
import useApi from '@hooks/shared/api/useApi'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@/hooks/shared/useSearchForm'
import { handleIdNmAutoCompleteChange } from '@/hooks/shared/autoCompleteFieldHandlers'
import { formatDateToYmd } from '@utils/shared/date.utils'
import dayjs from 'dayjs'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

const initialSearchValues: TstItemListSearchParam = {
  startTstReqDt: dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
  endTstReqDt: dayjs().format('YYYY-MM-DD'),
  startTstReqNo: null,
  endTstReqNo: null,
  deptCd: null,
  deptCds: [],
  custCdNm: null,
  custCd: null,
  custCds: [],
  patNm: null,
  directAcctCd: null,
  directAcctNm: null,
  directAcctCdNm: null,
  hospChartNo: null,
  creator: null,
  creatorNm: null,
  creatorIdNm: null,
  empUserId: null,
  empUserNm: null,
  empUserIdNm: null,
  salsTeamCd: null,
  reqDivCd: null,
  tstDeptCd: null,
  wrklstCds: [],
  tstCd: null,
  genomeRegNo: null,
}

const allOption = { label: '전체', value: '' }

const advancedSearchKeys = [
  'salsTeamCd',
  'empUserId',
  'empUserNm',
  'empUserIdNm',
  'creator',
  'creatorNm',
  'creatorIdNm',
  'hospChartNo',
  'tstDeptCd',
  'reqDivCd',
  'wrklstCds',
  'tstCd',
  'tstCds',
  'genomeRegNo',
] as const

const omitAdvancedSearchValues = (
  values: TstItemListSearchParam
): TstItemListSearchParam => {
  const nextValues: Partial<TstItemListSearchParam> = { ...values }
  advancedSearchKeys.forEach(key => {
    delete nextValues[key]
  })
  return nextValues as TstItemListSearchParam
}

export const useTestRequestManagement = () => {
  const [salesOfficeOptions, setSalesOfficeOptions] = useState<any[]>([])
  const [tstDeptOptions, setTstDeptOptions] = useState<any[]>([{ label: '전체', value: '' }])
  const [creatorIdNmDisplay, setCreatorIdNmDisplay] = useState('')
  const [empUserIdNmDisplay, setEmpUserIdNmDisplay] = useState('')
  const [directCdNmDisplay, setDirectCdNmDisplay] = useState('')
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')
  const [tstCdDisplay, setTstCdDisplay] = useState('')
  const [wrklstOptions, setWrklstOptions] = useState<{ label: string; value: string }[]>([])

  const { useCodeOptions } = useSystemCode(['RQDV', 'SLTM'])
  const tstReqDivOptions = [allOption, ...useCodeOptions('RQDV')]
  const salsTeamOptions = [allOption, ...useCodeOptions('SLTM')]

  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: TstItemListSearchParam
    searchParam: TstItemListSearchParam
    creatorIdNmDisplay: string
    empUserIdNmDisplay: string
    directCdNmDisplay: string
    custCdNmDisplay: string
    tstCdDisplay: string
  }>({ version: 3 })

  const {
    searchParam,
    values,
    handleChange: formikHandleChange,
    handleReset,
    formik,
    setSearchParamOnly,
    setValues,
  } = useSearchForm(initialSearchValues, () => {})

  const submitForm = useCallback(
    (includeAdvanced = true) => {
      const submitValues = includeAdvanced
        ? formik.values
        : omitAdvancedSearchValues(formik.values)
      setSearchParamOnly(submitValues)
    },
    [formik.values, setSearchParamOnly]
  )

  const getVisibleSearchParam = useCallback(
    (
      params: TstItemListSearchParam = searchParam,
      includeAdvanced = true
    ) => (includeAdvanced ? params : omitAdvancedSearchValues(params)),
    [searchParam]
  )

  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setSearchParamOnly(draft.searchParam)
      setValues(draft.values)
      setCreatorIdNmDisplay(draft.creatorIdNmDisplay)
      setEmpUserIdNmDisplay(draft.empUserIdNmDisplay)
      setDirectCdNmDisplay(draft.directCdNmDisplay)
      setCustCdNmDisplay(draft.custCdNmDisplay)
      setTstCdDisplay(draft.tstCdDisplay ?? '')
    }
    isDraftReadyRef.current = true
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values,
      searchParam,
      creatorIdNmDisplay,
      empUserIdNmDisplay,
      directCdNmDisplay,
      custCdNmDisplay,
      tstCdDisplay,
    })
  }, [
    values,
    searchParam,
    creatorIdNmDisplay,
    empUserIdNmDisplay,
    directCdNmDisplay,
    custCdNmDisplay,
    tstCdDisplay,
    saveDraft,
  ])

  // 날짜 핸들러 (Date → 'YYYY-MM-DD' 변환)
  const handleChange = useCallback(
    (
      e:
        | React.ChangeEvent<HTMLInputElement>
        | { target: { name: string; value: any } }
    ) => {
      if (e.target.value instanceof Date) {
        const formattedDate = formatDateToYmd(e.target.value)
        formik.setFieldValue(e.target.name, formattedDate)
      } else {
        formikHandleChange(e as React.ChangeEvent<HTMLInputElement>)
      }
    },
    [formik, formikHandleChange]
  )

  // 등록자 자동완성 핸들러
  const creatorIdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setCreatorIdNmDisplay(
          `${e.selectedItem.userId} - ${e.selectedItem.userNm}`
        )
        formik.setFieldValue('creator', e.selectedItem.userId)
        formik.setFieldValue('creatorNm', e.selectedItem.userNm)
        formik.setFieldValue('creatorIdNm', null)
      } else {
        setCreatorIdNmDisplay(e.value)
        formik.setFieldValue('creatorIdNm', e.value)
        formik.setFieldValue('creator', null)
        formik.setFieldValue('creatorNm', null)
      }
    },
    [formik]
  )

  // 영업담당자 자동완성 핸들러
  const empUserIdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      handleIdNmAutoCompleteChange(e, {
        setDisplay: setEmpUserIdNmDisplay,
        setFieldValue: formik.setFieldValue,
        idField: 'empUserId',
        nmField: 'empUserNm',
        keywordField: 'empUserIdNm',
        keywordClearValue: null,
        emptyValue: null,
      })
    },
    [formik]
  )

  // 직접거래처 자동완성 핸들러
  const directCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      handleIdNmAutoCompleteChange(e, {
        setDisplay: setDirectCdNmDisplay,
        setFieldValue: formik.setFieldValue,
        idField: 'directAcctCd',
        nmField: 'directAcctNm',
        keywordField: 'directAcctCdNm',
        selectedIdKey: 'directAcctCd',
        selectedNmKey: 'directAcctNm',
        keywordClearValue: null,
        emptyValue: null,
      })
    },
    [formik]
  )

  // 검사코드 자동완성 핸들러
  const tstCdAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setTstCdDisplay(`${e.selectedItem.tstCd} - ${e.selectedItem.tstNm}`)
        formik.setFieldValue('tstCd', e.selectedItem.tstCd)
      } else {
        setTstCdDisplay(e.value)
        formik.setFieldValue('tstCd', null)
      }
    },
    [formik]
  )

  // 워크리스트 멀티셀렉 핸들러
  const handleWrklstCdsChange = useCallback(
    (value: string[]) => {
      formik.setFieldValue('wrklstCds', value)
    },
    [formik]
  )

  // 재수탁거래처 자동완성 핸들러
  const custCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      handleIdNmAutoCompleteChange(e, {
        setDisplay: setCustCdNmDisplay,
        setFieldValue: formik.setFieldValue,
        idField: 'custCd',
        keywordField: 'custCdNm',
        selectedIdKey: 'custCd',
        selectedNmKey: 'custNm',
        keywordClearValue: null,
        emptyValue: null,
      })
    },
    [formik]
  )

  // 검사부서 트리 정렬
  const sortDeptTree = useCallback((items: DepartmentListSimpleResponse[]) => {
    const map = new Map<string, DepartmentListSimpleResponse>()
    items.forEach(item => map.set(item.deptCd, item))

    const childrenMap = new Map<string, DepartmentListSimpleResponse[]>()
    items.forEach(item => {
      const key = item.upDeptCd ?? 'root'
      if (!childrenMap.has(key)) childrenMap.set(key, [])
      childrenMap.get(key)!.push(item)
    })
    childrenMap.forEach(list => list.sort((a, b) => a.sortOrder - b.sortOrder))

    const result: DepartmentListSimpleResponse[] = []
    const rootNodes = items
      .filter(item => !item.upDeptCd || !map.has(item.upDeptCd))
      .sort((a, b) => a.sortOrder - b.sortOrder)

    const dfs = (parentCd: string) => {
      const children = childrenMap.get(parentCd)
      if (!children) return
      for (const child of children) {
        result.push(child)
        dfs(child.deptCd)
      }
    }
    rootNodes.forEach(root => {
      result.push(root)
      dfs(root.deptCd)
    })
    return result
  }, [])

  // 검사부서 목록 조회 api
  const { callApi: getSimpleDepartments } = useApi<
    DepartmentSimpleSearchParam,
    DepartmentListSimpleResponse[]
  >({ api: departmentService.getSimpleDepartments })

  // 검사부서 옵션 로드
  useEffect(() => {
    getSimpleDepartments({ deptTypeCd: 'DT_TS', deptLvls: [3, 4] }).then(
      (res: DepartmentListSimpleResponse[]) => {
        const sorted = sortDeptTree(res ?? [])
        setTstDeptOptions([
          allOption,
          ...sorted.map(item => ({
            label:
              item.deptLvl === 4
                ? `\u00A0\u00A0\u00A0${item.deptNm}`
                : item.deptNm,
            value: item.deptCd,
          })),
        ])
      }
    )
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  // 영업소 멀티셀렉 핸들러
  const handleDeptCdsChange = useCallback(
    (value: string[]) => {
      formik.setFieldValue('deptCds', value)
    },
    [formik]
  )

  // 영업소 옵션 로드
  useEffect(() => {
    const fetchSalesOffices = async () => {
      try {
        const response = await testRequestService.getSalesOffices()
        const options = response.data
          .map(office => ({
            label: office.deptNm,
            value: office.deptCd,
          }))
          .sort((a, b) => a.label.localeCompare(b.label))
        setSalesOfficeOptions(options)
      } catch (error) {
        console.error('Failed to fetch sales offices:', error)
      }
    }
    fetchSalesOffices()
  }, [])

  // 워크리스트 심플 목록 로드
  useEffect(() => {
    testRequestService.getWrklstSimpleList({ useYn: true }).then(res => {
      setWrklstOptions(
        (res.data || []).map((item: any) => ({
          label: item.wrklistCd,
          value: item.wrklistCd,
          name: item.wrklistNm,
        }))
      )
    })
  }, [])

  // 영업소가 1개만 반환된 경우(RO_SLCP 등) 자동 선택
  const nonEmptySalesOfficeOptions = useMemo(
    () => salesOfficeOptions,
    [salesOfficeOptions]
  )

  useEffect(() => {
    if (nonEmptySalesOfficeOptions.length === 1 && values.deptCds.length === 0) {
      formik.setFieldValue('deptCds', [nonEmptySalesOfficeOptions[0].value])
    }
  }, [nonEmptySalesOfficeOptions, formik, values.deptCds])

  // isSingleOffice: 영업소 옵션이 1개만 있을 때 (RO_SLCP 등) 드롭다운 비활성화용
  const isSingleOffice = nonEmptySalesOfficeOptions.length === 1

  const handleExcelDownload = useCallback(async (includeAdvanced = true) => {
    const response = await testRequestService.getTstItemExcel(
      getVisibleSearchParam(searchParam, includeAdvanced)
    )
    const url = window.URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `검사의뢰목록_${dayjs().format('YYYYMMDDHHmm')}.xlsx`
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  }, [getVisibleSearchParam, searchParam])

  // 초기화 핸들러
  const handleInitializeSearch = useCallback(() => {
    handleReset()
    setCreatorIdNmDisplay('')
    setEmpUserIdNmDisplay('')
    setDirectCdNmDisplay('')
    setCustCdNmDisplay('')
    setTstCdDisplay('')
    // 영업소가 1개뿐이면 초기화 후에도 해당 영업소 유지
    if (nonEmptySalesOfficeOptions.length === 1) {
      formik.setFieldValue('deptCds', [nonEmptySalesOfficeOptions[0].value])
    }
  }, [handleReset, nonEmptySalesOfficeOptions, formik])

  return {
    searchParam,
    values,
    handleChange,
    submitForm,
    handleInitializeSearch,
    creatorIdNmDisplay,
    creatorIdNmAutoCompleteHandleChange,
    empUserIdNmDisplay,
    empUserIdNmAutoCompleteHandleChange,
    directCdNmDisplay,
    directCdNmAutoCompleteHandleChange,
    custCdNmDisplay,
    custCdNmAutoCompleteHandleChange,
    salesOfficeOptions,
    isSingleOffice,
    tstDeptOptions,
    tstReqDivOptions,
    salsTeamOptions,
    handleExcelDownload,
    getVisibleSearchParam,
    tstCdDisplay,
    tstCdAutoCompleteHandleChange,
    wrklstOptions,
    handleWrklstCdsChange,
    handleDeptCdsChange,
  }
}
