import { IfFieldInfoResponse } from '@/core/dto/customer/ifFieldInfo.dto'
import {
  RefItemPayload,
  TstItemPayload,
  TstRequestPayload,
} from '@/core/dto/tst/excelReqInfo.dto'
import custTstCdMpgService from '@/core/services/customer/custTstCdMpg.service'

/**
 * 엑셀 row를 의뢰 payload(JSON)로 변환하는 엔진
 *
 * @param row 엑셀에서 파싱된 행 데이터 (any[] 배열: colIdx-1로 값 접근)
 * @param fieldInfos 고객별 필드 매핑 메타 정보 (colIdx 포함)
 * @param custCd 고객 코드
 * @returns TstRequestPayload 변환된 의뢰 payload
 */
export async function transformRowToPayload(
  row: any[],
  fieldInfos: IfFieldInfoResponse[],
  custCd: string
): Promise<{ payload: TstRequestPayload; errors: string[]; rawRow: any[] }> {
  const payload: TstRequestPayload = {
    custCd,
    refItems: [],
    tstItems: [],
  }
  const refItems: RefItemPayload[] = []
  const tstItems: TstItemPayload[] = []
  const errors: string[] = []

  // 필드 정보를 순회하면서 매핑
  for (const fieldInfo of fieldInfos) {
    // (피드백 3, 7) 'colIdx' 라는 확정된 이름으로 인덱스를 가져옴
    // 이 코드는 백엔드 API가 fieldInfos에 colIdx를 포함해서 내려준다고 전제함
    const colIndex = (fieldInfo as any).colIdx

    // 유효한 컬럼 인덱스가 없으면 이 필드 정보는 건너뜁니다.
    if (colIndex === undefined || colIndex === null || colIndex < 1) {
      continue
    }

    // col_idx를 배열 인덱스로 변환하여 값을 찾습니다. (1부터 시작 → 0부터 시작)
    const excelValue = row[colIndex - 1]

    // (피드백 6) 공백(' ')도 비어있는 값으로 처리하도록 trim() 추가
    const isEmpty =
      excelValue === undefined ||
      excelValue === null ||
      String(excelValue).trim() === ''
    if (isEmpty) {
      continue
    }

    try {
      // (피드백 4) camelCase로 통일
      const colType = (fieldInfo as any).colType

      switch (colType) {
        case 'CT_DIRECT':
          // 직접 필드 매핑
          await handleDirectMapping(payload, fieldInfo, excelValue)
          break

        case 'CT_REF':
          // 참조 항목 배열 추가
          handleRefMapping(refItems, fieldInfo, excelValue)
          break

        case 'CT_TST':
          // 검사 항목 배열 추가 (고객 검사코드 → 내부 검사코드 + 대표검체)
          await handleTstMapping(
            tstItems,
            fieldInfo,
            excelValue,
            custCd,
            errors
          )
          break

        default:
          errors.push(
            `알 수 없는 col_type: ${colType} (필드: ${fieldInfo.ifFieldNm})`
          )
      }
    } catch (error: any) {
      errors.push(
        `필드 변환 실패 (${fieldInfo.ifFieldNm}): ${error.message || error}`
      )
    }
  }

  payload.refItems = refItems
  payload.tstItems = tstItems

  return { payload, errors, rawRow: row }
}

/**
 * CT_DIRECT: 직접 필드 매핑 처리
 */
