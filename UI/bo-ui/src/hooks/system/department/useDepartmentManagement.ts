import { FormBtn } from '@/components'
import {
  DepartmentDetailResponse,
  DepartmentTreeNode,
  DepartmentUserParam,
} from '@/core/dto/system/department.dto'
import { UserResponse } from '@/core/dto/system/user.dto'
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

interface SearchFormValues {
  firstName: string
  lastName: string
  email: string
}

const initialSearchValues: SearchFormValues = {
  firstName: '',
  lastName: '',
  email: '',
}

export const useDepartmentManagement = () => {
  const { pageTitle } = usePageManagement('부서관리')
  const DepartmentDetailDlg = useDialog(DialogType.DepartmentDetailDlg)

  // 시스템코드 자동 로드 (DT: 부서유형, OP: 직급, JP: 직책, ED: 직원구분, ES: 직원상태)
  const { systemCodes, getSystemCodeName } = useSystemCode([
    'DT',
    'OP',
    'JP',
    'ED',
    'ES',
  ])

  // 상태 관리
  const [selectedDepartment, setSelectedDepartment] =
    useState<DepartmentTreeNode | null>(null)
  const [departmentUserParams, setDepartmentUserParams] =
    useState<DepartmentUserParam | null>(null)
  const [refreshKey, setRefreshKey] = useState(0)
  const [selectedUser, setSelectedUser] = useState<UserResponse>()

  const refreshTree = useCallback(() => setRefreshKey(prev => prev + 1), [])

  // 검색 폼 관리
  const { values, handleChange, submitForm, setValues } = useSearchForm(
    initialSearchValues,
    submitValues => {
      alert(JSON.stringify(submitValues, null, 2))
    }
  )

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
  const selectDepartment = useCallback((e: { node: TreeNode }) => {
    if (e.node?.data) {
      const dept = e.node.data as DepartmentTreeNode
      setSelectedDepartment(dept)
      setDepartmentUserParams({
        departmentId: dept.deptCd,
      })
    }
  }, [])

  // 사용자 선택 핸들러
  const handleUserSelect = useCallback((e: any) => {
    setSelectedUser(e.value)
  }, [])

  // 트리 로드 완료 시 첫 번째 부서 자동 선택
  const handleTreeLoaded = useCallback(
    (treeData: DepartmentTreeNode[]) => {
      if (treeData && treeData.length > 0 && !selectedDepartment) {
        const firstDept = treeData[0]
        setSelectedDepartment(firstDept)
        setDepartmentUserParams({
          departmentId: firstDept.deptCd,
        })
      }
    },
    [selectedDepartment]
  )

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
      alert('부서 정보를 가져오는데 실패했습니다.')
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
      alert('수정할 부서를 선택해주세요.')
      return
    }
    getDepartmentDetailApi(selectedDepartment.deptCd)
  }, [selectedDepartment])

  // 검색 폼 초기화
  const handleInitializeSearch = useCallback(() => {
    setValues(initialSearchValues)
  }, [setValues])

  // 버튼 리스트 정의
  const btnsList: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        action: handleAddDepartment,
      },
      {
        key: 'edit',
        action: handleEditDepartment,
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
    [handleUserSelect, setSelectedUser]
  )

  const useYnOptions = useMemo(
    () => [
      { label: '사용', value: true },
      { label: '미사용', value: false },
    ],
    []
  )

  const getUseYnLabel = useCallback(
    (value?: boolean) => {
      if (value === undefined || value === null) return ''
      return useYnOptions.find(option => option.value === value)?.label || ''
    },
    [useYnOptions]
  )

  const loginPossYnOptions = useMemo(
    () => [
      { label: '가능', value: true },
      { label: '불가능', value: false },
    ],
    []
  )

  const getLoginPossYnLabel = useCallback(
    (value?: boolean) => {
      if (value === undefined || value === null) return ''
      return (
        loginPossYnOptions.find(option => option.value === value)?.label || ''
      )
    },
    [loginPossYnOptions]
  )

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

    // 헬퍼
    getSystemCodeName,
    getUseYnLabel,
  }
}
