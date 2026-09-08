import {
  IfCustInfoCommand,
  IfCustInfoResponse,
} from '@/core/dto/customer/ifCustInfo.dto'
import { IfFieldInfoResponse } from '@/core/dto/customer/ifFieldInfo.dto'
import ifCustInfoService from '@/core/services/customer/ifCustInfo.service'
import ifFieldInfoService from '@/core/services/customer/ifFieldInfo.service'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useFormik } from 'formik'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useState } from 'react'

interface UseTabCustomerExcelProps {
  customerData: any
}

interface ColumnMapping {
  ifConfInfoId?: string
  ifFieldInfoId: string
  ifFieldNm?: string
  colIdx: number
  _uiKey?: string
}

const validationSchema = Yup.object({
  headerInclYn: Yup.boolean().required(),
  skipRowCnt: Yup.number()
    .min(0, '무시행갯수는 0 이상이어야 합니다.')
    .required(),
  columnMappings: Yup.array()
    .min(1, '컬럼 매핑 정보를 1개 이상 등록해야 합니다.')
    .required(),
})

const initialFormValues = {
  custMstId: '',
  custCd: '',
  headerInclYn: true,
  skipRowCnt: 0,
  ifDesc: '',
  columnMappings: [] as ColumnMapping[],
}

export const useTabCustomerExcel = ({
  customerData,
}: UseTabCustomerExcelProps) => {
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const custMstId = customerData?.custMstId || ''

  // 필드 목록
  const [fieldList, setFieldList] = useState<IfFieldInfoResponse[]>([])

  // 필드 목록을 Map으로 변환 (빠른 조회용)
  const fieldMap = useMemo(
    () =>
      fieldList.reduce(
        (acc, field) => {
          acc[field.ifFieldInfoId] = field
          return acc
        },
        {} as Record<string, IfFieldInfoResponse>
      ),
    [fieldList]
  )

  // 현재 로드된 설정 ID (1고객 1양식이므로 localStorage 불필요)
  const [selectedConfigId, setSelectedConfigId] = useState<string | undefined>(
    undefined
  )

  // 로딩/에러 상태
  const [isLoading, setIsLoading] = useState<boolean>(false)
  const [error, setError] = useState<string | null>(null)

  // 편집 모드
  const isEditMode = useMemo(() => !!selectedConfigId, [selectedConfigId])

  const formik = useFormik({
    initialValues: initialFormValues,
    enableReinitialize: false,
    validationSchema: validationSchema,
    onSubmit: async values => {
      setIsLoading(true)
      setError(null)

      try {
        const command: IfCustInfoCommand = {
          custMstId: customerData.custMstId,
          custCd: customerData.custCd,
          applyStartDt: new Date().toISOString().split('T')[0],
          headerInclYn: values.headerInclYn,
          skipRowCnt: values.skipRowCnt,
          ifDesc: values.ifDesc,
          confInfoList: values.columnMappings.map(m => ({
            ifConfInfoId: m.ifConfInfoId, // 백엔드에서 자동 생성
            ifFieldInfoId: m.ifFieldInfoId,
            colIdx: m.colIdx,
          })),
        }

        // 신규/수정 구분 없이 항상 createIfCustInfo 호출
        // 백엔드에서 이력 관리 로직에 따라 INSERT/UPDATE 자동 결정
        await ifCustInfoService.createIfCustInfo(command)
        openAlert('성공', '저장되었습니다.')

        await fetchExcelConfigs()
        setSelectedConfigId(undefined)
      } catch (err: any) {
        setError(err.message)
        const errorMessage =
          err?.response?.data?.detail || '저장에 실패했습니다.'
        openAlert('오류', errorMessage)
      } finally {
        setIsLoading(false)
      }
    },
  })

  // 필드 목록 조회
  const loadFieldList = useCallback(async () => {
    try {
      const response = await ifFieldInfoService.getIfFieldInfoList()
      setFieldList(response.data || [])
    } catch (error) {
      console.error('필드 목록 조회 실패:', error)
    }
  }, [])

  const fetchExcelConfigs = useCallback(async () => {
    if (!custMstId) return

    setIsLoading(true)
    setError(null)

    try {
      // 1고객 1양식이므로 항상 목록 조회 후 첫 번째 항목 사용
      const response = await ifCustInfoService.getIfCustInfoList({
        custMstId,
        page: 0,
        size: 1,
      })

      const config = response.data?.content?.[0] || null

      if (config && config.ifCustInfoId) {
        // 설정이 있으면 Formik 상태 업데이트
        setSelectedConfigId(config.ifCustInfoId)

        formik.setValues({
          custMstId: config.custMstId,
          custCd: config.custCd,
          headerInclYn: config.headerInclYn,
          skipRowCnt: config.skipRowCnt || 0,
          ifDesc: config.ifDesc || '',
          columnMappings:
            config.confInfoList?.map(c => ({
              ...c,
              _uiKey: c.ifConfInfoId,
            })) || [],
        })
      } else {
        // 설정이 없으면 초기화
        formik.resetForm({
          values: {
            ...initialFormValues,
            custMstId: customerData.custMstId,
            custCd: customerData.custCd,
          },
        })
        setSelectedConfigId(undefined)
      }
    } catch (err: any) {
      setError(err.message)
    } finally {
      setIsLoading(false)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [custMstId, customerData.custMstId, customerData.custCd])

  // 저장
  const handleSave = useCallback(async () => {
    const errors = await formik.validateForm()
    if (Object.keys(errors).length > 0) {
      for (const key of Object.keys(validationSchema.fields)) {
        const errorKey = key as keyof typeof errors
        if (errors[errorKey]) {
          openAlert('알림', String(errors[errorKey]))
          return
        }
      }
    }
    formik.handleSubmit()
  }, [formik])

  // 컬럼 삭제
  const handleDeleteColumns = useCallback(
    (rows: ColumnMapping[]) => {
      if (rows.length === 0) {
        openAlert('알림', '삭제할 항목을 선택해주세요.')
        return
      }

      const updatedMappings = formik.values.columnMappings.filter(
        mapping => !rows.includes(mapping)
      )
      formik.setFieldValue('columnMappings', updatedMappings)
    },
    [formik]
  )

  // 초기 로드: 표준 필드 목록 조회
  useEffect(() => {
    loadFieldList()
  }, [loadFieldList])

  // 고객 데이터 변경 시: 기존 Excel 설정 조회
  useEffect(() => {
    if (customerData?.custMstId) {
      fetchExcelConfigs()
    }
  }, [customerData?.custMstId, fetchExcelConfigs])

  return {
    // Formik
    formik,

    // State
    fieldList,
    fieldMap,
    isLoading,
    error,
    isEditMode,
    selectedConfigId,

    // Handlers
    handleSave,
    handleDeleteColumns,
    setIsLoading,
    setSelectedConfigId,
    fetchExcelConfigs,
  }
}
