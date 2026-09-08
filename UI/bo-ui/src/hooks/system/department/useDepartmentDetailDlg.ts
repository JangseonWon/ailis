import {
  DepartmentDetailResponse,
  DepartmentRegisterCommand,
  DepartmentUpdateCommand,
} from '@/core/dto/system/department.dto'
import departmentService from '@/core/services/system/department.service'
import systemCodeService from '@/core/services/system/systemCode.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { DialogKind } from '@store/useGlobalStore'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import { useEffect, useMemo, useState } from 'react'

const formatDate = (date: Date | string | undefined | null): string | null => {
  if (!date) return null
  const d = new Date(date)
  const year = d.getFullYear()
  const month = (d.getMonth() + 1).toString().padStart(2, '0')
  const day = d.getDate().toString().padStart(2, '0')
  return `${year}-${month}-${day}`
}

const validationSchema = Yup.object().shape({
  deptCd: Yup.string().required('부서코드는 필수입니다.'),
  deptNm: Yup.string().required('부서명은 필수입니다.'),
  upDeptCd: Yup.string()
    .required('상위부서는 필수입니다.')
    .test('not-self', '상위부서를 다시 선택해 주세요', function (value) {
      return value !== this.parent.deptCd
    }),
  deptLvl: Yup.number().required('부서레벨은 필수입니다.'),
  sortOrder: Yup.number().required('정렬순서는 필수입니다.'),
  deptTypes: Yup.array()
    .of(
      Yup.object().shape({
        deptTypeCd: Yup.string().required(),
        deptTypeNm: Yup.string().required(),
      })
    )
    .min(1, '부서유형은 최소 1개 이상 선택해야 합니다.')
    .required('부서유형은 필수입니다.'),
  useYn: Yup.string().required('사용여부는 필수입니다.'),
  telNo: Yup.string().matches(
    /^\d{2,4}-\d{3,4}-\d{4}$/,
    '전화번호 형식이 올바르지 않습니다.'
  ),
})

const initialValues: DepartmentDetailResponse = {
  deptCd: '',
  upDeptCd: '',
  deptNm: '',
  deptAbbrNm: '',
  deptEngNm: '',
  deptEngAbbrNm: '',
  deptLvl: 0,
  sortOrder: 0,
  deptheadId: '',
  deptheadNm: '',
  deptTypes: [],
  locDivCd: '',
  deptOpenDt: new Date(),
  deptCloseDt: undefined,
  telNo: '',
  faxNo: '',
  zipcd: '',
  addr1: '',
  addr2: '',
  useYn: true,
  bzoffiCd: '',
  barcodeStartNo: '',
  barcodeEndNo: '',
}

interface UseDepartmentDetailDlgProps {
  dialogKind: DialogKind
  dialogData?: any
  isDialogShow: boolean
  onSuccess: () => void
}

