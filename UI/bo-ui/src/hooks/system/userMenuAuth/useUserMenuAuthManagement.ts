import { UserMenuAuthSearchParam } from '@/core/dto/user/userMenuAuth.dto'
import { userMenuAuthService } from '@/core/services/system/userMenuAuth.service'
import { pageDefaultParams } from '@components/shared/datatable/ApiDataTableSWR'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { usePageDraft } from '@hooks/shared/usePageDraft'

const initialSearchValues: UserMenuAuthSearchParam = {
  page: pageDefaultParams.page,
  size: pageDefaultParams.size,
  userNm: undefined,
  menuNm: undefined,
}

export const useUserMenuAuthManagement = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: UserMenuAuthSearchParam
    searchParam: UserMenuAuthSearchParam
  }>({ version: 1 })

  const { getSystemCodeName } = useSystemCode(['RO'])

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

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      formik.setValues(draft.values)
      setSearchParam(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam })
  }, [values, searchParam, saveDraft])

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
      {
        field: 'roleCd',
        header: '역할 코드',
        style: { width: '100px' },
        body: rowData =>
          rowData.roleCd ? getSystemCodeName('RO', rowData.roleCd) : '',
      },
      { field: 'regCreator', header: '등록자', style: { width: '100px' } },
      {
        field: 'regCreateDtime',
        header: '등록일시',
        style: { width: '150px' },
        body: rowData =>
          rowData.regCreateDtime?.replace('T', ' ').split('.')[0] ?? '',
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
