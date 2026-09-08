type EstimateSearch = {
  startDt: string
  endDt: string
  docType?: string
  receiver?: string
  reference?: string
}

type EstimateItemResponse = {
  estimateItemId: string
  estimateId: string
  item: string
  qty: number
  unitPrice: number
  supval: number
  addtax: number
  totalAmt: number
}

type EstimateResponse = {
  estimateId: string
  docType: string
  docNo: string
  regDt: string
  title: string
  receiver?: string
  reference?: string
  writerEmpNo?: string
  deptCd?: string
  remark?: string
  note?: string
  items: EstimateItemResponse[]
  totalSupval: number
  totalAddtax: number
  totalAmt: number
  creator: string
  createDtime: string
}

type EstimateItemCommand = {
  item: string
  qty: number
  unitPrice: number
  supval?: number
  addtax?: number
}

type CreateEstimateCommand = {
  docType: string
  regDt: string
  title: string
  receiver?: string
  reference?: string
  writerEmpNo?: string
  deptCd?: string
  remark?: string
  note?: string
  items?: EstimateItemCommand[]
}

type UpdateEstimateCommand = {
  title: string
  receiver?: string
  reference?: string
  writerEmpNo?: string
  deptCd?: string
  remark?: string
  note?: string
  items?: EstimateItemCommand[]
}
type DeleteEstimateResponse = {
  estimateId: string
  deleted: boolean
}

export type {
  EstimateSearch,
  EstimateItemResponse,
  EstimateResponse,
  EstimateItemCommand,
  CreateEstimateCommand,
  UpdateEstimateCommand,
  DeleteEstimateResponse,
}
