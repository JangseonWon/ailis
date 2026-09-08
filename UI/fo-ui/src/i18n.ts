import i18n from 'i18next'
import { initReactI18next } from 'react-i18next'
import LanguageDetector from 'i18next-browser-languagedetector'
import { addLocale, locale } from 'primereact/api'

// KO - component
import koSearchBtns from './locales/ko/component/SearchBtns.json'
import koFooter from './locales/ko/component/Footer.json'
import koLoginExtension from './locales/ko/component/LoginExtension.json'
import koLoginDlg from './locales/ko/component/LoginDlg.json'
import koCustomDlg from './locales/ko/component/CustomDlg.json'
import koTestLisSearchDlg from './locales/ko/component/TestLisSearchDlg.json'
import koHeader from './locales/ko/component/Header.json'
import koAiAssistantPanel from './locales/ko/component/AiAssistantPanel.json'
import koNoticePopupCarousel from './locales/ko/component/NoticePopupCarousel.json'
import koApiDataTable from './locales/ko/component/ApiDataTable.json'

// KO - policy
import koPolicyPrivacy from './locales/ko/policy/privacy.json'
import koPolicyEmailPolicy from './locales/ko/policy/emailPolicy.json'

// KO - page
import koNoticeDetail from './locales/ko/page/NoticeDetail.json'
import koNotice from './locales/ko/page/Notice.json'
import koTestResult from './locales/ko/page/TestResult.json'
import koTestManual from './locales/ko/page/TestManual.json'
import koHospital from './locales/ko/page/Hospital.json'
import koSettings from './locales/ko/page/Settings.json'
import koTestExcelUpload from './locales/ko/page/TestExcelUpload.json'
import koTestRequest from './locales/ko/page/TestRequest.json'
import koTestRequestForm from './locales/ko/page/TestRequestForm.json'
import koTestRequestDetail from './locales/ko/page/TestRequestDetail.json'

// EN - component
import enSearchBtns from './locales/en/component/SearchBtns.json'
import enFooter from './locales/en/component/Footer.json'
import enLoginExtension from './locales/en/component/LoginExtension.json'
import enLoginDlg from './locales/en/component/LoginDlg.json'
import enCustomDlg from './locales/en/component/CustomDlg.json'
import enTestLisSearchDlg from './locales/en/component/TestLisSearchDlg.json'
import enHeader from './locales/en/component/Header.json'
import enAiAssistantPanel from './locales/en/component/AiAssistantPanel.json'
import enNoticePopupCarousel from './locales/en/component/NoticePopupCarousel.json'
import enApiDataTable from './locales/en/component/ApiDataTable.json'

// EN - policy
import enPolicyPrivacy from './locales/en/policy/privacy.json'
import enPolicyEmailPolicy from './locales/en/policy/emailPolicy.json'

// EN - page
import enNoticeDetail from './locales/en/page/NoticeDetail.json'
import enNotice from './locales/en/page/Notice.json'
import enTestResult from './locales/en/page/TestResult.json'
import enTestManual from './locales/en/page/TestManual.json'
import enHospital from './locales/en/page/Hospital.json'
import enSettings from './locales/en/page/Settings.json'
import enTestExcelUpload from './locales/en/page/TestExcelUpload.json'
import enTestRequest from './locales/en/page/TestRequest.json'
import enTestRequestForm from './locales/en/page/TestRequestForm.json'
import enTestRequestDetail from './locales/en/page/TestRequestDetail.json'

i18n
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    resources: {
      ko: {
        'component/SearchBtns': koSearchBtns,
        'component/Footer': koFooter,
        'component/LoginExtension': koLoginExtension,
        'component/LoginDlg': koLoginDlg,
        'component/CustomDlg': koCustomDlg,
        'component/TestLisSearchDlg': koTestLisSearchDlg,
        'component/Header': koHeader,
        'component/AiAssistantPanel': koAiAssistantPanel,
        'component/NoticePopupCarousel': koNoticePopupCarousel,
        'component/ApiDataTable': koApiDataTable,
        'policy/privacy': koPolicyPrivacy,
        'policy/emailPolicy': koPolicyEmailPolicy,
        'page/NoticeDetail': koNoticeDetail,
        'page/Notice': koNotice,
        'page/TestResult': koTestResult,
        'page/TestManual': koTestManual,
        'page/Hospital': koHospital,
        'page/Settings': koSettings,
        'page/TestExcelUpload': koTestExcelUpload,
        'page/TestRequest': koTestRequest,
        'page/TestRequestForm': koTestRequestForm,
        'page/TestRequestDetail': koTestRequestDetail,
      },
      en: {
        'component/SearchBtns': enSearchBtns,
        'component/Footer': enFooter,
        'component/LoginExtension': enLoginExtension,
        'component/LoginDlg': enLoginDlg,
        'component/CustomDlg': enCustomDlg,
        'component/TestLisSearchDlg': enTestLisSearchDlg,
        'component/Header': enHeader,
        'component/AiAssistantPanel': enAiAssistantPanel,
        'component/NoticePopupCarousel': enNoticePopupCarousel,
        'component/ApiDataTable': enApiDataTable,
        'policy/privacy': enPolicyPrivacy,
        'policy/emailPolicy': enPolicyEmailPolicy,
        'page/NoticeDetail': enNoticeDetail,
        'page/Notice': enNotice,
        'page/TestResult': enTestResult,
        'page/TestManual': enTestManual,
        'page/Hospital': enHospital,
        'page/Settings': enSettings,
        'page/TestExcelUpload': enTestExcelUpload,
        'page/TestRequest': enTestRequest,
        'page/TestRequestForm': enTestRequestForm,
        'page/TestRequestDetail': enTestRequestDetail,
      },
    },
    fallbackLng: 'ko',
    supportedLngs: ['ko', 'en'],
    detection: {
      order: ['sessionStorage', 'navigator'],
      caches: ['sessionStorage'],
      lookupSessionStorage: 'fo-lang',
    },
    interpolation: {
      escapeValue: false,
    },
  })

addLocale('ko', {
  firstDayOfWeek: 0,
  dayNames: ['일요일', '월요일', '화요일', '수요일', '목요일', '금요일', '토요일'],
  dayNamesShort: ['일', '월', '화', '수', '목', '금', '토'],
  dayNamesMin: ['일', '월', '화', '수', '목', '금', '토'],
  monthNames: [
    '1월',
    '2월',
    '3월',
    '4월',
    '5월',
    '6월',
    '7월',
    '8월',
    '9월',
    '10월',
    '11월',
    '12월',
  ],
  monthNamesShort: [
    '1월',
    '2월',
    '3월',
    '4월',
    '5월',
    '6월',
    '7월',
    '8월',
    '9월',
    '10월',
    '11월',
    '12월',
  ],
  today: '오늘',
  clear: '초기화',
  weekHeader: '주',
})

locale(i18n.language === 'ko' ? 'ko' : 'en')

export default i18n
