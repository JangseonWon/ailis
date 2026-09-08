export interface AgingAnalysisSearchParam {
  startMonth: string // YYYY-MM
  endMonth: string // YYYY-MM
  custCd?: string
  excludeZeroBalance?: boolean
}

export interface AgingAnalysisResponse {
  rprsCustCd: string
  rprsCustNm: string
  monthlyDemands: Record<string, number>
  avgDemandCharge: number
  avgCollectAmt: number
  currentBalance: number
}
