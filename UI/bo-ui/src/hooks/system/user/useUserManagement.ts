import { FormBtn } from '@/components'
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import { UserResponse, UserSearchParam } from '@/core/dto/system/user.dto'
import { SearchType } from '@/core/enums/system/user.enums'
import { usePageManagement } from '@/hooks/shared/usePageManagement'
import { useSearchForm } from '@/hooks/shared/useSearchForm'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { useCallback, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'

const initialSearchValues: UserSearchParam = {
  keyword: '',
  searchType: SearchType.ALL,
  useYn: true,
}

export const useUserManagement = () => {
  const { pageTitle } = usePageManagement('사용자 관리')
  const navigate = useNavigate()
  const [selectedUser, setSelectedUser] = useState<UserResponse | null>(null)

  const { getSystemCodeName } = useSystemCode(['ED', 'OP'])

  const [apiSearchParam, setApiSearchParam] =
    useState<UserSearchParam>(initialSearchValues)

  const { values, handleChange, handleReset, submitForm } = useSearchForm(
    initialSearchValues,
    submittedValues => {
      // API에 전달할 UserSearchParam 객체 생성
      const newApiParam: UserSearchParam = {
        useYn: submittedValues.useYn, // useYn은 항상 포함
      }

      // keyword가 있을 경우, searchType에 따라 적절한 필드에 매핑
      if (submittedValues.keyword) {
        switch (submittedValues.searchType) {
          case SearchType.ALL:
            newApiParam.q = submittedValues.keyword
            break
          case SearchType.USER_NAME:
            newApiParam.userNm = submittedValues.keyword
            break
          case SearchType.EMAIL:
            newApiParam.emailAddr = submittedValues.keyword
            break
          case SearchType.DEPT_NAME:
            newApiParam.deptNm = submittedValues.keyword
            break
          default:
            newApiParam.q = submittedValues.keyword // 기본값으로 q에 할당
            break
        }
      }
      setApiSearchParam(newApiParam) // 최종 API 파라미터로 searchParam 상태 업데이트
    }
  )

  const searchParam = apiSearchParam

  const searchTypeOptions = useMemo(
    () => [
      { name: SearchType.ALL, code: '전체' },
      { name: SearchType.USER_NAME, code: '사용자명' },
      { name: SearchType.EMAIL, code: '이메일' },
      { name: SearchType.DEPT_NAME, code: '부서명' },
    ],
    []
  )

  const dtColumns: EditorColumnProps[] = useMemo(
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
        style: { width: '250px' },
        body: (rowData: UserResponse) => {
          return rowData.dept?.deptNm || rowData.deptCd
        },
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
        style: { width: '130px' },
        body: (rowData: UserResponse) => {
          return rowData.loginPossYn ? '가능' : '불가능'
        },
      },
    ],
    [getSystemCodeName]
  )

  const handleNavigateToDetail = useCallback(
    (userId?: string) => {
      const path = userId
        ? `/system/UserDetail/${userId}`
        : '/system/UserDetail'
      navigate(path)
    },
    [navigate]
  )

  const handleInitializeSearch = useCallback(() => {
    handleReset() // 폼 입력값 초기화
    setApiSearchParam(initialSearchValues) // API 검색 파라미터 초기화
  }, [handleReset])

  const handleSearchTypeChange = useCallback(
    (e: any) => {
      handleChange({
        target: { name: 'searchType', value: e.value.name },
      })
    },
    [handleChange]
  )

  const topBtns: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        action: () => handleNavigateToDetail(),
        authorities: ['AU_SMM'],
      },
    ],
    [handleNavigateToDetail]
  )

  return {
    pageTitle,
    searchParam,
    values,
    searchTypeOptions,
    dtColumns,
    topBtns,
    selectedUser,

    handleChange,
    handleSearchTypeChange,
    handleNavigateToDetail,
    handleInitializeSearch,
    submitForm,
    setSelectedUser,
  }
}
