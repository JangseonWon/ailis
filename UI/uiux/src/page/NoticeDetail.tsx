import {
  FormField,
  FormFileList,
  PageContent,
  PageFooter,
  PageHeader,
  PageTitle,
} from '@/components'
import { Button } from 'primereact/button'
import { useNavigate } from 'react-router-dom'

export default function NoticeDetail() {
  const navigate = useNavigate()

  return (
    <>
      <PageHeader>
        <PageTitle>공지사항 상세</PageTitle>
      </PageHeader>
      <PageContent className='!max-w-[1480px] space-y-2.5'>
        <div className='rounded-lg border-gray-130 bg-white'>
          {/* 공지사항상단 */}
          <div className='border-b border-gray-110 px-[30px] py-5'>
            <div className='flex items-center justify-between'>
              <div className='flex items-center gap-4'>
                <span className='text-lg font-normal text-blue-70'>공문.정보지</span>
                <h4 className='text-lg text-gray-10'>
                  [안내문] 아이캔서치 외 5건 변경에 따른 안내
                </h4>
              </div>
              <div className='flex items-center gap-4 font-normal text-gray-60'>
                <span>2025.11.09</span>
                <span className='h-4 w-[2px] bg-gray-110' />
                <span>마케팅팀</span>
              </div>
            </div>
          </div>
          {/* 공지사항내용 */}
          <div className='min-h-[400px] p-[30px]'>
            <div className='font-normal text-black'>공지사항 내용 노출</div>
          </div>
          {/* 공지사항하단 */}
          <div className='border-t border-gray-110 px-[30px] py-5'>
            <FormField label='첨부파일' className='gap-y-2.5' styleType='default' type='col'>
              <FormFileList
                fileItems={[
                  { name: '[별첨] 텔로리스크 샘플.pdf', key: '1' },
                  { name: '[안내문] 텔로리스크 안내문.pdf', key: '2' },
                ]}
              />
            </FormField>
          </div>
        </div>
        {/* 이전글 다음글 */}
        <div className='rounded-lg border-gray-130 bg-white'>
          <button
            disabled
            className='group flex w-full items-center border-b border-gray-110 px-[30px] py-5 text-gray-20 disabled:text-gray-100'
          >
            <span>이전글</span>
            <span className='ml-[2px] flex h-[22px] w-[22px] items-center justify-center'>
              <i className='pi pi-chevron-up text-sm' />
            </span>
            <span className='ml-5 text-lg font-normal text-gray-10 group-disabled:text-gray-70'>
              이전글이 없습니다.
            </span>
          </button>
          <button className='group flex w-full items-center px-[30px] py-5 text-gray-20 disabled:text-gray-100'>
            <span>다음글</span>
            <span className='ml-[2px] flex h-[22px] w-[22px] items-center justify-center'>
              <i className='pi pi-chevron-down text-sm' />
            </span>
            <span className='ml-5 text-lg font-normal text-gray-10 group-disabled:text-gray-70'>
              신규검사 및 검사정보 변경 안내
            </span>
          </button>
        </div>
      </PageContent>
      <PageFooter>
        <Button severity='danger' size='large' onClick={() => navigate('/Notice')}>
          목록
        </Button>
      </PageFooter>
    </>
  )
}
