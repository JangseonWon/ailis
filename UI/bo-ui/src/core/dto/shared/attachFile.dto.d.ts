/**
 * 첨부파일 타입
 */
type AttachedFileType =
  | 'NOTICE' // 공지사항
  | 'CUST' // 고객관리 추가정보
  | 'CUST_CONTRACT' // 고객 계약서
  | 'TST_CONTENT' // 검사 기준정보
  | 'REQ_DOC' // 검사의뢰 의뢰서류
  | 'RST_DOC' // 결과서
  | 'REQ_EXCEL' // 검사의뢰 엑셀 접수
  | 'LIMS_PDF' // 검사결과 대표파일
  | 'SMS' // SMS 첨부 이미지

/**
 * 첨부파일 생성 요청
 */
type AttachedFileCreateCommand = {
  uploadType: string
  additionalInfoCd?: string
  filePath: string
  orgFileName: string
  realFileName?: string
  fileExtension?: string
  fileSize: number
  mimeType?: string
  useYn?: boolean
}

/**
 * 첨부파일 그룹 생성 요청
 * - 기존 파일 재사용 + 새 파일 추가를 통한 파일 그룹 생성
 */
type AttachedFileGroupCreateCommand = {
  /**
   * 재사용할 기존 첨부파일 그룹 ID
   * - null: 새로운 그룹 생성
   * - string: 기존 그룹에 파일 추가
   */
  attachedFileGroupId: string | null
  /**
   * 새로 업로드된 파일 정보 목록
   */
  newFiles: AttachedFileCreateCommand[]
}

/**
 * 첨부파일 저장 응답
 */
type AttachedFileResponse = {
  attachedFileGroupId: string
}

/**
 * 첨부파일 상세 정보
 */
type AttachedFile = {
  attachedFileId: string
  attachedFileGroupId: string
  fileType: AttachedFileType
  additionalInfoCd?: string
  filePath: string
  fileName: string
  orgFileName: string
  fileExtension?: string
  fileSize: number
  mimeType?: string
  useYn: boolean
  creator: string
  creatorNm: string
  createDtime: string
  updater: string
  updateDtime: string
}

/**
 * 업로드 파일 커맨드 (multipart/form-data)
 */
type UploadFileCommand = {
  file: File
  fileType: AttachedFileType
}

export type {
  AttachedFileType,
  AttachedFileCreateCommand,
  AttachedFileGroupCreateCommand,
  AttachedFileResponse,
  AttachedFile,
  UploadFileCommand,
}
