import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import {
  TemplateRegisterCommand,
  TemplateResponse,
  TemplateSearchParam,
  TemplateUpdateCommand,
} from '@/core/dto/system/template.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const templateService = {
  // 템플릿 목록 조회 (페이징)
  getTemplates: (
    params: TemplateSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<TemplateResponse>>> =>
    api.get(`/api/base/templates`, params, headerParams),

  // 템플릿 등록
  registerTemplate: (
    data: TemplateRegisterCommand,
    headerParams?: HeaderParams
  ) => api.post(`/api/base/templates`, data, headerParams),

  // 템플릿 수정
  updateTemplate: (
    tmplId: number,
    data: TemplateUpdateCommand,
    headerParams?: HeaderParams
  ) => api.put(`/api/base/templates/${tmplId}`, data, headerParams),

  // 템플릿 삭제
  deleteTemplate: (tmplId: number, headerParams?: HeaderParams) =>
    api.remove(`/api/base/templates/${tmplId}`, undefined, headerParams),
}

export default templateService
