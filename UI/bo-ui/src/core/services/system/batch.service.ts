import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import {
  BatchJobDetailResponse,
  BatchJobRegisterCommand,
  BatchJobResponse,
  BatchJobRunCommand,
  BatchJobRunResponse,
  BatchJobSearchParam,
  BatchJobUpdateCommand,
  BatchRunSearchParam,
} from '@/core/dto/system/batch.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const batchService = {
  getBatchJobs: (
    params: BatchJobSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<BatchJobResponse>>> =>
    api.get(`/api/base/batch-jobs`, params, headerParams),

  getBatchJobDetail: (
    batchJobId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<BatchJobDetailResponse>> =>
    api.get(`/api/base/batch-jobs/${batchJobId}`, undefined, headerParams),

  registerBatchJob: (
    data: BatchJobRegisterCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<BatchJobResponse>> =>
    api.post(`/api/base/batch-jobs`, data, headerParams),

  updateBatchJob: (
    batchJobId: string,
    data: BatchJobUpdateCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<BatchJobResponse>> =>
    api.put(`/api/base/batch-jobs/${batchJobId}`, data, headerParams),

  deleteBatchJob: (
    batchJobId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.remove(`/api/base/batch-jobs/${batchJobId}`, undefined, headerParams),

  runBatchJob: (
    batchJobId: string,
    data?: BatchJobRunCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.post(`/api/base/batch-jobs/${batchJobId}/run`, data ?? {}, headerParams),

  getBatchJobRuns: (
    batchJobId: string,
    params: PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<BatchJobRunResponse>>> =>
    api.get(`/api/base/batch-jobs/${batchJobId}/runs`, params, headerParams),

  getBatchJobRunDetail: (
    runId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<BatchJobRunResponse>> =>
    api.get(`/api/base/batch-jobs/runs/${runId}`, undefined, headerParams),

  getBatchRunList: (
    params: BatchRunSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<BatchJobRunResponse>>> =>
    api.get(`/api/base/batch-jobs/result`, params, headerParams),
}

export default batchService