const useDepartmentDetailDlg = ({
  dialogKind,
  dialogData,
  isDialogShow,
  onSuccess,
}: UseDepartmentDetailDlgProps) => {
  // useDialog 훅 호출
  const { openAlert } = useDialog(DialogType.CustomDlg)

  // 부서유형 객체 배열을 표시용 문자열로 변환
  const getDeptTypeDisplayNames = (
    codes: Array<{ deptTypeCd: string; deptTypeNm: string }> | undefined
  ): string => {
    if (!codes || codes.length === 0) return ''
    // Simply extract deptTypeNm from each object
    return codes.map(code => code.deptTypeNm).join(', ')
  }

  // 부서 등록 API
  const { callApi: createDepartment } = useApi({
    api: departmentService.registerDepartment,
    onSuccess: () => {
      openAlert('성공', '부서가 등록되었습니다.')
      onSuccess()
    },
    onError: err => {
      if (err.response?.status === 409) {
        openAlert('오류', err.response.data.message)
      } else {
        openAlert('오류', '부서 정보 저장에 실패했습니다.')
      }
    },
  })

  // 부서 수정 API
  const { callApi: updateDepartment } = useApi({
    api: (params: { deptCd: string; data: DepartmentUpdateCommand }) =>
      departmentService.updateDepartment(params.deptCd, params.data),
    onSuccess: () => {
      openAlert('성공', '부서가 수정되었습니다.')
      onSuccess()
    },
    onError: err => {
      if (err.response?.status === 409) {
        openAlert('오류', err.response.data.message)
      } else {
        openAlert('오류', '부서 정보 저장에 실패했습니다.')
      }
    },
  })

  // 사용여부 옵션
  const useYnOptions = useMemo(
    () => [
      { label: '사용', value: true },
      { label: '미사용', value: false },
    ],
    []
  )

  // 폼 제출 핸들러
  const handleSubmit = (values: DepartmentDetailResponse) => {
    if (dialogKind === 'create') {
      const deptTypeCodes =
        values.deptTypes?.map(dt =>
          typeof dt === 'string' ? dt : dt.deptTypeCd
        ) || []

      const command: DepartmentRegisterCommand = {
        deptCd: values.deptCd,
        deptNm: values.deptNm,
        upDeptCd: values.upDeptCd || null,
        deptheadId: values.deptheadId || null,
        deptLvl: values.deptLvl,
        sortOrder: values.sortOrder,
        deptTypes: deptTypeCodes,
        deptAbbrNm: values.deptAbbrNm || null,
        deptEngNm: values.deptEngNm || null,
        deptEngAbbrNm: values.deptEngAbbrNm || null,
        deptOpenDt: formatDate(values.deptOpenDt),
        deptCloseDt: formatDate(values.deptCloseDt),
        useYn: values.useYn,
        telNo: values.telNo || null,
        faxNo: values.faxNo || null,
        zipcd: values.zipcd || null,
        addr1: values.addr1 || null,
        addr2: values.addr2 || null,
        bzoffiCd: values.bzoffiCd || null,
        barcodeStartNo: values.barcodeStartNo || null,
        barcodeEndNo: values.barcodeEndNo || null,
      }
      createDepartment(command)
    } else {
      const deptTypeCodes =
        values.deptTypes?.map(dt =>
          typeof dt === 'string' ? dt : dt.deptTypeCd
        ) || []

      const command: DepartmentUpdateCommand = {
        upDeptCd: values.upDeptCd || null,
        deptNm: values.deptNm,
        deptAbbrNm: values.deptAbbrNm || null,
        deptEngNm: values.deptEngNm || null,
        deptEngAbbrNm: values.deptEngAbbrNm || null,
        deptLvl: values.deptLvl,
        sortOrder: values.sortOrder,
        deptheadId: values.deptheadId || null,
        deptTypes: deptTypeCodes,
        locDivCd: values.locDivCd || null,
        deptOpenDt: formatDate(values.deptOpenDt),
        deptCloseDt: formatDate(values.deptCloseDt),
        telNo: values.telNo || null,
        faxNo: values.faxNo || null,
        zipcd: values.zipcd || null,
        addr1: values.addr1 || null,
        addr2: values.addr2 || null,
        bzoffiCd: values.bzoffiCd || null,
        useYn: values.useYn,
        barcodeStartNo: values.barcodeStartNo || null,
        barcodeEndNo: values.barcodeEndNo || null,
      }
      updateDepartment({ deptCd: values.deptCd, data: command })
    }
  }

  // Formik 설정
  const formik = useFormik<DepartmentDetailResponse>({
    initialValues,
    validationSchema,
    onSubmit: handleSubmit,
    validateOnChange: false, // 입력 중에는 검증하지 않음
    validateOnBlur: false, // blur 시에도 검증하지 않음 (저장 버튼 클릭 시만 검증)
  })

  // 다이얼로그 열릴 때 데이터 설정
  useEffect(() => {
    if (isDialogShow) {
      // 다이얼로그 열릴 때: 데이터 설정
      if (dialogKind === 'modify' && dialogData) {
        const dataToSet = { ...initialValues, ...dialogData }

        // Keep deptTypes as full objects (code + name) for display
        if (dialogData.deptTypes && Array.isArray(dialogData.deptTypes)) {
          dataToSet.deptTypes = dialogData.deptTypes
        }

        Object.keys(dataToSet).forEach(key => {
          if (dataToSet[key] === null) {
            dataToSet[key] = key === 'deptTypes' ? [] : ''
          }
        })
        formik.setValues(dataToSet, false) // false = validate 하지 않음
      } else {
        formik.setValues(initialValues, false)
      }
      // 에러 상태 초기화
      formik.setErrors({})
      formik.setTouched({})
    } else {
      // 다이얼로그 닫힐 때: 모든 상태 초기화
      formik.resetForm()
    }
  }, [isDialogShow, dialogKind, dialogData])

  return {
    formik,
    useYnOptions,
    getDeptTypeDisplayNames,
  }
}
export default useDepartmentDetailDlg
