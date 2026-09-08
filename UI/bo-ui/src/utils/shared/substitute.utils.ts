import type { SystemCodeResponse } from '@/core/dto/system/systemCode.dto'

export type SubstituteRow = Record<string, unknown>
export type FieldResolver = (row: SubstituteRow) => string
export type FieldResolvers = Record<string, FieldResolver>

export function substituteCodeParams(
  text: string,
  row: SubstituteRow,
  codes: SystemCodeResponse[],
  resolvers: FieldResolvers = {}
): string {
  let result = text
  for (const code of codes) {
    if (!code.etc1) continue
    const value = resolvers[code.etc1]
      ? resolvers[code.etc1](row)
      : String(row[code.etc1] ?? '')
    result = result.replace(new RegExp(`#${code.cd}#`, 'g'), value)
  }
  return result
}

export function substituteCodePreview(
  text: string,
  codes: SystemCodeResponse[]
): string {
  let result = text
  for (const code of codes) {
    result = result.replace(new RegExp(`#${code.cd}#`, 'g'), `[${code.cdNm}]`)
  }
  return result
}
