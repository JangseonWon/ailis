import {
  TestCdAutoCompleteResponse,
  TestCdAutoCompleteSearchParam,
  TestCodeMappingCommand,
  TestCodeMappingResponse,
  TestCodeMappingSearchParam,
  TestCodeValidByExcel,
} from '@/core/dto/customer/testCodeMapping.dto'
import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const testCodeMappingService = {
  //고객 검사 코드 맵핑 페이지 목록
  getTestCodeMappingPage: (
    params: TestCodeMappingSearchParam & PageParams
  ): Promise<AxiosResponse<Page<TestCodeMappingResponse>>> => {
    return api.get('/api/sals/custs/tst-cd-mpgs', params)
  },

  //고객 검사 코드 맵핑 리스트 목록
  getTestCodeMappingList: (
    custCd: string
  ): Promise<AxiosResponse<Page<TestCodeMappingResponse>>> => {
    return api.get(`/api/sals/custs/tst-cd-mpgs/list?custCd=${custCd}`)
  },

  //고객 검사 코드 맵핑 등록
  createTestCodeMapping: (
    command: TestCodeMappingCommand
  ): Promise<AxiosResponse<TestCodeMappingResponse>> => {
    return api.post('/api/sals/custs/tst-cd-mpgs', command)
  },

  //고객 검사 코드 맵핑 수정
  updateTestCodeMapping: (
    custTstCdMpgId: string,
    command: TestCodeMappingCommand
  ): Promise<AxiosResponse<TestCodeMappingResponse>> => {
    return api.put(`/api/sals/custs/tst-cd-mpgs/${custTstCdMpgId}`, command)
  },

  //고객 검사 코드 맵핑 삭제
  deleteTestCodeMapping: (
    custTstCdMpgId: string,
  ): Promise<AxiosResponse<TestCodeMappingResponse>> => {
    return api.remove(`/api/sals/custs/tst-cd-mpgs/${custTstCdMpgId}`)
  },

  //고객 검사코드맵핑 엑셀일괄등록 검증
  validTestCodeMappingByExcel: (
    commands: TestCodeMappingCommand[]
  ): Promise<AxiosResponse<TestCodeValidByExcel[]>> => {
    return api.post('/api/sals/custs/tst-cd-mpgs/excel-valid', commands)
  },

  //고객 검사코드맵핑 엑셀일괄등록 저장
  createTestCodeMappingByExcel: (
    commands: TestCodeMappingCommand[]
  ): Promise<AxiosResponse<TestCodeMappingResponse[]>> => {
    return api.post('/api/sals/custs/tst-cd-mpgs/excel-save', commands)
  },

  getTestCodeMappingExcel: async (
    params: TestCodeMappingSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/sals/custs/tst-cd-mpgs/excel`, params, headerParams, {
      responseType: 'blob',
    }),

  getTestCdAutoCompleteList: async (
    params: TestCdAutoCompleteSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestCdAutoCompleteResponse[]>> =>
    api.get(`/api/tst/bts/item/auto-complete`, params, headerParams),
}

export default testCodeMappingService
