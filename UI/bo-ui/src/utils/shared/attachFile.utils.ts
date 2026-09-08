/**
 * orgFileName과 fileExtension을 조합하여 다운로드용 파일명을 반환한다.
 * 기존 데이터(이미 확장자 포함)와 신규 데이터(확장자 미포함) 모두 호환.
 * 예) "계약서", "pdf" → "계약서.pdf"
 *     "계약서.pdf", "pdf" → "계약서.pdf" (기존 데이터 호환)
 */
export const resolveDownloadFileName = (
  orgFileName: string,
  fileExtension?: string | null
): string => {
  if (!fileExtension) return orgFileName
  const suffix = `.${fileExtension}`
  return orgFileName.toLowerCase().endsWith(suffix.toLowerCase())
    ? orgFileName
    : `${orgFileName}${suffix}`
}
