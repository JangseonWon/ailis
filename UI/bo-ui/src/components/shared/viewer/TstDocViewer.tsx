import tstDocumentService from '@/core/services/tst/tstDocument.service'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { Button } from 'primereact/button'
import { Sidebar } from 'primereact/sidebar'
import React, { useCallback, useEffect, useRef, useState } from 'react'

/**
 * 의뢰서/동의서 이미지 뷰어 (우측 플로팅 패널).
 *
 * 왜 이미지 뷰어인가
 *   LIMS S3 에 올라오는 원본은 확장자가 PDF 이지만 내용은 A4 300dpi 스캔 이미지 1장이다.
 *   서버가 PDF 안의 이미지를 그대로 추출해 내려주므로 여기서는 일반 이미지로 다룬다.
 *   PDF 렌더링 라이브러리가 필요 없고, 파일 하나가 곧 한 장이라 페이지 이동도 필요 없다.
 *
 * 왜 목록을 받아 좌측 탭으로 보여주는가
 *   한 의뢰에 문서가 여러 장이고(의뢰서_1, 의뢰서_2, 통합문서...) 종류도 늘어난다.
 *   목록 화면에서 종류별로 컬럼·버튼을 늘리는 대신, 뷰어 하나가 의뢰의 모든
 *   문서를 받아 좌측 탭으로 전환하게 한다. 종류가 늘어도 화면 수정이 없다.
 *
 * 왜 비모달인가
 *   문서를 보면서 뒤쪽 의뢰 정보를 계속 확인·조작해야 한다.
 *   목록의 다른 행을 클릭하면 패널이 닫히지 않고 내용만 교체된다.
 *
 * 스캔본은 화질이 좋지 않아 확대가 필수다. CSS transform 으로 확대/이동을 처리한다.
 * 배율이 커도 리렌더가 아니라 GPU 합성으로 처리되어 부드럽다.
 */

const MIN_SCALE = 0.25
const MAX_SCALE = 4
const SCALE_STEP = 0.25
/** 휠 1노치당 배율. 버튼 클릭보다 미세하게 움직이도록 작게 잡았다. */
const WHEEL_SCALE_STEP = 0.12

type TstDocViewerItem = {
  tstDocId: string
  /** 헤더와 다운로드 파일명에 쓰는 이름 (예: 원본 파일명) */
  title: string
  /** 좌측 탭에 표시할 짧은 이름 (예: `의뢰서`, `통합문서`). 없으면 title 을 쓴다. */
  label?: string
}

type TstDocViewerProps = {
  /** 볼 문서 목록. 비어 있으면 패널이 닫힌다. */
  docs: TstDocViewerItem[]
  /** 처음 열 문서의 위치 */
  initialIndex?: number
  onClose: () => void
}

const clampScale = (value: number) =>
  Math.min(MAX_SCALE, Math.max(MIN_SCALE, value))

