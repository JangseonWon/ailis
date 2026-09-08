import {
  PatientDetailResponse,
  TstItemResponse,
} from '@/core/dto/tst/testRequest.dto'
import testRequestService from '@/core/services/tst/testRequest.service'
import { useEffect, useRef, useState } from 'react'

export function useTestRequestSelection() {
  // 체크박스 선택용 state (다중 선택)
  const [checkboxSelection, setCheckboxSelection] = useState<any[]>([])

  // row 클릭 선택용 state (단일 선택)
  const [selectedRowId, setSelectedRowId] = useState<string | undefined>(
    undefined
  )

  // 수진자 상세 데이터 state
  const [patientDetail, setPatientDetail] =
    useState<PatientDetailResponse | null>(null)

  // 검사항목 데이터 state
  const [testItemData, setTestItemData] = useState<TstItemResponse[]>([])
  const abortControllerRef = useRef<AbortController | null>(null)

  // row 클릭 시 수진자 상세 조회하여 검사항목 데이터 로드
  const handleRowClick = async (e: { data: any; originalEvent?: any }) => {
    setSelectedRowId(e.data.patientId)

    // 이전 요청 취소 (race condition 방지)
    if (abortControllerRef.current) {
      abortControllerRef.current.abort()
    }

    // 새 AbortController 생성
    abortControllerRef.current = new AbortController()

    try {
      // 수진자 상세 조회
      const response = await testRequestService.getPatientDetail(
        e.data.patientId,
        { signal: abortControllerRef.current.signal }
      )
      const detail = response.data
      setPatientDetail(detail)

      // 검사항목 조회 추가 (동일한 AbortController 사용)
      const itemsResponse = await testRequestService.getTstItemsByPatient(
        detail.tstReqDt.toString(), // LocalDate → string
        detail.tstReqNo,
        { signal: abortControllerRef.current.signal } // 취소 로직 추가
      )
      setTestItemData(itemsResponse.data || [])
    } catch (error: any) {
      // abort된 요청은 무시
      if (error.name === 'CanceledError') return

      console.error('Failed to fetch patient detail:', error)
      setPatientDetail(null)
      setTestItemData([])
    }
  }

  // 컴포넌트 언마운트 시 진행 중인 요청 취소
  useEffect(() => {
    return () => {
      if (abortControllerRef.current) {
        abortControllerRef.current.abort()
      }
    }
  }, [])

  return {
    checkboxSelection,
    setCheckboxSelection,
    selectedRowId,
    patientDetail,
    testItemData,
    handleRowClick,
  }
}
