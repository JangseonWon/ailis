import { DepartmentDetailResponse } from '@/core/dto/system/department.dto'
import departmentService from '@/core/services/system/department.service'
import useApi from '@hooks/shared/api/useApi'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { DialogKind } from '@store/useGlobalStore'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import { useEffect, useMemo } from 'react'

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
  deptTypeCd: Yup.string().required('부서유형은 필수입니다.'),
  deptOpenDt: Yup.date().required('부서개설일은 필수입니다.'),
  useYn: Yup.string().required('사용여부는 필수입니다.'),
  telNo: Yup.string()
    .required('전화번호는 필수입니다.')
    .matches(/^\d{2,4}-\d{3,4}-\d{4}$/, '전화번호 형식이 올바르지 않습니다.'),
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
  deptHeadNm: '',
  deptTypeCd: '',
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
}

interface UseDepartmentDetailDlgProps {
  dialogKind: DialogKind
  dialogData?: any
  isDialogShow: boolean
  onSuccess: () => void
}

export const useDepartmentDetailDlg = ({
  dialogKind,
  dialogData,
  isDialogShow,
  onSuccess,
}: UseDepartmentDetailDlgProps) => {
  // 시스템 코드 로드 및 옵션 생성
  const { useCodeOptions } = useSystemCode(['DT'])

  // 부서 등록 API
  const { callApi: createDepartment } = useApi({
    api: departmentService.registerDepartment,
    onSuccess: () => {
      alert('부서가 등록되었습니다.')
      onSuccess()
    },
    onError: err => {
      if (err.response?.status === 409) {
        alert(err.response.data.message)
      } else {
        alert('부서 정보 저장에 실패했습니다.')
      }
    },
  })

  // 부서 수정 API
  const { callApi: updateDepartment } = useApi({
    api: (params: DepartmentDetailResponse) =>
      departmentService.updateDepartment(params.deptCd, params),
    onSuccess: () => {
      alert('부서가 수정되었습니다.')
      onSuccess()
    },
    onError: err => {
      if (err.response?.status === 409) {
        alert(err.response.data.message)
      } else {
        alert('부서 정보 저장에 실패했습니다.')
      }
    },
  })

  // 부서 유형 옵션
  const deptTypeOptions = useCodeOptions('DT')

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
      createDepartment(values)
    } else {
      updateDepartment(values)
    }
  }

  // Formik 설정
  const formik = useFormik<DepartmentDetailResponse>({
    initialValues,
    validationSchema,
    onSubmit: handleSubmit,
  })

  // 다이얼로그 열릴 때 데이터 설정
  useEffect(() => {
    if (dialogKind === 'modify' && dialogData) {
      // Sanitize the data: merge with initialValues and convert nulls to empty strings
      const dataToSet = { ...initialValues, ...dialogData }
      Object.keys(dataToSet).forEach(key => {
        if (dataToSet[key] === null) {
          dataToSet[key] = ''
        }
      })
      formik.setValues(dataToSet)
    } else {
      formik.setValues(initialValues)
    }
  }, [isDialogShow, dialogKind, dialogData])

  return {
    formik,
    deptTypeOptions,
    useYnOptions,
  }
}