function TstDocViewer({ docs, initialIndex = 0, onClose }: TstDocViewerProps) {
  const [index, setIndex] = useState(initialIndex)
  const [blobUrl, setBlobUrl] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [scale, setScale] = useState(1)
  const [offset, setOffset] = useState({ x: 0, y: 0 })
  const [isDragging, setIsDragging] = useState(false)
  const [isDownloading, setIsDownloading] = useState(false)
  const [isDownloadingAll, setIsDownloadingAll] = useState(false)
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const blobUrlRef = useRef<string | null>(null)
  const stageRef = useRef<HTMLDivElement>(null)
  // 드래그 시작 시점의 마우스 좌표와 그때의 offset 을 함께 저장한다.
  // offset 만 보고 계산하면 렌더 사이에 값이 밀려 이미지가 튄다.
  const dragOriginRef = useRef({ mouseX: 0, mouseY: 0, offsetX: 0, offsetY: 0 })

  const isOpen = docs.length > 0
  // index 가 목록 밖을 가리키지 않게 방어한다.
  // 목록이 줄어든 상태로 교체되면(다른 행 클릭) 범위를 벗어날 수 있다.
  const safeIndex = Math.min(Math.max(index, 0), Math.max(docs.length - 1, 0))
  const currentDoc = docs[safeIndex]

  const releaseBlobUrl = useCallback(() => {
    if (blobUrlRef.current) {
      URL.revokeObjectURL(blobUrlRef.current)
      blobUrlRef.current = null
    }
  }, [])

  const resetTransform = useCallback(() => {
    setScale(1)
    setOffset({ x: 0, y: 0 })
  }, [])

  // 목록이 교체되면 시작 위치로 돌아간다.
  // docs 배열의 첫 아이디를 키로 삼아 "같은 목록 재렌더"와 "다른 목록 교체"를 구분한다.
  const docsKey = docs.map(doc => doc.tstDocId).join(',')
  useEffect(() => {
    setIndex(initialIndex)
  }, [docsKey, initialIndex])

  // 현재 문서의 이미지를 받아온다.
  useEffect(() => {
    if (!currentDoc) {
      releaseBlobUrl()
      setBlobUrl(null)
      setErrorMessage(null)
      return
    }

    let isMounted = true
    resetTransform()
    setErrorMessage(null)
    setLoading(true)

    tstDocumentService
      .getTstDocumentImage(currentDoc.tstDocId)
      .then(response => {
        if (!isMounted) return
        releaseBlobUrl()
        const url = URL.createObjectURL(response.data)
        blobUrlRef.current = url
        setBlobUrl(url)
      })
      .catch(() => {
        if (!isMounted) return
        releaseBlobUrl()
        setBlobUrl(null)
        // 원인은 두 가지다.
        //   [1] LIMS 가 S3 원본을 지웠는데 매핑 해제 통보가 유실됨 -> 원본 없음
        //   [2] 스캔 이미지가 아닌 PDF 라 이미지 추출 실패 (DOC401)
        // 어느 쪽이든 사용자가 할 수 있는 행동은 원본 다운로드이므로 함께 안내한다.
        setErrorMessage(
          '이미지를 표시할 수 없습니다. 원본 파일을 내려받아 확인해 주세요.'
        )
      })
      .finally(() => {
        if (isMounted) setLoading(false)
      })

    return () => {
      isMounted = false
    }
  }, [currentDoc?.tstDocId, releaseBlobUrl, resetTransform])

  // 언마운트 시 Blob URL 정리
  useEffect(() => releaseBlobUrl, [releaseBlobUrl])

  // 휠 확대/축소.
  // React 의 onWheel 은 passive 로 붙어 preventDefault 가 통하지 않는 경우가 있어
  // 직접 non-passive 리스너를 등록한다. 안 그러면 확대하는 동안 페이지가 함께 스크롤된다.
  useEffect(() => {
    const stage = stageRef.current
    if (!stage || !blobUrl) return

    const handleWheel = (event: WheelEvent) => {
      event.preventDefault()
      const direction = event.deltaY > 0 ? -1 : 1
      setScale(prev => clampScale(prev + direction * WHEEL_SCALE_STEP))
    }

    stage.addEventListener('wheel', handleWheel, { passive: false })
    return () => stage.removeEventListener('wheel', handleWheel)
  }, [blobUrl])

  const handleZoomIn = useCallback(
    () => setScale(prev => clampScale(prev + SCALE_STEP)),
    []
  )

  const handleZoomOut = useCallback(
    () => setScale(prev => clampScale(prev - SCALE_STEP)),
    []
  )

  const handleMouseDown = useCallback(
    (event: React.MouseEvent<HTMLDivElement>) => {
      // 좌클릭만 드래그로 취급한다.
      if (!blobUrl || event.button !== 0) return
      setIsDragging(true)
      dragOriginRef.current = {
        mouseX: event.clientX,
        mouseY: event.clientY,
        offsetX: offset.x,
        offsetY: offset.y,
      }
    },
    [blobUrl, offset.x, offset.y]
  )

  const handleMouseMove = useCallback(
    (event: React.MouseEvent<HTMLDivElement>) => {
      if (!isDragging) return
      const origin = dragOriginRef.current
      setOffset({
        x: origin.offsetX + (event.clientX - origin.mouseX),
        y: origin.offsetY + (event.clientY - origin.mouseY),
      })
    },
    [isDragging]
  )

  const stopDragging = useCallback(() => setIsDragging(false), [])

  const handleDownloadOriginal = useCallback(async () => {
    if (!currentDoc) return
    setIsDownloading(true)
    try {
      const response = await tstDocumentService.downloadTstDocument(
        currentDoc.tstDocId
      )
      const url = URL.createObjectURL(response.data)
      const anchor = document.createElement('a')
      anchor.href = url
      anchor.download = currentDoc.title
      document.body.appendChild(anchor)
      anchor.click()
      document.body.removeChild(anchor)
      // 브라우저가 다운로드를 시작할 시간을 준 뒤 해제한다.
      setTimeout(() => URL.revokeObjectURL(url), 100)
    } catch {
      openAlert('오류', '원본 파일을 내려받지 못했습니다.')
    } finally {
      setIsDownloading(false)
    }
  }, [currentDoc])

  /**
   * 목록의 모든 문서 원본을 내려받는다.
   *
   * 한 건씩 순차로 받는 이유는 동시에 여러 blob 다운로드를 시작하면
   * 브라우저 팝업 차단이 일부를 삼키는 경우가 있기 때문이다.
   */
  const handleDownloadAll = useCallback(async () => {
    if (!docs.length) return
    setIsDownloadingAll(true)
    try {
      for (const doc of docs) {
        // eslint-disable-next-line no-await-in-loop
        const response = await tstDocumentService.downloadTstDocument(
          doc.tstDocId
        )
        const url = URL.createObjectURL(response.data)
        const anchor = document.createElement('a')
        anchor.href = url
        anchor.download = doc.title
        document.body.appendChild(anchor)
        anchor.click()
        document.body.removeChild(anchor)
        setTimeout(() => URL.revokeObjectURL(url), 100)
      }
    } catch {
      openAlert('오류', '전체 다운로드 중 일부 파일을 내려받지 못했습니다.')
    } finally {
      setIsDownloadingAll(false)
    }
  }, [docs])

  // 폭은 화면 절반으로 잡는다.
  // 스캔본이라 글씨가 작아 1/3 폭에서는 배율을 올리지 않으면 읽기 어려웠다.
  // 비모달이라 뒤쪽 목록을 계속 조작할 수 있어야 해서 전체 폭은 쓰지 않는다.
  // min-width 는 좁은 노트북에서 툴바 버튼이 줄바꿈되지 않는 최소 폭이다.
  //
  // 반드시 inline style 로 준다. 이 프로젝트의 PrimeReact Tailwind passthrough 가
  // 사이드바 루트에 w-80(320px)을 넣는데, className 의 w-[..vw] 유틸리티는 같은
  // 특이도라 Tailwind CSS 생성 순서에 따라 밀린다(실제로 밀려서 min-w 만 적용됐었다).
  return (
    <Sidebar
      style={{ width: '50vw', minWidth: '640px' }}
      dismissable={false}
      modal={false}
      position='right'
      showCloseIcon={false}
      visible={isOpen}
      onHide={onClose}
    >
      <div className='flex h-full flex-col'>
        {/*
          상단 한 줄에 조작 전부를 모은다: 확대/축소 · 파일명 · 다운로드 · 닫기.
          별도 헤더 행을 두지 않아 세로 공간을 이미지에 더 준다.
          버튼들이 문서 위에 있으면 스캔본 상단 내용을 가리므로 이미지 밖이어야 한다.
        */}
        <div className='flex shrink-0 items-center gap-2 border-b border-gray-200 pb-2'>
          <Button
            aria-label='축소'
            disabled={!blobUrl || scale <= MIN_SCALE}
            icon='pi pi-search-minus'
            outlined
            severity='secondary'
            size='small'
            onClick={handleZoomOut}
          />
          <span className='w-14 shrink-0 text-center text-sm tabular-nums text-gray-600'>
            {Math.round(scale * 100)}%
          </span>
          <Button
            aria-label='확대'
            disabled={!blobUrl || scale >= MAX_SCALE}
            icon='pi pi-search-plus'
            outlined
            severity='secondary'
            size='small'
            onClick={handleZoomIn}
          />
          <Button
            aria-label='원래대로'
            disabled={!blobUrl}
            icon='pi pi-refresh'
            outlined
            severity='secondary'
            size='small'
            onClick={resetTransform}
          />

          {/* min-w-0 이 없으면 truncate 가 동작하지 않고 파일명이 버튼들을 밀어낸다. */}
          <span
            className='min-w-0 flex-1 truncate px-2 text-center text-base font-bold text-gray-800'
            title={currentDoc?.title}
          >
            {currentDoc?.title ?? '제출서류'}
          </span>

          <Button
            disabled={!currentDoc}
            icon='pi pi-download'
            label='현재 문서'
            loading={isDownloading}
            // outlined info(회색 배경 위 회색 글자)는 대비가 약해 묻힌다.
            // 검색 화면들의 조회 버튼과 같은 채움형(secondary)으로 통일한다.
            severity='secondary'
            size='small'
            onClick={handleDownloadOriginal}
          />
          {docs.length > 1 && (
            <Button
              icon='pi pi-download'
              label='전체'
              loading={isDownloadingAll}
              severity='secondary'
              size='small'
              onClick={handleDownloadAll}
            />
          )}
          <Button
            aria-label='닫기'
            className='shrink-0'
            severity='secondary'
            size='small'
            text
            onClick={onClose}
          >
            <IconClose size={20} />
          </Button>
        </div>

        {/*
          본문: 좌측 문서 탭 + 우측 뷰.
          min-h-0 이 없으면 flex 자식이 내용만큼 늘어나 스테이지가 패널 밖으로 넘친다.
        */}
        <div className='flex min-h-0 flex-1 gap-2 pt-2'>
          {/*
            문서 탭. 이전/다음 버튼 대신 목록 전체를 보여준다.
            같은 종류가 여러 장이면 같은 이름이 반복될 수 있어(의뢰서, 의뢰서)
            title 툴팁으로 원본 파일명을 구분하게 한다.
          */}
          <div className='flex w-36 shrink-0 flex-col gap-1 overflow-y-auto'>
            {docs.map((doc, i) => (
              <button
                key={doc.tstDocId}
                className={`truncate rounded border px-2 py-2 text-left text-sm transition-colors ${
                  i === safeIndex
                    ? 'border-blue-500 bg-blue-50 font-bold text-blue-700'
                    : 'border-gray-200 bg-white text-gray-700 hover:bg-gray-50'
                }`}
                title={doc.title}
                type='button'
                onClick={() => setIndex(i)}
              >
                {doc.label ?? doc.title}
              </button>
            ))}
          </div>

          {/* 우측: 이미지 스테이지 */}
          <div className='flex min-w-0 flex-1 flex-col'>
            {/*
              이미지 스테이지.
              overflow-hidden + transform 조합으로 잘라 보여주고 드래그로 위치를 옮긴다.
              스크롤바를 쓰지 않는 이유는 배율이 클 때 스크롤 조작이 번거롭기 때문이다.
            */}
            <div
              className={`relative flex-1 overflow-hidden rounded border border-gray-200 bg-gray-100 ${
                isDragging ? 'cursor-grabbing' : blobUrl ? 'cursor-grab' : ''
              }`}
              ref={stageRef}
              onDoubleClick={resetTransform}
              onMouseDown={handleMouseDown}
              onMouseLeave={stopDragging}
              onMouseMove={handleMouseMove}
              onMouseUp={stopDragging}
            >
              {loading && (
                <div className='absolute inset-0 flex items-center justify-center'>
                  <i className='pi pi-spin pi-spinner text-3xl text-blue-500' />
                </div>
              )}

              {!loading && errorMessage && (
                <div className='absolute inset-0 flex flex-col items-center justify-center gap-3 px-6 text-center'>
                  <i className='pi pi-exclamation-triangle text-3xl text-amber-500' />
                  <p className='text-sm leading-relaxed text-gray-600'>
                    {errorMessage}
                  </p>
                </div>
              )}

              {!loading && !errorMessage && blobUrl && (
                <img
                  alt={currentDoc?.title ?? '제출서류'}
                  className='absolute left-1/2 top-1/2 select-none'
                  draggable={false}
                  src={blobUrl}
                  style={{
                    transform: `translate(-50%, -50%) translate(${offset.x}px, ${offset.y}px) scale(${scale})`,
                    transformOrigin: 'center center',
                    // 배율 100% = 페이지 맞춤. 한 페이지가 스테이지 안에 통째로 들어온다.
                    // 이전의 폭 맞춤(width:100%)은 패널이 넓어지자 A4 세로 비율이
                    // 스테이지 높이를 넘어 상하단이 잘렸다. max-w/max-h 를 함께 주면
                    // 브라우저가 비율을 유지한 채 둘 다 만족하는 크기(contain)로 줄인다.
                    maxWidth: '100%',
                    maxHeight: '100%',
                  }}
                />
              )}
            </div>

            <p className='shrink-0 pt-2 text-xs text-gray-500'>
              마우스 휠 또는 +/- 로 확대, 드래그로 이동, 더블클릭으로 원래대로
            </p>
          </div>
        </div>
      </div>
    </Sidebar>
  )
}

export type { TstDocViewerItem }
export default TstDocViewer
