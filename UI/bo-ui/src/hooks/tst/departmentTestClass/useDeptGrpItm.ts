import { FormBtn } from '@/components'
import {
  DeptGrpItmReqDto,
  DeptGrpItmResDto,
} from '@/core/dto/tst/deptTstItm.dto'
import deptTstItmService from '@/core/services/tst/deptTstItm.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useState } from 'react'

const initialSearchValues = {
  deptCd: '',
}

export const useDeptGroupItem = (
  deptCd?: string,
  tstCateCd?: string | undefined
) => {
  const [isCreateMode, setIsCreateMode] = useState<boolean>(true)
  const [refreshKey, setRefreshKey] = useState<number>(0)
  const [deptGrpItmformData, setDeptGrpItmFormData] = useState<
    Partial<DeptGrpItmResDto>
  >({})
  const [selectedRow, setSelectedRow] = useState<DeptGrpItmResDto | null>(null)
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const { searchParam, values, handleChange, submitForm, setValues } =
    useSearchForm(initialSearchValues, () => {
      setSelectedRow(null)
      setDeptGrpItmFormData({})
      setIsCreateMode(false)
    })
  const refreshTable = useCallback(() => {
    setRefreshKey(prev => prev + 1)
  }, [])

  useEffect(() => {
    if (isCreateMode) {
      setDeptGrpItmFormData(prev => ({
        ...prev,
        deptCd: deptCd || '',
        tstCateCd: tstCateCd || '',
      }))
    }
  }, [deptCd, tstCateCd, isCreateMode])

  useEffect(() => {
    setSelectedRow(null)
  }, [tstCateCd])

  const deptGrpItmApiParams = useMemo(() => {
    return {
      deptCd: deptCd,
      tstCateCd: tstCateCd,
      refreshKey,
    }
  }, [deptCd, tstCateCd, refreshKey])

  const { callApi: createDeptGrpItm } = useApi({
    api: (params: DeptGrpItmReqDto) =>
      deptTstItmService.registerDeptGroupItem(params),
    onSuccess: () => {
      openAlert('등록 완료', '부서 분류그룹 항목이 등록되었습니다.')
      refreshTable()
      setDeptGrpItmFormData({})
      setSelectedRow(null)
      setIsCreateMode(true)
    },
    onError: () => {
      openAlert('오류', '부서 분류그룹 항목 등록에 실패하였습니다.')
    },
  })
  const { callApi: updateDeptGrpItm } = useApi({
    api: (params: { id: string; body: DeptGrpItmReqDto }) =>
      deptTstItmService.updateDeptGroupItem(params.id, params.body),
    onSuccess: () => {
      openAlert('수정 완료', '부서 분류그룹 항목이 수정되었습니다.')
      refreshTable()
      setDeptGrpItmFormData({})
      setSelectedRow(null)
      setIsCreateMode(true)
    },
  })
  const { callApi: deleteDeptGrpItm } = useApi({
    api: (id: string) => deptTstItmService.deleteDeptGroupItem(id),
    onSuccess: () => {
      openAlert('삭제 완료', '부서 분류그룹 항목이 삭제되었습니다.')
      refreshTable()
      setDeptGrpItmFormData({})
      setSelectedRow(null)
      setIsCreateMode(true)
    },
  })

  const handleRowSelect = useCallback((e: any) => {
    const selected = e.value
    setSelectedRow(selected)
    if (selected) {
      setDeptGrpItmFormData(selected)
      setIsCreateMode(false)
    }
  }, [])
  const handleNew = useCallback(() => {
    setIsCreateMode(true)
    setSelectedRow(null)
    setDeptGrpItmFormData({
      deptGrpItmId: '',
      deptCd: deptCd || '',
      tstCateCd: tstCateCd || '',
      tstCateItemCd: '',
      tstCateItemNm: '',
      sortOrder: 0,
      testCount: 0,
    })
  }, [deptCd, tstCateCd])

  const handleDelete = useCallback(() => {
    if (!selectedRow) {
      openAlert('오류', '삭제할 항목을 선택해주세요.')
      return
    }
    if (selectedRow.testCount > 0) {
      openAlert('오류', '검사종목이 존재하여 삭제할 수 없습니다.')
      return
    }
    openConfirm('삭제 확인', '선택한 항목을 삭제하시겠습니까?', async () => {
      await deleteDeptGrpItm(selectedRow.deptGrpItmId)
    })
  }, [selectedRow])
  const handleSave = useCallback(() => {
    if (!deptCd) {
      openAlert('오류', '검사부서를 먼저 선택해주세요.')
      return
    }
    if (!tstCateCd) {
      openAlert('오류', '분류그룹을 먼저 선택해주세요.')
      return
    }

    if (isCreateMode) {
      if (!deptGrpItmformData.tstCateItemCd) {
        openAlert('오류', '분류항목을 입력해주세요.')
        return
      } else if (!deptGrpItmformData.tstCateItemNm) {
        openAlert('오류', '항목명을 입력해주세요.')
        return
      }
    }
    if (!isCreateMode && !deptGrpItmformData.deptGrpItmId) {
      openAlert('오류', '항목을 선택해주세요.')
      return
    }

    const deptGrpItmReqData = {
      deptCd,
      tstCateCd,
      tstCateItemCd: deptGrpItmformData.tstCateItemCd || '',
      tstCateItemNm: deptGrpItmformData.tstCateItemNm || '',
      sortOrder: deptGrpItmformData.sortOrder || 0,
    }

    if (isCreateMode) {
      openConfirm(
        '등록 확인',
        '분류그룹 항목을 등록하시겠습니까?',
        async () => {
          await createDeptGrpItm(deptGrpItmReqData as DeptGrpItmReqDto)
        }
      )
    } else {
      openConfirm(
        '수정 확인',
        '분류그룹 항목을 수정하시겠습니까?',
        async () => {
          await updateDeptGrpItm({
            id: deptGrpItmformData.deptGrpItmId!,
            body: deptGrpItmReqData,
          })
        }
      )
    }
  }, [deptGrpItmformData, isCreateMode, deptCd, tstCateCd])
  const handleFormChange = useCallback((e: any) => {
    const { name, value } = e.target
    setDeptGrpItmFormData(prev => ({ ...prev, [name]: value }))
  }, [])

  const deptGrpItmColumn: ColumnProps[] = useMemo(
    () => [
      //bbs_dept_grp_itm
      {
        header: '분류항목',
        field: 'tstCateItemCd',
      },
      {
        header: '순서',
        field: 'sortOrder',
        style: { width: '30px' },
      },
      {
        header: '항목명',
        field: 'tstCateItemNm',
        style: { textAlign: 'left' },
      },
      {
        header: '종목수',
        field: 'testCount',
        style: { width: '80px', textAlign: 'right' },
      },
    ],
    []
  )
  const btnList: FormBtn[] = useMemo(
    () => [
      { key: 'add', action: handleNew, authorities: ['AU_BOM'] },
      { key: 'del', action: handleDelete, authorities: ['AU_BOM'] },
      { key: 'save', action: handleSave, authorities: ['AU_BOM'] },
    ],
    [handleNew, handleDelete, handleSave]
  )
  useEffect(() => {
    // 1. 선택 해제
    setSelectedRow(null)
    setIsCreateMode(true)
    // 2. Formik 완전 초기화

    setDeptGrpItmFormData({})
  }, [deptCd])

  return {
    deptGrpItmApiParams,
    deptGrpItmColumn,
    handleDelete,
    handleNew,
    handleSave,
    selectDeptGrpItmRow: selectedRow,
    deptGrpItmformData,
    setDeptGrpItmFormData,
    btnList,
    deptGrpItmHandleFormChange: handleFormChange,
    isCreateMode,
    values,
    searchParam,
    handleChange,
    submitForm,
    setValues,
    handleDeptGrpItmRowSelect: handleRowSelect,
    refreshTable,
  }
}
