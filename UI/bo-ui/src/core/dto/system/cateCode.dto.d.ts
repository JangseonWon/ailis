type CateCodeResponse = {
    cateCd: string
    creator: string
    updater: string
    createDtime: string
    updateDtime: string
    cateNm?: string
    cateCont?: string
    bzDivCd?: string
    sortOrder?: number
    etc1?: string
    etc2?: string
    etc3?: string
    remark?: string
    useYn?: boolean
}

type CateCodeSearchParam = {
    cateNm?: string
    cateCd?: string
    useYn?: boolean
    bizType?: string
}

type CateCodeRegisterCommand = {
    cateCd: string
    cateNm: string
    cateCont?: string
    bzDivCd?: string
    sortOrder?: number
    remark?: string
    etc1?: string
    etc2?: string
    etc3?: string
    useYn: boolean
    creator?: string
    createDtime: string
    updater?: string
    updateDtime: string
}

type CateCodeUpdateCommand = {
    useYn: boolean
    cateNm?: string
    cateCont?: string
    bzDivCd?: string
    sortOrder?: number
    etc1?: string
    etc2?: string
    etc3?: string
    remark?: string
    updater?: string
    updateDtime?: string
}

export type {
  CateCodeResponse,
  CateCodeSearchParam,
  CateCodeRegisterCommand,
  CateCodeUpdateCommand,
}