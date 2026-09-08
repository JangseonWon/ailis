import tstDocumentService from '@/core/services/tst/tstDocument.service'
import { TstDocResponse } from '@/core/dto/tst/tstDocument.dto'
import { TstDocViewerItem } from '@components/shared/viewer/TstDocViewer'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useCallback, useState } from 'react'

/**
 * 검사의뢰등록 화면의 의뢰지/동의서 목록 훅 (조회 전용).
 *
 * 이전 버전(usePatientFileManagement)은 파일 선택·업로드·삭제를 모두 담당했다.
 * 의뢰서/동의서 보관 주체가 LIMS(S3)로 넘어가면서 ARIS 는 파일 CUD 를 하지 않는다.
 * 그래서 업로드·삭제·유형변경 기능을 전부 제거하고 조회와 뷰어 열기만 남겼다.
 *
 * 목록 출처도 바뀌었다.
 *   변경 전: rbs_patient.atch_file_grup_id -> csy_atch_file (온프레미스 첨부파일)
 *   변경 후: (의뢰일자, 의뢰번호)          -> tst_scm.rbs_tst_doc (S3 매핑)
 */

/** 화면 표시용 서류 행 */
export type PatientDocRow = TstDocResponse

export const usePatientDocuments = () => {
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const [documents, setDocuments] = useState<PatientDocRow[]>([])
  const [viewerDocs, setViewerDocs] = useState<TstDocViewerItem[]>([])
  const [viewerIndex, setViewerIndex] = useState(0)
  const [downloadingId, setDownloadingId] = useState<string | null>(null)

  /**
   * 서류 이름. 뷰어 헤더와 다운로드 파일명에 쓴다.
   *
   * 원본 파일명이 있으면 그것을, 없으면 `의뢰서_1` 형태로 만든다.
   */
  const resolveDocTitle = useCallback(
    (doc: PatientDocRow) =>
      doc.orgFileName ?? `${doc.docDivNm ?? doc.docDivCd}_${doc.docSeq}`,
    []
  )

  /** 뷰어 좌측 탭용 짧은 이름 (구분명, 같은 구분이 여러 장이면 연번 병기) */
  const resolveDocLabel = useCallback((doc: PatientDocRow) => {
    const name = doc.docDivNm ?? doc.docDivCd
    return doc.docSeq > 1 ? `${name}_${doc.docSeq}` : name
  }, [])

  /**
   * 의뢰 기준 서류 목록 조회.
   *
   * 조회 실패는 화면 전체를 막을 만한 일이 아니므로 목록을 비우고 넘어간다.
   * (의뢰 상세 진입 자체가 실패하면 상위에서 이미 처리된다)
   */
  const loadDocuments = useCallback(
    async (tstReqDt?: string | null, tstReqNo?: string | number | null) => {
      if (!tstReqDt || tstReqNo === null || tstReqNo === undefined || tstReqNo === '') {
        setDocuments([])
        return
      }

      try {
        const response = await tstDocumentService.getTstDocuments({
          tstReqDt: String(tstReqDt).slice(0, 10),
          tstReqNo: Number(tstReqNo),
        })
        setDocuments(response.data?.documents ?? [])
      } catch (error) {
        console.error('의뢰지/동의서 조회 실패:', error)
        setDocuments([])
      }
    },
    []
  )

  const clearDocuments = useCallback(() => setDocuments([]), [])

  /**
   * 뷰어 열기.
   *
   * 목록 전체를 넘기고 클릭한 행의 위치를 초기 인덱스로 준다.
   * 그러면 패널을 닫지 않고 이전/다음으로 다른 서류까지 훑을 수 있다.
   */
  const openViewer = useCallback(
    (doc: PatientDocRow) => {
      const items = documents.map(row => ({
        tstDocId: row.tstDocId,
        title: resolveDocTitle(row),
        label: resolveDocLabel(row),
      }))
      const clickedIndex = documents.findIndex(
        row => row.tstDocId === doc.tstDocId
      )
      setViewerDocs(items)
      setViewerIndex(clickedIndex < 0 ? 0 : clickedIndex)
    },
    [documents, resolveDocTitle, resolveDocLabel]
  )

  const closeViewer = useCallback(() => {
    setViewerDocs([])
    setViewerIndex(0)
  }, [])

  const downloadDocument = useCallback(
    async (doc: PatientDocRow) => {
      setDownloadingId(doc.tstDocId)
      try {
        const response = await tstDocumentService.downloadTstDocument(
          doc.tstDocId
        )
        const url = URL.createObjectURL(response.data)
        const anchor = document.createElement('a')
        anchor.href = url
        anchor.download = resolveDocTitle(doc)
        document.body.appendChild(anchor)
        anchor.click()
        document.body.removeChild(anchor)
        // 브라우저가 다운로드를 시작할 시간을 준 뒤 해제한다.
        setTimeout(() => URL.revokeObjectURL(url), 100)
      } catch (error: any) {
        openAlert('오류', `파일 다운로드 실패: ${error.message}`)
      } finally {
        setDownloadingId(null)
      }
    },
    [resolveDocTitle]
  )

  return {
    documents,
    loadDocuments,
    clearDocuments,
    viewerDocs,
    viewerIndex,
    openViewer,
    closeViewer,
    downloadDocument,
    downloadingId,
    resolveDocTitle,
  }
}
