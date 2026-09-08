import {
  DepartmentListSimpleResponse,
  DepartmentSimpleSearchParam,
} from '@/core/dto/system/department.dto'
import {
  DeptTestItemDto,
  DeptTstItmCateResDto,
} from '@/core/dto/tst/deptTstItm.dto'
import departmentService from '@/core/services/system/department.service'
import deptTstItmService from '@/core/services/tst/deptTstItm.service'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useMediumCateTstCd } from '@hooks/tst/testCate/useTstCate'
import { getMessages } from '@utils/shared/common.utils'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

// Validation Schema
const validationSchema = Yup.object({
  deptCd: Yup.string().required('검사부서는 필수입니다.'),
  tstCd: Yup.string()
    .required('검사코드는 필수입니다.')
    .max(50, '검사코드는 최대 50자까지 입력 가능합니다.'),
  danDivCd: Yup.string()
    .required('주야구분은 필수입니다.')
    .max(50, '주야구분은 1개만 선택 가능합니다.'),
  tstDayweek: Yup.string()
    .required('검사요일은 필수입니다.')
    .max(7, '검사요일은 최대 7개까지 선택 가능합니다.'),
  tstTatday: Yup.string()
    .required('검사 소요일은 필수입니다.')
    .matches(/^\d*$/, '검사 소요일은 숫자만 입력 가능합니다.'),
  deptTstDesc: Yup.string()
    .nullable()
    .max(1000, '비고는 최대 1000자까지 입력 가능합니다.'),
})

// 등록 form 초깃값
const initialValues: DeptTestItemDto = {
  deptCd: '',
  tstCd: '',
  danDivCd: '',
  tstDayweek: '',
  tstTatday: null,
  deptTstDesc: '',
}

// 부서 검사종목 검색 초깃값
const deptInitialValues: {
  deptCd: string
  tstLargeCateCd: string | undefined
  tstMediumCateCd: string | undefined
  keyword: string | undefined
} = {
  deptCd: '',
  tstLargeCateCd: undefined,
  tstMediumCateCd: undefined,
  keyword: undefined,
}

/**
 * 부서 검사종목 리스트 상태 관리 hook
 *
 * - 대분류 선택 상태 관리
 * - 중분류 옵션 생성
 * - 검색 폼 상태 관리
 * - 재조회(reload) 기능 제공
 *
 * 지정/미지정 리스트에서 공통으로 사용됨
 */
export const useDeptTestItem = (scope?: string) => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    searchParam: typeof deptInitialValues
  }>({ version: 2, scope })

  const [selectedLargeCd, setSelectedLargeCd] = useState<string>('') // 선택된 대분류 코드
  const { mediumCateTstCdList } = useMediumCateTstCd(selectedLargeCd, true) // 중분류 리스트

  // 중분류 리스트를 옵션 형태로 변환
  const mediumOptions = useMemo(
    () =>
      (mediumCateTstCdList ?? []).map(item => ({
        label: item.cateNm,
        value: item.tstMediumCateCd,
      })),
    [mediumCateTstCdList]
  )

  // ===== 검색 폼 관리 (useSearchForm 사용) =====
  const { searchParam, setSearchParams } = useSearchForm(
    deptInitialValues,
    submitValues => {
      setSearchParams(submitValues)
    }
  )

  // keyword 입력값 (조회 버튼/엔터로 확정 시에만 searchParam.keyword에 반영)
  const [keywordInput, setKeywordInput] = useState('')

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setSearchParams(draft.searchParam)
      setKeywordInput(draft.searchParam.keyword ?? '')
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ searchParam })
  }, [searchParam, saveDraft])

  // 리스트 재조회 함수
  const reload = () => setSearchParams({ ...searchParam })

  // keyword 검색 확정 (빈 값이면 keyword 조건 제거)
  const searchKeyword = () =>
    setSearchParams({
      ...searchParam,
      keyword: keywordInput.trim() || undefined,
    })

  // keyword 입력값 초기화 (부서 변경 등으로 검색 조건이 무효화될 때)
  const clearKeyword = () => setKeywordInput('')

  return {
    mediumOptions,
    searchParam,
    setSearchParams,
    reload,
    setSelectedLargeCd,
    keywordInput,
    setKeywordInput,
    searchKeyword,
    clearKeyword,
  }
}

