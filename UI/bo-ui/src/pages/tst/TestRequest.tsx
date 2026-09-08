// ID - RECP_REG
import { FormText } from '@/components'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormCheckboxGroups,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormTextarea,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
// 좁은 패널 다중 테이블 화면이라 빈 상태 메시지는 Thin(6rem)을 쓴다.
// 기본형(customEmptyMessage)은 min-h 44rem 이라 빈 테이블에서도 내용이
// 스크롤 영역(149~450px)을 넘어 데이터가 없는데 스크롤바가 생겼다.
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import TstDocViewer from '@components/shared/viewer/TstDocViewer'
import { useTestRequest } from '@hooks/tst/testRequest/useTestRequest'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { useEventListener } from 'primereact/hooks'
import { Splitter, SplitterPanel } from 'primereact/splitter'
import React, { useEffect, useState } from 'react'

function Page() {
  const {
    pageTitle,
    values,
    handleChange,
    submitForm,
    searchParam,
    handleReset,
    salesOfficeOptions,
    gdOptions,
    rqdvOptions,
    lgOptions,
    patientInfo,
    handlePatientInfoChange,
    patientInfoCustOptions,
    isLoadingCustomers,
    isLoadingBranches,
    isLoadingDepts,
    searchFormCustDisplay,
    handleOpenSearchFormCustomerSearchDlg,
    deptBusinessOptions,
    deptCdOptions,
    handleDeptBusinessChange,
    selectedTestRequest,
    setSelectedTestRequest,
    selectedServices,
    selectedItemsInServiceList,
    handleServiceListSelectionChange,
    handleServiceRowDoubleClick,
    SearchTopBtns,
    testRequestService,
    dtColumns,
    ServiceListColumn,
    tstColumns,
    addOnItems,
    AddOnItemsColumn,
    handleAddOnItemAdd,
    handleSaveAddOnItems,
    handleDeleteAddOnItems,
    selectedAddOnItems,
    setSelectedAddOnItems,
    fileColumns,
    patientListColumn,
    handlePatientSelectionChange,
    localCheckedPatients,
    handlePatientInfoInitialize,
    handleTstReqNoChange,
    tstReqNoParts,
    handleDeleteSelectedServices,
    isServiceItemSelectable,
    filteredTstServiceData,
    serviceSearchTerm,
    setServiceSearchTerm,
    handleConfirmRequest,
    handleOpenCustomerSearchDlg,
    // 의뢰지/동의서 (조회 전용 - 보관 주체가 LIMS(S3)로 이관됨)
    documents,
    viewerDocs,
    viewerIndex,
    openViewer,
    closeViewer,
    // 체크박스 관련
    keepFieldsOnNew,
    setKeepFieldsOnNew,
    deptUsers,
    // 수정 모드 여부
    isEditMode,
    // 바코드 범위
    barcodeRange,
  } = useTestRequest()

  // 키보드 이벤트
  const [bindKeyDown, unbindKeyDown] = useEventListener({
    type: 'keydown',
    listener: (e: KeyboardEvent) => {
      if (!e.ctrlKey) return

      switch (e.key.toLowerCase()) {
        case 'f':
          e.preventDefault()
          handlePatientInfoInitialize()
          break

        case 'g':
          e.preventDefault()
          handleConfirmRequest('a')()
          break

        case 'h':
          e.preventDefault()
          handleConfirmRequest('x')()
          break
      }
    },
  })
  // 키보드 이벤트 등록
  useEffect(() => {
    bindKeyDown()
    return () => unbindKeyDown()
  }, [bindKeyDown, unbindKeyDown])

  // 수진자목록(우측 검색 패널) 접기/펼치기.
  //
  // 기본값은 "열림". 처음에는 닫아 뒀는데 토글이 작아 패널이 숨겨진 줄
  // 모르겠다는 실사용 피드백이 있었다. 대신 마지막 상태를 localStorage 에
  // 기억해, 닫아 두는 사용자는 다음 진입에도 닫힌 채로 시작한다.
  //
  // 여닫기는 CSS 로만 처리한다(패널 !basis 덮어쓰기 + 내용 hidden).
  // 리마운트/언마운트 방식은 테이블이 깜빡이고 재조회되어 쓰지 않는다.
  const PATIENT_LIST_OPEN_KEY = 'testRequest.patientListOpen'
  const [isPatientListOpen, setIsPatientListOpen] = useState<boolean>(() => {
    try {
      return localStorage.getItem(PATIENT_LIST_OPEN_KEY) !== 'false'
    } catch {
      return true
    }
  })
  const togglePatientList = () =>
    setIsPatientListOpen(prev => {
      const next = !prev
      try {
        localStorage.setItem(PATIENT_LIST_OPEN_KEY, String(next))
      } catch {
        // 저장 실패(시크릿 모드 등)는 무시 - 세션 내 동작에는 지장 없다
      }
      return next
    })

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      {/*
        페이지를 뷰포트 높이에 고정해 페이지 스크롤을 없앤다.
        하단 확정 버튼이 스크롤 없이 항상 보이게 하기 위해서다.
        (스크롤이 있으면 하단 배치 버튼은 끝까지 내려야만 보인다)

        높이 계산: 100dvh - 74px(헤더 48 + 래퍼 상단여백 10 + 하단여백 16).
        zoom 0.92 로 렌더 높이가 0.92배 되므로 0.92 로 나눠 보정한다.
        넘치는 내용은 페이지가 아니라 각 패널/테이블 안에서 스크롤된다.
      */}
      <PageContent className='flex h-[calc((100dvh-74px)/0.92)] min-h-0 flex-col overflow-hidden !pb-3 !pt-4 [zoom:0.92]'>
        <TwPgContentInner className='flex min-h-0 flex-1 flex-col'>
          {/*
            접기/펼치기는 리마운트 없이 CSS 로만 처리한다.
            처음에는 key 리마운트로 size 를 다시 반영했는데, 그러면 모든
            테이블이 재마운트되어 목록이 깜빡이고 api 테이블은 재조회됐다.
            Splitter 의 인라인 flex-basis 는 !important 유틸리티로 덮어쓴다.
            (닫힘: 우측 패널 !basis 축소 + 가운데 패널 !grow 로 흡수)
          */}
          {/*
            닫힘 상태에서는 가운데-우측 사이 거터(크기 조절 바)를 숨긴다.
            우측 패널이 28px 고정이라 조절해 봐야 빈 흰 영역만 늘어난다.
            Splitter 자식 순서가 [패널,거터,패널,거터,패널]이라 4번째 자식이
            해당 거터다.
          */}
          <Splitter
            className={`min-h-0 flex-1 ${
              isPatientListOpen ? '' : '[&>div:nth-child(4)]:hidden'
            }`}
          >
            <SplitterPanel size={22}>
              <div className='h-full w-full min-w-[340px] space-y-8 overflow-y-auto pr-4'>
                <div className='space-y-4'>
                  <PageSubTitle>수진자정보</PageSubTitle>
                  <Form>
                    <FormRow dlClass='grid-cols-[110px_1fr]' rowType='custom'>
                      <FormField label='영업소'>
                        <FormSelect
                          disabled
                          name='branchCd'
                          value={patientInfo.branchCd || ''}
                          onChange={handleDeptBusinessChange}
                          options={deptBusinessOptions}
                          optionLabel='label'
                          optionValue='value'
                          loading={isLoadingBranches}
                          placeholder={isLoadingBranches ? 'Loading...' : ''}
                        />
                        <FormSelect
                          disabled
                          name='bzoffiCd'
                          value={patientInfo.bzoffiCd || ''}
                          onChange={handlePatientInfoChange}
                          options={deptCdOptions}
                          optionLabel='label'
                          optionValue='value'
                          loading={isLoadingDepts}
                          placeholder={isLoadingDepts ? 'Loading...' : ''}
                        />
                        <FormCheckboxGroups
                          id='check07'
                          inputData={[{ val: '1' }]}
                          value={
                            keepFieldsOnNew.branchCd || keepFieldsOnNew.bzoffiCd
                              ? ['1']
                              : []
                          }
                          onChange={e => {
                            const isChecked = e.value.includes('1')
                            setKeepFieldsOnNew({
                              ...keepFieldsOnNew,
                              branchCd: isChecked,
                              bzoffiCd: isChecked,
                            })
                          }}
                        />
                      </FormField>
                      <FormField label='고객' required>
                        <FormSelect
                          disabled
                          filter={true}
                          name='custCd'
                          value={patientInfo.custCd || ''}
                          onChange={handlePatientInfoChange}
                          options={patientInfoCustOptions}
                          optionLabel='label'
                          optionValue='value'
                          itemTemplate={opt => `${opt.label}(${opt.value})`}
                          loading={isLoadingCustomers}
                          placeholder={isLoadingCustomers ? 'Loading...' : ''}
                        />
                        <Button
                          disabled={isEditMode}
                          label='검색'
                          size='small'
                          type='button'
                          onClick={handleOpenCustomerSearchDlg}
                        />
                        <FormCheckboxGroups
                          id='check08'
                          inputData={[{ val: '1' }]}
                          value={keepFieldsOnNew.custCd ? ['1'] : []}
                          onChange={e => {
                            const isChecked = e.value.includes('1')
                            setKeepFieldsOnNew({
                              ...keepFieldsOnNew,
                              custCd: isChecked,
                              // 고객 체크 시 영업소 정보도 함께 유지하도록 설정
                              branchCd: isChecked
                                ? true
                                : keepFieldsOnNew.branchCd,
                              bzoffiCd: isChecked
                                ? true
                                : keepFieldsOnNew.bzoffiCd,
                            })
                          }}
                        />
                      </FormField>
                      <FormField label='의뢰일자' required>
                        <FormDate
                          name='tstReqDt'
                          value={
                            patientInfo.tstReqDt
                              ? new Date(patientInfo.tstReqDt)
                              : null
                          }
                          onChange={e =>
                            handlePatientInfoChange({
                              target: { name: 'tstReqDt', value: e.value },
                            })
                          }
                          disabled={isEditMode}
                        />
                      </FormField>
                      <FormField label='의뢰번호' required>
                        <FormInput
                          name='tstReqNo3'
                          value={tstReqNoParts.part1}
                          onChange={handleTstReqNoChange}
                          disabled
                        />
                        <FormInput
                          name='tstReqNo4'
                          value={tstReqNoParts.part2}
                          onChange={handleTstReqNoChange}
                          maxLength={4}
                          placeholder={`${barcodeRange.start}-${barcodeRange.end}`}
                          disabled={isEditMode}
                        />
                      </FormField>
                      <FormField label='수진자명' required>
                        <FormInput
                          name='patNm'
                          value={patientInfo.patNm || ''}
                          onChange={handlePatientInfoChange}
                        />
                      </FormField>
                      <FormField label='차트번호'>
                        <FormInput
                          name='hospChartNo'
                          value={patientInfo.hospChartNo || ''}
                          onChange={handlePatientInfoChange}
                        />
                      </FormField>
                      <FormField label='생년월일'>
                        <FormDate
                          name='patBday'
                          value={
                            patientInfo.patBday
                              ? new Date(patientInfo.patBday)
                              : null
                          }
                          onChange={e =>
                            handlePatientInfoChange({
                              target: { name: 'patBday', value: e.value },
                            })
                          }
                        />
                      </FormField>
                      <FormField label='나이/성별'>
                        <FormInput
                          name='patAge'
                          value={patientInfo.patAge || ''}
                          onChange={handlePatientInfoChange}
                        />
                        <FormSelect
                          name='patGenderCd'
                          value={patientInfo.patGenderCd || ''}
                          onChange={handlePatientInfoChange}
                          options={gdOptions}
                          optionLabel='label'
                          optionValue='value'
                        />
                      </FormField>
                      <FormField label='진료과목'>
                        <FormInput
                          name='mediSbjtNm'
                          value={patientInfo.mediSbjtNm || ''}
                          onChange={handlePatientInfoChange}
                        />
                        <FormCheckboxGroups
                          id='check01'
                          inputData={[{ val: '1' }]}
                          value={keepFieldsOnNew.mediSbjtNm ? ['1'] : []}
                          onChange={e =>
                            setKeepFieldsOnNew({
                              ...keepFieldsOnNew,
                              mediSbjtNm: e.value.includes('1'),
                            })
                          }
                        />
                      </FormField>
                      <FormField label='병동'>
                        <FormInput
                          name='sikRoom'
                          value={patientInfo.sikRoom || ''}
                          onChange={handlePatientInfoChange}
                        />
                        <FormCheckboxGroups
                          id='check02'
                          inputData={[{ val: '1' }]}
                          value={keepFieldsOnNew.sikRoom ? ['1'] : []}
                          onChange={e =>
                            setKeepFieldsOnNew({
                              ...keepFieldsOnNew,
                              sikRoom: e.value.includes('1'),
                            })
                          }
                        />
                      </FormField>
                      <FormField label='담당의사'>
                        <FormInput
                          name='drNm'
                          value={patientInfo.drNm || ''}
                          onChange={handlePatientInfoChange}
                        />
                        <FormCheckboxGroups
                          id='check03'
                          inputData={[{ val: '1' }]}
                          value={keepFieldsOnNew.drNm ? ['1'] : []}
                          onChange={e =>
                            setKeepFieldsOnNew({
                              ...keepFieldsOnNew,
                              drNm: e.value.includes('1'),
                            })
                          }
                        />
                      </FormField>
                      <FormField label='검체채취일'>
                        <FormDate
                          name='spcmTakeDt'
                          value={
                            patientInfo.spcmTakeDt
                              ? new Date(patientInfo.spcmTakeDt)
                              : null
                          }
                          onChange={e =>
                            handlePatientInfoChange({
                              target: { name: 'spcmTakeDt', value: e.value },
                            })
                          }
                        />
                        <FormCheckboxGroups
                          id='check04'
                          inputData={[{ val: '1' }]}
                          value={keepFieldsOnNew.spcmTakeDt ? ['1'] : []}
                          onChange={e =>
                            setKeepFieldsOnNew({
                              ...keepFieldsOnNew,
                              spcmTakeDt: e.value.includes('1'),
                            })
                          }
                        />
                      </FormField>
                      <FormField label='검체수'>
                        <FormInput
                          name='spcmCnt'
                          value={patientInfo.spcmCnt || ''}
                          onChange={handlePatientInfoChange}
                        />
                        <FormCheckboxGroups
                          id='check05'
                          inputData={[{ val: '1' }]}
                          value={keepFieldsOnNew.spcmCnt ? ['1'] : []}
                          onChange={e =>
                            setKeepFieldsOnNew({
                              ...keepFieldsOnNew,
                              spcmCnt: e.value.includes('1'),
                            })
                          }
                        />
                      </FormField>
                      <FormField label='접수메모'>
                        <FormTextarea
                          name='memo'
                          value={patientInfo.memo || ''}
                          onChange={handlePatientInfoChange}
                          rows={3}
                        />
                      </FormField>
                      <FormField label='의뢰구분' required>
                        <FormSelect
                          name='tstReqDivCd'
                          value={patientInfo.tstReqDivCd || ''}
                          onChange={handlePatientInfoChange}
                          options={rqdvOptions}
                          optionLabel='label'
                          optionValue='value'
                        />
                        <FormCheckboxGroups
                          id='check06'
                          inputData={[{ val: '1' }]}
                          value={keepFieldsOnNew.tstReqDivCd ? ['1'] : []}
                          onChange={e =>
                            setKeepFieldsOnNew({
                              ...keepFieldsOnNew,
                              tstReqDivCd: e.value.includes('1'),
                            })
                          }
                        />
                      </FormField>
                      <FormField label='결과지' required>
                        <FormSelect
                          name='reportLanCd'
                          value={patientInfo.reportLanCd || ''}
                          onChange={handlePatientInfoChange}
                          options={lgOptions}
                          optionLabel='label'
                          optionValue='value'
                        />
                      </FormField>
                    </FormRow>
                  </Form>
                </div>

                {/* 국내고객 (직접거래처) */}
                <div className='space-y-4 border border-layout-brd bg-gray-100 p-4'>
                  <Form>
                    <FormRow dlClass='grid-cols-[100px_1fr]' rowType='custom'>
                      <FormField label='고객전화'>
                        <FormText>{patientInfo.telNo || '정보없음'}</FormText>
                      </FormField>
                    </FormRow>
                  </Form>
                  {/* ApiDataTable s */}
                  <ApiDataTable
                    apiData={deptUsers}
                    columns={dtColumns}
                    emptyMessage={customEmptyMessageThin()}
                    scrollHeight='149px'
                    isHideTotal
                    dataKey='custContactId'
                  />
                  {/* ApiDataTable e */}
                </div>

                {/* 국내고객 (위탁거래처) */}
                {/*
                <div className='space-y-4 border border-layout-brd bg-warning-100 p-4'>
                  <Form>
                    <FormRow dlClass='grid-cols-[100px_1fr]' rowType='custom'>
                      <FormField label='직접거래처'>
                        <FormInput />
                      </FormField>
                      <FormField label='고객전화'>
                        <FormInput />
                      </FormField>
                    </FormRow>
                  </Form>
                  <ApiDataTable
                    apiData={tempDtData}
                    columns={dtColumns}
                    emptyMessage={customEmptyMessageThin()}
                    scrollHeight='149px'
                    isHideTotal
                  />
                </div>
                */}

                {/* 해외고객 */}
                {/*
                <div className='space-y-4 border border-layout-brd bg-success-100 p-4'>
                  <Form>
                    <FormRow dlClass='grid-cols-[100px_1fr]' rowType='custom'>
                      <FormField label='직접거래처'>
                        <FormInput />
                      </FormField>
                      <FormField label='고객전화'>
                        <FormInput />
                      </FormField>
                      <FormField label='국가'>
                        <FormInput />
                      </FormField>
                    </FormRow>
                  </Form>
                  <ApiDataTable
                    apiData={tempDtData}
                    columns={dtColumns}
                    emptyMessage={customEmptyMessageThin()}
                    scrollHeight='149px'
                    isHideTotal
                  />
                </div>
                */}
              </div>
            </SplitterPanel>
            <SplitterPanel
              className={isPatientListOpen ? '' : '!grow'}
              size={48}
            >
              {/*
                패널을 세로 flex 로 바꿔 상단 그리드(검사항목/서비스 목록)가
                남는 높이를 흡수한다(고정 488px -> flex-1). 테이블은
                scrollHeight='flex' 로 그 높이를 따라간다. 아래의
                추가등록항목/의뢰지·동의서 블록은 고정 높이 유지.
              */}
              <div className='flex h-full w-full min-w-[700px] flex-col space-y-8 overflow-y-auto px-4'>
                <div className='grid min-h-[300px] flex-1 grid-cols-[1fr_350px] gap-4'>
                  <TwGridBox className='cn-dt-fit flex min-h-0 flex-col'>
                    {/* ApiDataTable s */}
                    <ApiDataTable
                      apiData={selectedServices}
                      columns={ServiceListColumn}
                      dataKey='tstCd'
                      selectionMode='checkbox'
                      selection={selectedItemsInServiceList}
                      onSelectionChange={handleServiceListSelectionChange}
                      emptyMessage={customEmptyMessageThin()}
                      // cn-dt-fit(_custom.scss)이 flex 의 "무조건 채움"을
                      // "내용만큼~최대 컨테이너"로 완화하므로, 빈/적음/많음이
                      // 하나의 동작으로 통일된다. 조건부 분기가 필요 없다.
                      scrollable
                      scrollHeight='flex'
                      title='검사항목'
                      topBtns={[
                        {
                          key: 'del',
                          action: handleDeleteSelectedServices,
                          authorities: ['AU_RQR'],
                        },
                      ]}
                      isDataSelectable={isServiceItemSelectable}
                      isHideTotal
                    />
                    {/* ApiDataTable e */}
                  </TwGridBox>

                  <TwGridBox className='flex min-h-0 flex-col'>
                    <div className='flex shrink-0 justify-end'>
                      <FormInput
                        className='max-w-[180px]'
                        placeholder='검색'
                        value={serviceSearchTerm}
                        onChange={e => setServiceSearchTerm(e.target.value)}
                      />
                    </div>
                    {/* ApiDataTable s */}
                    <div
                      className={`cn-dt-fit flex min-h-0 flex-1 flex-col tst-service-table-hover${filteredTstServiceData?.length ? ' has-data' : ''}`}
                    >
                      <ApiDataTable
                        apiData={filteredTstServiceData}
                        columns={tstColumns}
                        dataKey='tstCd'
                        emptyMessage={customEmptyMessageThin()}
                        selection={selectedServices}
                        onRowDoubleClick={handleServiceRowDoubleClick}
                        scrollable
                        scrollHeight='flex'
                        rowHover
                        isHideTotal
                      />
                    </div>
                    {/* ApiDataTable e */}
                    {/* Style for hover effect on row*/}
                    <style>{`
                      .tst-service-table-hover .p-datatable .p-datatable-tbody > tr:not(.p-highlight):hover {
                        background-color: #f3f4f6 !important;
                        cursor: pointer;
                      }
                      .tst-service-table-hover.has-data .p-datatable th.tst-nm-col-header .p-column-header-content {
                        justify-content: flex-start;
                      }
                    `}</style>
                  </TwGridBox>
                </div>

                <div className='grid grid-cols-2 gap-4'>
                  {/* ApiDataTable s */}
                  <ApiDataTable
                    apiData={addOnItems}
                    columns={AddOnItemsColumn}
                    dataKey='refItemId'
                    emptyMessage={customEmptyMessageThin()}
                    scrollHeight='370px'
                    title='추가등록항목'
                    selectionMode='multiple'
                    selection={selectedAddOnItems}
                    onSelectionChange={(e: any) =>
                      setSelectedAddOnItems(e.value)
                    }
                    topBtns={[
                      {
                        key: 'add',
                        txt: '+ 추가',
                        action: handleAddOnItemAdd,
                        authorities: ['AU_RQR'],
                      },
                      {
                        key: 'save',
                        txt: '저장',
                        action: handleSaveAddOnItems,
                        authorities: ['AU_RQR'],
                      },
                      {
                        key: 'del',
                        txt: '삭제',
                        action: handleDeleteAddOnItems,
                        authorities: ['AU_RQR'],
                      },
                    ]}
                    isHideTotal
                  />
                  {/* ApiDataTable e */}

                  {/*
                    의뢰지/동의서 (조회 전용)

                    보관 주체가 LIMS(S3)로 넘어가면서 삭제 / 파일 찾기 / 저장 버튼과
                    hidden file input, 업로드 제한 안내문을 제거했다.
                    파일 개수·용량 제한 안내도 업로드가 없어져 의미가 없다.

                    행의 [보기] 를 누르면 우측 플로팅 뷰어가 열린다.
                  */}
                  <div>
                    {/* ApiDataTable s */}
                    <ApiDataTable
                      apiData={documents}
                      columns={fileColumns}
                      dataKey='tstDocId'
                      emptyMessage={customEmptyMessageThin()}
                      scrollHeight='370px'
                      title='의뢰지/동의서'
                      isHideTotal
                      onRowClick={(e: any) => openViewer(e.data)}
                    />
                    {/* ApiDataTable e */}
                  </div>
                </div>

                {/*
                  커밋 버튼 행. 추가등록항목/의뢰지·동의서 아래, 패널 맨 끝
                  우측 정렬. 위의 검사항목 그리드가 flex(가변)라 이 행의
                  높이는 그리드가 흡수한다 - 다른 패널 높이에 영향이 없어
                  스크롤바를 만들지 않는다.
                  FormBtns 를 유지하는 이유: 권한(AU_RQR) 체크와 미보유 시
                  비활성 + 툴팁 처리가 그 컴포넌트에 있다.
                */}
                <div className='flex shrink-0 justify-end'>
                  <FormBtns
                    btnsList={[
                      {
                        key: 'add',
                        txt: '신규(Ctrl+F)',
                        action: handlePatientInfoInitialize,
                        authorities: ['AU_RQR'],
                      },
                      {
                        key: 'save',
                        txt: '확정(Ctrl+G)',
                        action: handleConfirmRequest('a'),
                        authorities: ['AU_RQR'],
                      },
                      {
                        key: 'save',
                        txt: '확정후다음(Ctrl+H)',
                        action: handleConfirmRequest('x'),
                        authorities: ['AU_RQR'],
                      },
                    ]}
                  />
                </div>
              </div>
            </SplitterPanel>
            <SplitterPanel
              // !grow-0: 테마가 모든 SplitterPanel 에 grow 를 줘서, 끄지 않으면
              // 닫힘 패널이 basis 28px 지정에도 남는 공간을 나눠 갖고 넓어진다.
              className={
                isPatientListOpen ? '' : '!min-w-0 !grow-0 !basis-[28px]'
              }
              size={30}
            >
              <div className='flex h-full min-w-0'>
                {/*
                  접기/펼치기 토글. 패널 왼쪽 가장자리(구분선 쪽) 세로 스트립.
                  닫힘: '<' 로 열기 / 열림: '>' 로 닫기.
                */}
                <button
                  aria-label={
                    isPatientListOpen ? '수진자목록 닫기' : '수진자목록 열기'
                  }
                  // 배경 톤을 깔아 "클릭 가능한 스트립"으로 읽히게 한다.
                  // 투명 배경일 때는 테두리 장식으로 오인된다는 피드백이 있었다.
                  className={`flex h-full w-6 shrink-0 items-center justify-center border-r border-layout-brd bg-grid-header-bg text-gray-600 transition-colors hover:bg-gray-200 hover:text-gray-900 ${
                    isPatientListOpen ? '' : 'border-l'
                  }`}
                  title={
                    isPatientListOpen ? '수진자목록 닫기' : '수진자목록 열기'
                  }
                  type='button'
                  onClick={togglePatientList}
                >
                  <i
                    className={`pi ${
                      isPatientListOpen ? 'pi-angle-right' : 'pi-angle-left'
                    }`}
                  />
                </button>

                {/*
                  검색폼은 고정, 수진자목록이 남는 높이를 흡수한다.
                  닫힘 상태에서 언마운트하지 않고 hidden 으로 숨긴다.
                  언마운트하면 다시 열 때 테이블이 재마운트·재조회되며 깜빡인다.
                */}
                <div
                  className={`h-full w-full min-w-[600px] flex-col space-y-8 overflow-y-auto pl-4 ${
                    isPatientListOpen ? 'flex' : 'hidden'
                  }`}
                >
                  <div className='shrink-0 space-y-4'>
                    {/* SearchForm s */}
                    <Form>
                      <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
                        <FormField label='의뢰일자' required>
                          <FormDate
                            name='startTstReqDt'
                            value={
                              values.startTstReqDt
                                ? new Date(values.startTstReqDt)
                                : null
                            }
                            onChange={handleChange}
                          />
                          ~
                          <FormDate
                            name='endTstReqDt'
                            value={
                              values.endTstReqDt
                                ? new Date(values.endTstReqDt)
                                : null
                            }
                            onChange={handleChange}
                          />
                        </FormField>
                        <FormField label='의뢰번호'>
                          <FormInput
                            name='startTstReqNo'
                            value={values.startTstReqNo?.toString() ?? ''}
                            onChange={handleChange}
                          />
                          ~
                          <FormInput
                            name='endTstReqNo'
                            value={values.endTstReqNo?.toString() ?? ''}
                            onChange={handleChange}
                          />
                        </FormField>
                        <FormField label='영업소'>
                          <FormSelect
                            disabled
                            name='deptCd'
                            value={values.deptCd || ''}
                            options={salesOfficeOptions}
                            optionLabel='label'
                            optionValue='value'
                            itemTemplate={opt =>
                              opt.value
                                ? `${opt.label}(${opt.value})`
                                : opt.label
                            }
                            loading={isLoadingBranches}
                            placeholder={isLoadingBranches ? 'Loading...' : ''}
                          />
                        </FormField>
                        <FormField label='고객'>
                          <FormInput disabled value={searchFormCustDisplay} />
                          <Button
                            label='검색'
                            size='small'
                            type='button'
                            onClick={handleOpenSearchFormCustomerSearchDlg}
                          />
                        </FormField>
                        <FormField label='수진자'>
                          <FormInput
                            name='patNm'
                            value={values.patNm ?? ''}
                            onChange={handleChange}
                          />
                        </FormField>
                      </FormRow>
                    </Form>

                    <SearchFormBtns
                      submitForm={submitForm}
                      initialize={handleReset}
                    />
                    {/* SearchForm e */}
                  </div>
                  <TwDivLine className='shrink-0' />
                  {/* ApiDataTable s */}
                  <div className='flex min-h-0 flex-1 flex-col'>
                    <ApiDataTable
                      api={testRequestService.getTestRequestPatients}
                      params={searchParam}
                      allowApiCall={!!searchParam}
                      columns={patientListColumn}
                      emptyMessage={customEmptyMessageThin()}
                      scrollable
                      scrollHeight='flex'
                      title='수진자목록'
                      topBtns={SearchTopBtns}
                      dataKey='patientId'
                      selectionMode='multiple'
                      selection={localCheckedPatients}
                      onSelectionChange={handlePatientSelectionChange}
                      onRowClick={e => setSelectedTestRequest(e.data)}
                      selectedRowKey={
                        selectedTestRequest
                          ? selectedTestRequest.patientId
                          : null
                      }
                      selectedRowClassName='bg-green-100'
                      isPaginator
                      rows={15}
                      serverSideSort
                    />
                  </div>
                  {/* ApiDataTable e */}
                </div>
              </div>
            </SplitterPanel>
          </Splitter>
        </TwPgContentInner>
      </PageContent>

      {/*
        의뢰지/동의서 이미지 뷰어 (우측 플로팅 패널).
        비모달이라 열어둔 상태로 좌측 의뢰 정보를 계속 확인·입력할 수 있고,
        목록의 다른 행을 클릭하면 패널이 닫히지 않고 내용만 바뀐다.
      */}
      <TstDocViewer
        docs={viewerDocs}
        initialIndex={viewerIndex}
        onClose={closeViewer}
      />
    </>
  )
}

export default Page
