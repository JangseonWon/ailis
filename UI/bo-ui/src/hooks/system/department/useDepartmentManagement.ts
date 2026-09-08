import { FormBtn } from '@/components'
import {
  DepartmentDetailResponse,
  DepartmentTreeNode,
  DepartmentUserParam,
} from '@/core/dto/system/department.dto'
import { UserResponse, UserSearchParam } from '@/core/dto/system/user.dto'
import departmentService from '@/core/services/system/department.service'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { ColumnProps } from 'primereact/column'
import { TreeNode } from 'primereact/treenode'
import { useCallback, useMemo, useState } from 'react'

const initialSearchValues: {
  userSearchType:
    | 'userId'
    | 'userNm'
    | 'deptNm'
    | 'emailAddr'
    | 'moblPhno'
    | undefined
  userSearchValue: string
} = {
  userSearchType: undefined,
  userSearchValue: '',
}

export const useDepartmentManagement = () => {
  const { pageTitle } = usePageManagement('부서관리')
  const DepartmentDetailDlg = useDialog(DialogType.DepartmentDetailDlg)

  // 시스템코드 자동 로드 (DT: 부서유형, OP: 직급, JP: 직책, ED: 직원구분, ES: 직원상태)
  const { getSystemCodeName } = useSystemCode(['DT', 'OP', 'JP', 'ED', 'ES'])

  // 상태 관리
  const [selectedDepartment, setSelectedDepartment] =
    useState<DepartmentTreeNode | null>(null)
  const [departmentUserParams, setDepartmentUserParams] =
    useState<(DepartmentUserParam & UserSearchParam) | null>(null)
  const [refreshKey, setRefreshKey] = useState(0)
  const [selectedUser, setSelectedUser] = useState<UserResponse>()
  const [searchValue, setSearchValue] = useState('')

  const refreshTree = useCallback(() => setRefreshKey(prev => prev + 1), [])

  // 사용자 검색 핸들러
  const handleSearch = useCallback(
    (searchValues: typeof initialSearchValues) => {
      if (!selectedDepartment) {
        setDepartmentUserParams(null)
        return
      }

      const newParams: DepartmentUserParam & UserSearchParam = {
        departmentId: selectedDepartment.deptCd,
      }

      // 검색어가 있을 경우, 파라미터 구성
      if (searchValues.userSearchValue) {
        if (searchValues.userSearchType) {
          // 특정 필드 검색 (userId, userNm 등)
          ;(newParams as any)[searchValues.userSearchType] =
            searchValues.userSearchValue
        } else {
          // '전체' 검색
          newParams.q = searchValues.userSearchValue
        }
      }
      setDepartmentUserParams(newParams)
    },
    [selectedDepartment]
  )

  // 검색 폼 관리
  const { values, handleChange, submitForm, setValues } = useSearchForm(
    initialSearchValues,
    handleSearch
  )

  // 검색 폼 초기화
  const handleInitializeSearch = useCallback(() => {
    setValues(initialSearchValues)
    if (selectedDepartment) {
      const resetParams: DepartmentUserParam & UserSearchParam = {
        departmentId: selectedDepartment.deptCd,
      }
      setDepartmentUserParams(resetParams)
    } else {
      setDepartmentUserParams(null)
    }
  }, [setValues, selectedDepartment])

  // 트리 데이터를 TreeNode 객체로 변환
  const convertToTreeObj = useCallback(
    (apiData: DepartmentTreeNode): TreeNode => {
      const treeNode: TreeNode = {
        key: apiData.deptCd,
        label: apiData.deptNm,
        data: apiData,
      }

      if (apiData.children && apiData.children.length > 0) {
        treeNode.children = apiData.children.map(child =>
          convertToTreeObj(child)
        )
      }

      return treeNode
    },
    []
  )

  // 부서 선택 핸들러
  const selectDepartment = useCallback(
    (e: { node: TreeNode }) => {
      if (e.node?.data) {
        const dept = e.node.data as DepartmentTreeNode
        setSelectedDepartment(dept)
        // 부서 변경 시 사용자 검색 폼 초기화
        setValues(initialSearchValues)
        const newDepartmentParams: DepartmentUserParam & UserSearchParam = {
          departmentId: dept.deptCd,
        }
        setDepartmentUserParams(newDepartmentParams)
      }
    },
    [setValues]
  )

  // 사용자 선택 핸들러
  const handleUserSelect = useCallback((e: any) => {
    setSelectedUser(e.value)
  }, [])

  // 트리 검색 핸들러
  const handleSearchChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      setSearchValue(e.value)
      // 선택된 항목이 있으면 해당 부서를 선택
      if (e.selectedItem) {
        const treeNode = {
          node: {
            key: e.selectedItem.deptCd,
            label: e.selectedItem.deptNm,
            data: {
              deptCd: e.selectedItem.deptCd,
              deptNm: e.selectedItem.deptNm,
            },
          },
        }
        selectDepartment(treeNode)
      }
    },
    [selectDepartment]
  )

  // 트리 로드 완료 시 첫 번째 부서 자동 선택
  const handleTreeLoaded = useCallback(
    (treeData: DepartmentTreeNode[]) => {
      if (treeData && treeData.length > 0 && !selectedDepartment) {
        const firstDept = treeData[0]
        setSelectedDepartment(firstDept)
        const initialDepartmentParams: DepartmentUserParam & UserSearchParam = {
          departmentId: firstDept.deptCd,
        }
        setDepartmentUserParams(initialDepartmentParams)
      }
    },
    [selectedDepartment]
  )

  const { openAlert } = useDialog(DialogType.CustomDlg)

  // 부서 상세 조회 API
  const { callApi: getDepartmentDetailApi } = useApi({
    api: departmentService.getDepartmentDetail,
    onSuccess: (data: DepartmentDetailResponse) => {
      DepartmentDetailDlg.openDialog({
        dialogKind: 'modify',
        data,
        actions: {
          refresh: refreshTree,
        },
      })
    },
    onError: error => {
      console.error('Failed to fetch department details:', error)
      openAlert('오류', '부서 정보를 가져오는데 실패했습니다.')
    },
  })

  // 부서 추가 핸들러
  const handleAddDepartment = useCallback(() => {
    DepartmentDetailDlg.openDialog({
      dialogKind: 'create',
      actions: { refresh: refreshTree },
    })
  }, [DepartmentDetailDlg, refreshTree])

  // 부서 수정 핸들러
  const handleEditDepartment = useCallback(() => {
    if (!selectedDepartment) {
      openAlert('알림', '수정할 부서를 선택해주세요.')
      return
    }
    getDepartmentDetailApi(selectedDepartment.deptCd)
  }, [selectedDepartment, getDepartmentDetailApi, openAlert])

  // 버튼 리스트 정의
  const btnsList: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        action: handleAddDepartment,
        authorities: ['AU_SMM'],
      },
      {
        key: 'edit',
        action: handleEditDepartment,
        authorities: ['AU_SMM'],
      },
    ],
    [handleAddDepartment, handleEditDepartment]
  )

  // 사용자 목록 로드 완료 시 첫 번째 사용자 자동 선택
  const handleUsersLoaded = useCallback(
    (users: UserResponse[]) => {
      if (users && users.length > 0) {
        handleUserSelect({ value: users[0] })
      } else {
        setSelectedUser(undefined) // 사용자가 없는 경우 상세 정보 초기화
      }
    },
    [handleUserSelect]
  )

  const getUseYnLabel = useCallback((value?: boolean) => {
    if (value === undefined || value === null) return ''
    return value ? '사용' : '미사용'
  }, [])

  const getLoginPossYnLabel = useCallback((value?: boolean) => {
    if (value === undefined || value === null) return ''
    return value ? '가능' : '불가능'
  }, [])

  // 테이블 컬럼 정의
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '40px' },
        body: cstmClmnRowIndex,
      },
      {
        header: '사용자 아이디 ',
        field: 'userId',
        style: { width: '150px' },
      },
      {
        header: '사용자명',
        field: 'userNm',
        style: { width: '150px' },
      },
      {
        header: '부서명',
        field: 'deptNm',
        style: { width: '250px' },
        body: (rowData: UserResponse) => rowData.dept?.deptNm,
      },
      {
        header: '직급',
        field: 'ofpoCd',
        style: { width: '150px' },
        body: (rowData: UserResponse) =>
          getSystemCodeName('OP', rowData.ofpoCd),
      },
      {
        header: '이메일',
        field: 'emailAddr',
        style: { width: '350px' },
      },
      {
        header: '휴대폰 번호',
        field: 'moblPhno',
        style: { width: '250px' },
      },
      {
        header: '직원구분',
        field: 'emplDivCd',
        style: { width: '150px' },
        body: (rowData: UserResponse) =>
          getSystemCodeName('ED', rowData.emplDivCd),
      },
      {
        header: '로그인 가능 여부',
        field: 'loginPossYn',
        style: { width: '130px' },
        body: (rowData: UserResponse) =>
          getLoginPossYnLabel(rowData.loginPossYn),
      },
    ],
    [getSystemCodeName, getLoginPossYnLabel]
  )

  const userSearchOptions = useMemo(
    () => [
      { label: '전체', value: undefined },
      { label: '사용자아이디', value: 'userId' },
      { label: '사용자명', value: 'userNm' },
      { label: '부서명', value: 'deptNm' },
      { label: '이메일', value: 'emailAddr' },
      { label: '휴대폰번호', value: 'moblPhno' },
    ],
    []
  )

  return {
    // 상태
    pageTitle,
    selectedDepartment,
    departmentUserParams,
    values,
    dtColumns,
    btnsList,
    DepartmentDetailDlg,
    refreshKey,
    selectedUser,
    searchValue,
    userSearchOptions,

    // API 및 서비스
    departmentService,
    convertToTreeObj,

    // 핸들러
    handleChange,
    submitForm,
    selectDepartment,
    handleTreeLoaded,
    handleAddDepartment,
    handleInitializeSearch,
    handleUserSelect,
    handleUsersLoaded,
    handleSearchChange,

    // 헬퍼
    getSystemCodeName,
    getUseYnLabel,
  }
}