/**
 * 부서 검사종목 페이지 비즈니스 로직
 * - 부서 검사종목 목록 조회, 검색
 * - 검사종목 수정
 * - 선택된 부서의 검사종목 추가, 삭제
 * - Formik 폼 관리
 */
export const useDepartmentTest = () => {
  // 부서 검사종목 선택용 (다중 선택)
  const [checkedDeptItem, setCheckedDeptItem] = useState<
    DeptTstItmCateResDto[]
  >([])
  // 미지정 검사종목 선택용 (다중선택)
  const [checkedPendItem, setCheckedPendItem] = useState<
    DeptTstItmCateResDto[]
  >([])
  // 부서 검사종목 row 선택용 (단일 선택)
  const [selectedItem, setSelectedItem] = useState<DeptTstItmCateResDto | null>(
    null
  )
  const [deptOptions, setDeptOptions] = useState([{ label: '전체', value: '' }]) // 부서 목록 options
  const { getSystemCodeName, useCodeOptions } = useSystemCode(['TC'])
  const largeCateOptions = useCodeOptions('TC') // 대분류 options
  const emptyMessage = useMemo(() => customEmptyMessageThin(), [])
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const deptItemHook = useDeptTestItem('dept') // 지정 검사종목 리스트용 hook
  const pendItemHook = useDeptTestItem('pend') // 미지정 검사종목 리스트용 hook

  // ===== 데이터 가공 utils =====
  // 부서 목록을 트리 구조로 정렬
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

  // 배열을 요일 문자열로 변환
  const mapDayweek = (str?: string) => {
    if (!str) return ''
    const days = ['월', '화', '수', '목', '금', '토', '일']
    return str
      .split('')
      .map((ch, idx) => (ch === 'Y' ? days[idx] : null))
      .filter(Boolean)
      .join('')
  }

  // 문자열을 배열로 변환
  const mapDbToCheckbox = (dbValue?: string): string[] => {
    if (!dbValue) return []
    return dbValue
      .split('')
      .map((v, idx) => (v === 'Y' ? String(idx + 1) : null))
      .filter(Boolean) as string[]
  }

  // 배열을 문자열로 변환
  const mapCheckboxToDb = (values: string[]): string => {
    // 7자리 기본값 'NNNNNNN' 생성
    const result = Array(7).fill('N')

    values.forEach(v => {
      const idx = Number(v) - 1 // 숫자-1 = 인덱스
      if (idx >= 0 && idx < 7) {
        result[idx] = 'Y'
      }
    })
    return result.join('')
  }

  // ===== API 호출 =====
  // 부서 목록 조회 api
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

  // 검사종목 추가 api
  const { callApi: registerApi } = useApi({
    api: deptTstItmService.registerTestItem,
  })

  // 검사종목 수정 api
  const { callApi: updateDeptTestItem } = useApi({
    api: (params: { id: string; body: DeptTestItemDto }) =>
      deptTstItmService.updateDeptTestItem(params.id, params.body),
    onSuccess: () => {
      openAlert('수정 완료', '검사 종목을 수정했습니다.')
      refetchTestItems()
    },
    onError: err => {
      openAlert('오류', `검사 종목 수정을 실패했습니다.\n${err}`)
    },
  })

  // 검사종목 삭제 api
  const { callApi: deleteApi } = useApi({
    api: deptTstItmService.deleteTestItem,
  })

  // ===== 초기 데이터 로드 =====
  // 부서 목록 조회 api 호출
  useEffect(() => {
    getSimpleDepartments({ deptTypeCd: 'DT_TS', deptLvls: [3, 4] }).then(
      (res: DepartmentListSimpleResponse[]) => {
        // 순서 정렬
        const sortedDepts = sortDeptTree(res ?? [])
        // 옵션값 세팅
        setDeptOptions([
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
  }, [])

  // ===== 재조회 함수 (지정/미지정 검사종목 list) =====
  const refetchTestItems = useCallback(() => {
    deptItemHook.reload()
    pendItemHook.reload()
  }, [deptItemHook.reload, pendItemHook.reload])

  // ===== Formik 필드 onChange 핸들러 (null 처리용) =====
  // 검사종목 추가 핸들러
  const handleItemRegister = useCallback(async () => {
    if (checkedPendItem.length === 0) {
      openAlert('오류', '검사 종목을 선택해주세요.')
      return
    }

    try {
      await Promise.all(
        checkedPendItem.map(s =>
          registerApi({
            deptCd: pendItemHook.searchParam.deptCd ?? '',
            tstCd: s.tstCd,
            danDivCd: s.danDivCd,
            tstDayweek: s.tstDayweek,
            tstTatday: s.tstTatday,
            deptTstDesc: s.deptTstDesc,
          })
        )
      )
      openAlert('등록 완료', '검사 종목을 등록했습니다.')
      refetchTestItems()
      formik.resetForm()
    } catch (err) {
      openAlert('오류', `검사 종목 등록을 실패했습니다.\n${err}`)
    }
  }, [checkedPendItem, pendItemHook.searchParam.deptCd, registerApi])

  // 검사종목 삭제 핸들러
  const handleItemDelete = useCallback(async () => {
    if (checkedDeptItem.length === 0) {
      openAlert('오류', '검사 종목을 선택해주세요.')
    }

    try {
      await Promise.all(checkedDeptItem.map(s => deleteApi(s.deptTstItemId)))
      openAlert('삭제 완료', '검사 종목을 삭제했습니다.')
      refetchTestItems()
    } catch (err) {
      openAlert('오류', `검사 종목 삭제를 실패했습니다.\n${err}`)
    }
  }, [checkedDeptItem, deleteApi])

  // 저장 버튼 핸들러
  const handleSubmit = async (body: DeptTestItemDto) => {
    if (selectedItem && !formik.dirty) {
      openAlert('오류', '변경된 내용이 없습니다.')
      return
    }

    try {
      await validationSchema.validate(body, { abortEarly: false })
    } catch (error) {
      if (error instanceof Yup.ValidationError) {
        // 모든 에러 메시지를 줄바꿈으로 연결
        openAlert(
          '입력값 검증 오류',
          error.errors.map(msg => `• ${msg}`).join('\n')
        )
        return
      }

      return
    }

    return updateDeptTestItem({
      id: selectedItem?.deptTstItemId ?? '',
      body,
    })
  }

  // ===== Formik 설정 =====
  // 검사종목 수정 formik
  const formik = useFormik<DeptTestItemDto>({
    initialValues: initialValues,
    enableReinitialize: true,
    onSubmit: handleSubmit,
  })

  // 부서 검사종목 columns
  const deptColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '대분류',
        field: 'tstLargeCateCd',
        body: row => getSystemCodeName('TC', row.tstLargeCateCd),
        sortable: true,
      },
      { header: '중분류', field: 'cateNm', sortable: true },
      { header: '검사코드', field: 'tstCd', sortable: true },
      {
        header: '검사명',
        field: 'tstNm',
        bodyStyle: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '주야',
        field: 'danDivCd',
        body: row =>
          row.danDivCd === 'D'
            ? '주간'
            : row.danDivCd === 'N'
              ? '야간'
              : row.danDivCd === 'A'
                ? '주야'
                : row.danDivCd,
        sortable: true,
      },

      {
        header: '검사요일',
        field: 'tstDayweek',
        body: row => mapDayweek(row.tstDayweek),
        sortable: true,
      },
      {
        header: '검사소요',
        field: 'tstTatday',
        body: row => `${row.tstTatday} day`,
        sortable: true,
      },
      { header: '비고', field: 'deptTstDesc', sortable: true },
    ],
    []
  )

  // 미지정 검사종목 columns
  const pendColumns: ColumnProps[] = useMemo(
    () => [
      { header: '검사코드', field: 'tstCd', sortable: true },
      {
        header: '검사명',
        field: 'tstNm',
        bodyStyle: { textAlign: 'left' },
        sortable: true,
      },
    ],
    []
  )

  return {
    deptItemHook,
    pendItemHook,
    formik,
    mapDbToCheckbox,
    mapCheckboxToDb,
    selectedItem,
    setSelectedItem,
    handleItemRegister,
    handleItemDelete,
    checkedDeptItem,
    setCheckedDeptItem,
    checkedPendItem,
    setCheckedPendItem,
    largeCateOptions,
    emptyMessage,
    deptColumns,
    pendColumns,
    deptOptions,
  }
}
