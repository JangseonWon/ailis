import { UserMenuAuthSearchParam } from '@/core/dto/user/userMenuAuth.dto'
import { userMenuAuthService } from '@/core/services/system/userMenuAuth.service'
import { pageDefaultParams } from '@components/shared/datatable/ApiDataTableSWR'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import { useCallback, useMemo, useState } from 'react'

const initialSearchValues: UserMenuAuthSearchParam = {
  page: pageDefaultParams.page,
  size: pageDefaultParams.size,
  userNm: undefined,
  menuNm: undefined,
}

export const useUserMenuAuthManagement = () => {
  const formik = useFormik({
    initialValues: initialSearchValues,
    onSubmit: values => {
      setSearchParam({
        ...values,
        userNm: values.userNm?.trim?.() || undefined,
        menuNm: values.menuNm?.trim?.() || undefined,
      })
    },
  })

  const { values, handleChange, submitForm, resetForm } = formik

  const [searchParam, setSearchParam] =
    useState<UserMenuAuthSearchParam>(initialSearchValues)

  const handleInitialize = useCallback(() => {
    resetForm()
    setSearchParam({ ...initialSearchValues })
  }, [resetForm, initialSearchValues])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '40px' },
        body: cstmClmnRowIndex,
      },
      { field: 'userId', header: '사용자 ID', style: { width: '100px' } },
      { field: 'userNm', header: '사용자명', style: { width: '150px' } },
      { field: 'deptCd', header: '부서 코드', style: { width: '100px' } },
      { field: 'programId', header: '프로그램 ID', style: { width: '100px' } },
      { field: 'programNm', header: '프로그램명', style: { width: '200px' } },
      { field: 'menuNm', header: '메뉴명', style: { width: '150px' } },
      { field: 'roleCd', header: '역할 코드', style: { width: '100px' } },
      { field: 'regCreator', header: '등록자', style: { width: '100px' } },
      {
        field: 'regCreateDtime',
        header: '등록일시',
        style: { width: '150px' },
      },
    ],
    []
  )

  return {
    values,
    handleChange,
    submitForm: submitForm,
    handleReset: handleInitialize,
    searchParam,
    userMenuAuthService,
    dtColumns,
  }
}
