import type { IfFieldInfoResponse } from '@/core/dto/excelRequest.dto'

/**
 * targetPath를 파싱해서 객체에서 값 추출
 */
function getValueByPath(obj: any, targetPath: string): any {
  if (!obj || !targetPath) return undefined

  // 배열 경로 처리: "refItems[].refCd:refCont" 또는 "tstItems[].tstCd"
  const arrayMatch = targetPath.match(/^(\w+)\[\]\.(.+)$/)
  if (arrayMatch) {
    const [, arrayKey, fieldPart] = arrayMatch
    const arr = obj[arrayKey]
    if (!Array.isArray(arr)) return undefined

    const fields = fieldPart.split(':')
    const targetField = fields[fields.length - 1]

    return arr
      .map((item: any) => item?.[targetField])
      .filter((v: any) => v !== undefined && v !== null && v !== '')
      .join(', ')
  }

  return obj[targetPath]
}

/**
 * payload 객체를 fieldInfos의 colIdx 순서대로 배열로 변환
 */
export function convertPayloadToRawRow(
  payload: any,
  fieldInfos: IfFieldInfoResponse[],
): any[] {
  if (!payload || !fieldInfos || fieldInfos.length === 0) {
    return []
  }

  const maxColIdx = Math.max(...fieldInfos.map((f) => f.colIdx ?? 0))
  if (maxColIdx <= 0) return []

  const rawRow: any[] = new Array(maxColIdx).fill(undefined)

  for (const field of fieldInfos) {
    const colIdx = field.colIdx
    if (!colIdx || colIdx <= 0) continue

    const colType = field.colType
    let value: any

    if (colType === 'CT_REF' && field.statDtlCd) {
      const refItems = payload.refItems
      if (Array.isArray(refItems)) {
        const matchedItem = refItems.find(
          (item: any) => item?.refCd === field.statDtlCd,
        )
        value = matchedItem?.refCont
      }
    } else if (colType === 'CT_TST') {
      const tstItems = payload.tstItems
      if (Array.isArray(tstItems)) {
        value = tstItems
          .map((item: any) => item?.tstCd)
          .filter((v: any) => v !== undefined && v !== null && v !== '')
          .join(', ')
      }
    } else {
      value = getValueByPath(payload, field.targetPath ?? '')
    }

    rawRow[colIdx - 1] = value
  }

  return rawRow
}

/**
 * payload JSON + 필드 정보 → 셀 값 맵 (colIdx → 값)
 */
export function buildCellsFromPayload(
  payload: any,
  fieldInfos: IfFieldInfoResponse[],
): Record<number, any> {
  const cells: Record<number, any> = {}

  for (const field of fieldInfos) {
    const colIdx = field.colIdx
    if (!colIdx || colIdx <= 0) continue

    let value: any

    if (field.colType === 'CT_REF' && field.statDtlCd) {
      const refItems = payload.refItems
      if (Array.isArray(refItems)) {
        const matchedItem = refItems.find(
          (refItem: any) => refItem?.refCd === field.statDtlCd,
        )
        value = matchedItem?.refCont
      }
    } else if (field.colType === 'CT_TST') {
      const tstItems = payload.tstItems
      if (Array.isArray(tstItems)) {
        value = tstItems
          .map((tstItem: any) => tstItem?.tstCd)
          .filter((v: any) => v !== undefined && v !== null && v !== '')
          .join(', ')
      }
    } else if (field.targetPath) {
      value = getValueByPath(payload, field.targetPath)
    }

    if (value !== undefined) {
      cells[colIdx] = value
    }
  }

  return cells
}
