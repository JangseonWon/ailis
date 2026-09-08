import { PatientDocumentFileDto } from '@/core/dto/tst/patient.dto'
import patientService from '@/core/services/tst/patient.service'
import tstDocumentService from '@/core/services/tst/tstDocument.service'
import { IconDownload, IconFile } from '@components/shared/icons'
import { TstDocViewerItem } from '@components/shared/viewer/TstDocViewer'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'

interface SearchForm {
  startTstReqDt: string
  endTstReqDt: string
  startTstReqNo: string
  endTstReqNo: string
  reqRegYn: string
  agmtRegYn: string
  patNm: string
  tstCd: string | null
}

interface SearchParam {
  startTstReqDt: string
  endTstReqDt: string
  startTstReqNo: string
  endTstReqNo: string
  reqRegYn?: boolean
  agmtRegYn?: boolean
  patNm?: string
  tstCd?: string
}

const today = dayjs()
const oneWeekAgo = today.subtract(1, 'week')

const initialFormValues: SearchForm = {
  startTstReqDt: oneWeekAgo.format('YYYY-MM-DD'),
  endTstReqDt: today.format('YYYY-MM-DD'),
  startTstReqNo: '',
  endTstReqNo: '',
  reqRegYn: '',
  agmtRegYn: '',
  patNm: '',
  tstCd: null,
}

const toSearchParam = (values: SearchForm): SearchParam => ({
  startTstReqDt: values.startTstReqDt,
  endTstReqDt: values.endTstReqDt,
  startTstReqNo: values.startTstReqNo,
  endTstReqNo: values.endTstReqNo,
  reqRegYn:
    values.reqRegYn === 'true'
      ? true
      : values.reqRegYn === 'false'
        ? false
        : undefined,
  agmtRegYn:
    values.agmtRegYn === 'true'
      ? true
      : values.agmtRegYn === 'false'
        ? false
        : undefined,
  patNm: values.patNm.trim() || undefined,
  tstCd: values.tstCd || undefined,
})

/**
 * 의뢰서 동의서 조회 화면 훅.
 *
 * 의뢰서/동의서 보관 주체가 LIMS(S3)로 넘어가면서 이 화면은 조회 전용이 되었다.
 *   - 일괄 업로드 기능을 제거했다. ARIS 에서 파일 CUD 를 하지 않는다.
 *   - 목록의 서류 정보는 csy_atch_file 이 아니라 tst_scm.rbs_tst_doc 매핑에서 온다.
 *   - "도착 / 미도착" 검색도 rbs_patient 플래그가 아니라 매핑 존재 여부로 판정된다(서버).
 */
