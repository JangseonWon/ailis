import { FormBtn } from '@/components'
import {
  CreateEstimateCommand,
  DeleteEstimateResponse,
  EstimateItemCommand,
  EstimateItemResponse,
  EstimateResponse,
  UpdateEstimateCommand,
} from '@/core/dto/bill/estimate.dto'
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import {
  DepartmentListSimpleResponse,
  DepartmentSimpleSearchParam,
} from '@/core/dto/system/department.dto'
import estimateService from '@/core/services/bill/estimate.service'
import departmentService from '@/core/services/system/department.service'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import {
  formatKrwAmount,
  getMessages,
  parseKrwAmount,
} from '@utils/shared/common.utils'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

// 날짜 컨버팅
const toYmdString = (date: Date) => {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

const validationSchema = Yup.object({
  docType: Yup.string().required('문서유형은 필수입니다.'),
  regDt: Yup.string().required('등록일시는 필수입니다.'),
  title: Yup.string().required('제목은 필수입니다.'),
})

const initialValues: CreateEstimateCommand = {
  docType: '',
  regDt: dayjs().format('YYYY-MM-DD'),
  title: '',
  receiver: '',
  reference: '',
  writerEmpNo: '',
  deptCd: '',
  remark: '',
  note: '',
  items: [],
}

export const useEstimate = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: {
      startDt: string
      endDt: string
      receiver: string
      reference: string
    }
    searchParam: {
      startDt: string
      endDt: string
      receiver: string
      reference: string
    }
  }>({ version: 1 })

  const emptyMessage = useCallback(() => customEmptyMessageThin(), [])
  const [editMode, setEditMode] = useState<boolean>(false)
  const [refreshKey, setRefreshKey] = useState(0)
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const [estimateDetail, setEstimateDetail] = useState<
    EstimateItemResponse[] | null
  >(null)
  const [selectedEstimate, setSelectedEstimate] =
    useState<EstimateResponse | null>(null)
  const [estimateItems, setEstimateItems] = useState<EstimateItemCommand[]>([])
  const [isItemsModified, setIsItemsModified] = useState<boolean>(false)

  // api 선언
  const { callApi: createEstimate } = useApi({
    api: estimateService.createEstimate,
    onSuccess: () => {
      openAlert('등록 완료', '견적서가 등록되었습니다.')
      setRefreshKey(prevState => prevState + 1)
      setSelectedEstimate(null)
      setEstimateItems([])
    },
  })
  const { callApi: updateEstimate } = useApi<
    { estimateId: string; body: UpdateEstimateCommand },
    EstimateResponse
  >({
    api: estimateService.updateEstimate,
    onSuccess: () => {
      openAlert('수정 완료', '견적서가 수정되었습니다.')
      setRefreshKey(prevState => prevState + 1)
      setSelectedEstimate(null)
      setEstimateItems([])
      formik.resetForm({ values: initialValues })
      setEditMode(false)
      setIsItemsModified(false)
    },
  })

  const { callApi: deleteEstimate } = useApi<string, DeleteEstimateResponse>({
    api: estimateService.deleteEstimate,
    onSuccess: () => {
      openAlert('삭제 완료', '견적서가 삭제되었습니다.')
      setRefreshKey(prevState => prevState + 1)
      setSelectedEstimate(null)
      setEditMode(false)
      setEstimateItems([])
      setEstimateDetail([])
      setIsItemsModified(false)
      formik.resetForm({ values: initialValues })
    },
  })

  const { callApi: getEstimateDetail } = useApi<string, EstimateResponse>({
    api: estimateService.getEstimateDetail,
    onSuccess: data => {
      setEstimateDetail(data.items)
      setEstimateItems(
        data.items?.map(item => ({
          ...item,
        })) || []
      )
    },
  })

  const [deptOption, setDeptOption] = useState([{ label: '선택', value: '' }])

  const { callApi: getSimpleDepartment } = useApi<
    DepartmentSimpleSearchParam,
    DepartmentListSimpleResponse[]
  >({
    api: departmentService.getSimpleDepartments,
    onError: error => {
      console.error('검사부서 조회 실패:', getMessages(error))
      openAlert('오류', '검사부서 조회에 실패했습니다.')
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
    getSimpleDepartment({ deptTypeCd: 'DT_SL', deptLvls: [3, 4] }).then(
      (res: DepartmentListSimpleResponse[]) => {
        // 순서 정렬
        const sortedDepts = sortDeptTree(res ?? [])
        // 옵션값 세팅
        setDeptOption([
          { label: '선택', value: '' }, // 전체 옵션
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
  }, [setDeptOption, sortDeptTree])

  const getDeptLabel = (value: string): string => {
    if (value == '') return ''
    const foundOption = deptOption.find(option => option.value === value)
    return foundOption ? foundOption.label : ''
  }

  // 검색 폼 선언
  const searchForm = useSearchForm(
    {
      startDt: '',
      endDt: '',
      // docType: '',
      receiver: '',
      reference: '',
    },
    () => {
      setRefreshKey(prevState => prevState + 1)
    }
  )

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      searchForm.setValues(draft.values)
      searchForm.setSearchParams(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values: searchForm.values,
      searchParam: searchForm.searchParam,
    })
  }, [searchForm.values, searchForm.searchParam, saveDraft])

  // 항목 핸들러
  const resolveAmounts = (row: any) => {
    const supval =
      parseKrwAmount(row.supval) ??
      (parseKrwAmount(row.qnty) ?? 0) * (parseKrwAmount(row.unitPrice) ?? 0)
    const addtax = parseKrwAmount(row.addtax) ?? Math.round(supval / 10)
    return { ...row, supval, addtax, demandCharge: supval + addtax }
  }

  const handleModifiedRows = (modifiedRows: any) => {
    const { updatedRows, createdRows, deletedRows } = modifiedRows

    const hasNoChanges =
      updatedRows.length === 0 &&
      createdRows.length === 0 &&
      deletedRows.length === 0

    if (hasNoChanges) {
      openAlert('오류', '변경된 내용이 없습니다.')
      return
    }

    if (!selectedEstimate && !formik.dirty) {
      openAlert('오류', '상세 정보를 입력해주세요.')
      return
    }

    setIsItemsModified(true)

    const created: any[] = modifiedRows?.createdRows || []
    const updated: any[] = modifiedRows?.updatedRows || []
    const deleted: any[] = modifiedRows?.deletedRows || []

    setEstimateItems(prevItems => {
      let newItems = prevItems ? [...prevItems] : []

      // 1. 삭제된 항목 제거 (dataTableIds로 찾아서 제거)
      if (deleted.length > 0) {
        const deletedDtlIds = deleted.map(item => item.estimateDtlId)
        newItems = newItems.filter(
          (item: any) => !deletedDtlIds.includes(item.estimateDtlId)
        )
      }

      // 2. 수정된 항목 업데이트
      if (updated.length > 0) {
        updated.forEach((updatedItem: any, index: number) => {
          const { dataTableIds, ...itemData } = updatedItem
          if (newItems[index]) {
            newItems[index] = resolveAmounts(itemData)
          }
        })
      }

      // 3. 생성된 항목 추가
      if (created.length > 0) {
        const newCreatedItems = created.map(item => {
          const { dataTableIds, ...itemData } = item
          return resolveAmounts(itemData)
        })
        newItems = [...newItems, ...newCreatedItems]
      }

      return newItems
    })

    if (selectedEstimate) {
      formik.handleSubmit()
    } else {
      openAlert('저장 완료', '상세 정보를 저장해주세요.')
    }
  }

  // 검색 파라미터
  const mergedSearchParam = useMemo(() => {
    const params: any = {
      _refreshKey: refreshKey,
    }
    if (searchForm.searchParam.startDt) {
      params.startDt = toYmdString(new Date(searchForm.searchParam.startDt))
    } else {
      params.startDt = toYmdString(new Date())
    }

    if (searchForm.searchParam.endDt) {
      params.endDt = toYmdString(new Date(searchForm.searchParam.endDt))
    } else {
      params.endDt = toYmdString(new Date())
    }
    // if (searchForm.searchParam.docType) {
    //   params.docType = searchForm.searchParam.docType
    // }
    if (searchForm.searchParam.receiver) {
      params.receiver = searchForm.searchParam.receiver
    }
    if (searchForm.searchParam.reference) {
      params.reference = searchForm.searchParam.reference
    }

    return params
  }, [searchForm.searchParam, refreshKey])

  // formik 선언
  const formik = useFormik({
    initialValues,
    enableReinitialize: true,
    onSubmit: async values => {
      // 1. 입력값 검증(등록 포함)
      try {
        await validationSchema.validate(values, { abortEarly: false })
      } catch (error) {
        if (error instanceof Yup.ValidationError) {
          openAlert(
            '입력값 검증 오류',
            error.errors.map(msg => `• ${msg}`).join('\n')
          )
          return
        }
      }

      // 2. 요청 값 변환
      const payload: CreateEstimateCommand = {
        ...values,
        regDt: values.regDt
          ? typeof values.regDt === 'string'
            ? values.regDt
            : toYmdString(new Date(values.regDt))
          : toYmdString(new Date()),
        items: estimateItems as EstimateItemCommand[],
      }

      if (editMode) {
        if (!formik.dirty && !isItemsModified) {
          openAlert('오류', '변경된 내용이 없습니다.')
          return
        } else if (!selectedEstimate) {
          openAlert('오류', '수정 할 견적서를 선택해주세요.')
          return
        } else {
          openConfirm('수정 확인', '견적서를 수정하시겠습니까?', () => {
            updateEstimate({
              estimateId: selectedEstimate!.estimateId,
              body: payload,
            })
            handleNew()
          })
        }
      } else {
        openConfirm('생성 확인', '견적서를 생성하시겠습니까?', () => {
          createEstimate(payload)
          handleNew()
        })
      }
    },
  })

  // 검색
  const handleSearch = () => {
    setSelectedEstimate(null)
    setIsItemsModified(false)
    setEstimateDetail([])
    setEditMode(false)
    formik.resetForm({ values: initialValues })
    return searchForm.submitForm()
  }

  // 검색 초기화
  const handleResetSearch = useCallback(() => {
    setSelectedEstimate(null)
    setIsItemsModified(false)
    searchForm.handleReset()
    setRefreshKey(prevState => prevState + 1)
    formik.resetForm({ values: initialValues })
    setEstimateDetail([])
  }, [searchForm])

  // 삭제
  const handleDeleteEstimate = useCallback(() => {
    if (!selectedEstimate) {
      openAlert('오류', '삭제할 견적서를 선택해주세요.')
      return
    }
    openConfirm('삭제 확인', '견적서를 삭제하시겠습니까?', () =>
      deleteEstimate(selectedEstimate!.estimateId)
    )
  }, [selectedEstimate, deleteEstimate, openAlert, openConfirm])
  // 출력
  const left = window.screen.width / 2 - 800 / 2
  const top = window.screen.height / 2 - 600 / 2
  const handlePrintEstimate = useCallback(() => {
    if (!selectedEstimate) {
      return
    }
    window.open(
      `/bill/Print?estimateId=${selectedEstimate?.estimateId}&reportType=IK`,
      '_blank',
      `width=1200,height=900,left=${left},top=${top}`
    )
  }, [editMode, selectedEstimate])

  // 등록 핸들러
  const handleNew = useCallback(() => {
    setSelectedEstimate(null)
    setEstimateItems([])
    setEstimateDetail([])
    setEditMode(false)
    setIsItemsModified(false)
    formik.resetForm({ values: initialValues })
  }, [])

  //onChange 핸들러
  const handleSelectChange = useCallback(
    (fieldName: string) => (e: { value: any }) => {
      formik.setFieldValue(fieldName, e.value || null)
    },
    [formik]
  )
  const handleSelectionChange = useCallback((e: any) => {
    setSelectedEstimate(e.value)
    setEstimateItems([])
    setIsItemsModified(false)
    if (e.value) {
      setEditMode(true)
    } else {
      setEditMode(false)
    }
  }, [])
  useEffect(() => {
    // 행 선택 해제 시
    if (!selectedEstimate) {
      setEditMode(false)
      setEstimateItems([])
      setEstimateDetail([])
      setIsItemsModified(false)
      formik.resetForm({ values: initialValues })
      return
    }

    // 행 선택 시
    setEditMode(true)
    formik.resetForm({ values: selectedEstimate })
    getEstimateDetail(selectedEstimate.estimateId)
  }, [selectedEstimate])

  // Colum & TopBtn & Option
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '등록일자',
        field: 'regDt',
        sortable: true,
      },
      {
        header: '문서유형',
        field: 'docType',
        style: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '수신',
        field: 'receiver',
        style: {
          textAlign: 'left',
        },
        sortable: true,
      },
      {
        header: '참조',
        field: 'reference',
        style: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '합계',
        field: 'totalAmt',
        style: { textAlign: 'right' },
        body: rowData => (rowData.totalAmt ?? 0).toLocaleString(),
        sortable: true,
      },
      {
        header: '공급가액',
        field: 'totalSupval',
        style: { textAlign: 'right' },
        body: rowData => (rowData.totalSupval ?? 0).toLocaleString(),
        sortable: true,
      },
      {
        header: '세액',
        field: 'totalAddtax',
        style: { textAlign: 'right' },
        body: rowData => (rowData.totalAddtax ?? 0).toLocaleString(),
        sortable: true,
      },
      {
        header: '비고',
        field: 'remark',
        style: { textAlign: 'right' },
        sortable: true,
      },
      {
        header: '특이사항',
        field: 'note',
        style: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '작성자',
        field: 'writerEmpNo',
        style: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '부서',
        field: 'deptCd',
        style: { textAlign: 'left' },
        body: (rowData: any) => getDeptLabel(rowData.deptCd),
        sortable: true,
      },
    ],
    [getDeptLabel]
  )
  const dtColumns2: EditorColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple',
        style: { width: '36px' },
      },
      {
        header: '항목',
        field: 'item',
        style: { textAlign: 'left', width: '100px' },
        editorType: 'input',
      },
      {
        header: '수량',
        field: 'qnty',
        style: { width: '70px', textAlign: 'right' },
        editorType: 'input',
      },
      {
        header: '단가',
        field: 'unitPrice',
        style: { width: '100px', textAlign: 'right' },
        editorType: 'input',
        body: rowData => formatKrwAmount(rowData.unitPrice),
      },
      {
        header: '공급가액',
        field: 'supval',
        style: { width: '130px', textAlign: 'right' },
        editorType: 'input',
        body: rowData => {
          const supval =
            parseKrwAmount(rowData.supval) ??
            (rowData.qnty ?? 0) * (rowData.unitPrice ?? 0)
          return formatKrwAmount(supval)
        },
      },
      {
        header: '세액',
        field: 'addtax',
        style: { width: '120px', textAlign: 'right' },
        editorType: 'input',
        body: rowData => {
          const supval =
            parseKrwAmount(rowData.supval) ??
            (rowData.qnty ?? 0) * (rowData.unitPrice ?? 0)
          const addtax =
            parseKrwAmount(rowData.addtax) ?? Math.round(supval / 10)
          return formatKrwAmount(addtax)
        },
      },
      {
        header: '합계',
        field: 'demandCharge',
        style: { width: '130px', textAlign: 'right' },
        body: rowData => {
          const supval =
            parseKrwAmount(rowData.supval) ??
            (rowData.qnty ?? 0) * (rowData.unitPrice ?? 0)
          const addtax =
            parseKrwAmount(rowData.addtax) ?? Math.round(supval / 10)
          return formatKrwAmount(supval + addtax)
        },
      },
    ],
    []
  )
  const listTopBtns: FormBtn[] = [
    { key: 'add', txt: '신규등록', action: handleNew, authorities: ['AU_INS'] },
    {
      key: 'add',
      txt: '출력',
      action: handlePrintEstimate,
      authorities: ['AU_INS'],
    },
    { key: 'del', action: handleDeleteEstimate, authorities: ['AU_INS'] },
    {
      key: 'save',
      txt: '저장',
      action: formik.handleSubmit,
      authorities: ['AU_INS'],
    },
  ]

  const docTypeOptions = useMemo(
    () => [
      { label: '선택', value: '' },
      { label: '견적서', value: '견적서' },
      { label: '거래명세서', value: '거래명세서' },
    ],
    []
  )

  const estimateDetailTotals = useMemo(() => {
    const items = estimateDetail ?? []
    return items.reduce(
      (acc, row: any) => {
        const supval =
          parseKrwAmount(row.supval) ??
          (parseKrwAmount(row.qnty) ?? 0) *
            (parseKrwAmount(row.unitPrice) ?? 0)
        const addtax =
          parseKrwAmount(row.addtax) ?? Math.round(supval / 10)
        return {
          supval: acc.supval + supval,
          addtax: acc.addtax + addtax,
          demandCharge: acc.demandCharge + supval + addtax,
        }
      },
      { supval: 0, addtax: 0, demandCharge: 0 }
    )
  }, [estimateDetail])

  const [estimateListTotals, setEstimateListTotals] = useState({
    totalAmt: 0,
    totalSupval: 0,
    totalAddtax: 0,
  })

  const handleListValueChange = useCallback((rows: any[]) => {
    const totals = (rows ?? []).reduce(
      (acc, row) => ({
        totalAmt: acc.totalAmt + (row.totalAmt ?? 0),
        totalSupval: acc.totalSupval + (row.totalSupval ?? 0),
        totalAddtax: acc.totalAddtax + (row.totalAddtax ?? 0),
      }),
      { totalAmt: 0, totalSupval: 0, totalAddtax: 0 }
    )
    setEstimateListTotals(totals)
  }, [])

  return {
    docTypeOptions,
    deptOption,
    listTopBtns,
    dtColumns,
    dtColumns2,
    emptyMessage,
    searchForm,
    mergedSearchParam,
    formik,
    estimateDetail,
    estimateDetailTotals,
    estimateListTotals,
    handleListValueChange,
    selectedEstimate,
    handleSearch,
    handleResetSearch,
    handleSelectionChange,
    handleSelectChange,
    handleModifiedRows,
  }
}
