export interface TestDocumentRes {
    docCd: string,
    docDivCd: string,
    docNm?: string,
    docEngNm?: string,
    docFileId?: string,
    docEngFileId?: string,
    creator: string,
    createDtime: string,
    updater: string,
    updateDtime: string,
}

export interface TestDocumentReq {
    docCd?: string,
    docDivCd: string,
    docNm?: string,
    docEngNm?: string,
    docFileId?: string,
    docEngFileId?: string
}