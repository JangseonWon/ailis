import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto';
import {
  ResourceRegisterCommand,
  ResourceResponse,
  ResourceSearchParam,
  ResourceUpdateCommand,
} from '@/core/dto/system/resource.dto';
import { api } from '@/hooks/shared/api/useApi';
import { AxiosResponse } from 'axios';

const resourceService = {
  getResourcePage: (
    params: ResourceSearchParam & PageParams
  ): Promise<AxiosResponse<Page<ResourceResponse>>> => {
    return api.get('/api/base/resources', params);
  },

  getResource: (
    resourceId: number
  ): Promise<AxiosResponse<ResourceResponse>> => {
    return api.get(`/api/base/resources/${resourceId}`);
  },

  createResource: (
    command: ResourceRegisterCommand
  ): Promise<AxiosResponse<ResourceResponse>> => {
    return api.post('/api/base/resources', command);
  },

  updateResource: (
    resourceId: number,
    command: ResourceUpdateCommand
  ): Promise<AxiosResponse<ResourceResponse>> => {
    return api.put(`/api/base/resources/${resourceId}`, command);
  },

  deleteResource: (resourceId: number): Promise<AxiosResponse<void>> => {
    return api.remove(`/api/base/resources/${resourceId}`);
  },

  searchResources: (
    params: ResourceSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ResourceResponse[]>> =>
    api.get(`/api/base/resources/search`, params, headerParams),
};

export default resourceService;
