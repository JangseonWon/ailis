type HolyYearResponse = {
  holyId: number
  holyNm: string
  holyDt: string
  applyYear: string
  useYn: boolean
}

type HolyYearSearchParam = {
  applyYear?: string
  useYn?: boolean
}

type HolyYearRegisterCommand = {
  holyNm: string
  holyDt: string
  applyYear: string
  useYn: boolean
}

type HolyYearUpdateCommand = {
  holyNm: string
  holyDt: string
  applyYear: string
  useYn: boolean
}

type HolyYearImportCommand = {
  applyYear: string
}

type HolyYearImportResponse = {
  applyYear: string
  totalFetched: number
  insertedCount: number
  updatedCount: number
}
