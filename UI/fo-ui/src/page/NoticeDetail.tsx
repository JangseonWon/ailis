import {
  FormField,
  FormFileList,
  PageContent,
  PageFooter,
  PageHeader,
  PageTitle,
} from '@/components'
import type { AttachedFileItem, NoticeSummary, Notice } from '@/core/dto/notice.dto'
import noticeService from '@/core/services/notice.service'
import NoticeImage from '@/components/notice/NoticeImage'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import { Button } from 'primereact/button'
import { useEffect, useRef, useState } from 'react'
import { useLocation, useNavigate, useSearchParams } from 'react-router-dom'
import { useTranslation } from 'react-i18next'

export default function NoticeDetail() {
  const { t } = useTranslation('page/NoticeDetail')
  const navigate = useNavigate()
  const location = useLocation()
  const [searchParams] = useSearchParams()
  // 팝업 등에서 새 탭으로 열 때는 라우터 state가 없으므로 쿼리스트링(notiId)도 함께 지원한다.
  const notiId: number | undefined =
    location.state?.notiId ?? (searchParams.get('notiId') ? Number(searchParams.get('notiId')) : undefined)

  const { getSystemCodeName } = useSystemCode(['NT'])

  const resolveDownloadFileName = (file?: AttachedFileItem) => {
    if (!file) return undefined
    if (!file.fileExtension) return file.orgFileName
    const suffix = `.${file.fileExtension}`
    return file.orgFileName.toLowerCase().endsWith(suffix.toLowerCase())
      ? file.orgFileName
      : `${file.orgFileName}${suffix}`
  }

  const [notice, setNotice] = useState<Notice | null>(null)
  const [prev, setPrev] = useState<NoticeSummary | null>(null)
  const [next, setNext] = useState<NoticeSummary | null>(null)
  const [attachments, setAttachments] = useState<AttachedFileItem[]>([])
  // StrictMode의 마운트 시 이펙트 이중 실행 때문에 조회수(read_cnt)가 두 번 오르는 것을 막기 위한 가드.
  // 이미 요청을 보낸 notiId면 재실행하지 않고, 실제로 다른 글로 이동했을 때만 다시 불러온다.
  const loadedNotiIdRef = useRef<number | null>(null)

  useEffect(() => {
    if (!notiId) return
    if (loadedNotiIdRef.current === notiId) return
    loadedNotiIdRef.current = notiId

    const load = async () => {
      try {
        const [noticeRes, prevRes, nextRes] = await Promise.all([
          noticeService.getNotice(notiId),
          noticeService.getPrevNotice(notiId),
          noticeService.getNextNotice(notiId),
        ])
        setNotice(noticeRes.data)
        setPrev(prevRes.data)
        setNext(nextRes.data)

        if (noticeRes.data.notiAtchFileGrupId) {
          const attachRes = await noticeService.getAttachmentsByGroupId(noticeRes.data.notiAtchFileGrupId)
          setAttachments(attachRes.data)
        }
      } catch (e) {
        console.error(e)
      }
    }

    load()
  }, [notiId])

  const handleDownload = async (attachedFileId: string) => {
    try {
      const res = await noticeService.downloadAttachment(attachedFileId)
      const file = attachments.find((a) => a.attachedFileId === attachedFileId)
      const url = URL.createObjectURL(res.data)
      const a = document.createElement('a')
      a.href = url
      a.download = resolveDownloadFileName(file) ?? attachedFileId
      a.click()
      URL.revokeObjectURL(url)
    } catch (e) {
      console.error(e)
    }
  }

  const handleNavigate = (targetNotiId: number) => {
    navigate('/NoticeDetail', { state: { notiId: targetNotiId } })
  }

  const formattedDate = notice?.createDtime?.substring(0, 10).replace(/-/g, '.')

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
      </PageHeader>
      <PageContent className='!max-w-[1480px] space-y-2.5'>
        <div className='rounded-lg border-gray-130 bg-white'>
          {/* 공지사항 상단 */}
          <div className='border-b border-gray-110 px-[30px] py-5'>
            <div className='flex items-center justify-between'>
              <div className='flex items-center gap-4'>
                <span className='text-lg font-normal text-blue-70'>
                  {notice ? getSystemCodeName('NT', notice.notiTypeCd) || notice.notiTypeCd : ''}
                </span>
                <h4 className='text-lg text-gray-10'>{notice?.notiTitle ?? ''}</h4>
              </div>
              <div className='flex items-center gap-4 font-normal text-gray-60'>
                <span>{formattedDate}</span>
                {notice?.deptNm && (
                  <>
                    <span className='h-4 w-[2px] bg-gray-110' />
                    <span>{notice.deptNm}</span>
                  </>
                )}
              </div>
            </div>
          </div>
          {/* 공지사항 내용 */}
          <div className='min-h-[400px] p-[30px]'>
            {notice?.rprsImgFileGrupId && (
              <NoticeImage
                className='mb-5 max-h-[400px] w-full rounded-md object-contain'
                groupId={notice.rprsImgFileGrupId}
              />
            )}
            <div
              className='whitespace-pre-wrap font-normal text-black'
              // eslint-disable-next-line react/no-danger
              dangerouslySetInnerHTML={{ __html: notice?.notiCont ?? '' }}
            />
          </div>
          {/* 공지사항 하단 */}
          {attachments.length > 0 && (
            <div className='border-t border-gray-110 px-[30px] py-5'>
              <FormField label={t('form.attachment')} className='gap-y-2.5' styleType='default' type='col'>
                <FormFileList
                  fileItems={attachments.map((a) => ({ name: a.orgFileName, key: a.attachedFileId }))}
                  onDownload={handleDownload}
                />
              </FormField>
            </div>
          )}
        </div>
        {/* 이전글 다음글 */}
        <div className='rounded-lg border-gray-130 bg-white'>
          <button
            disabled={!prev}
            className='group flex w-full items-center border-b border-gray-110 px-[30px] py-5 text-gray-20 disabled:text-gray-100'
            onClick={() => prev && handleNavigate(prev.notiId)}
          >
            <span>{t('prev')}</span>
            <span className='ml-[2px] flex h-[22px] w-[22px] items-center justify-center'>
              <i className='pi pi-chevron-up text-sm' />
            </span>
            <span className='ml-5 text-lg font-normal text-gray-10 group-disabled:text-gray-70'>
              {prev ? prev.notiTitle : t('noPrev')}
            </span>
          </button>
          <button
            disabled={!next}
            className='group flex w-full items-center px-[30px] py-5 text-gray-20 disabled:text-gray-100'
            onClick={() => next && handleNavigate(next.notiId)}
          >
            <span>{t('next')}</span>
            <span className='ml-[2px] flex h-[22px] w-[22px] items-center justify-center'>
              <i className='pi pi-chevron-down text-sm' />
            </span>
            <span className='ml-5 text-lg font-normal text-gray-10 group-disabled:text-gray-70'>
              {next ? next.notiTitle : t('noNext')}
            </span>
          </button>
        </div>
      </PageContent>
      <PageFooter>
        <Button severity='danger' size='large' onClick={() => navigate('/Notice')}>
          {t('btn.list')}
        </Button>
      </PageFooter>
    </>
  )
}
