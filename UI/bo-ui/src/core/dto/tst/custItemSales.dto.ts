export type FilterOperator = 'EQ' | 'NEQ' | 'CONTAINS' | 'GTE' | 'LTE'
export type FilterFieldType = 'string' | 'number' | 'date' | 'boolean'

export interface FilterCondition {
  field: string
  operator: FilterOperator
  value: string
}

export interface CustItemSalesSearchParam {
  filters: FilterCondition[]
}

export interface CustItemSalesColumnMeta {
  field: string
  header: string
  type: FilterFieldType
  sortable: boolean
}

export const CUST_ITEM_SALES_COLUMNS: CustItemSalesColumnMeta[] = [
  { field: 'genomeCustTstReqNo', header: '지놈의뢰번호', type: 'string', sortable: false },
  { field: 'tstReqNo', header: '의뢰번호', type: 'number', sortable: true },
  { field: 'tstReqDt', header: '의뢰일자', type: 'date', sortable: true },
  { field: 'tstCd', header: '지놈종목코드', type: 'string', sortable: true },
  { field: 'custTstCd', header: '종목코드', type: 'string', sortable: false },
  { field: 'tstNm', header: '종목명', type: 'string', sortable: true },
  { field: 'tstLargeCateCd', header: '대분류', type: 'string', sortable: true },
  { field: 'tstMediumCateCd', header: '소분류', type: 'string', sortable: true },
  { field: 'insuApplyCd', header: '급여구분', type: 'string', sortable: true },
  { field: 'bzoffiCd', header: '영업소코드', type: 'string', sortable: false },
  { field: 'branchCd', header: '지점', type: 'string', sortable: false },
  { field: 'bzoffiNm', header: '영업소명', type: 'string', sortable: false },
  { field: 'custCd', header: '거래처코드', type: 'string', sortable: true },
  { field: 'custNm', header: '거래처명', type: 'string', sortable: false },
  { field: 'empUserNm', header: '담당자명', type: 'string', sortable: false },
  { field: 'empUserTelNo', header: '담당자연락처', type: 'string', sortable: false },
  { field: 'custTypeCd', header: '고객유형', type: 'string', sortable: false },
  { field: 'demandCharge', header: '청구수가', type: 'number', sortable: true },
  { field: 'supval', header: '공급가액', type: 'number', sortable: true },
  { field: 'addtax', header: '부가세', type: 'number', sortable: true },
  { field: 'directAcctBar', header: 'Labs의뢰번호', type: 'string', sortable: false },
  { field: 'labsPrice', header: '랩스매출', type: 'number', sortable: false },
  { field: 'patNm', header: '환자명', type: 'string', sortable: true },
  { field: 'reqCanYn', header: '취소', type: 'boolean', sortable: true },
  { field: 'bizrno', header: '사업자등록번호', type: 'string', sortable: false },
  { field: 'tstReqDivCd', header: '구분', type: 'string', sortable: true },
  { field: 'limsRcvDtime', header: '결과입력일', type: 'date', sortable: true },
  { field: 'rstShort', header: '검사결과', type: 'string', sortable: true },
  { field: 'limsTatDt', header: '결과예정일', type: 'date', sortable: true },
]

// 필터 가능한 컬럼 (genomeCustTstReqNo 등 계산 필드 제외)
export const FILTERABLE_COLUMNS = CUST_ITEM_SALES_COLUMNS.filter(
  col => col.field !== 'genomeCustTstReqNo'
)

// 타입별 연산자 옵션
export const OPERATOR_OPTIONS: Record<FilterFieldType, { label: string; value: FilterOperator }[]> = {
  string: [
    { label: '같음', value: 'EQ' },
    { label: '다름', value: 'NEQ' },
    { label: '포함', value: 'CONTAINS' },
  ],
  number: [
    { label: '같음', value: 'EQ' },
    { label: '이상', value: 'GTE' },
    { label: '이하', value: 'LTE' },
  ],
  date: [
    { label: '같음', value: 'EQ' },
    { label: '이후', value: 'GTE' },
    { label: '이전', value: 'LTE' },
  ],
  boolean: [
    { label: '같음', value: 'EQ' },
  ],
}

export interface CustItemSalesResponse {
  genomeCustTstReqNo: string | null
  tstReqNo: number | null
  tstReqDt: string | null
  tstCd: string | null
  custTstCd: string | null
  tstNm: string | null
  tstLargeCateCd: string | null
  tstMediumCateCd: string | null
  insuApplyCd: string | null
  bzoffiCd: string | null
  branchCd: string | null
  branchNm: string | null
  bzoffiNm: string | null
  custCd: string | null
  custNm: string | null
  empUserNm: string | null
  empUserTelNo: string | null
  custTypeCd: string | null
  demandCharge: number | null
  supval: number | null
  addtax: number | null
  directAcctBar: string | null
  labsPrice: number | null
  patNm: string | null
  reqCanYn: boolean | null
  bizrno: string | null
  tstReqDivCd: string | null
  limsRcvDtime: string | null
  rstShort: string | null
  limsTatDt: string | null
}