async function handleDirectMapping(
  payload: TstRequestPayload,
  fieldInfo: IfFieldInfoResponse,
  value: any
): Promise<void> {
  const targetPath =
    (fieldInfo as any).targetPath || (fieldInfo as any).target_path
  const ifFieldExps =
    (fieldInfo as any).ifFieldExps || (fieldInfo as any).if_field_exps

  // 값 변환 (if_field_exps 적용)
  const transformedValue = applyFieldExpression(String(value), ifFieldExps)

  // target_path에 따라 payload의 적절한 필드에 값 세팅
  switch (targetPath) {
    case 'patNm':
      payload.patNm = transformedValue
      break
    case 'custCd':
      payload.custCd = transformedValue
      break
    case 'hospChartNo':
      payload.hospChartNo = transformedValue
      break
    case 'patGenderCd':
      payload.patGenderCd = transformedValue
      break
    case 'patRrn1':
      payload.patRrn1 = transformedValue
      break
    case 'patAge':
      payload.patAge = parseInt(transformedValue, 10) || undefined
      break
    case 'mediSbjtNm':
      payload.mediSbjtNm = transformedValue
      break
    case 'drNm':
      payload.drNm = transformedValue
      break
    case 'sikRoom':
      payload.sikRoom = transformedValue
      break
    case 'memo':
      payload.memo = transformedValue
      break
    case 'tstReqDt':
      payload.tstReqDt = transformedValue
      break
    default:
      // 다른 필드는 무시하거나 에러 처리
      console.warn(`알 수 없는 target_path: ${targetPath}`)
  }
}

/**
 * CT_REF: 참조 항목 배열 추가 처리
 * target_path 형식: "refItems[].refCd:refCont"
 */
function handleRefMapping(
  refItems: RefItemPayload[],
  fieldInfo: IfFieldInfoResponse,
  value: any
): void {
  const statDtlCd =
    (fieldInfo as any).statDtlCd || (fieldInfo as any).stat_dtl_cd

  if (!statDtlCd) {
    throw new Error(
      `CT_REF 필드에 stat_dtl_cd가 없습니다: ${fieldInfo.ifFieldNm}`
    )
  }

  refItems.push({
    refCd: statDtlCd,
    refCont: String(value),
  })
}

/**
 * CT_TST: 검사 항목 배열 추가 처리
 * 고객 검사코드 → 내부 검사코드 + 대표검체 조회
 */
async function handleTstMapping(
  tstItems: TstItemPayload[],
  fieldInfo: IfFieldInfoResponse,
  value: any,
  custCd: string,
  errors: string[]
): Promise<void> {
  const custTstCd = String(value).trim()

  if (!custTstCd) {
    errors.push(`검사코드 값이 비어있습니다: ${fieldInfo.ifFieldNm}`)
    return
  }

  try {
    // 백엔드 API 호출: 고객 검사코드 → 내부 검사코드 + 대표검체
    const response = await custTstCdMpgService.getCustTstCdMapping({
      custCd,
      custTstCd,
    })

    const mapping = response.data

    if (!mapping || !mapping.tstCd) {
      errors.push(
        `검사코드 매핑을 찾을 수 없습니다: custCd=${custCd}, custTstCd=${custTstCd}`
      )
      return
    }

    tstItems.push({
      tstCd: mapping.tstCd,
      spcmCd: mapping.spcmCd || null,
    })
  } catch (error: any) {
    const errorMsg =
      error?.response?.data?.detail ||
      error?.message ||
      '검사코드 매핑 조회 실패'
    errors.push(`검사코드 매핑 실패 (custTstCd=${custTstCd}): ${errorMsg}`)
  }
}

/**
 * 값 변환 식(if_field_exps) 적용
 * 예: "M→GD_M,F→GD_FM" 형식의 매핑
 */
function applyFieldExpression(value: string, exps?: string | null): string {
  if (!exps) {
    return value
  }

  // "M→GD_M,F→GD_FM" 파싱
  const mapping: Record<string, string> = {}
  exps.split(',').forEach(rule => {
    const parts = rule.split('→')
    if (parts.length === 2) {
      mapping[parts[0].trim()] = parts[1].trim()
    }
  })

  return mapping[value] || value
}

/**
 * 엑셀 컬럼명 기반 target_path 추론 (fallback)
 * ifFieldColNm이 없을 때 ifFieldNm 기반으로 추론
 */
export function inferTargetPath(ifFieldNm: string): string | null {
  const lowerName = ifFieldNm.toLowerCase()

  if (lowerName.includes('수진자') || lowerName.includes('환자명'))
    return 'patNm'
  if (lowerName.includes('차트')) return 'hospChartNo'
  if (lowerName.includes('성별')) return 'patGenderCd'
  if (lowerName.includes('주민') || lowerName.includes('rrn')) return 'patRrn1'
  if (lowerName.includes('나이') || lowerName.includes('age')) return 'patAge'
  if (lowerName.includes('진료과')) return 'mediSbjtNm'
  if (lowerName.includes('의사')) return 'drNm'
  if (lowerName.includes('병실') || lowerName.includes('병동')) return 'sikRoom'
  if (lowerName.includes('메모') || lowerName.includes('비고')) return 'memo'

  return null
}

