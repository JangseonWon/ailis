export interface salesTargetSearchDto {
  year: string
  directAcctCd?: string
  salsTeamCd?: string
  empUserId?: string
}

export interface salesTargetResponse {
  salesTargetId: string
  year: string
  custCd: string
  custNm: string
  salesTeamCd: string
  totalTarget: number
  prevYearSales: number
  targetGrowthRate?: number
}

export interface salesTargetSaveRequest {
  year: string
  directAcctCd?: string
}

export interface salesTargetDetailResponse {
  salesTargetId: string
  year: string
  custCd: string
  custNm: string
  salesTeamCd: string
  month: string
  monthlyTarget: number
  prevYearSales: number
}

export interface salesTargetSaveRequest {
  year: string
  custCd: string
  monthlyTargets: MonthlyTargetItem[]
}

export interface monthlyTargetItem {
  month: string
  salesTeamCd: string
  monthlyTarget: number
  prevYearSales: number
}
