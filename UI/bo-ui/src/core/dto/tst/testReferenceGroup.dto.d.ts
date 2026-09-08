export interface TestReferenceGroupRes {
    refGroupCd: string,
    refNm: string,
    refAbbrNm: string,
    refEngNm: string,
    refEngAbbrNm: string,
    sortOrder: string,
    creator: string,
    createDtime: string,
    updater: string,
    updateDtime: string
}

export interface TestReferenceGroupReq {
    refGroupCd?: string
    refNm: string,
    refAbbrNm: string,
    refEngNm: string,
    refEngAbbrNm: string,
    sortOrder: string
}

export interface TestReferenceGroupItemRes {
    tstRefGroupItemId: string,
    refGroupCd: string,
    refCd: string,
    refNm: string,
    sortOrder: string,
    creator: string,
    createDtime: string,
    updater: string,
    updateDtime: string
}

export interface TestReferenceGroupItemReq {
    refGroupCd: string,
    refCd: string,
    sortOrder: string
}

export interface TestReferenceByGroup {
    refGroupCd: string,
    refCateCd: string,
}