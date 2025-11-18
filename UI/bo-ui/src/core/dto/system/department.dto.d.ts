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
  deptHeadNm?: string
  deptTypeCd: string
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
}

type DepartmentRegisterCommand = DepartmentDetailResponse

type DepartmentUpdateCommand = Partial<DepartmentDetailResponse>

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

export type {
  DepartmentDetailResponse,
  DepartmentRegisterCommand,
  DepartmentUpdateCommand,
  DepartmentTreeNode,
  DepartmentUserParam,
  DepartmentSearchParam,
  DepartmentListResponse,
}
