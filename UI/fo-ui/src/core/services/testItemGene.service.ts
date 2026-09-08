import { api } from '@/hooks/shared/api/useApi'
import type { AxiosResponse } from 'axios'
import type { GeneDiseaseDto, GeneSimpleDto, TestItemGeneDto } from '@/core/dto/testItemGene.dto'
import type { Page } from '@/core/dto/shared.dto'
import type { TestItemSimpleDto } from '@/core/dto/testItem.dto'

const testItemGeneService = {
  getSimpleGenesByTest: (tstCd: string, lang?: string): Promise<AxiosResponse<TestItemGeneDto[]>> =>
    api.get(`/api/tst/bts/item-gene/simple`, { tstCd }, lang ? { 'fo-lang': lang } : undefined),

  getFoGenes: (params: { keyword?: string; page: number; size: number }): Promise<AxiosResponse<Page<GeneSimpleDto>>> =>
    api.get(`/api/tst/bts/item-gene/fo-genes`, params),

  getTestsByGeneCd: (geneCd: string): Promise<AxiosResponse<TestItemSimpleDto[]>> =>
    api.get(`/api/tst/bts/item-gene/fo-gene/${geneCd}/tests`),

  getDiseasesByGeneCd: (geneCd: string): Promise<AxiosResponse<GeneDiseaseDto[]>> =>
    api.get(`/api/tst/bts/item-gene/fo-gene/${geneCd}/diseases`),
}
export default testItemGeneService
