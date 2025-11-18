import { FormBtn } from '@/components'
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import { UserResponse, UserSearchParam } from '@/core/dto/system/user.dto'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { SearchType } from '@/core/enums/system/user.enums'
import { usePageManagement } from '@/hooks/shared/usePageManagement'
import { useSearchForm } from '@/hooks/shared/useSearchForm'
import { useCallback, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useSystemCode } from '@/hooks/shared/useSystemCode';

const initialSearchValues: UserSearchParam = {
  keyword: '',
  searchType: SearchType.ALL,
  useYn: true,
}

export const useUserManagement = () => {
  const { pageTitle } = usePageManagement('사용자 관리')
  const navigate = useNavigate()
  const [selectedUser, setSelectedUser] = useState<UserResponse | null>(null)

  const { getSystemCodeName } = useSystemCode(['ED', 'OP']);

  const { searchParam, values, handleChange, handleReset, submitForm } =
    useSearchForm(initialSearchValues, submittedValues => {
      console.log('Search submitted:', submittedValues)
    })

  const searchTypeOptions = useMemo(
    () => [
      { name: SearchType.ALL, code: '전체' },
      { name: SearchType.USER_NAME, code: '사용자명' },
      { name: SearchType.EMAIL, code: '이메일' },
      { name: SearchType.DEPT_CODE, code: '부서코드' },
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
        body: (rowData: UserResponse) => getSystemCodeName('OP', rowData.ofpoCd),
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
        body: (rowData: UserResponse) => getSystemCodeName('ED', rowData.emplDivCd),
      },
      {
        header: '로그인 가능 여부',
        style: { width: '130px' },
        body: (rowData: UserResponse) => {
          return rowData.loginPossYn ? '가능' : '불가능'
        },
      },
    ],
    []
  )

  const handleNavigateToDetail = useCallback((userId?: string) => {
    const path = userId ? `/system/UserDetail/${userId}` : '/system/UserDetail'
    navigate(path)
  }, [navigate])

  const handleInitializeSearch = handleReset;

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
