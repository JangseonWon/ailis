import { AxiosResponse } from 'axios'
import { useCallback, useEffect, useState } from 'react'
import useApi from './api/useApi'
import { useAutoSelectTree } from './useAutoSelectTree'

/**
 * Master-Detail 뷰 패턴을 위한 통합 훅
 * 트리/목록에서 아이템을 선택하면 해당 아이템의 상세 데이터를 페이징으로 조회하는 패턴에 사용
 *
 * @template MasterItem - 마스터(부모) 아이템의 타입 (예: DepartmentTreeNode)
 * @template DetailData - 디테일(자식) 데이터의 타입 (예: UserResponse 페이지)
 */
export interface MasterDetailConfig<MasterItem, DetailData> {
  /** 마스터 데이터 조회 API */
  masterApi: () => Promise<AxiosResponse<MasterItem[], any, {}>>

  /** 디테일 데이터 조회 API (파라미터를 받는 함수) */
  detailApi: (params: any) => Promise<AxiosResponse<DetailData>>

  /** 마스터 아이템에서 ID를 추출하는 함수 */
  getItemId: (item: MasterItem) => string

  /** 마스터 ID를 디테일 API 파라미터로 변환하는 함수 */
  buildDetailParams?: (masterId: string, page: number, size: number) => any

  /** 첫 번째 마스터 아이템을 자동으로 선택할지 여부 (기본값: true) */
  autoSelectFirst?: boolean

  /** 초기 페이지 크기 (기본값: 20) */
  initialPageSize?: number

  /** API 성공/에러 콜백 */
  onDetailSuccess?: (data: DetailData) => void
  onDetailError?: (error: any) => void
  onMasterLoaded?: (data: MasterItem[]) => void
}

/**
 * Master-Detail 뷰를 위한 통합 훅
 *
 * 사용 예시:
 * ```typescript
 * const {
 *   selectedMaster,
 *   detailData,
 *   handleTreeLoaded,
 *   handleItemSelect,
 *   handlePageChange
 * } = useMasterDetailView({
 *   masterApi: () => systemService.getDepartmentTree(),
 *   detailApi: (params) => systemService.getUsersByDepartmentId(params),
 *   getItemId: (dept) => dept.key,
 *   buildDetailParams: (masterId, page, size) => ({
 *     departmentId: masterId,
 *     page,
 *     size,
 *   }),
 *   autoSelectFirst: true,
 *   initialPageSize: 15
 * })
 * ```
 */
export const useMasterDetailView = <MasterItem, DetailData>(
  config: MasterDetailConfig<MasterItem, DetailData>
) => {
  const {
    masterApi,
    detailApi,
    getItemId,
    buildDetailParams,
    autoSelectFirst = true,
    initialPageSize = 20,
    onDetailSuccess,
    onDetailError,
    onMasterLoaded,
  } = config

  // 페이징 상태 관리
  const [currentPage, setCurrentPage] = useState(0)
  const [pageSize, setPageSize] = useState(initialPageSize)

  // 마스터 아이템 자동 선택 관리
  const {
    selectedItem: selectedMaster,
    handleTreeLoaded: handleMasterLoaded,
    handleItemSelect,
    clearSelection: clearMasterSelection,
    setSelectedItem: setSelectedMaster,
  } = useAutoSelectTree<MasterItem>(undefined, autoSelectFirst)

  // 디테일 데이터 조회 API
  const { callApi: callDetailApi, data: detailData } = useApi<any, DetailData>({
    api: detailApi,
    onSuccess: onDetailSuccess,
    onError: onDetailError,
  })

  // 디테일 데이터 로드
  const loadDetailData = useCallback(() => {
    if (selectedMaster) {
      const masterId = getItemId(selectedMaster)
      const params = buildDetailParams
        ? buildDetailParams(masterId, currentPage, pageSize)
        : {
            departmentId: masterId, // 기본값 (하위 호환성)
            page: currentPage,
            size: pageSize,
          }
      callDetailApi(params)
    }
  }, [selectedMaster, getItemId, currentPage, pageSize, buildDetailParams])

  // 마스터 선택 변경 시 첫 페이지로 리셋하고 데이터 로드
  useEffect(() => {
    if (selectedMaster) {
      if (currentPage === 0) {
        loadDetailData()
      } else {
        setCurrentPage(0) // 이것이 다음 useEffect를 트리거
      }
    }
  }, [selectedMaster])

  // 페이지나 페이지 크기 변경 시 데이터 로드
  useEffect(() => {
    if (selectedMaster && currentPage >= 0) {
      loadDetailData()
    }
  }, [currentPage, pageSize])

  // 마스터 데이터 로드 완료 시 처리
  const handleTreeLoaded = useCallback(
    (treeData: MasterItem[]) => {
      onMasterLoaded?.(treeData)
      handleMasterLoaded(treeData)
    },
    [handleMasterLoaded, onMasterLoaded]
  )

  // 페이지 변경 핸들러 (DataTable에서 사용)
  const handlePageChange = useCallback((event: any) => {
    setCurrentPage(event.page)
    setPageSize(event.rows)
  }, [])

  // 첫 페이지로 이동
  const resetToFirstPage = useCallback(() => {
    setCurrentPage(0)
  }, [])

  // 마스터 아이템 선택 시 처리 (첫 페이지로 리셋)
  const handleMasterSelect = useCallback(
    (item: MasterItem) => {
      handleItemSelect(item)
      resetToFirstPage()
    },
    [handleItemSelect, resetToFirstPage]
  )

  // 마스터 아이템을 수동으로 설정 (자동 선택 우회)
  const selectMaster = useCallback(
    (item: MasterItem) => {
      setSelectedMaster(item)
      resetToFirstPage()
    },
    [setSelectedMaster, resetToFirstPage]
  )

  // 전체 데이터 새로고침 (마스터는 다시 로드하지 않고 디테일만)
  const refreshAll = useCallback(() => {
    loadDetailData()
  }, [loadDetailData])

  return {
    // 마스터 관련
    selectedMaster: selectedMaster as MasterItem,

    // 디테일 관련
    detailData,

    // 페이징 관련
    currentPage,
    pageSize,

    // 이벤트 핸들러 (컴포넌트에서 직접 사용)
    handleTreeLoaded, // ApiTreeV2의 onSuccess에 연결
    handleMasterSelect, // 트리 노드 클릭 시 사용
    handlePageChange, // ApiDataTable의 onPage에 연결

    // 프로그래밍 방식 제어
    selectMaster, // 코드에서 직접 마스터 선택
    clearMasterSelection, // 마스터 선택 해제
    refreshAll, // 디테일 데이터 새로고침
    resetToFirstPage, // 첫 페이지로 이동
  }
}
