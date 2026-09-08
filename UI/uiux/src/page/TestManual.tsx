import imgSample from '@/assets/images/img_sample.png'
import imgNodata from '@/assets/images/img_nodata.png'
import { Button } from 'primereact/button'
import { useEffect, useState } from 'react'
import { SelectButton } from 'primereact/selectbutton'
import { classNames } from 'primereact/utils'
import { Paginator, type PaginatorPageChangeEvent } from 'primereact/paginator'
import {
  ContentTitle,
  FormField,
  FormFileList,
  FormInput,
  FormSelect,
  FormText,
  PageContent,
  PageHeader,
  PageSearch,
  PageTitle,
  SearchBtns,
} from '@/components'

export default function TestManual() {
  // 검사유전자 더보기
  const [isMore, setIsMore] = useState(false)

  const options: string[] = [
    '전체',
    'A',
    'B',
    'C',
    'D',
    'E',
    'F',
    'G',
    'H',
    'I',
    'J',
    'K',
    'L',
    'M',
    'N',
    'O',
    'P',
    'Q',
    'R',
    'S',
    'T',
    'U',
    'V',
    'W',
    'X',
    'Y',
    'Z',
  ]
  const [value, setValue] = useState<string>(options[0])

  // 더미 리스트 데이터
  const tempList = [
    {
      id: '1',
      title: '가던트조직생검(Tissue Next)',
      testCode: 'A028',
      insuranceCode: '-',
    },
    {
      id: '2',
      title: '가던트조직생검(Tissue Next)',
      testCode: 'A028',
      insuranceCode: '-',
    },
    {
      id: '3',
      title: '가던트조직생검(Tissue Next)',
      testCode: 'A028',
      insuranceCode: '-',
    },
    {
      id: '4',
      title: 'Myelodysplastic Syndromes(MDS) / Myeloproliferative Neoplasm(MPN) Panel',
      testCode: 'A028',
      insuranceCode: '-',
    },
    {
      id: '5',
      title:
        '최대 크기 벗어나면 말줄임 처리 최대 크기 벗어나면 말줄임 처리 최대 크기 벗어나면 말줄임 처리',
      testCode: 'A028',
      insuranceCode: '-',
    },
    {
      id: '6',
      title: '가던트조직생검(Tissue Next)',
      testCode: 'A028',
      insuranceCode: '-',
    },
    {
      id: '7',
      title: '가던트조직생검(Tissue Next)',
      testCode: 'A028',
      insuranceCode: '-',
    },
    {
      id: '8',
      title: '가던트조직생검(Tissue Next)',
      testCode: 'A028',
      insuranceCode: '-',
    },
  ]

  const tempList2 = [
    {
      id: '1',
      title: 'BRCA1 gene mutation',
      testCode: 'A028',
      insuranceCode: '-',
    },
    {
      id: '2',
      title: 'BRCA1 gene mutation',
      testCode: 'A028',
      insuranceCode: '-',
    },
    {
      id: '3',
      title: 'BRCA1 gene mutation',
      testCode: 'A028',
      insuranceCode: '-',
    },
  ]

  // 선택된 리스트
  const [selectListItem, setSelectListItem] = useState<string | null>(null)

  // 페이지 네이션
  const [first, setFirst] = useState<number>(0)
  const [rows, setRows] = useState<number>(10)
  const onPageChange = (event: PaginatorPageChangeEvent) => {
    setFirst(event.first)
    setRows(event.rows)
  }

  // 탭 리스트
  const tabList = ['검사코드', '유전자']
  // 선택된 탭
  const [selectTab, setSelectTab] = useState('검사코드')

  // 탭 이동시 리스트 선택 초기화
  useEffect(() => {
    setSelectListItem(null)
  }, [selectTab])

  return (
    <>
      <PageHeader>
        <PageTitle>검사편람조회</PageTitle>
        <div className='space-y-2.5'>
          {/* 탭 */}
          <div className='flex justify-center gap-2.5 border-b border-gray-60'>
            {tabList.map((item) => {
              return (
                <button
                  className={classNames(
                    'relative -mb-[1px] h-[40px] w-[300px] rounded-t border-b-0 border-t',
                    selectTab === item
                      ? 'border border-gray-60 bg-white'
                      : 'border-gray-140 bg-gray-140 text-gray-90 after:absolute after:bottom-0 after:left-0 after:h-[1px] after:w-full after:bg-gray-60',
                  )}
                  key={item}
                  onClick={() => setSelectTab(item)}
                >
                  <span>{item}</span>
                </button>
              )
            })}
          </div>
          {/* 조회 영역 */}
          <PageSearch>
            <div className='flex gap-6'>
              {selectTab === '검사코드' && (
                <>
                  <FormField label='분류' className='gap-x-2'>
                    <FormSelect className='min-w-[200px]' />
                    <FormSelect className='min-w-[400px]' />
                  </FormField>
                  <FormField label='검색어' className='gap-x-2'>
                    <FormInput placeholder='검색어를 입력해 주세요' className='w-[400px]' />
                  </FormField>
                </>
              )}
              {selectTab === '유전자' && (
                <FormField label='검색어' className='gap-x-2'>
                  <FormInput placeholder='검색어를 입력해 주세요' className='w-[400px]' />
                </FormField>
              )}
              {/* 조회 */}
              <SearchBtns />
            </div>
          </PageSearch>
        </div>
      </PageHeader>

      <PageContent className='flex gap-x-6'>
        {/* 리스트 영역 */}
        <div className='sticky top-[90px] h-fit w-[500px] rounded-lg border-gray-130 bg-white desktop:w-[700px]'>
          {selectTab === '검사코드' && (
            <div className='space-y-2 px-10 py-5'>
              <ul className='space-y-2'>
                {tempList.map((item) => (
                  <li className='border-b border-gray-130 pb-2' key={item.id}>
                    <button
                      onClick={() => setSelectListItem(item.id)}
                      className={classNames(
                        'w-full rounded-lg border p-5 text-left',
                        selectListItem === item.id
                          ? 'border-blue-70 bg-blue-150'
                          : 'border-white hover:border-gray-150 hover:bg-gray-150',
                      )}
                    >
                      <h3 className='truncate text-gray-20'>{item.title}</h3>
                      <p className='mt-1 flex gap-x-[30px] text-sm font-normal text-gray-60'>
                        <span>검사코드 : {item.testCode}</span>
                        <span>보험코드 : {item.insuranceCode}</span>
                      </p>
                    </button>
                  </li>
                ))}
              </ul>
              <Paginator first={first} rows={rows} totalRecords={120} onPageChange={onPageChange} />
            </div>
          )}
          {selectTab === '유전자' && (
            <div>
              <div className='border-b border-gray-110 px-[30px] py-6'>
                <span className='text-lg font-normal text-gray-10'>
                  유전자명 : <b className='text-xl font-semibold'>BRCA1P1</b>
                </span>
              </div>
              <div className='space-y-5 px-[30px] py-5'>
                <div className='space-y-[14px] rounded-lg bg-gray-150 px-[30px] py-[17px]'>
                  <FormField type='col' styleType='accent' label='Alias'>
                    <FormText>PsiBRCA1, pseudo-BRCA1, LBRCA1</FormText>
                  </FormField>
                  <FormField type='col' styleType='accent' label='연관질환'>
                    <FormText>-</FormText>
                  </FormField>
                </div>
                <div className='space-y-2.5'>
                  <ContentTitle>연관검사</ContentTitle>
                  <ul className='space-y-2 px-2.5'>
                    {tempList2.map((item) => (
                      <li className='border-b border-gray-130 pb-2' key={item.id}>
                        <button
                          onClick={() => setSelectListItem(item.id)}
                          className={classNames(
                            'w-full rounded-lg border p-5 text-left',
                            selectListItem === item.id
                              ? 'border-blue-70 bg-blue-150'
                              : 'border-white hover:border-gray-150 hover:bg-gray-150',
                          )}
                        >
                          <h3 className='truncate text-gray-20'>{item.title}</h3>
                          <p className='mt-1 flex gap-x-[30px] text-sm font-normal text-gray-60'>
                            <span>검사코드 : {item.testCode}</span>
                            <span>보험코드 : {item.insuranceCode}</span>
                          </p>
                        </button>
                      </li>
                    ))}
                  </ul>
                </div>
              </div>
            </div>
          )}
        </div>
        {/* 상세페이지 영역 */}
        {selectListItem ? (
          <div className='min-w-0 flex-1 rounded-lg border-gray-130 bg-white pb-5'>
            {/* 상단 */}
            <div className='flex items-center justify-between border-b border-gray-110 px-[30px] py-5'>
              <div>
                <h3 className='text-xl text-blue-10'>
                  <span className='mr-2 inline-block rounded-full bg-blue-150 px-4 py-1 text-sm leading-[22px] text-blue-50'>
                    검사코드 : A028
                  </span>
                  <span>
                    Myelodysplastic Syndromes(MDS) / Myeloproliferative Neoplasm(MPN) Panel
                  </span>
                </h3>
              </div>
              <div className='flex gap-2.5'>
                <Button icon='pi pi-print' severity='danger' />
                <Button icon='pi pi-download' severity='danger' />
              </div>
            </div>
            {/* 컨텐츠 */}
            <div className='space-y-5 border-b border-gray-110 px-[30px] py-5'>
              <div className='grid grid-cols-3 gap-x-2.5 gap-y-5 rounded-lg bg-gray-150 px-[30px] py-[14px]'>
                <FormField type='col' styleType='accent' label='검사방법'>
                  <FormText>NGS(next generation sequencing)</FormText>
                </FormField>
                <FormField type='col' styleType='accent' label='검사일'>
                  <FormText>월-금</FormText>
                </FormField>
                <FormField type='col' styleType='accent' label='소요일'>
                  <FormText>21</FormText>
                </FormField>
                <FormField type='col' styleType='accent' label='검사수가'>
                  <FormText>문의요망</FormText>
                </FormField>
                <FormField type='col' styleType='accent' label='보험코드'>
                  <FormText>-</FormText>
                </FormField>
                <FormField type='col' styleType='accent' label='분류번호'>
                  <FormText>-</FormText>
                </FormField>
              </div>
              <div className='grid grid-cols-3 gap-x-2.5 gap-y-6 px-[30px]'>
                <FormField type='col' styleType='default' label='검사수가'>
                  <FormText>문의요망</FormText>
                </FormField>
                <FormField type='col' styleType='default' label='채취량'>
                  <FormText>Unstained slide 5-10 um 두께 6장</FormText>
                </FormField>
                <div className='row-span-3 flex h-fit flex-col items-center space-y-2.5 rounded-lg border border-gray-110 py-[14px]'>
                  <img alt='sample' className='h-auto max-w-full' src={imgSample} />
                  <p className='font-normal text-gray-50'>Unstained slide</p>
                </div>
                <FormField type='col' styleType='default' label='검체보관'>
                  <FormText>실온 7일</FormText>
                </FormField>
                <FormField type='col' styleType='default' label='안정성'>
                  <FormText>실온(1일), 냉장(3일)</FormText>
                </FormField>
                <FormField type='col' className='col-span-2' styleType='default' label='주의사항'>
                  <FormText>
                    <p>
                      - 부적합 검사대상자: 혈액암 환자(Hematologic Malignancies), 1-2기의 암환자,
                      질병이 항암제 치료에 반응하거나 안정상태인 경우(Stable disease, SD)
                    </p>
                    <p>- Tumor Area 25 mm² 이상 의뢰 권장(최소 2 mm²이상 의뢰 가능)</p>
                    <p>- Tumor content 20% 이상 의뢰 권장(최소 5% 이상 의뢰 가능)</p>
                    <p>
                      - Tumor content 미충족시 추가 샘플을 요청하거나 취소될 수 있음(검사실 도착 후
                      2-3일 소요)
                    </p>
                  </FormText>
                </FormField>
                <FormField className='col-span-3' type='col' styleType='default' label='검체정보'>
                  <FormText>FFPE block 1개 이상 또는 unstatined slide 6장 H&E slide 1장</FormText>
                </FormField>
                <FormField className='col-span-3' type='col' styleType='default' label='임상적의의'>
                  <FormText>
                    가던트 조직생검 검사는 950개 유전자와 MSI, TMB Status를 Tissue biopsy로
                    검사합니다. 3-4기의 진행성, 전이성 고형암 환자에서 추천합니다. *병리소견서(영문)
                    필수
                  </FormText>
                </FormField>
                <FormField className='col-span-3' type='col' styleType='default' label='참고사항'>
                  <FormText>-</FormText>
                </FormField>
              </div>
            </div>
            {/* 검사유전자 */}
            <div className='border-b border-gray-110 px-[30px] py-5'>
              <div className='px-[30px]'>
                <FormField
                  className='space-y-2.5'
                  type='col'
                  styleType='default'
                  label='검사유전자'
                >
                  <SelectButton
                    value={value}
                    onChange={(e) => setValue(e.value)}
                    options={options}
                    allowEmpty={false}
                  />
                  <div className={classNames(!isMore && 'max-h-[80px] overflow-y-auto')}>
                    <p className='text-gary-50 text-sm font-normal'>
                      BRCA2, BRCC3, BRD2, BRD3, BRD4, BRIP1, BSG, BTG1, BTG2, BTK, BUB1B, C9orf78,
                      CALR, CAMTA1, CAPZB, CARD11, CASP8, CASR, CAV1, CBFA2T3, CBFB, CBL, CBLB,
                      CCAR1, CCDC32, CCN6, CCNA2, CCNB1, CCNB3, CCND1, CCND2, CCND3, CCNE1, CCNE2,
                      CCR4, BRCA2, BRCC3, BRD2, BRD3, BRD4, BRIP1, BSG, BTG1, BTG2, BTK, BUB1B,
                      C9orf78, CALR, CAMTA1, CAPZB, CARD11, CASP8, CASR, CAV1, CBFA2T3, CBFB, CBL,
                      CBLB, CCAR1, CCDC32, CCN6, CCNA2, CCNB1, CCNB3, CCND1, CCND2, CCND3, CCNE1,
                      CCNE2, CCR4, BRCA2, BRCC3, BRD2, BRD3, BRD4, BRIP1, BSG, BTG1, BTG2, BTK,
                      BUB1B, C9orf78, CALR, CAMTA1, CAPZB, CARD11, CASP8, CASR, CAV1, CBFA2T3, CBFB,
                      CBL, CBLB, CCAR1, CCDC32, CCN6, CCNA2, CCNB1, CCNB3, CCND1, CCND2, CCND3,
                      CCNE1, CCNE2, CCR4, BRCA2, BRCC3, BRD2, BRD3, BRD4, BRIP1, BSG, BTG1, BTG2,
                      BTK, BUB1B, C9orf78, CALR, CAMTA1, CAPZB, CARD11, CASP8, CASR, CAV1, CBFA2T3,
                      CBFB, CBL, CBLB, CCAR1, CCDC32, CCN6, CCNA2, CCNB1, CCNB3, CCND1, CCND2,
                      CCND3, CCNE1, CCNE2, CCR4,
                    </p>
                  </div>
                  <button
                    className='flex items-center gap-[2px]'
                    onClick={() => setIsMore(!isMore)}
                  >
                    <span className='text-sm text-gray-90'>{isMore ? '접기' : '더 보기'}</span>
                    <span className='flex h-[18px] w-[18px] items-center justify-center text-xs text-gray-50'>
                      {isMore ? (
                        <i className='pi pi-chevron-up' />
                      ) : (
                        <i className='pi pi-chevron-down' />
                      )}
                    </span>
                  </button>
                  <p className='text-xs text-red-10'>
                    * 유전자 항목이 많을 경우 기기 사양에 따라 더보기 열람이 지연될 수 있습니다.
                  </p>
                </FormField>
              </div>
            </div>
            {/* 필수서류 */}
            <div className='px-[30px] py-5'>
              <div className='space-y-2.5 px-[30px]'>
                <div className='cn-field-style-default cn-field-style flex items-center justify-between'>
                  <div className='cn-label-wrap'>
                    <span className='cn-label'>필수서류</span>
                  </div>
                  <button className='flex items-center gap-[2px] text-blue-50'>
                    <span>전체 다운로드</span>
                    <span className='flex h-[22px] w-[22px] items-center justify-center'>
                      <i className='pi pi-download' />
                    </span>
                  </button>
                </div>
                <FormFileList
                  fileItems={[
                    { name: 'Tissue Next 전용의뢰서', key: '1' },
                    { name: '분자유전학 검사의뢰서 G 일반', key: '2' },
                    { name: '유전자검사 동의서', key: '3' },
                  ]}
                />
              </div>
            </div>
          </div>
        ) : (
          <div className='flex min-h-[900px] min-w-0 flex-1 items-center justify-center rounded-lg border-gray-130 bg-white pb-5'>
            <div className='space-y-5'>
              <img alt='nodata' className='h-auto max-w-full' src={imgNodata} />
              <p className='text-xl font-normal text-gray-10'>검사명을 선택 해 주세요</p>
            </div>
          </div>
        )}
      </PageContent>
    </>
  )
}
