import { PageParams } from '@/core/dto/shared/shared.dto'

export type BatchJobStatus = 'READY' | 'RUNNING' | 'SUCCESS' | 'FAILED'

export type BatchTypeCd = string

export interface BatchJobRegisterCommand {
  batchJobNm: string
  bzDivCd?: string
  batchJobDesc?: string
  jobId: string
  runSche?: string
  picId?: string
  dupRunYn: boolean
  useYn: boolean
  batchTypeCd: BatchTypeCd
}

export interface BatchJobUpdateCommand
  extends Partial<BatchJobRegisterCommand> {
  batchJobId: string
}

export interface BatchJobSearchParam extends PageParams {
  batchJobNm?: string
  bzDivCd?: string
  useYn?: boolean
  _rev?: number
}

export interface BatchJobResponse {
  batchJobId: string
  batchJobNm: string
  bzDivCd?: string
  batchJobDesc?: string
  jobId: string
  batchTypeCd: BatchTypeCd
  batchTypeCdNm?: string
  runSche?: string
  picId?: string
  dupRunYn: boolean
  useYn: boolean
  lastRunTime?: string
  lastRunStatus?: BatchJobStatus
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface BatchJobDetailResponse extends BatchJobResponse {}

export interface BatchJobRunResponse {
  batchJobRunId: string
  batchJobId: string
  jobName?: string
  batchStatCd: BatchJobStatus
  startDtime: string
  endDtime?: string
  procCnt?: number
  batchRunRslt?: string
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface BatchJobRunCommand {
  execParams?: Record<string, string>
}

export interface BatchRunSearchParam extends PageParams {
  picId?: string
  bzDivCd?: string
  startDtime?: string
  endDtime?: string
}
