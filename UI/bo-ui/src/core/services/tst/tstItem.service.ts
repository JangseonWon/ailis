import { HeaderParams } from '@/core/dto/shared.dto'
import { TestCodeAutoComplete } from '@/core/dto/tst/testResult.dto'
import {
  ExcelGeneRegisterCommand,
  ExcelGeneValidationResponse,
  TestGeneRequest,
  TestGeneResponse,
  TestItemEssentialDocDetailResponse,
  TestItemEssentialDocListResponse,
  TestItemEssentialDocRegisterRequest,
  TestItemEssentialDocResponse,
  TestItemEssentialDocUpdateRequest,
  TestItemGeneListRequest,
  TestItemGeneRegisterRequest,
  TestItemGeneResponse,
  TestItemListResponse,
  TestItemLogsResponse,
  TestItemLogsSearchParam,
  TestItemRefDetailResponse,
  TestItemRefItemRegisterRequest,
  TestItemRefItemResponse,
  TestItemRefItemUpdateRequest,
  TestItemRefRequest,
  TestItemRefResponse,
  TestItemRegisterRequest,
  TestItemResponse,
  TestItemSearchParam,
  TestItemSpecimenListResponse,
  TestItemSpecimenLogsResponse,
  TestItemSpecimenLogsSearchParam,
  TestItemSpecimenRegisterRequest,
  TestItemSpecimenResponse,
  TestItemSpecimenUpdateRequest,
  TestItemSubRegisterRequest,
  TestItemSubResponse,
  TestItemSubUpdateRequest,
  TestItemUpdateRequest,
} from '@/core/dto/tst/tstItem.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const tstItemService = {
  // 검사 검사종목 목록
  getTestItems: (
    params?: TestItemSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemListResponse[]>> => {
    return api.get(`/api/tst/bts/item`, params, headerParams)
  },
  // 검사 검사종목 기본정보 조회
  getTestItem: (
    tstCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemResponse>> => {
    return api.get(`/api/tst/bts/item/base/${tstCd}`, headerParams)
  },
  // 검사 검사종목 기본정보 등록
  registerItem: (
    params: TestItemRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemResponse>> => {
    return api.post(`/api/tst/bts/item/base`, params, headerParams)
  },
  // 검사 검사종목 기본정보 수정
  updateItem: (
    params: {
      tstCd: string
      data: TestItemUpdateRequest
    },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemResponse>> => {
    return api.put(
      `/api/tst/bts/item/base/${params.tstCd}`,
      params.data,
      headerParams
    )
  },

  // 검사 검사종목 참조항목 목록
  getRefItemsByTstCd: (
    params: TestItemRefRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemRefResponse[]>> => {
    return api.get(`/api/tst/bts/ref-item`, params, headerParams)
  },
  // 검사 검사종목 참조항목 조회
  getRefItem: (
    refItemId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemRefDetailResponse>> => {
    return api.get(`/api/tst/bts/ref-item/${refItemId}`, headerParams)
  },
  // 검사 검사종목 참조항목 등록
  registerRefItem: (
    params: TestItemRefItemRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemRefItemResponse>> => {
    return api.post(`/api/tst/bts/ref-item`, params, headerParams)
  },
  // 검사 검사종목 참조항목 수정
  updateRefItem: (
    refItemId: string,
    params: TestItemRefItemUpdateRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemRefItemResponse>> => {
    return api.put(`/api/tst/bts/ref-item/${refItemId}`, params, headerParams)
  },

  // 검사 검사종목 참조항목 삭제
  deleteRefItem: (
    refItemId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(`/api/tst/bts/ref-item/${refItemId}`, headerParams)
  },
  // 검사 검사종목 검체 목록
  getTstSpecimen: (
    params: { tstCd?: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemSpecimenListResponse>> => {
    return api.get(`/api/tst/bts/spcm`, params, headerParams)
  },

  // 검사 검사종목 검체 등록
  registerTstSpecimen: (
    params: TestItemSpecimenRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.post(`/api/tst/bts/spcm`, params, headerParams)
  },

  //검사 검사종목 검체 수정
  updateTstSpecimen: (
    params: { spcmId: string; body: TestItemSpecimenUpdateRequest },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemSpecimenResponse>> => {
    return api.put(
      `/api/tst/bts/spcm/${params.spcmId}`,
      params.body,
      headerParams
    )
  },
  deleteTstSpecimen: (
    spcmId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(`/api/tst/bts/spcm/${spcmId}`, headerParams)
  },
  // 검사 검사종목 검체 상세조회
  getTstSpecimenDetail: (
    spcmId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemSpecimenResponse>> => {
    return api.get(`/api/tst/bts/spcm/${spcmId}`, headerParams)
  },

  getGene: (
    params: TestGeneRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestGeneResponse[]>> => {
    return api.get(`/api/tst/bbs/gene`, params, headerParams)
  },
  getGeneItem: (
    params: TestItemGeneListRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemGeneResponse>> => {
    return api.get(`/api/tst/bts/item-gene`, params, headerParams)
  },

  registerGeneItem: (
    params: TestItemGeneRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.post(`/api/tst/bts/item-gene`, params, headerParams)
  },
  deleteGeneItem: (
    itemGeneId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(`/api/tst/bts/item-gene/${itemGeneId}`, headerParams)
  },
  validateExcelGenes: (
    params: { tstCd: string; commands: ExcelGeneRegisterCommand[] },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExcelGeneValidationResponse>> => {
    return api.post(`/api/tst/bts/item-gene/excel-valid`, params, headerParams)
  },
  excelRegisterGenes: (
    params: { tstCd: string; commands: ExcelGeneRegisterCommand[] },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<number>> => {
    return api.post(`/api/tst/bts/item-gene/excel-save`, params, headerParams)
  },

  // 검사종목 기본검사 변경이력 목록 조회
  getTestItemHistoryLogList: (
    params: TestItemLogsSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemLogsResponse[]>> => {
    return api.get(`/api/tst/bts/item/logs`, params, headerParams)
  },

  // 검사종목 검체 변경이력 목록 조회
  getTestItemSpecimenHistoryLogList: (
    params: TestItemSpecimenLogsSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemSpecimenLogsResponse[]>> => {
    return api.get(`/api/tst/bts/spcm/logs`, params, headerParams)
  },

  // 검사종목 필수서류 목록
  getEssentialDocsByTest: (
    params: { tstCd?: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemEssentialDocListResponse[]>> => {
    return api.get('/api/tst/bts/item-estl-doc', params, headerParams)
  },

  // 검사 필수서류 조회
  getEssentialDoc: (
    itemEstlDocId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemEssentialDocDetailResponse>> => {
    return api.get(`/api/tst/bts/item-estl-doc/${itemEstlDocId}`, headerParams)
  },

  // 검사 필수서류 등록
  registerEssentialDoc: (
    params: TestItemEssentialDocRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemEssentialDocResponse>> => {
    return api.post('/api/tst/bts/item-estl-doc', params, headerParams)
  },

  // 검사 필수서류 삭제
  deleteEssentialDoc: (
    itemEstlDocId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(
      `/api/tst/bts/item-estl-doc/${itemEstlDocId}`,
      headerParams
    )
  },

  // 부속코드 목록 조회
  getItemSubsByTstCd: (
    params: { tstCd: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemSubResponse[]>> => {
    return api.get(`/api/tst/bts/item-sub`, params, headerParams)
  },

  // 부속코드 등록
  registerItemSub: (
    params: TestItemSubRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemSubResponse>> => {
    return api.post(`/api/tst/bts/item-sub`, params, headerParams)
  },

  // 부속코드 수정
  updateItemSub: (
    params: { itemSubId: string; data: TestItemSubUpdateRequest },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestItemSubResponse>> => {
    return api.put(
      `/api/tst/bts/item-sub/${params.itemSubId}`,
      params.data,
      headerParams
    )
  },

  // 부속코드 삭제
  deleteItemSub: (
    itemSubId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(`/api/tst/bts/item-sub/${itemSubId}`, headerParams)
  },

  /**
   * 검사종목 자동완성 (백엔드 API 준비 필요)
   */
  getTestItemAutoComplete: (
    params: { keyword: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestCodeAutoComplete[]>> =>
    api.get(`/api/tst/bts/item/autocomplete`, params, headerParams),
}
export default tstItemService