export const useConsentSearch = () => {
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: SearchForm
    searchParam: SearchParam | undefined
    tstCdDisplay: string
  }>({ version: 3 })

  const { getSystemCodeName } = useSystemCode(['RQST', 'RQDV', 'TST_REQ_DOC'])

  const [searchParam, setSearchParam] = useState<SearchParam | undefined>(
    toSearchParam(initialFormValues)
  )

  // 뷰어 상태. 문서가 여러 장일 수 있어(의뢰서_1, 의뢰서_2) 목록으로 넘긴다.
  const [viewerDocs, setViewerDocs] = useState<TstDocViewerItem[]>([])

  const [tstCdDisplay, setTstCdDisplay] = useState('')

  const formik = useFormik({
    initialValues: initialFormValues,
    onSubmit: values => {
      setSearchParam(toSearchParam(values))
    },
  })

  const {
    values,
    handleChange: formikHandleChange,
    submitForm,
    resetForm,
  } = formik

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      formik.setValues(draft.values)
      setSearchParam(draft.searchParam)
      setTstCdDisplay(draft.tstCdDisplay ?? '')
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam, tstCdDisplay })
  }, [values, searchParam, tstCdDisplay, saveDraft])

  const [downloadingIds, setDownloadingIds] = useState<Set<string>>(new Set())

  /**
   * 서류 이름. 뷰어 헤더와 다운로드 파일명에 쓴다.
   *
   * 원본 파일명이 있으면 그것을 쓰고, 없으면 `의뢰서_1` 형태로 만든다.
   */
  const resolveDocTitle = useCallback(
    (file: PatientDocumentFileDto) =>
      file.orgFileName ??
      `${getSystemCodeName('TST_REQ_DOC', file.docDivCd) ?? file.docDivCd}_${file.docSeq}`,
    [getSystemCodeName]
  )

  /**
   * 뷰어 좌측 탭에 표시할 짧은 이름 (구분명, 같은 구분이 여러 장이면 연번 병기).
   *
   * 시스템코드에 없는 신규 구분(기타문서 이후 추가분)은 코드값을 그대로 보여준다.
   * 서버가 형식만 맞으면 등록을 허용하므로 화면도 모르는 코드에서 깨지면 안 된다.
   */
  const resolveDocLabel = useCallback(
    (file: PatientDocumentFileDto) => {
      const name =
        getSystemCodeName('TST_REQ_DOC', file.docDivCd) ?? file.docDivCd
      return file.docSeq > 1 ? `${name}_${file.docSeq}` : name
    },
    [getSystemCodeName]
  )

  const handleOpenViewer = useCallback(
    (files: PatientDocumentFileDto[]) => {
      if (!files?.length) return
      setViewerDocs(
        files.map(file => ({
          tstDocId: file.tstDocId,
          title: resolveDocTitle(file),
          label: resolveDocLabel(file),
        }))
      )
    },
    [resolveDocTitle, resolveDocLabel]
  )

  const handleCloseViewer = useCallback(() => setViewerDocs([]), [])

  const handleDownloadFiles = useCallback(
    async (files: PatientDocumentFileDto[]) => {
      if (!files?.length) return

      const ids = files.map(f => f.tstDocId)
      setDownloadingIds(prev => new Set([...prev, ...ids]))

      try {
        // 한 건씩 순차로 내려받는다. 동시에 여러 blob 을 만들면
        // 브라우저가 팝업 차단으로 일부 다운로드를 삼키는 경우가 있다.
        for (const file of files) {
          const response = await tstDocumentService.downloadTstDocument(
            file.tstDocId
          )
          const url = URL.createObjectURL(response.data)
          const anchor = document.createElement('a')
          anchor.href = url
          anchor.download = resolveDocTitle(file)
          document.body.appendChild(anchor)
          anchor.click()
          document.body.removeChild(anchor)
          setTimeout(() => URL.revokeObjectURL(url), 100)
        }
      } catch (error: any) {
        openAlert('오류', `파일 다운로드 실패: ${error.message}`)
      } finally {
        setDownloadingIds(prev => {
          const next = new Set(prev)
          ids.forEach(id => next.delete(id))
          return next
        })
      }
    },
    [resolveDocTitle]
  )

  const handleChange = useCallback(
    (
      e:
        | React.ChangeEvent<HTMLInputElement>
        | { target: { name: string; value: any } }
    ) => {
      if (e.target.value instanceof Date) {
        const formattedDate = dayjs(e.target.value).format('YYYY-MM-DD')
        formik.setFieldValue(e.target.name, formattedDate)
      } else {
        formikHandleChange(e as React.ChangeEvent<HTMLInputElement>)
      }
    },
    [formik, formikHandleChange]
  )

  const tstCdAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setTstCdDisplay(`${e.selectedItem.tstCd} - ${e.selectedItem.tstNm}`)
        formik.setFieldValue('tstCd', e.selectedItem.tstCd)
      } else {
        setTstCdDisplay(e.value)
        formik.setFieldValue('tstCd', null)
      }
    },
    [formik]
  )

  const handleInitialize = useCallback(() => {
    resetForm()
    setTstCdDisplay('')
    setSearchParam(toSearchParam(initialFormValues))
  }, [resetForm])

  /**
   * 문서 셀 렌더러 (통합 컬럼).
   *
   * 이전에는 의뢰서/동의서 컬럼을 나눠 구분코드로 필터링했지만, 문서 종류가
   * 늘어나므로(통합문서, 기타문서...) 종류별 컬럼을 두지 않는다.
   * 의뢰의 모든 문서를 뷰어 하나로 열고, 종류 구분은 뷰어의 좌측 탭이 담당한다.
   */
  const renderDocCell = useCallback(
    (rowData: any) => {
      const files: PatientDocumentFileDto[] = rowData.files ?? []
      const hasFiles = files.length > 0
      const isDownloading = files.some((f: PatientDocumentFileDto) =>
        downloadingIds.has(f.tstDocId)
      )

      return (
        <span className='flex items-center justify-center gap-1'>
          {/*
            아이콘은 다운로드 버튼처럼 SVG 자식으로 넣는다.
            PrimeReact 의 icon prop 방식은 빈 라벨 슬롯이 gap 을 차지해
            아이콘이 중앙에서 밀리고, 폰트 아이콘이라 outlined 색상도
            제대로 따라오지 않았다. (currentColor SVG 는 둘 다 해결)
          */}
          <Button
            aria-label='보기'
            disabled={!hasFiles}
            outlined
            severity={hasFiles ? 'success' : 'secondary'}
            size='small'
            onClick={() => handleOpenViewer(files)}
          >
            <IconFile size={14} />
          </Button>
          <Button
            aria-label='전체 다운로드'
            disabled={!hasFiles || isDownloading}
            loading={isDownloading}
            outlined
            severity={hasFiles ? 'info' : 'secondary'}
            size='small'
            onClick={() => handleDownloadFiles(files)}
          >
            <IconDownload size={14} />
          </Button>
        </span>
      )
    },
    [downloadingIds, handleOpenViewer, handleDownloadFiles]
  )

  const documentColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '구분',
        field: 'tstReqDivCd',
        style: { width: '150px' },
        body: rowData => getSystemCodeName('RQDV', rowData.tstReqDivCd),
      },
      {
        header: '단계',
        field: 'tstReqStatCd',
        style: { width: '150px' },
        body: rowData => getSystemCodeName('RQST', rowData.tstReqStatCd),
      },
      {
        header: '의뢰일자',
        field: 'tstReqDt',
        sortable: true,
        style: { width: '200px' },
      },
      {
        header: '의뢰번호',
        field: 'tstReqNo',
        sortable: true,
        style: { width: '300px' },
      },
      {
        header: '타기관등록번호',
        field: 'genomeRegNo',
        style: { width: '200px' },
      },
      {
        header: '고객코드',
        field: 'custCd',
        sortable: true,
        style: { width: '200px' },
      },
      {
        header: '고객명',
        field: 'custNm',
        sortable: true,
        style: { width: '200px' },
      },
      {
        header: '직접거래처',
        field: 'directAcctNm',
        style: { width: '250px' },
      },
      {
        header: '수진자',
        field: 'patNm',
        sortable: true,
        style: { width: '200px' },
      },
      {
        header: '검사코드',
        field: 'tstCd',
        style: { width: '120px' },
      },
      {
        header: '검사명',
        field: 'tstNm',
        style: { width: '300px' },
      },
      {
        header: '영업소',
        field: 'bzoffiNm',
        style: { width: '400px' },
      },
      {
        header: '문서',
        field: 'columns16',
        style: { width: '130px' },
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        body: rowData => renderDocCell(rowData),
      },
    ],
    [getSystemCodeName, renderDocCell]
  )

  return {
    values,
    searchParam,
    patientService,
    documentColumns,
    handleChange,
    submitForm,
    handleInitialize,
    viewerDocs,
    handleCloseViewer,
    tstCdDisplay,
    tstCdAutoCompleteHandleChange,
  }
}
