/** springframework.data.domain.Page */
type Page<T> = {
  content: T[]
  empty: boolean
  first: boolean
  last: boolean
  number: number
  numberOfElements: number
  size: number
  totalElements: number
  totalPages: number
}

type PageParams = {
  page: number
  size: number
}

type HeaderParams = {
  pageUrl?: string
  'fo-lang'?: string
  'X-Frgn-Acct-Yn'?: string
  'X-Auth-FrgnAcctYn'?: string
}

export type { Page, PageParams, HeaderParams }
