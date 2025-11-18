type BusinessCodeResponse = {
    cateCd: string
    cateNm?: string
    bzDivCd?: string
    cateDesc?: string
    useYn?: boolean
    confVal?: BzStndConfType[]
    creator?: string
    updater?: string
    createDtime?: string
    updateDtime?: string
}

type BusinessCodeSearchParam = {
    cateNm?: string
    cateCd?: string
    useYn?: boolean
    bizType?: string
}

type BusinessCodeRegisterCommand = {
    cateCd: string
    cateNm?: string
    bzDivCd?: string
    cateDesc?: string
    useYn?: boolean
}

type BusinessCodeUpdateCommand = {
    cateCd: string
    cateNm?: string
    bzDivCd?: string
    cateDesc?: string
    confVal?: BzStndConfType[]
    useYn?: boolean
}

type BzStndConfType = {
    colName: string,
    type: string,
    size: number,
    useYn: boolean,
    requiredYn: boolean,
    searchable: boolean,
    orderNum: number
}

export type {
  BusinessCodeResponse,
  BusinessCodeSearchParam,
  BusinessCodeRegisterCommand,
  BusinessCodeUpdateCommand,
  BzStndConfType
}