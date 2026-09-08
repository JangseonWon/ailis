type DepartmentUserParam = {
  departmentId: string
}

type DepartmentDetailResponse = {
  deptCd: string
  upDeptCd?: string
  deptNm: string
  deptAbbrNm?: string
  deptEngNm?: string
  deptEngAbbrNm?: string
  deptLvl: number
  sortOrder: number
  deptheadId?: string
  deptheadNm?: string
  deptTypes?: Array<{
    deptTypeCd: string
    deptTypeNm: string
  }>
  locDivCd?: string
  deptOpenDt?: Date
  deptCloseDt?: Date
  telNo?: string
  faxNo?: string
  zipcd?: string
  addr1?: string

  addr2?: string
  useYn: boolean
  bzoffiCd?: string
  barcodeStartNo?: string
  barcodeEndNo?: string
}

type DepartmentRegisterCommand = {
  deptCd: string
  deptNm: string
  upDeptCd?: string | null
  deptheadId?: string | null
  deptLvl: number
  sortOrder: number
  deptTypes: string[]
  deptAbbrNm?: string | null
  deptEngNm?: string | null
  deptEngAbbrNm?: string | null
  deptOpenDt?: string | null
  deptCloseDt?: string | null
  useYn: boolean
  telNo?: string | null
  faxNo?: string | null
  zipcd?: string | null
  addr1?: string | null
  addr2?: string | null
  bzoffiCd?: string | null
  barcodeStartNo?: string | null
  barcodeEndNo?: string | null
}

type DepartmentUpdateCommand = {
  upDeptCd?: string | null
  deptNm: string
  deptAbbrNm?: string | null
  deptEngNm?: string | null
  deptEngAbbrNm?: string | null
  deptLvl: number
  sortOrder: number
  deptheadId?: string | null
  deptTypes: string[]
  locDivCd?: string | null
  deptOpenDt?: string | null
  deptCloseDt?: string | null
  telNo?: string | null
  faxNo?: string | null
  zipcd?: string | null
  addr1?: string | null
  addr2?: string | null
  bzoffiCd?: string | null
  useYn: boolean
  barcodeStartNo?: string | null
  barcodeEndNo?: string | null
}

type DepartmentTreeNode = {
  deptCd: string
  deptNm: string
  useYn: boolean
  sortOrder: number
  deptLvl: number
  children: DepartmentTreeNode[]
}

type DepartmentSearchParam = {
  deptCd?: string
  deptNm?: string
}

type DepartmentListResponse = {
  deptCd: string
  deptNm: string
  deptHeadNm?: string
  useYn: boolean
}

type DepartmentSimpleSearchParam = {
  deptCd?: string
  deptNm?: string
  deptTypeCd?: string
  deptLvls: number[]
}

type DepartmentListSimpleResponse = {
  deptCd: string
  deptNm: string
  upDeptCd?: string
  deptLvl: number
  sortOrder: number
}

export type {
  DepartmentDetailResponse,
  DepartmentRegisterCommand,
  DepartmentUpdateCommand,
  DepartmentTreeNode,
  DepartmentUserParam,
  DepartmentSearchParam,
  DepartmentListResponse,
  DepartmentSimpleSearchParam,
  DepartmentListSimpleResponse,
}
