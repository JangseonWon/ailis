type TestItemGeneDto = {
  itemGeneId: string
  tstCd: string
  geneCd: string
  geneNm: string | null
}

type GeneSimpleDto = { geneCd: string; geneNm: string | null }

type GeneDiseaseDto = { diseaseCd: string; diseaseNm: string | null }

export type { TestItemGeneDto, GeneSimpleDto, GeneDiseaseDto }
