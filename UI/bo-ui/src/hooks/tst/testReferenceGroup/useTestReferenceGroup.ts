import {
  TestReferenceByGroup,
  TestReferenceGroupItemRes,
  TestReferenceGroupReq,
  TestReferenceGroupRes,
} from '@/core/dto/tst/testReferenceGroup.dto'
import TestReferenceGroupService from '@/core/services/tst/testReferenceGroup.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { usePageDraft } from '@hooks/shared/usePageDraft'

const validationSchema = Yup.object().shape({
  refGroupCd: Yup.string().required('그룹 코드는 필수입니다.'),
  refNm: Yup.string().required('그룹명(한글)은 필수입니다.'),
  refEngNm: Yup.string().required('그룹명(영문)은 필수입니다.'),
})

const initialValues: TestReferenceGroupReq = {
  refGroupCd: '',
  refNm: '',
  refAbbrNm: '',
  refEngNm: '',
  refEngAbbrNm: '',
  sortOrder: '0',
}

const initialSearchValues: TestReferenceByGroup = {
  refGroupCd: '',
  refCateCd: '',
}

export const useTestReferenceGroup = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    searchParam: TestReferenceByGroup
  }>({ version: 1 })

  const { useCodeOptions, getSystemCodeName } = useSystemCode(['REF_CATE'])
  const referenceOptions = useCodeOptions('REF_CATE')
  const [saveType, setSaveType] = useState<'new' | 'edit'>('new')
  const [refreshKey, setRefreshKey] = useState<number>(0)
  const [selectedGroup, setSelectedGroup] =
    useState<TestReferenceGroupRes | null>(null)
  const [selectedGroupItem, setSelectedGroupItem] =
    useState<TestReferenceGroupItemRes | null>(null)
  const [selectedItem, setSelectedItem] =
    useState<TestReferenceGroupItemRes | null>(null)
  const [groupItems, setGroupItems] = useState<
    TestReferenceGroupItemRes[] | []
  >([])
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const { callApi: getGroup } = useApi({
    api: TestReferenceGroupService.getGroup,
    onSuccess: res => {
      formik.resetForm({ values: res })
    },
  })

  const { callApi: registerGroup } = useApi({
    api: TestReferenceGroupService.registerGroup,
    onSuccess: () => {
      openAlert('등록 완료', '검사 참조그룹을 등록했습니다.')
    },
    onError: err => {
      openAlert('오류', '검사 참조그룹을 추가 중 오류가 발생했습니다.')
      console.error('검사 참조그룹을 추가 오류. ', err)
    },
  })

  const { callApi: updateGroup } = useApi({
    api: TestReferenceGroupService.updateGroup,
    onSuccess: () => {
      openAlert('수정 완료', '검사 참조그룹을 수정했습니다.')
    },
    onError: err => {
      openAlert('오류', '검사 참조그룹을 수정 중 오류가 발생했습니다.')
      console.error('검사 참조그룹을 수정 오류. ', err)
    },
  })

  const { callApi: deleteGroup } = useApi({
    api: TestReferenceGroupService.deleteGroup,
    onSuccess: () => {
      openAlert('삭제 완료', '검사 참조그룹을 삭제했습니다.')
    },
    onError: err => {
      openAlert('오류', '검사 참조그룹을 삭제 중 오류가 발생했습니다.')
      console.error('검사 참조그룹을 삭제 오류. ', err)
    },
  })

  const { callApi: getGroupItemsByGroup } = useApi({
    api: TestReferenceGroupService.getGroupItemsByGroup,
    onSuccess: res => {
      setGroupItems(res)
    },
  })

  const { callApi: registerGroupItem } = useApi({
    api: TestReferenceGroupService.registerGroupItem,
    onError: err => {
      openAlert('오류', '검사 참조항목을 등록 중 오류가 발생했습니다.')
      console.error('error', err)
    },
  })

  const { callApi: deleteGroupItem } = useApi({
    api: TestReferenceGroupService.deleteGroupItem,
    onError: err => {
      openAlert('오류', '검사 참조항목을 삭제 중 오류가 발생했습니다.')
      console.error('error', err)
    },
  })

  const {
    values: searchValues,
    searchParam,
    setSearchParams,
  } = useSearchForm(initialSearchValues, submitValues => {
    setSearchParams(submitValues)
  })

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setSearchParams(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ searchParam })
  }, [searchParam, saveDraft])

  const formik = useFormik({
    initialValues,
    onSubmit: async submitValues => {
      if (selectedGroup && !formik.dirty) {
        openAlert('오류', '변경된 내용이 없습니다.')
        return
      }

      try {
        try {
          await validationSchema.validate(formik.values, { abortEarly: false })
        } catch (error) {
          if (error instanceof Yup.ValidationError) {
            // 모든 에러 메시지를 줄바꿈으로 연결
            const errorMessages = error.errors.map(msg => `• ${msg}`).join('\n')

            openAlert('입력값 검증 오류', errorMessages)
            return
          }
          openAlert('오류', '입력값 검증 중 오류가 발생했습니다.')
          return
        }

        if (saveType === 'new') {
          await registerGroup(submitValues)
        } else {
          await updateGroup(submitValues)
        }

        formik.resetForm({ values: initialValues })
        setGroupItems([])
        setSelectedGroup(null)
        setSelectedGroupItem(null)
        setSelectedItem(null)

        refreshTable()
        setSaveType('new')
      } catch (err) {
        console.error('error', err)
      }
    },
  })

  const refreshTable = useCallback(() => {
    setRefreshKey(prev => prev + 1)
  }, [])

  const apiParams = useMemo(
    () => ({
      undefined,
      _refreshKey: refreshKey,
    }),
    [refreshKey]
  )

  const handleSelectedRow = useCallback(
    async (selected: any) => {
      if (selected.value === null) return // 동일 행 재클릭 시 선택 해제 방지
      if (selected.value) {
        setSelectedGroup(selected.value)
        const refGroupCd = selected.value.refGroupCd
        setSaveType('edit')

        await getGroup(refGroupCd)
        await getGroupItemsByGroup(refGroupCd)

        setSelectedItem(null)
        setSelectedGroupItem(null)
        setSearchParams({ ...searchParam, refGroupCd: refGroupCd })
      } else if (!selected.value) {
        formik.resetForm({ values: initialValues })
        setGroupItems([])
        setSelectedGroup(null)
        setSelectedItem(null)
        setSelectedGroupItem(null)
        setSaveType('new')
      }
    },
    [selectedGroup, groupItems, saveType]
  )

  const handleRegister = useCallback(() => {
    setSaveType('new')
    setSelectedGroup(null)
    setGroupItems([])
    formik.resetForm({ values: initialValues })
  }, [saveType])

  const handleDelete = useCallback(() => {
    openConfirm(
      '삭제 확인',
      '선택하신 그룹을 삭제하시겠습니까?',
      async () => {
        if (!formik.values.refGroupCd) {
          openAlert('오류', '먼저 삭제하실 그룹을 선택해 주십시오.')
          return
        }

        await deleteGroup(formik.values.refGroupCd)
        groupItems.map(item => {
          deleteGroupItem(item.tstRefGroupItemId)
        })

        setSaveType('new')
        formik.resetForm({ values: initialValues })
        setGroupItems([])
        refreshTable()
      },
      () => {
        setSaveType('new')
        formik.resetForm({ values: initialValues })
        setGroupItems([])
        refreshTable()
      }
    )
  }, [formik.values, groupItems])

  const handleRegisterGroupItem = useCallback(async () => {
    if (!selectedGroup) {
      openAlert('오류', '먼저 그룹을 선택해 주십시오.')
      return
    }

    if (!selectedItem) {
      openAlert('오류', '추가할 항목을 선택해 주십시오.')
      return
    }

    const reqBody = {
      refGroupCd: selectedGroup.refGroupCd,
      refCd: selectedItem.refCd,
      sortOrder: selectedItem.sortOrder,
    }

    await registerGroupItem(reqBody)
    await getGroupItemsByGroup(selectedGroup.refGroupCd)

    setSearchParams({ ...searchParam, refGroupCd: selectedGroup.refGroupCd })
    setSelectedItem(null)
  }, [selectedGroup, selectedItem, selectedGroup, searchParam])

  const handleDeleteGroupItem = useCallback(async () => {
    if (!selectedGroup) {
      openAlert('오류', '먼저 그룹을 선택해 주십시오.')
      return
    }

    if (!selectedGroupItem) {
      openAlert('오류', '삭제할 항목을 선택해 주십시오.')
      return
    }

    await deleteGroupItem(selectedGroupItem?.tstRefGroupItemId)
    await getGroupItemsByGroup(selectedGroup.refGroupCd)

    setSearchParams({ ...searchParam, refGroupCd: selectedGroup.refGroupCd })
    setSelectedGroupItem(null)
  }, [selectedGroupItem, selectedGroup, searchParam])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '그룹코드',
        field: 'refGroupCd',
        style: { width: '130px' },
      },
      {
        header: '순서',
        field: 'sortOrder',
      },
      {
        header: '그룹명',
        field: 'refNm',
        style: { textAlign: 'left' },
      },
      {
        header: '그룹명 약어',
        field: 'refAbbrNm',
        style: { textAlign: 'left' },
      },
      {
        header: '그룹명(영문)',
        field: 'refEngNm',
        style: { textAlign: 'left' },
      },
      {
        header: '그룹명 약어(영문)',
        field: 'refEngAbbrNm',
        style: { textAlign: 'left' },
      },
    ],
    []
  )

  const dtColumns2: ColumnProps[] = useMemo(
    () => [
      {
        header: '코드',
        field: 'refCd',
      },
      {
        header: '순서',
        field: 'sortOrder',
      },
      {
        header: '참조명',
        field: 'refNm',
        bodyStyle: { textAlign: 'left' },
      },
    ],
    []
  )

  const dtColumns3: ColumnProps[] = useMemo(
    () => [
      {
        header: '코드',
        field: 'refCd',
      },
      {
        header: '분류',
        field: 'refCateCd',
        body: (rowData: any) =>
          getSystemCodeName('REF_CATE', rowData.refCateCd),
      },
      {
        header: '순서',
        field: 'sortOrder',
      },
      {
        header: '참조명',
        field: 'refNm',
        bodyStyle: { textAlign: 'left' },
      },
    ],
    [getSystemCodeName]
  )

  return {
    dtColumns,
    dtColumns2,
    dtColumns3,
    referenceOptions,
    apiParams,
    searchValues,
    setSearchParams,
    searchParam,
    formik,
    saveType,
    selectedGroup,
    setSelectedGroup,
    selectedGroupItem,
    setSelectedGroupItem,
    selectedItem,
    setSelectedItem,
    groupItems,
    handleSelectedRow,
    handleRegister,
    handleDelete,
    handleRegisterGroupItem,
    handleDeleteGroupItem,
  }
}
