import { FormBtn } from '@/components'
import { SpecimenResponse } from '@/core/dto/tst/specimen.dto'
import { SpecimenContainerDto } from '@/core/dto/tst/tstContainer.dto'
import {
  TestItemListResponse,
  TestItemSpecimenListResponse,
  TestItemSpecimenRegisterRequest,
  TestItemSpecimenResponse,
  TestItemSpecimenUpdateRequest,
} from '@/core/dto/tst/tstItem.dto'
import specimenService from '@/core/services/tst/specimen.service'
import tstContainerService from '@/core/services/tst/tstContainer.service'
import tstItemService from '@/core/services/tst/tstItem.service'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import useSystemCodeStore from '@store/useSystemCodeStore'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import { confirmDialog } from 'primereact/confirmdialog'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useState } from 'react'

interface UseTabTestGeneProps {
  selectedItem: TestItemListResponse | null
  activeIndex: number
}

const validationSchema = Yup.object({
  spcmCd: Yup.string().required('검체는 필수입니다.'),
  estlYn: Yup.boolean().required('필수여부를 선택해주세요.'),
})
const initialValues: TestItemSpecimenRegisterRequest = {
  tstCd: '',
  spcmCd: '',
  sortOrder: 0,
  estlYn: false,
  takeQnty: '',
  engTakeQnty: '',
  useQnty: '',
  engUseQnty: '',
  strgMethod: '',
  engStrgMethod: '',
  spcmStbl: '',
  engSpcmStbl: '',
  takeMethod: '',
  engTakeMethod: '',
  spcmDesc: '',
  engDesc: '',
  caution: '',
  engCaution: '',
  spcmCntnCd: '',
}
export const useTstSpecimen = ({
  selectedItem,
  activeIndex,
}: UseTabTestGeneProps) => {
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const [refreshKey, setRefreshKey] = useState<number>(0)
  const [specimenList, setSpecimenList] = useState<SpecimenResponse[]>([])
  const [containerList, setContainerList] = useState<SpecimenContainerDto[]>([])
  const [spcmCateCd, setSpcmCateCd] = useState<string>('')

  const [tstSpecimenDetail, setTstSpecimenDetail] =
    useState<TestItemSpecimenResponse | null>(null)

  const { getSystemCodes, makeCodeOptions, systemCodes } = useSystemCodeStore()
  const { openDialog } = useDialog(DialogType.TestItemSpecimenHistoryDlg)
  const { openDialog: openCustomDialog } = useDialog(DialogType.CustomDlg)

  const { openDialog: openUpdteReasonDialog } = useDialog(
    DialogType.CustomerUpdateReasonDlg
  )

  useEffect(() => {
    getSystemCodes(['SPCM_CATE'])
  }, [])

  useEffect(() => {
    setTstSpecimenDetail(null)
  }, [selectedItem])

  // 검색용 옵션 ('전체' 포함)
  const spcmCateOptions = useMemo(
    () => [{ label: '선택', value: '' }, ...makeCodeOptions('SPCM_CATE')],
    [systemCodes, makeCodeOptions]
  )

  const apiParams = useMemo(() => {
    return {
      tstCd: selectedItem?.tstCd,
      refreshKey,
    }
  }, [selectedItem?.tstCd, refreshKey])

  //검사종목 검체 상세조회
  const { callApi: getTstSpecimenDetail } = useApi({
    api: tstItemService.getTstSpecimenDetail,
    onSuccess: data => {
      setTstSpecimenDetail(data)
    },
  })
  //검체 목록 조회
  const { callApi: getSpecimens } = useApi({
    api: specimenService.getSpecimens,
    onSuccess: data => {
      setSpecimenList(data)
    },
  })
  //검체용기 목록 조회
  const { callApi: getContainers } = useApi({
    api: tstContainerService.getContainers,
    onSuccess: data => {
      setContainerList(data)
    },
  })
  //검사 종목 검체 등록
  const { callApi: registerTstSpcm } = useApi({
    api: tstItemService.registerTstSpecimen,
    onSuccess: () => {
      openAlert('등록 완료', '검체가 등록되었습니다.')
      setRefreshKey(prevState => prevState + 1)
      setTstSpecimenDetail(null)
      formik.resetForm({ values: initialValues })
    },
    onError: () => openAlert('오류', '검체 등록에 실패하였습니다.'),
  })

  const { callApi: updateTstSpcm } = useApi<
    { spcmId: string; body: TestItemSpecimenUpdateRequest },
    TestItemSpecimenResponse
  >({
    api: tstItemService.updateTstSpecimen,
    onSuccess: () => {
      openAlert('수정 완료', '검체가 수정되었습니다.')
      setRefreshKey(prevState => prevState + 1)
      formik.resetForm({ values: initialValues })
    },
    onError: () => openAlert('오류', '검체 수정에 실패하였습니다.'),
  })

  const { callApi: deleteTstSpcm } = useApi({
    api: tstItemService.deleteTstSpecimen,
    onSuccess: () => {
      openAlert('삭제 완료', '검체가 삭제되었습니다.')
      setRefreshKey(prevState => prevState + 1)
      formik.resetForm({ values: initialValues })
    },
    onError: () => openAlert('오류', '검체 삭제에 실패하였습니다.'),
  })
  // ====검체 옵션 생성 로직====

  useEffect(() => {
    if (!spcmCateCd) {
      setSpecimenList([])
      formik.setFieldValue('spcmCd', '')
      return
    }

    getSpecimens({ spcmCateCd }).then(() => {
      if (tstSpecimenDetail?.spcmCd) {
        formik.setFieldValue('spcmCd', tstSpecimenDetail.spcmCd)
      }
    })
  }, [spcmCateCd])
  const handleSpcmCateChange = useCallback((e: { value: string }) => {
    setSpcmCateCd(e.value)
  }, [])
  const spcmOptions = useMemo(
    () =>
      specimenList.map(spcm => ({
        label: spcm.spcmNm,
        value: spcm.spcmCd,
      })),
    [specimenList]
  )

  // ====검체용기 옵션 생성 로직====
  useEffect(() => {
    getContainers({})
  }, [])

  const containerOptions = useMemo(
    () =>
      containerList.map(cntn => ({
        label: cntn.cntnNm, // ← 실제 필드명 맞게
        value: cntn.spcmCntnCd,
      })),
    [containerList]
  )
  const handleCreate = useCallback(
    (data: TestItemSpecimenRegisterRequest) => {
      openConfirm(
        '생성 확인',
        '검체를 생성하시겠습니까?',
        async () => await registerTstSpcm(data)
      )
    },
    [registerTstSpcm, openConfirm]
  )
  const handleUpdate = useCallback(
    (data: TestItemSpecimenUpdateRequest) => {
      if (!tstSpecimenDetail) {
        openAlert('오류', '수정할 검체를 선택해주세요.')
        return
      }
      openConfirm(
        '수정 확인',
        '검체를 수정하시겠습니까?',
        async () =>
          await updateTstSpcm({ spcmId: tstSpecimenDetail.spcmId, body: data })
      )
    },
    [tstSpecimenDetail, updateTstSpcm]
  )
  const handleDelete = useCallback(() => {
    openConfirm('삭제 확인', '검체를 삭제하시겠습니까?', async () => {
      await deleteTstSpcm(tstSpecimenDetail!.spcmId)
      formik.resetForm({ values: initialValues })
    })
  }, [deleteTstSpcm, openConfirm])
  // const handleSelectionChange = useCallback((e: any) => {
  //   setTstSpecimenDetail(e.value)
  // }, [])

  const formik = useFormik({
    initialValues,
    validationSchema,
    enableReinitialize: true,
    onSubmit: values => {
      if (tstSpecimenDetail) {
        // 수정 모드일 때 변경사항 체크
        if (!formik.dirty) {
          openCustomDialog({
            data: {
              header: '오류',
              content: '변경된 내용이 없습니다.',
              footer: {
                close: {
                  txt: '확인',
                },
              },
            },
          })
          return
        }

        const { spcmCd, ...updateData } = values
        // handleUpdate(updateData as TestItemSpecimenUpdateRequest)
        confirmDialog({
          message: '수정사유를 등록하겠습니까?',
          header: '검사종목 검체 수정',
          icon: 'pi pi-question-circle',
          acceptLabel: '예',
          rejectLabel: '아니오',
          accept: () => {
            openUpdteReasonDialog({
              data: {
                header: '검사종목 검체 수정',
                onConfirm: async (reason: string) => {
                  const reqBody = {
                    ...values,
                    updateReason: reason,
                  } as TestItemSpecimenUpdateRequest
                  await updateTstSpcm({
                    spcmId: tstSpecimenDetail!.spcmId,
                    body: reqBody,
                  })
                },
              },
            })
          },
          reject: async () => {
            const reqBody = { ...values } as TestItemSpecimenUpdateRequest
            await updateTstSpcm({
              spcmId: tstSpecimenDetail!.spcmId,
              body: reqBody,
            })
          },
        })
      } else {
        handleCreate(values)
      }
    },
  })

  useEffect(() => {
    if (tstSpecimenDetail) {
      formik.resetForm({ values: tstSpecimenDetail })
      setSpcmCateCd(tstSpecimenDetail.spcmCateCd || '')
    } else {
      formik.resetForm({ values: initialValues })
      if (selectedItem) {
        formik.setFieldValue('tstCd', selectedItem.tstCd)
      }
    }
  }, [tstSpecimenDetail, selectedItem])

  const handleNullableFieldChange = useCallback(
    (fieldName: string) => (e: React.ChangeEvent<HTMLInputElement>) => {
      formik.setFieldValue(fieldName, e.target.value || null)
    },
    [formik]
  )
  const handleNew = useCallback(() => {
    setTstSpecimenDetail(null)
    setSpcmCateCd('')
  }, [])

  const handleSelectChange = useCallback(
    (fieldName: string) => (e: { value: any }) => {
      formik.setFieldValue(fieldName, e.value || null)
    },
    [formik]
  )

  const handleShowHistory = useCallback(() => {
    if (!tstSpecimenDetail) {
      openAlert('오류', '변경이력을 조회할 검체를 선택해주세요.')
      return
    }
    openDialog({
      data: {
        tstCd: tstSpecimenDetail.tstCd,
        spcmCd: tstSpecimenDetail.spcmCd,
        header: '검체 변경이력',
      },
    })
  }, [tstSpecimenDetail, openDialog])
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '검체코드',
        field: 'spcmCd',
        style: { width: '55px' },
      },
      {
        header: '순서',
        field: 'sortOrder',
        style: { width: '55px' },
      },
      {
        header: '검체명',
        field: 'spcmNm',
        style: { textAlign: 'left' },
      },
      {
        header: '필수',
        field: 'estlYn',
        style: { width: '80px' },
        body: (rowData: TestItemSpecimenListResponse) =>
          rowData.estlYn ? '예' : '아니오',
      },
    ],
    []
  )

  const topBtns: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        txt: '변경이력 조회',
        action: handleShowHistory,
        authorities: ['AU_BOM'],
      },
      {
        key: 'add',
        txt: '삭제',
        action: handleDelete,
        authorities: ['AU_BOM'],
      },
      { key: 'add', action: handleNew, authorities: ['AU_BOM'] },
      { key: 'save', action: formik.handleSubmit, authorities: ['AU_BOM'] },
    ],
    [handleShowHistory, handleNew, formik.handleSubmit]
  )
  const gridEmptyMessage = useCallback(() => customEmptyMessageThin(), [])

  return {
    formik,
    apiParams,
    dtColumns,
    topBtns,
    // handleSelectionChange,
    handleNullableFieldChange,
    handleSelectChange,
    gridEmptyMessage,
    spcmCateOptions,
    getTstSpecimenDetail,
    handleSpcmCateChange,
    spcmOptions,
    containerOptions,
    spcmCateCd,
  }
}
