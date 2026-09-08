export interface NoticeSearchParam {
  notiTitle?: string
  notiTypeCd?: string
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}

export interface Notice {
  notiId: number
  notiTypeCd: string
  notiTitle: string
  notiCont: string
  putupYn: boolean
  popNotiYn: boolean
  readCnt?: number
  rprsImgFileGrupId?: string
  notiAtchFileGrupId?: string
  creator: string
  createDtime: string
  creatorNm?: string
  deptNm?: string
}

export interface NoticeSummary {
  notiId: number
  notiTitle: string
}

export interface AttachedFileItem {
  attachedFileId: string
  orgFileName: string
  fileSize: number
  fileExtension?: string
}

export interface NoticePage {
  content: Notice[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}
