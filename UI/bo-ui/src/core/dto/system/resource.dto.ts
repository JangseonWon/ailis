import { MethodType, ResourceType } from '@/core/enums/system/resource.enums'

export interface ResourceSearchParam {
  q?: string
  path?: string
  resourceNm?: string
  authCd?: string
  useYn?: boolean
}

export interface ResourceListResponse {
  resourceId: number
  resourceNm: string
  path: string
  method?: string
  authCd: string
}

export type ResourceResponse = {
  resourceId: number
  resourceNm: string
  resourceTypeCd: ResourceType
  path: string
  depth: number
  selector?: string
  method?: MethodType
  authCd: string
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export type ResourceRegisterCommand = {
  resourceNm: string
  path: string
  resourceTypeCd: ResourceType
  method: string
  authCd: string
  depth: number
  useYn?: boolean
}

export type ResourceUpdateCommand = {
  resourceNm: string
  resourceTypeCd: ResourceType
  path: string
  depth: number
  method: string
  authCd: string
  useYn: boolean
}
