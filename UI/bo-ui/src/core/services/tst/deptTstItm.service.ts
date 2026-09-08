import { HeaderParams } from '@/core/dto/shared.dto'
import {
  DeptGrpItmReqDto,
  DeptGrpItmResDto,
  DeptGrpItmTstReqDto,
  DeptGrpItmTstResDto,
  DeptGrpReqDto,
  DeptGrpResDto,
  DeptTestItemDto,
  DeptTstItmCateResDto,
  DeptTstItmSearchDto,
  RegisterTestItemResponse,
  TestItemSearchParam,
  TestItemSimpleResponse,
} from '@/core/dto/tst/deptTstItm.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const deptTstItmService = {
  //bbs_dept_group

  getDeptGrpByDeptCd: (
    params?: { deptCd?: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DeptGrpResDto>> => {
    return api.get(`/api/tst/bbs/dept-group`, params, headerParams)
  },
  getDeptGrpById: (
    deptGroupId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DeptGrpResDto>> => {
    return api.get(`/api/tst/bbs/dept-group/${deptGroupId}`, headerParams)
  },
  regDeptGroup: (
    params: DeptGrpReqDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DeptGrpResDto>> => {
    return api.post(`/api/tst/bbs/dept-group`, params, headerParams)
  },
  updateDeptGrp: (
    id: string,
    body: DeptGrpReqDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DeptGrpResDto>> => {
    return api.put(`/api/tst/bbs/dept-group/${id}`, body, headerParams)
  },
  deleteDeptGrp: (
    id: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(`/api/tst/bbs/dept-group/${id}`, headerParams)
  },

  //bbs_dept_grp_itm
  getDeptGroupItem: (
    params: { deptCd: string; tstCateCd: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DeptGrpItmResDto>> => {
    return api.get(`/api/tst/bbs/dept-group-item`, params, headerParams)
  },

  // 부서 분류그룹 항목 생성
  registerDeptGroupItem: (
    params: DeptGrpReqDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.post(`/api/tst/bbs/dept-group-item`, params, headerParams)
  },

  updateDeptGroupItem: (
    deptGrpItmId: string,
    body: DeptGrpItmReqDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.put(
      `/api/tst/bbs/dept-group-item/${deptGrpItmId}`,
      body,
      headerParams
    )
  },

  deleteDeptGroupItem: (
    deptGrpItmId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(
      `/api/tst/bbs/dept-group-item/${deptGrpItmId}`,
      headerParams
    )
  },
  //bbs_dept_grp_itm_tst
  getDeptGrpItmTst: (
    params: { deptCd: string; tstCateCd: string; tstCateItmCd: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DeptGrpItmTstResDto>> => {
    return api.get(`/api/tst/bts/dept-group-item-tst`, params, headerParams)
  },

  registerDeptGrpItmTst: (
    params: DeptGrpItmTstReqDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.post(`/api/tst/bts/dept-group-item-tst`, params, headerParams)
  },

  deleteDeptGrpItmTst: (
    params: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(
      `/api/tst/bts/dept-group-item-tst/${params}`,
      headerParams
    )
  },

  // dept_tst_item

  // 부서별 검사 항목 수정
  updateDeptTestItem: (
    id: string,
    body: DeptTestItemDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DeptTestItemDto>> => {
    return api.put(`/api/tst/bbs/dept-tst-item/${id}`, body, headerParams)
  },

  // 부서별 검사 항목 목록 조회 (부서코드별)
  getDeptTstItm: (
    params: DeptTstItmSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DeptTstItmCateResDto>> => {
    return api.get(`/api/tst/bbs/dept-tst-item`, params, headerParams)
  },

  // 미지정 검사 종목 목록 조회
  getItems: (
    params: TestItemSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemSimpleResponse>> => {
    return api.get(`/api/tst/bbs/item`, params, headerParams)
  },

  // 검사 종목 등록
  registerTestItem: (
    params: DeptTestItemDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<RegisterTestItemResponse>> => {
    return api.post(`/api/tst/bbs/dept-tst-item`, params, headerParams)
  },

  // 검사 종목 삭제
  deleteTestItem: (
    deptTstItemId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(
      `/api/tst/bbs/dept-tst-item/${deptTstItemId}`,
      null,
      headerParams
    )
  },
}
export default deptTstItmService
