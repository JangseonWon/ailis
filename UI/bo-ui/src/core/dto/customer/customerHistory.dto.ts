type CustomerHistoryResponse = {
    custMstHstId: number,
    custMstId: string,
    editBy: string,
    editAt: string,
    updateReason?: string,
    editContents: string
}

type CustomerHistoryDetailResponse = {
    custMstId: string,
    fieldName: string,
    oldValue: string,
    newValue: string,
}

type CustomerHistorySearchParam = {
    custMstId: string
}

export type {CustomerHistoryDetailResponse, CustomerHistoryResponse, CustomerHistorySearchParam}