/**
 * payload 검증 (필수 필드 확인)
 */
export function validatePayload(payload: TstRequestPayload): {
  valid: boolean
  errors: string[]
} {
  const errors: string[] = []

  if (!payload.custCd) {
    errors.push('고객코드(custCd)는 필수입니다')
  }

  if (!payload.patNm) {
    errors.push('수진자명(patNm)은 필수입니다')
  }

  if (!payload.tstReqDt) {
    errors.push('의뢰일자(tstReqDt)는 필수입니다')
  }

  if (!payload.tstItems || payload.tstItems.length === 0) {
    errors.push('검사 항목(tstItems)이 1개 이상 필요합니다')
  }

  return {
    valid: errors.length === 0,
    errors,
  }
}

/**
 * targetPath를 파싱해서 객체에서 값 추출
 * @param obj payload 객체
 * @param targetPath 예: "patNm", "tstItems[].tstCd", "refItems[].refCd:refCont"
 */
export function getValueByPath(obj: any, targetPath: string): any {
  if (!obj || !targetPath) return undefined

  // 배열 경로 처리: "refItems[].refCd:refCont" 또는 "tstItems[].tstCd"
  const arrayMatch = targetPath.match(/^(\w+)\[\]\.(.+)$/)
  if (arrayMatch) {
    const [, arrayKey, fieldPart] = arrayMatch
    const arr = obj[arrayKey]
    if (!Array.isArray(arr)) return undefined

    // 다중 필드: "refCd:refCont" → 마지막 필드만 사용
    const fields = fieldPart.split(':')
    const targetField = fields[fields.length - 1] // 마지막 필드

    return arr
      .map(item => item?.[targetField])
      .filter(v => v !== undefined && v !== null && v !== '')
      .join(', ')
  }

  // 단순 1레벨 경로: "patNm"
  return obj[targetPath]
}

/**
 * payload 객체를 fieldInfos의 colIdx 순서대로 배열로 변환
 * DB 로드 시 payload 객체를 _rawRow 배열로 변환하는데 사용
 */
export function convertPayloadToRawRow(
  payload: any,
  fieldInfos: IfFieldInfoResponse[]
): any[] {
  if (!payload || !fieldInfos || fieldInfos.length === 0) {
    return []
  }

  // 가장 큰 colIdx 찾기
  const maxColIdx = Math.max(...fieldInfos.map(f => f.colIdx ?? 0))
  if (maxColIdx <= 0) return []

  // colIdx 순서대로 배열 생성
  const rawRow: any[] = new Array(maxColIdx).fill(undefined)

  for (const field of fieldInfos) {
    const colIdx = field.colIdx
    if (!colIdx || colIdx <= 0) continue

    const colType = field.colType
    let value: any

    if (colType === 'CT_REF' && field.statDtlCd) {
      // CT_REF: statDtlCd로 매칭되는 refItem의 refCont 값 추출
      const refItems = payload.refItems
      if (Array.isArray(refItems)) {
        const matchedItem = refItems.find(
          (item: any) => item?.refCd === field.statDtlCd
        )
        value = matchedItem?.refCont
      }
    } else if (colType === 'CT_TST') {
      // CT_TST: 모든 tstItems의 tstCd를 join
      const tstItems = payload.tstItems
      if (Array.isArray(tstItems)) {
        value = tstItems
          .map((item: any) => item?.tstCd)
          .filter((v: any) => v !== undefined && v !== null && v !== '')
          .join(', ')
      }
    } else {
      // CT_DIRECT 또는 기타: 기존 로직 사용
      value = getValueByPath(payload, field.targetPath ?? '')
    }

    rawRow[colIdx - 1] = value
  }

  return rawRow
}
