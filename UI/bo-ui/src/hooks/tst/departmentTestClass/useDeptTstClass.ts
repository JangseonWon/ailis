import { FormBtn } from '@/components'
import {
  DepartmentListSimpleResponse,
  DepartmentSimpleSearchParam,
} from '@/core/dto/system/department.dto'
import { DeptGrpReqDto, DeptGrpResDto } from '@/core/dto/tst/deptTstItm.dto'
import departmentService from '@/core/services/system/department.service'
import deptTstItmService from '@/core/services/tst/deptTstItm.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { getMessages } from '@utils/shared/common.utils'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useState } from 'react'

const initialSearchValues = {
  deptCd: '',
}
export const useDeptCd = () => {
  const [deptOption, setDeptOption] = useState([{ label: '선택', value: '' }])
  const { openAlert } = useDialog(DialogType.CustomDlg)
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
    getSimpleDepartment({ deptTypeCd: 'DT_TS', deptLvls: [3, 4] }).then(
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

  return { deptOption }
}
export const useHandleDeptGroup = (currentDeptCd: string) => {
  const [selectedRow, setSelectedRow] = useState<DeptGrpResDto | null>(null)
  const [refreshKey, setRefreshKey] = useState<number>(0)
  const [formData, setFormData] = useState<Partial<DeptGrpResDto>>({})
  const [isCreateMode, setIsCreateMode] = useState<boolean>(true)
  const { searchParam, values, handleChange, submitForm, setValues } =
    useSearchForm(initialSearchValues, () => {
      setSelectedRow(null)
      setFormData({})
      setIsCreateMode(false)
    })
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const refreshTable = useCallback(() => {
    setRefreshKey(prev => prev + 1)
  }, [])

  useEffect(() => {
    setSelectedRow(null)
  }, [currentDeptCd])

  const apiParams = useMemo(() => {
    return {
      deptCd: currentDeptCd,
      refreshKey,
    }
  }, [currentDeptCd, refreshKey])

  const { callApi: createDeptGroup } = useApi({
    api: (params: DeptGrpReqDto) => deptTstItmService.regDeptGroup(params),
    onSuccess: () => {
      openAlert('등록 완료', '부서 분류그룹이 등록되었습니다.')
      refreshTable()
      setFormData({})
      setSelectedRow(null)
      setIsCreateMode(true)
    },
    onError: () => openAlert('오류', '부서 분류그룹 등록에 실패하였습니다.'),
  })
  const { callApi: updateDeptGroup } = useApi({
    api: (params: { id: string; body: DeptGrpReqDto }) =>
      deptTstItmService.updateDeptGrp(params.id, params.body),
    onSuccess: () => {
      openAlert('수정 완료', '부서 분류그룹이 수정되었습니다.')
      refreshTable()
      setFormData({})
      setSelectedRow(null)
      setIsCreateMode(true)
    },
    onError: () => openAlert('오류', '부서 분류그룹 수정에 실패하였습니다.'),
  })

  const { callApi: deleteDeptGroup } = useApi({
    api: (params: string) => deptTstItmService.deleteDeptGrp(params),
    onSuccess: () => {
      openAlert('삭제 완료', '부서 분류그룹이 삭제되었습니다.')
      refreshTable()
      setFormData({})
      setSelectedRow(null)
      setIsCreateMode(true)
    },
    onError: err => {
      openAlert('오류', getMessages(err))
    },
  })

  const handleRowSelect = useCallback((e: any) => {
    const selected = e.value
    setSelectedRow(selected)
    if (selected) {
      setFormData(selected)
      setIsCreateMode(false)
    }
  }, [])

  const handleNew = useCallback(() => {
    setIsCreateMode(true)
    setSelectedRow(null)
    setFormData({
      deptGroupId: '',
      deptCd: currentDeptCd,
      tstCateCd: '',
      tstCateNm: '',
      updateAuthCd: '',
      dupAllowYn: false,
      sortOrder: 0,
    })
  }, [currentDeptCd])
  const handleDelete = useCallback(() => {
    if (selectedRow?.updateAuthCd === 'S') {
      openAlert('오류', '삭제할 수 없습니다.')
      return
    }
    if (!selectedRow) {
      openAlert('오류', '삭제할 항목을 선택해주세요.')
      return
    }
    openConfirm('삭제 확인', '선택한 항목을 삭제하시겠습니까?', async () => {
      await deleteDeptGroup(selectedRow.deptGroupId)
    })
  }, [selectedRow])
  const handleSave = useCallback(() => {
    if (!currentDeptCd) {
      openAlert('오류', '검사부서를 먼저 선택해주세요.')
      return
    }

    // 신규 생성인 경우
    if (isCreateMode) {
      if (!formData.tstCateCd) {
        openAlert('오류', '분류코드를 입력해주세요.')
        return
      } else if (!formData.tstCateNm) {
        openAlert('오류', '분류명을 입력해주세요.')
        return
      }
    }

    // 수정일 경우
    if (!isCreateMode && !formData.deptGroupId) {
      openAlert('오류', '그룹을 선택해주세요.')
      return
    }

    const deptGrpReqData = {
      deptCd: currentDeptCd,
      tstCateCd: formData.tstCateCd || '',
      tstCateNm: formData.tstCateNm || '',
      updateAuthCd: formData.updateAuthCd || '',
      dupAllowYn: formData.dupAllowYn || false,
      sortOrder: formData.sortOrder || 0,
    }

    if (isCreateMode) {
      openConfirm(
        '등록 확인',
        '부서 분류그룹을 등록하시겠습니까?',
        async () => {
          await createDeptGroup(deptGrpReqData as DeptGrpReqDto)
        }
      )
    } else {
      openConfirm(
        '수정 확인',
        '해당 부서 분류그룹을 수정하시겠습니까?',
        async () => {
          await updateDeptGroup({
            id: formData.deptGroupId!,
            body: deptGrpReqData,
          })
        }
      )
    }
  }, [formData, isCreateMode, currentDeptCd])
  const handleFormChange = useCallback((e: any) => {
    const { name, value } = e.target
    setFormData(prev => ({ ...prev, [name]: value }))
  }, [])

  const deptGrpColumn: ColumnProps[] = useMemo(
    () => [
      //bbs_dept_group
      {
        header: '분류코드',
        field: 'tstCateCd',
      },
      {
        header: '순서',
        field: 'sortOrder',
        style: { width: '30px' },
      },
      {
        header: '분류명',
        field: 'tstCateNm',
        style: { textAlign: 'left' },
      },
      {
        header: '중복허용',
        field: 'dupAllowYn',
        style: { width: '80px' },
        body: (rowData: DeptGrpResDto) => (rowData.dupAllowYn ? 'Y' : 'N'),
      },
    ],
    []
  )

  const deptTstItmColumn: ColumnProps[] = useMemo(
    () => [
      //tbs_dept_tst_item
      {
        header: '검사코드',
        field: 'tstCd',
        style: { width: '120px' },
      },
      {
        header: '검사명',
        field: 'tstNm',
        style: { textAlign: 'left' },
      },
    ],
    []
  )

  const btnsList: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        action: handleNew,
        authorities: ['AU_BOM'],
      },
      { key: 'del', action: handleDelete, authorities: ['AU_BOM'] },
      {
        key: 'save',
        action: handleSave,
        authorities: ['AU_BOM'],
      },
    ],
    [handleNew, handleDelete, handleSave]
  )
  useEffect(() => {
    // 1. 선택 해제
    setSelectedRow(null)
    setIsCreateMode(true)

    // 2. Formik 완전 초기화

    setFormData({})
  }, [currentDeptCd])

  return {
    handleRowSelect,
    handleChange,
    values,
    deptGrpColumn,
    deptTstItmColumn,
    btnsList,
    handleSave,
    handleDelete,
    handleNew,
    submitForm,
    selectedRow,
    searchParam,
    apiParams,
    formData,
    handleFormChange,
    isCreateMode,
    setFormData,
  }
}
