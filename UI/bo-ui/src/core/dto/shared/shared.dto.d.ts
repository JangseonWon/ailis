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
  editorType?: 'input' | 'select'
  editorOptions?: SelectOpt[]
}

export type {
  Page,
  PageParams,
  SearchParams,
  HeaderParams,
  PeriodParams,
  SelectOpt,
}
