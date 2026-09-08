// ID - RECP_AGREE_LIST
import patientService from '@/core/services/tst/patient.service'
import testRequestService from '@/core/services/tst/testRequest.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import TstDocViewer from '@components/shared/viewer/TstDocViewer'
import { useConsentSearch } from '@hooks/tst/testDocument/useConsentSearch'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

/**
 * 의뢰서 동의서 조회.
 *
 * 의뢰서/동의서 보관 주체가 LIMS(S3)로 넘어가 조회 전용 화면이 되었다.
 *   - 기존 "일괄 업로드" 기능을 제거했다. ARIS 에서 파일 CUD 를 하지 않는다.
 *   - 목록의 서류는 tst_scm.rbs_tst_doc 매핑에서 오고, 원본은 S3 를 프록시해 내려준다.
 *   - 서류 셀의 [보기] 를 누르면 우측 플로팅 뷰어가 열린다.
 */
function Page() {
  const pageTitle = '의뢰서 동의서 조회'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname, pageHistoryUpdate])

  const {
    values,
    searchParam,
    documentColumns,
    handleChange,
    submitForm,
    handleInitialize,
    viewerDocs,
    handleCloseViewer,
    tstCdDisplay,
    tstCdAutoCompleteHandleChange,
  } = useConsentSearch()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      {/*
        카드 상하 여백을 절반(pt-8/pb-8 -> pt-4/pb-4)으로 줄인다.
        검색 버튼을 사이드로 옮기고도 일반 해상도에서 몇 px 이 넘쳐
        스크롤바가 생겨서, 이 화면만 여백을 다이어트했다.

        [zoom:0.92] 는 본문 밀도 축소다 (검사의뢰 탭 화면들에 공통 적용).
        전체가 rem 기반(root 10px)이라 래퍼 font-size 로는 못 줄이고,
        zoom 은 텍스트·패딩·행높이가 비례로 줄어 그만큼 아이템이 더 보인다.
        헤더/LNB 는 이 래퍼 밖이라 영향 없다. 드롭다운·캘린더 오버레이는
        body 에 붙어 안 줄어드는 것이 알려진 한계다.
      */}
      <PageContent className='!pb-4 !pt-4 [zoom:0.92]' type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form onSubmit={submitForm}>
            <FormRow rowType='half'>
              <FormField label='의뢰일자'>
                <FormDate
                  name='startTstReqDt'
                  value={
                    values.startTstReqDt ? new Date(values.startTstReqDt) : null
                  }
                  onChange={handleChange}
                />
                ~
                <FormDate
                  name='endTstReqDt'
                  value={
                    values.endTstReqDt ? new Date(values.endTstReqDt) : null
                  }
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='의뢰번호'>
                <FormInput
                  name='startTstReqNo'
                  value={values.startTstReqNo}
                  onChange={handleChange}
                />
                ~
                <FormInput
                  name='endTstReqNo'
                  value={values.endTstReqNo}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='수진자명'>
                <FormInput
                  name='patNm'
                  value={values.patNm}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='검사코드'>
                <FormAutoInput
                  name='tstCd'
                  value={tstCdDisplay}
                  onChange={tstCdAutoCompleteHandleChange}
                  apiService={testRequestService.getTstCdAutoCompleteList}
                  searchParamKey='keyword'
                  displayField='tstNm'
                  itemTemplate={item => `${item.tstCd} - ${item.tstNm}`}
                  placeholder='검사코드 또는 검사명 입력'
                />
              </FormField>
              <FormField label='의뢰서'>
                <FormRadioGroups
                  name='reqRegYn'
                  value={values.reqRegYn}
                  onChange={handleChange}
                  inputData={[
                    { val: '', txt: '전체' },
                    { val: 'true', txt: '도착' },
                    { val: 'false', txt: '미도착' },
                  ]}
                />
              </FormField>
              <FormField label='동의서'>
                <FormRadioGroups
                  name='agmtRegYn'
                  value={values.agmtRegYn}
                  onChange={handleChange}
                  inputData={[
                    { val: '', txt: '전체' },
                    { val: 'true', txt: '도착' },
                    { val: 'false', txt: '미도착' },
                  ]}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            submitForm={submitForm}
            initialize={handleInitialize}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            api={patientService.getPatientDocumentList}
            columns={documentColumns}
            dataKey='tstItemId'
            isPaginator
            params={searchParam}
            serverSideSort
            title='의뢰서 동의서 목록'
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>

      {/* 우측 플로팅 이미지 뷰어. 비모달이라 뒤쪽 목록을 계속 조작할 수 있다. */}
      <TstDocViewer docs={viewerDocs} onClose={handleCloseViewer} />
    </>
  )
}

export default Page
