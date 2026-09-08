import { HeaderParams } from '@/core/dto/shared/shared.dto'
import {
  TestReferenceAutoCompleteParam,
  TestReferenceAutoCompleteResponse,
  TestReferenceGroupItemRegisterRequest,
  TestReferenceGroupItemResponse,
  TestReferenceGroupItemUpdateRequest,
  TestReferenceGroupRegisterRequest,
  TestReferenceGroupResponse,
  TestReferenceGroupUpdateRequest,
  TestReferenceRegisterRequest,
  TestReferenceResponse,
  TestReferenceSearchParam,
  TestReferenceUpdateRequest,
} from '@/core/dto/tst/tstReference.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const tstReferenceService = {
  // ==================== TestReference API ====================

  // 검사 항목 전체 조회 (Flow - 배열로 반환)
  getAllReferences: (
    params?: TestReferenceSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceResponse[]>> =>
    api.get(`/api/tst/bbs/tst-ref`, params, headerParams),

  // 검사 항목 전체 조회 (Flow - 배열로 반환)
  getSelectReferences: (
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceResponse[]>> =>
    api.get(`/api/tst/bbs/tst-ref?refCateCd=REF_CATE_ETC`, headerParams),

  // 검사 항목 단건 조회
  getReference: (
    refCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceResponse>> =>
    api.get(`/api/tst/bbs/tst-ref/${refCd}`, undefined, headerParams),

  // 검사 항목 등록
  registerReference: (
    data: TestReferenceRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceResponse>> =>
    api.post(`/api/tst/bbs/tst-ref`, data, headerParams),

  // 검사 항목 수정
  updateReference: (
    params: {
      refCd: string
      data: TestReferenceUpdateRequest
    },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceResponse>> =>
    api.put(`/api/tst/bbs/tst-ref/${params.refCd}`, params.data, headerParams),

  // 검사 항목 삭제
  deleteReference: (
    refCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.remove(`/api/tst/bbs/tst-ref/${refCd}`, undefined, headerParams),

  // 검사 항목 검색(refCd, refNm)
  autoCompleteReference: (
      params: TestReferenceAutoCompleteParam,
      headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceAutoCompleteResponse[]>> =>
      api.get('/api/tst/bbs/tst-ref/', params, headerParams),


  // ==================== TestReferenceGroup API ====================

  // 검사 항목 그룹 전체 조회
  getAllGroups: (
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceGroupResponse[]>> =>
    api.get(`/api/tst/bbs/tst-ref-group`, undefined, headerParams),

  // 검사 항목 그룹 단건 조회
  getGroup: (
    refGroupCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceGroupResponse>> =>
    api.get(
      `/api/tst/bbs/tst-ref-group/${refGroupCd}`,
      undefined,
      headerParams
    ),

  // 검사 항목 그룹 등록
  registerGroup: (
    data: TestReferenceGroupRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceGroupResponse>> =>
    api.post(`/api/tst/bbs/tst-ref-group`, data, headerParams),

  // 검사 항목 그룹 수정
  updateGroup: (
    params: {
      refGroupCd: string
      data: TestReferenceGroupUpdateRequest
    },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceGroupResponse>> =>
    api.put(
      `/api/tst/bbs/tst-ref-group/${params.refGroupCd}`,
      params.data,
      headerParams
    ),

  // 검사 항목 그룹 삭제
  deleteGroup: (
    refGroupCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.remove(
      `/api/tst/bbs/tst-ref-group/${refGroupCd}`,
      undefined,
      headerParams
    ),

  // ==================== TestReferenceGroupItem API ====================

  // 그룹별 항목 목록 조회
  getGroupItemsByGroup: (
    groupCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceGroupItemResponse[]>> =>
    api.get(
      `/api/tst/bbs/tst-ref-group-item/by-group/${groupCd}`,
      undefined,
      headerParams
    ),

  // 그룹 항목 단건 조회
  getGroupItem: (
    id: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceGroupItemResponse>> =>
    api.get(`/api/tst/bbs/tst-ref-group-item/${id}`, undefined, headerParams),

  // 그룹 항목 등록
  registerGroupItem: (
    data: TestReferenceGroupItemRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceGroupItemResponse>> =>
    api.post(`/api/tst/bbs/tst-ref-group-item`, data, headerParams),

  // 그룹 항목 수정
  updateGroupItem: (
    params: {
      id: string
      data: TestReferenceGroupItemUpdateRequest
    },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestReferenceGroupItemResponse>> =>
    api.put(
      `/api/tst/bbs/tst-ref-group-item/${params.id}`,
      params.data,
      headerParams
    ),

  // 그룹 항목 삭제
  deleteGroupItem: (
    id: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.remove(
      `/api/tst/bbs/tst-ref-group-item/${id}`,
      undefined,
      headerParams
    ),
}

export default tstReferenceService
