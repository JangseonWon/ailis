import { AttachedFile } from '@/core/dto/shared/attachFile.dto'
import { TstItemListResponse } from '@/core/dto/tst/testRequest.dto'
import {
  TestReportUpdateRequest,
  TestResultDetailResponse,
  TestResultListResponse,
  TestResultSearchParam,
} from '@/core/dto/tst/testResult.dto'
import { DepartmentListSimpleResponse, DepartmentSimpleSearchParam } from '@/core/dto/system/department.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import testResultService from '@/core/services/tst/testResult.service'
import departmentService from '@/core/services/system/department.service'
import workListService from '@/core/services/tst/workList.service'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { DialogType } from '@enums/shared/common.enums'
import { handleIdNmAutoCompleteChange } from '@/hooks/shared/autoCompleteFieldHandlers'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { FileItem } from '@store/useFileStore'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import { PDFDocument } from 'pdf-lib'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

// Validation Schema
const validationSchema = Yup.object({
  rstShort: Yup.string().nullable(),
  rstTxt: Yup.string().nullable(),
  rstUrl: Yup.string()
    .nullable()
    .max(200, '결과 URL은 최대 200자까지 입력 가능합니다'),
})

// form 초깃값
const initialValues: TestReportUpdateRequest = {
  tstReportId: '',
  atchGrupId: '',
  rstShort: '',
  rstTxt: '',
  rstUrl: '',
  deliveryYn: false,
}

// 검색 조건 초기값 (기존 패턴: String 형식으로 저장)
const initialSearchValues: TestResultSearchParam = {
  reqStartDt: dayjs().subtract(1, 'month').format('YYYY-MM-DD'), // 1개월 전
  reqEndDt: dayjs().format('YYYY-MM-DD'), // 오늘
  reportDt: null,
  reqNoFrom: null,
  reqNoTo: null,
  directAcctCd: null,
  custCd: null,
  directAcctCdNm: null,
  custCdNm: null,
  tstCd: null,
  deptCd: null,
  deliveryYn: '',
  patNm: null,
  hospChartNo: null,
  wrklstCds: [],
  resampleOnly: false,
}

const allOption = { label: '전체', value: '' }

/**
 * 검사 결과 보고서 상태 관리 hook
 * - 검사 결과 목록 조회, 검색
 * - 검사 결과 [단문, 장문, URL] 수정
 *
 * - 보고서 파일 조회, 수정, 삭제
 * - 보고서 수정 시 검사결과 이력 (보고서) 업데이트
 * - 보고서 일괄 출력(PDF 형식)
 * - 대표 파일, 일반 파일 제어
 */
