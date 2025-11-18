export interface TemplateResponse {
  tmplId: number
  tmplDivCd: string
  tmplTitle: string
  tmplCont: string
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface TemplateSearchParam {
  tmplDivCd?: string
  useYn?: boolean
}

export interface TemplateRegisterCommand {
  tmplDivCd: string
  tmplTitle: string
  tmplCont: string
  useYn: boolean
}

export interface TemplateUpdateCommand {
  tmplDivCd: string
  tmplTitle: string
  tmplCont: string
  useYn: boolean
}
