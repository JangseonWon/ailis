import { ColumnProps } from 'primereact/column'

/** springframework.data.domain.Page */
type Page<T> = {
  content: T[]
  empty: boolean
  first: boolean
  last: boolean
  number: number // 현재 페이지 넘버 (0 이 1 페이지 를 의미 함)
  numberOfElements: number
  size: number
  totalElements: number
  totalPages: number
}

type PageParams = {
  page: number
  size: number
}

type SearchParams = {
  search?: string
  keyword?: string
}

type HeaderParams = {
  pageUrl?: string
}

type PeriodParams = {
  stDate: string
  toDate: string
}

type SelectOpt = {
  val: any
  txt: string
}

// editorType을 추가하고, select인 경우 options를 받을 수 있도록 EditorColumnProps 정의
export interface EditorColumnProps extends ColumnProps {
  editorType?: 'input' | 'select' | 'checkbox'
  editorOptions?: SelectOpt[]
}

/** 파일 확장자 타입 (프론트엔드 검증용) */
type FileExtension =
  | 'gif'
  | 'png'
  | 'jpg'
  | 'jpeg'
  | 'pdf'
  | 'pptx'
  | 'doc'
  | 'docx'
  | 'xls'
  | 'xlsx'
  | 'zip'
  | 'txt'
  | 'csv'
  | 'svg'

/** 파일 업로드 옵션 (UI 컴포넌트용) */
type FileUploadOptions = {
  maxSize?: number // 최대 파일 크기 (MB)
  maxCount?: number // 최대 파일 개수
  allowedExtensions?: FileExtension[] // 허용 확장자
  autoUpload?: boolean // 즉시 업로드 여부 (false: 폼 제출 시 업로드)
}

export type {
  Page,
  PageParams,
  SearchParams,
  HeaderParams,
  PeriodParams,
  SelectOpt,
  FileExtension,
  FileUploadOptions,
}