export const useTestResult = () => {
  const { pageTitle } = usePageManagement('검사결과')
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: TestResultSearchParam
    searchParam: TestResultSearchParam
    directAcctCdNmDisplay: string
    custCdNmDisplay: string
    tstCdNmDisplay: string
  }>({ version: 4 }) // v4: 검색조건에 resampleOnly 추가 (이전 draft 는 무시)

  // 선택된 행 상태(목록 기준 데이터)
  const [selectedRow, setSelectedRow] = useState<TestResultListResponse | null>(null)
  // 선택된 행의 상세 데이터 (row 클릭 후 detail API 응답)
  const [selectedDetail, setSelectedDetail] = useState<TestResultDetailResponse | null>(null)
  const [checkedRow, setCheckedRow] = useState<TestResultListResponse[]>([]) // 다중 선택된 행 상태(PDF 일괄 출력용)
  const [activeTab, setActiveTab] = useState<number>(0) // 활성 탭 상태 (0: 보고서, 1: 단문, 2: 장문, 3: URL)
  const [isRprs, setIsRprs] = useState(true) // radio 선택 상태(true: 대표, false: 일반)

  // === 파일 상태 ===
  const [detailFiles, setDetailFiles] = useState<AttachedFile[]>([]) // 현재 파일 관리용
  const [uploadFiles, setUploadFiles] = useState<FileItem[]>([]) // 업로드한 파일 저장용
  const [deletedAtchFileIds, setDeletedAtchFileIds] = useState<string[]>([]) // 삭제할 파일 관리용
  const [isFileChanged, setIsFileChanged] = useState(false) // 파일 수정 확인용
  const [viewerFile, setViewerFile] = useState<AttachedFile | null>(null) // FileEmbedViewer 표시용

  // === 자동완성 표시값 ===
  const [directAcctCdNmDisplay, setDirectAcctCdNmDisplay] = useState<string>('') // 거래처
  const [custCdNmDisplay, setCustCdNmDisplay] = useState<string>('') // 병원
  const [tstCdNmDisplay, setTstCdNmDisplay] = useState<string>('') // 검사종목

  // === 검사부서 옵션 (FormSelect) ===
  const [tstDeptOptions, setTstDeptOptions] = useState<any[]>([{ label: '전체', value: '' }])
  // === 워크코드 옵션 (MultiSelect) ===
  const [wrklstOptions, setWrklstOptions] = useState<{ label: string; value: string; name?: string }[]>([])

  const [refreshKey, setRefreshKey] = useState<number>(0)
  const [isEditable, setIsEditable] = useState<boolean>(false)
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  // 배포 상태 options
  const deliveryOptions = [
    { value: '', label: '전체' },
    { value: 'Y', label: '배포' },
    { value: 'N', label: '미배포' },
  ]

  // ===== 검색 폼 관리 (useSearchForm 사용) =====
  const searchForm = useSearchForm(initialSearchValues, () => {
    setRefreshKey(prev => prev + 1)
    setSelectedRow(null)
    setCheckedRow([])
  })

  const handleWrklstCdsChange = useCallback(
    (value: string[]) => {
      searchForm.setFieldValue('wrklstCds', value)
    },
    [searchForm.setFieldValue]
  )

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      searchForm.setValues(draft.values)
      searchForm.setSearchParams(draft.searchParam)
      setDirectAcctCdNmDisplay(draft.directAcctCdNmDisplay)
      setCustCdNmDisplay(draft.custCdNmDisplay)
      setTstCdNmDisplay(draft.tstCdNmDisplay)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values: searchForm.values,
      searchParam: searchForm.searchParam,
      directAcctCdNmDisplay,
      custCdNmDisplay,
      tstCdNmDisplay,
    })
  }, [
    searchForm.values,
    searchForm.searchParam,
    directAcctCdNmDisplay,
    custCdNmDisplay,
    tstCdNmDisplay,
    saveDraft,
  ])

  // ===== 초기화 함수 =====
  // apiDataTable, 선택된 검사 결과, 자동완성, form input, 수정 가능 여부, file state 등 초기화
  const resetState = useCallback(() => {
    setRefreshKey(prev => prev + 1)
    setSelectedRow(null)
    setSelectedDetail(null)
    setDirectAcctCdNmDisplay('')
    setCustCdNmDisplay('')
    setTstCdNmDisplay('')
    setIsEditable(false)
    formik.resetForm({ values: initialValues })
    setIsFileChanged(false)
    setUploadFiles([])
    setDetailFiles([])
    setDeletedAtchFileIds([])
    setCheckedRow([])
    setViewerFile(null)
    setIsRprs(true)
  }, [searchForm.handleReset])

  /**
   * 삭제된 파일 ID 목록 추적
   * - uploadFiles(현재 상태)와 detailFiles(초기 상태) 비교
   * - 초기 상태에 있었으나 현재 없는 경우 삭제 대상
   */
  useEffect(() => {
    if (!detailFiles || !uploadFiles) return

    // 현재 모드(대표/일반)에 해당하는 기존 파일 Id 필터링
    const existingFileIds = detailFiles
      .filter(f =>
        isRprs ? f.fileType === 'LIMS_PDF' : f.fileType !== 'LIMS_PDF'
      )
      .map(f => f.attachedFileId)

    // 현재 UI 리스트에 남아있는 기존 파일 ID들
    const currentFileIds = uploadFiles
      .filter(f => f.isExisting)
      .map(f => f.tempAttachedFile?.attachedFileId)

    // 삭제 ID 갱신(현재 모드 기존 파일 - 남아있는 기존 파일 = 삭제된 파일)
    const deleted = existingFileIds.filter(
      id => id && !currentFileIds.includes(id)
    )

    setDeletedAtchFileIds(deleted)
  }, [uploadFiles, detailFiles])

  // ===== 자동완성 핸들러 =====
  // 거래처 자동완성 (미선택 시 directAcctCdNm에 검색어를 담아 LIKE 검색)
  const directAcctCdNmAutoCompleteHandleChange = (e: {
    value: string
    selectedItem?: any
  }) => {
    handleIdNmAutoCompleteChange(e, {
      setDisplay: setDirectAcctCdNmDisplay,
      setFieldValue: searchForm.setFieldValue,
      idField: 'directAcctCd',
      keywordField: 'directAcctCdNm',
      selectedIdKey: 'directAcctCd',
      selectedNmKey: 'directAcctNm',
      keywordClearValue: null,
      emptyValue: null,
    })
  }

  // 병원(재수탁거래처) 자동완성 (미선택 시 custCdNm에 검색어를 담아 LIKE 검색)
  const custCdNmAutoCompleteHandleChange = (e: {
    value: string
    selectedItem?: any
  }) => {
    handleIdNmAutoCompleteChange(e, {
      setDisplay: setCustCdNmDisplay,
      setFieldValue: searchForm.setFieldValue,
      idField: 'custCd',
      keywordField: 'custCdNm',
      selectedIdKey: 'custCd',
      selectedNmKey: 'custNm',
      keywordClearValue: null,
      emptyValue: null,
    })
  }

  // 검사종목 자동완성
  const tstCdNmAutoCompleteHandleChange = (e: {
    value: string
    selectedItem?: any
  }) => {
    if (e.selectedItem) {
      searchForm.setFieldValue('tstCd', e.selectedItem.tstCd)
      setTstCdNmDisplay(`${e.selectedItem.tstCd} - ${e.selectedItem.tstNm}`)
    } else {
      searchForm.setFieldValue('tstCd', e.value)
      setTstCdNmDisplay(e.value)
    }
  }

  // 검사부서 트리 정렬
  const sortDeptTree = useCallback((items: DepartmentListSimpleResponse[]) => {
    const map = new Map<string, DepartmentListSimpleResponse>()
    items.forEach(item => map.set(item.deptCd, item))
    const childrenMap = new Map<string, DepartmentListSimpleResponse[]>()
    items.forEach(item => {
      const key = item.upDeptCd ?? 'root'
      if (!childrenMap.has(key)) childrenMap.set(key, [])
      childrenMap.get(key)!.push(item)
    })
    childrenMap.forEach(list => list.sort((a, b) => a.sortOrder - b.sortOrder))
    const result: DepartmentListSimpleResponse[] = []
    const rootNodes = items
      .filter(item => !item.upDeptCd || !map.has(item.upDeptCd))
      .sort((a, b) => a.sortOrder - b.sortOrder)
    const dfs = (parentCd: string) => {
      const children = childrenMap.get(parentCd)
      if (!children) return
      for (const child of children) {
        result.push(child)
        dfs(child.deptCd)
      }
    }
    rootNodes.forEach(root => {
      result.push(root)
      dfs(root.deptCd)
    })
    return result
  }, [])

  const { callApi: getSimpleDepartments } = useApi<
    DepartmentSimpleSearchParam,
    DepartmentListSimpleResponse[]
  >({ api: departmentService.getSimpleDepartments })

  useEffect(() => {
    getSimpleDepartments({ deptTypeCd: 'DT_TS', deptLvls: [3, 4] }).then(
      (res: DepartmentListSimpleResponse[]) => {
        const sorted = sortDeptTree(res ?? [])
        setTstDeptOptions([
          allOption,
          ...sorted.map(item => ({
            label: item.deptLvl === 4 ? `   ${item.deptNm}` : item.deptNm,
            value: item.deptCd,
          })),
        ])
      }
    )
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  // 워크리스트 옵션 로드
  useEffect(() => {
    workListService.getWorkLists({ useYn: true }).then(res => {
      setWrklstOptions(
        (res.data || []).map((item: any) => ({
          label: item.wrklistCd,
          value: item.wrklistCd,
          name: item.wrklistNm,
        }))
      )
    })
  }, [])

  // ===== API 호출 =====
  // 보고서 파일 상세 조회
  const { callApi: getFilesByGroupId } = useApi({
    api: attachFileService.getFilesByGroupId,
    onSuccess: async response => {
      const files = response ?? []
      setDetailFiles(files)

      const limsFile = files.find(f => f.fileType === 'LIMS_PDF')
      if (limsFile) {
        setViewerFile(limsFile)
      } else {
        const pdfByMime = files.find(f => f.mimeType === 'application/pdf')
        const pdfByExt = files.find(
          f => f.fileExtension?.toLowerCase() === 'pdf'
        )
        setViewerFile(pdfByMime ?? pdfByExt ?? files[0] ?? null)
      }
    },
    onError: err => {
      console.error(err)
      openAlert('오류', `보고서 파일 조회를 실패했습니다.\n${String(err)}`)
    },
  })

  // 보고서 상세 조회 (row 클릭 시 호출)
  const { callApi: getTestReportDetail } = useApi({
    api: testResultService.getTestResult,
    onSuccess: (detail: TestResultDetailResponse) => {
      setSelectedDetail(detail)
      formik.resetForm({
        values: {
          tstReportId: detail.tstReportId,
          atchGrupId: detail.atchGrupId ?? undefined,
          rstShort: detail.rstShort ?? undefined,
          rstTxt: detail.rstTxt ?? undefined,
          rstUrl: detail.rstUrl ?? undefined,
          memo: detail.memo ?? undefined,
          deliveryYn: detail.deliveryYn,
        },
      })
      if (detail.atchGrupId) {
        getFilesByGroupId(detail.atchGrupId)
      }
    },
  })

  // 보고서 수정
  const { callApi: updateTestReport } = useApi({
    api: testResultService.updateTestReport,
    onSuccess: async () => {
      openAlert('수정 완료', '검사 결과를 수정했습니다.')
      resetState()
    },
  })

  // ===== Formik 필드 onChange 핸들러 (null 처리용) =====
  const handleSearch = () => {
    handleRowSelect(null)
    return searchForm.submitForm()
  }

  // 검색 초기화 - useSearchForm의 handleReset 사용
  const handleReset = useCallback(() => {
    resetState()
    handleRowSelect(null)
    searchForm.handleReset()
  }, [searchForm])

  // 행 선택 핸들러
  const handleSelectionChange = useCallback(
    (e: TestResultListResponse | null) => {
      if (!e) {
        resetState()
        return
      }

      setIsRprs(true)
      setViewerFile(null)
      setIsFileChanged(false)
      setIsEditable(e.rerYn === 'Y' && e.closingCd !== 'CLCD_Y')
      setSelectedRow(e)
      setSelectedDetail(null)
      setUploadFiles([])
      setDetailFiles([])
      formik.resetForm({ values: initialValues })
      getTestReportDetail(e.tstReportId)
    },
    [resetState, getTestReportDetail]
  )

  const handleExcelDownload = useCallback(async () => {
    const response = await testResultService.getTestResultExcel(
      searchForm.searchParam
    )
    const url = window.URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `검사결과목록_${dayjs().format('YYYYMMDDHHmm')}.xlsx`
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  }, [searchForm.searchParam])

  /**
   * PDF 일괄 출력 핸들러
   * 1. checkedRow 첨부파일 그룹 ID 확인
   * 2. 각 그룹 내 파일들을 순차적으로 다운로드
   * 3. pdf-lib 사용 -> 여러 PDF 페이지를 하나로 병합
   * 4. 이미지의 경우: A4 사이즈 PDF 페이지로 변환 및 회전 처리 후 삽입
   * 5. 최종 결과물은 새 창에서 PDF 뷰어로 출력
   */
  const handlePrint = useCallback(async () => {
    if (checkedRow.length === 0) {
      return openAlert('알림', '출력할 항목을 선택해주세요')
    }
    try {
      const mergedPdf = await PDFDocument.create()

      // 병합 대상 파일들을 담을 배열
      const validFileItems: Array<{ buffer: ArrayBuffer; ext: string }> = []
      let failedCount = 0 // 누락된 Row 카운트

      // 1. 파일 수집 및 데이터 다운로드
      for (const row of checkedRow) {
        if (!row.atchGrupId) {
          failedCount++
          continue
        }

        try {
          // 그룹에 속한 파일 목록 조회
          const fileListRes = await attachFileService.getFilesByGroupId(
            row.atchGrupId
          )
          const files = fileListRes.data || []

          if (files.length === 0) {
            failedCount++
            continue
          }

          // 그룹 내 개별 파일 다운로드
          for (const fileInfo of files) {
            try {
              const response = await attachFileService.downloadFile(
                fileInfo.attachedFileId
              )
              const data = response.data

              if (!data || (data instanceof Blob && data.size === 0)) continue

              const buffer =
                data instanceof Blob ? await data.arrayBuffer() : data
              const ext = (fileInfo.fileExtension || '').toLowerCase()

              validFileItems.push({ buffer, ext })
            } catch (fileErr) {
              console.warn(
                `개별 파일 다운로드 실패: ${fileInfo.attachedFileId}`,
                fileErr
              )
            }
          }
        } catch (err) {
          console.warn(`그룹 로드 실패 (ID: ${row.atchGrupId}):`, err)
          failedCount++
        }
      }

      // 2. 파일 누락 여부 확인 및 사용자 컨펌
      if (failedCount > 0) {
        if (validFileItems.length === 0) {
          return openAlert('알림', '병합 가능한 파일이 없습니다.')
        }

        const proceed = await openConfirm(
          '알림',
          `총 ${checkedRow.length}건 중 ${failedCount}건의 파일을 찾을 수 없습니다.\n나머지 ${checkedRow.length - failedCount}건만 병합하여 출력하시겠습니까?`
        )

        if (!proceed) return // 사용자가 취소를 누르면 중단
      } else if (validFileItems.length === 0) {
        return openAlert('알림', '출력 가능한 파일이 없습니다.')
      }

      // 3. 파일 병합 처리 (PDF는 페이지 복사, 이미지는 Canvas를 통한 A4 임베딩)
      for (const item of validFileItems) {
        try {
          const { buffer, ext } = item

          // --- PDF 처리 ---
          if (ext === 'pdf') {
            // PDF 헤더 검사 (%PDF-)
            const header = new Uint8Array(buffer.slice(0, 5))
            const headerString = String.fromCharCode(...header)

            if (headerString !== '%PDF-') {
              console.error('PDF 형식이 아닌 파일입니다. 스킵합니다.')
              continue
            }

            const sourcePdf = await PDFDocument.load(buffer)
            const copiedPages = await mergedPdf.copyPages(
              sourcePdf,
              sourcePdf.getPageIndices()
            )
            copiedPages.forEach((page: any) => mergedPdf.addPage(page))
          }
          // --- 이미지 처리 (JPG, PNG, GIF) ---
          else if (['jpg', 'jpeg', 'png', 'gif'].includes(ext)) {
            const img = await new Promise<HTMLImageElement>(
              (resolve, reject) => {
                const image = new Image()
                const blob = new Blob([buffer], {
                  type: `image/${ext === 'jpg' ? 'jpeg' : ext}`,
                })
                image.src = URL.createObjectURL(blob)
                image.onload = () => {
                  URL.revokeObjectURL(image.src)
                  resolve(image)
                }
                image.onerror = e => reject(e)
              }
            )

            const canvas = document.createElement('canvas')
            const ctx = canvas.getContext('2d')
            if (!ctx) throw new Error('Canvas 생성 실패')

            // 가로 사진 대응 ( Portrait 방향으로 회전 )
            if (img.width > img.height) {
              canvas.width = Number(img.height)
              canvas.height = Number(img.width)
              ctx.translate(Number(img.height), 0)
              ctx.rotate((90 * Math.PI) / 180)
            } else {
              canvas.width = img.width
              canvas.height = img.height
            }
            ctx.drawImage(img, 0, 0)

            const rotatedImageBuffer = await fetch(
              canvas.toDataURL('image/jpeg', 0.9)
            ).then(res => res.arrayBuffer())
            const embeddedImage = await mergedPdf.embedJpg(rotatedImageBuffer)

            const A4_WIDTH = 595.28
            const A4_HEIGHT = 841.89
            const page = mergedPdf.addPage([A4_WIDTH, A4_HEIGHT])

            const imgDims = embeddedImage.scale(1)
            const ratio = Math.min(
              A4_WIDTH / imgDims.width,
              A4_HEIGHT / imgDims.height
            )

            page.drawImage(embeddedImage, {
              x: (A4_WIDTH - imgDims.width * ratio) / 2,
              y: (A4_HEIGHT - imgDims.height * ratio) / 2,
              width: imgDims.width * ratio,
              height: imgDims.height * ratio,
            })
          }
        } catch (err) {
          console.error(`개별 파일 병합 중 에러 발생:`, err)
        }
      }

      // 4. 최종 Blob 생성 및 URL.createObjectURL을 통한 출력
      const mergedPdfBytes = await mergedPdf.save()
      const finalBlob = new Blob([mergedPdfBytes], { type: 'application/pdf' })
      const finalUrl = URL.createObjectURL(finalBlob)

      window.open(finalUrl, '_blank')

      // 메모리 해제 (5분 후)
      setTimeout(() => URL.revokeObjectURL(finalUrl), 300000)
    } catch (err) {
      console.error('전체 공정 오류:', err)
      openAlert('오류', '출력 처리 중 예상치 못한 에러가 발생했습니다.')
    }
  }, [checkedRow, attachFileService, openAlert, openConfirm])

  // ===== Formik 설정 =====
  const formik = useFormik<TestReportUpdateRequest>({
    initialValues,
    enableReinitialize: true,
    onSubmit: async values => {
      await handleSubmit(values)
    },
  })

  /**
   * 최종 수정 실행 함수
   * 1. deletedAtchFileIds(삭제할 fileId): 삭제 API 호출
   * 2. uploadFiles(새로 추가된 파일): 업로드 API 호출 -> 서버 경로 획득
   * 3. 획득한 경로 정보들로 AttachedFileGroup 갱신/생성
   * 4. 검사 결과 보고서 정보 최종 업데이트
   */
  const proceedWithUpdate = async (values: TestReportUpdateRequest) => {
    try {
      await validationSchema.validate(values, { abortEarly: false })

      // 현재 UI에 기존 파일이 있는지 확인
      const remainingExistingFiles = uploadFiles.filter(item => item.isExisting)

      // 만약 기존 파일을 다 지웠다면 GroupId를 null로 세팅
      let currentGroupId =
        remainingExistingFiles.length > 0
          ? values.atchGrupId || selectedRow?.atchGrupId || ''
          : null

      const newFiles = uploadFiles.filter(item => !item.isExisting)

      // 1. 기존 파일 물리 삭제 (병렬 처리)
      if (deletedAtchFileIds.length > 0) {
        await Promise.allSettled(
          deletedAtchFileIds.map(id => attachFileService.deleteAttachedFile(id))
        ).then(results => {
          results.forEach((res, idx) => {
            if (res.status === 'rejected') {
              console.error(
                `파일 삭제 실패 (ID: ${deletedAtchFileIds[idx]}):`,
                res.reason
              )
            }
          })
        })
      }

      // 2. 신규 파일 물리 업로드 (병렬 처리로 성능 최적화)
      const uploadedNewFilesInfo =
        newFiles.length > 0
          ? await (async () => {
              const uploadPromises = newFiles.map(fileItem =>
                attachFileService.uploadFile({
                  file: fileItem.file,
                  fileType: fileItem.fileType,
                  tstCd: selectedRow?.tstCd,
                })
              )

              const uploadResponses = await Promise.all(uploadPromises)

              return uploadResponses.map((res, idx) => ({
                uploadType: newFiles[idx].fileType,
                filePath: res.data.filePath,
                orgFileName: newFiles[idx].tempAttachedFile.orgFileName,
                realFileName: res.data.realFileName,
                fileSize: newFiles[idx].tempAttachedFile.fileSize,
                mimeType: newFiles[idx].tempAttachedFile.mimeType,
                useYn: true,
                fileExtension: res.data.fileExtension,
              }))
            })()
          : [] // 파일이 없으면 빈 배열

      // 3. 신규 파일 DB 매핑 저장 (GroupId 발급/갱신)
      if (uploadedNewFilesInfo.length > 0) {
        const saveRes = await attachFileService.saveAttachedFiles({
          attachedFileGroupId: currentGroupId,
          newFiles: uploadedNewFilesInfo,
        })
        currentGroupId = saveRes.data.attachedFileGroupId
      }

      // 4. 최종 검사 결과 리포트 정보 업데이트
      await updateTestReport({
        ...values,
        tstReportId: selectedRow?.tstReportId || '',
        atchGrupId: currentGroupId || '',
      })
    } catch (err: any) {
      console.error('에러 상세:', err.response?.data)
      openAlert('오류', '저장 중 서버 에러가 발생했습니다.')
    }
  }

  const handleSubmit = (values: TestReportUpdateRequest) => {
    if (selectedRow && !formik.dirty && !isFileChanged) {
      openAlert('오류', '변경된 내용이 없습니다.')
      return
    }
    if (selectedRow?.deliveryYn) {
      openConfirm(
        '수정 확인',
        '기존 검사결과가 배포되었습니다. 수정하시겠습니까?',
        () => {
          return proceedWithUpdate(values)
        }
      )
    } else {
      return proceedWithUpdate(values)
    }
  }

  // API 검색 파라미터 병합 (useSearchForm의 searchParam 사용)
  const mergedSearchParam = useMemo(() => {
    const params: any = {
      _refreshKey: refreshKey,
    }

    const searchParam = searchForm.searchParam

    // 빈 값이 아닌 경우만 추가
    if (searchParam.reqStartDt) {
      params.reqStartDt = searchParam.reqStartDt
    }
    if (searchParam.reqEndDt) {
      params.reqEndDt = searchParam.reqEndDt
    }
    if (searchParam.reportDt) {
      params.reportDt = searchParam.reportDt
    }
    if (searchParam.reqNoFrom) {
      params.reqNoFrom = searchParam.reqNoFrom
    }
    if (searchParam.reqNoTo) {
      params.reqNoTo = searchParam.reqNoTo
    }
    if (searchParam.directAcctCd) {
      params.directAcctCd = searchParam.directAcctCd
    }
    if (searchParam.custCd) {
      params.custCd = searchParam.custCd
    }
    if (searchParam.directAcctCdNm) {
      params.directAcctCdNm = searchParam.directAcctCdNm
    }
    if (searchParam.custCdNm) {
      params.custCdNm = searchParam.custCdNm
    }
    if (searchParam.tstCd) {
      params.tstCd = searchParam.tstCd
    }
    if (searchParam.deptCd) {
      params.deptCd = searchParam.deptCd
    }
    if (searchParam.deliveryYn) {
      params.deliveryYn = searchParam.deliveryYn
    }
    if (searchParam.patNm) {
      params.patNm = searchParam.patNm
    }
    if (searchParam.hospChartNo) {
      params.hospChartNo = searchParam.hospChartNo
    }
    if (searchParam.wrklstCds && searchParam.wrklstCds.length > 0) {
      params.wrklstCds = searchParam.wrklstCds
    }
    if (searchParam.resampleOnly) {
      params.resampleOnly = true
    }

    return params
  }, [searchForm.searchParam, refreshKey])

  const topBtns: DataTableTopBtn[] = useMemo(() => {
    if (!isEditable) return []

    return [
      {
        key: 'save',
        action: formik.submitForm,
        authorities: ['AU_TRR'],
      },
    ]
  }, [isEditable])

  const fmtDate = (val: string | null | undefined) => val ?? ''

  const fmtDatetime = (val: string | null | undefined) => {
    if (!val) return ''
    const d = new Date(val)
    const p = (n: number) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
  }

  // 테이블 컬럼 정의
  const dtColumns: ColumnProps[] = [
    {
      header: '상태',
      field: 'tstReqStatNm',
      style: { width: '80px' },
      body: (rowData: TestResultListResponse) =>
        rowData.tstReqStatNm ?? rowData.tstReqStatCd ?? '',
    },
    {
      // LIMS 가 검체 재채취를 요청한 항목. 상태는 원래 값 그대로 두고 옆에 표시만 한다
      header: '리샘플',
      field: 'resampleYn',
      style: { width: '70px', textAlign: 'center' },
      body: (rowData: TestResultListResponse) => (rowData.resampleYn ? 'O' : ''),
    },
    {
      header: '의뢰일자',
      field: 'tstReqDt',
      style: { width: '100px', minWidth: '100px' },
      sortable: true,
    },
    {
      header: '의뢰#',
      field: 'tstReqNo',
      style: { width: '90px', minWidth: '90px' },
      sortable: true,
    },
    {
      header: '수진자',
      field: 'patientNm',
      style: { width: '100px', minWidth: '100px' },
      sortable: true,
    },
    {
      header: '차트번호',
      field: 'hospChartNo',
      style: { width: '100px', minWidth: '100px' },
    },
    {
      header: '검사코드',
      field: 'tstCd',
      style: { width: '80px', minWidth: '80px' },
      sortable: true,
    },
    {
      header: '검사명',
      field: 'tstNm',
      style: { width: '200px', minWidth: '200px' },
      sortable: true,
    },
    {
      header: '거래처',
      field: 'directAcctNm',
      style: { width: '130px', minWidth: '130px' },
      sortable: true,
    },
    {
      header: '재수탁거래처',
      field: 'custNm',
      style: { width: '130px', minWidth: '130px' },
      sortable: true,
    },
    {
      header: '타기관등록번호',
      field: 'genomeRegNo',
      style: { width: '130px' },
    },
    {
      header: '배포여부',
      field: 'deliveryYn',
      style: { width: '100px', minWidth: '100px' },
      body: rowData => (rowData.deliveryYn ? 'Y' : 'N'),
      sortable: true,
    },
    {
      header: '결과보고예정일',
      field: 'tstTatDt',
      style: { width: '120px', minWidth: '120px' },
      sortable: true,
      body: (rowData: TestResultListResponse) => fmtDate(rowData.tstTatDt),
    },
    {
      header: '지놈예정일',
      field: 'limsTatDt',
      style: { width: '120px', minWidth: '120px' },
      sortable: true,
      body: (rowData: TestResultListResponse) => fmtDate(rowData.limsTatDt),
    },
    {
      header: '검사종료일',
      field: 'limsRcvDtime',
      style: { width: '150px' },
      body: (rowData: TestResultListResponse) => fmtDatetime(rowData.limsRcvDtime),
    },
  ]

  /**
   * 행 선택 시 탭 초기화
   */
  const handleRowSelect = (row: TestResultListResponse | null) => {
    setSelectedRow(row)
  }

  return {
    pageTitle,
    // 상태
    selectedRow,
    checkedRow,
    setCheckedRow,
    activeTab,
    detailFiles,
    deliveryOptions,
    handleReset,
    dtColumns,
    mergedSearchParam,
    handleSelectionChange,
    isEditable,
    setIsFileChanged,
    isRprs,
    viewerFile,

    // 자동완성
    directAcctCdNmDisplay,
    custCdNmDisplay,
    tstCdNmDisplay,

    // 자동완성 핸들러
    directAcctCdNmAutoCompleteHandleChange,
    custCdNmAutoCompleteHandleChange,
    tstCdNmAutoCompleteHandleChange,

    // 선택된 행 상세
    selectedDetail,

    // 검사부서 옵션
    tstDeptOptions,

    // 워크코드 옵션
    wrklstOptions,
    handleWrklstCdsChange,

    // 상태 변경 함수
    setActiveTab,
    setUploadFiles,
    setIsRprs,

    // form
    formik,
    searchForm,
    topBtns,

    // API 함수
    handleSearch,
    handlePrint,
    handleExcelDownload,

    // 그리드 강제 새로고침 (리샘플 의뢰 팝업 등 외부 액션 후)
    refreshList: () => setRefreshKey(prev => prev + 1),
  }
}
