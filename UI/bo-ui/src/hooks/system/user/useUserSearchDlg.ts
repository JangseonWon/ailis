import { UserResponse, UserSearchParam } from '@/core/dto/system/user.dto'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { ColumnProps } from 'primereact/column'
import { useMemo, useState } from 'react'

const initialSearchValues: UserSearchParam = {
  userId: '',
  userNm: '',
}

interface UseUserSearchDlgProps {
  onApply: (user: UserResponse) => void
}

export const useUserSearchDlg = ({ onApply }: UseUserSearchDlgProps) => {
  const [selectedUser, setSelectedUser] = useState<UserResponse | null>(null)

  const {
    values,
    handleChange,
    submitForm,
    searchParam,
    setValues,
    handleReset,
  } = useSearchForm(initialSearchValues, values => {
    console.log('Submitting search with params:', values)
  })

  const memoizedUpCds = useMemo(() => ['JP'], [])
  const { getSystemCodeName } = useSystemCode(memoizedUpCds)

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      { selectionMode: 'single', style: { width: '36px' } },
      { header: '사용자아이디', field: 'userId', style: { width: '180px' } },
      { header: '사용자명', field: 'userNm' },
      {
        header: '부서',
        field: 'dept.deptNm',
        style: { width: '150px' },
        body: (rowData: UserResponse) => rowData.dept?.deptNm,
      },
      {
        header: '직책',
        field: 'jbpoCd',
        style: { width: '150px' },
        body: (rowData: UserResponse) =>
          getSystemCodeName('JP', rowData.jbpoCd),
      },
      { header: '휴대폰번호', field: 'moblPhno', style: { width: '150px' } },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '100px' },
        body: (rowData: UserResponse) => (rowData.useYn ? '사용' : '미사용'),
      },
    ],
    [getSystemCodeName]
  )

  const handleApply = () => {
    if (selectedUser) {
      onApply(selectedUser)
    }
  }

  const handleSelectionChange = (e: any) => {
    setSelectedUser(e.value)
  }

  return {
    values,
    handleChange,
    submitForm,
    searchParam,
    handleReset,
    dtColumns,
    selectedUser,
    handleSelectionChange,
    handleApply,
  }
}
