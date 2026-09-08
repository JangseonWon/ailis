"""
AILIS 사용자 매뉴얼 screenshot overlay tool.

Unlike docs/화면명세서/scripts/mask_apply.py (which blurs/solid-fills real
production values), this tool REPLACES the value with fake text rendered
on top of a background-matched patch, so the resulting screenshot looks
like a normal, fully-populated screen with no blur.

Usage:
1. Capture the real screen at HIGH resolution (wide viewport / 2x DPR) and
   drop the ORIGINAL into raw/ next to this script.
2. Add an entry to OVERLAYS below:
     "filename.jpg": [(x0, y0, x1, y1, "표시할 텍스트", "left"|"right"|"center", font_size), ...]
   - Coordinates are pixel boxes over the VALUE only, not the label.
   - Reuse strings from FAKE_DATA so the same fake customer/patient keeps
     showing up consistently across different screenshots.
   - font_size is optional (pass None to auto-size off box height). Real UI
     text is usually much smaller than the row height, so auto-size tends to
     look oversized next to untouched columns (NO, dates, codes) - measure
     the actual on-screen font size once per screenshot (zoom into an
     untouched cell) and pass that same size explicitly for a consistent look.
3. Run: python overlay_apply.py
4. Open the result in ../assets/{bo|fo}/ and zoom in to confirm the
   original value is fully covered and the label is not clipped, before
   committing.

Re-running is safe: this always regenerates output from the untouched
copy in raw/, so fixing a box and re-running never compounds on a
previous (possibly wrong) overlay.
"""
from PIL import Image, ImageDraw, ImageFont
import os

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
SRC_DIR = os.path.join(SCRIPT_DIR, "raw")
ASSETS_DIR = os.path.join(os.path.dirname(SCRIPT_DIR), "assets")

# Windows Korean font. Adjust if running on a machine without Malgun Gothic.
FONT_PATH = "C:/Windows/Fonts/malgun.ttf"
FONT_CACHE = {}


def get_font(size):
    if size not in FONT_CACHE:
        try:
            FONT_CACHE[size] = ImageFont.truetype(FONT_PATH, size)
        except OSError:
            FONT_CACHE[size] = ImageFont.load_default()
    return FONT_CACHE[size]


# Reusable fake values, so the same screenshot set tells a consistent story
# (e.g. the same dummy customer appears in both the list and the detail
# screen). Keep these obviously fake / non-existent.
FAKE_DATA = {
    "cust_name": "가나다검사센터",
    "cust_name_2": "한빛의료재단",
    "hospital_name": "샘플종합병원",
    "patient_name": "김민준",
    "patient_name_2": "이서연",
    "phone": "010-1234-5678",
    "chart_no": "T-000123",
    "biz_no": "123-45-67890",
    "amount_small": "150,000",
    "amount_mid": "1,250,000",
    "amount_large": "12,480,000",
    "date": "2026-01-15",
    "user_id": "testuser01",
}

# Per-file overlay boxes: list of (x0, y0, x1, y1, text, align, font_size).
# align: "left" (default text columns), "right" (numbers/amounts),
# "center" (short badges/status chips). font_size: None to auto-size, or an
# explicit pixel size matched to the screenshot's real UI font (recommended).
FAKE_CUST_CODES = [
    "Y01ABC", "Y02ABC", "Y03ABC", "Y04ABC", "Y05ABC", "Y06ABC", "Y07ABC",
    "Y08ABC", "Y09ABC", "Y10ABC", "Y11ABC", "Y12ABC", "Y13ABC", "Y14ABC", "Y15ABC",
]

FAKE_CUST_NAMES = [
    "Sakura clinic tokyo", "Midori Iin", "Aozora Clinic", "Kawabata Iin",
    "Suzuki Byouin", "SAKAI STATION MINAMI CLINIC", "Tanaka Medical University Hospital",
    "Yamamoto Health University Nagoya Clinic", "HOSOKAWA LAB", "Fujiwara",
    "Medical corporation SHIMIZUKAI Nakamura clinic", "Ito Iin",
    "MORIOKA CLINIC x YS", "Kyoto Central Clinic", "Sano Internal Medicine Clinic",
]

OVERLAYS = {
    # FO 해외(영문) 매뉴얼 — 신규 의뢰 폼 (1896x1029, 2026-08-26 재캡처: Age 필드 삭제된 레이아웃).
    # 빈 입력란에 가짜 값 채움 + 계정/거래처명·한글 검사명을 영문 가짜값으로 교체
    "fo-en-testrequestform.png": [
        (1614, 14, 1840, 48, "SAMPLE CLINIC John Doe", "left", 13),
        (205, 199, 430, 221, "SAMPLE CLINIC", "left", 14),
        (254, 274, 470, 297, "John Doe", "left", 14),
        (717, 274, 930, 297, "T-000123", "left", 14),
        (1215, 274, 1390, 297, "1990-01-15", "left", 14),
        (1642, 274, 1830, 297, "Female", "left", 14),
        (290, 345, 470, 368, "2026-08-24", "left", 14),
        (717, 345, 930, 368, "2", "left", 14),
        (254, 416, 470, 439, "Obstetrics", "left", 14),
        (717, 416, 930, 439, "Ward 3", "left", 14),
        (1179, 416, 1390, 439, "Dr. Emily Carter", "left", 14),
        (254, 492, 900, 516, "Urgent sample - please report results by phone.", "left", 14),
        (190, 748, 460, 776, "G-NIPT Prenatal CMA", "left", 14),
        (190, 802, 460, 830, "G-NIPT Prime", "left", 14),
    ],
    # FO 해외(영문) 매뉴얼 — 결과조회 (1898x753). 실환자 5행 + 우측 상세 PII 교체.
    # Status/Gender가 EN UI에서 한글로 나오는 i18n 버그가 있어 영문으로 함께 덮음 (코드 이슈로 별도 기록)
    "fo-en-testresult.png": [
        (1620, 20, 1845, 50, "SAMPLE CLINIC John Doe", "left", 13),
        (40, 298, 135, 320, "1/1 [Total 5]", "left", 13),
        # 목록 5행: Patient Name / Status / Chart No. / DOB / Gender / Department
        (190, 394, 272, 416, "JANE DOE", "left", 13),
        (290, 394, 362, 416, "Completed", "center", 13),
        (372, 394, 458, 416, "T-000201", "center", 13),
        (478, 394, 560, 416, "1990-01-15", "center", 13),
        (583, 394, 614, 416, "F", "center", 13),
        (627, 394, 714, 416, "OBGYN", "left", 13),
        (190, 448, 272, 470, "MARY ROE", "left", 13),
        (290, 448, 362, 470, "Completed", "center", 13),
        (372, 448, 458, 470, "T-000202", "center", 13),
        (478, 448, 560, 470, "1991-03-22", "center", 13),
        (583, 448, 614, 470, "F", "center", 13),
        (627, 448, 714, 470, "OBGYN", "left", 13),
        (190, 502, 272, 524, "ANNA POE", "left", 13),
        (290, 502, 362, 524, "Confirmed", "center", 13),
        (372, 502, 458, 524, "T-000203", "center", 13),
        (478, 502, 560, 524, "1992-11-08", "center", 13),
        (583, 502, 614, 524, "F", "center", 13),
        (627, 502, 714, 524, "OBGYN", "left", 13),
        (190, 556, 272, 578, "LISA NOE", "left", 13),
        (290, 556, 362, 578, "Confirmed", "center", 13),
        (372, 556, 458, 578, "T-000204", "center", 13),
        (478, 556, 560, 578, "1986-06-17", "center", 13),
        (583, 556, 614, 578, "F", "center", 13),
        (627, 556, 714, 578, "OBGYN", "left", 13),
        (190, 610, 272, 632, "EMMA COE", "left", 13),
        (290, 610, 362, 632, "Confirmed", "center", 13),
        (372, 610, 458, 632, "T-000205", "center", 13),
        (478, 610, 560, 632, "1993-10-13", "center", 13),
        (583, 610, 614, 632, "F", "center", 13),
        (627, 610, 714, 632, "OBGYN", "left", 13),
        # 우측 상세
        (812, 360, 1050, 382, "SAMPLE CLINIC", "left", 14),
        (1078, 360, 1330, 382, "Obstetrics", "left", 14),
        (1358, 360, 1600, 382, "Dr. Emily Carter", "left", 14),
        (1622, 360, 1800, 382, "T-000201", "left", 14),
        (812, 431, 1000, 453, "JANE DOE", "left", 14),
        (1078, 431, 1250, 453, "1990-01-15", "left", 14),
    ],
    # FO 국내 매뉴얼 — 신규 의뢰 폼 (1948x861, 2026-08-26 재캡처: 나이 필드 삭제된 레이아웃).
    # 기존 fo-testrequestform-1.jpg와 같은 가짜 데이터(이서연 등)로 채워 교체
    "fo-testrequestform-1.png": [
        (1642, 14, 1900, 56, "샘플메디컬의원", "left", 14),
        (158, 203, 420, 224, "샘플메디컬의원", "left", 14),
        (190, 277, 490, 300, FAKE_DATA["patient_name_2"], "left", 14),
        (653, 277, 950, 300, "T-500123", "left", 14),
        (1150, 277, 1415, 300, "1988-04-12", "left", 14),
        (1577, 277, 1850, 300, "여", "left", 14),
        (225, 348, 490, 371, "2026-07-27", "left", 14),
        (653, 348, 950, 371, "2", "left", 14),
        (190, 419, 490, 442, "내과", "left", 14),
        (653, 419, 950, 442, "301호", "left", 14),
        (1114, 419, 1415, 442, "김테스트", "left", 14),
        (190, 495, 900, 519, "매뉴얼 예시용 테스트 데이터입니다.", "left", 14),
    ],
    # FO 국내 매뉴얼 — 결과조회 확장 필터 펼친 상태 (1995x810, 0건). 계정 배지만 교체
    "fo-testresult-filters.png": [
        (1660, 30, 1878, 60, "샘플메디컬의원", "left", 14),
    ],
    # FO 해외(영문) 매뉴얼 — 결과조회 Advanced Filters 펼친 상태 (검색 패널만 크롭, 하단 환자 행 제거). 계정 배지만 교체
    "fo-en-testresult-filters.png": [
        (1712, 20, 1935, 52, "SAMPLE CLINIC John Doe", "left", 13),
    ],
    # FO 해외(영문) 매뉴얼 — 엑셀 업로드 (1941x537, 정상 1행+검증실패 1행). 계정 배지만 교체
    "fo-en-testexcelupload.png": [
        (1624, 20, 1885, 52, "SAMPLE CLINIC John Doe", "left", 13),
    ],
    # FO 해외(영문) 매뉴얼 — 공지 목록 (빈 목록은 국내 fo-notice.jpg와 동일한 정책). 계정 배지만 교체
    "fo-en-notice.png": [
        (1620, 20, 1845, 48, "SAMPLE CLINIC John Doe", "left", 13),
    ],
    "bo-dashboard.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-customer-detail.jpg": [
        (160, 38, 400, 60, FAKE_DATA["cust_name"], "left", 18),
        (1000, 124, 1250, 140, FAKE_DATA["cust_name"], "left", 13),
        (1000, 146, 1250, 162, "GC 지놈랩", "left", 13),
        (1000, 168, 1250, 184, FAKE_DATA["cust_name"], "left", 13),
        (315, 124, 400, 140, "Y01ABC", "left", 13),
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-charge-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-charge-approve-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-testcode-mapping-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-customer-status.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-ms-search.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-customer-charge-analysis.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-customer-yearly-sales.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-testrequest-register.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-excel-request.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-link-request-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-testrequest-search-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-testmanage-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-patient-delete-list.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-consent-search-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-test-cancel-status.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-customer-addinfo-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-lims-fail-list.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-testitem.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-testcode-category.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-testdocument.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-specimen-container.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-specimen.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-testreference.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-department-test.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-department-test-class.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-testcode-status.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-worklist.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-testresult-empty.jpg": [
        (1481, 5, 1534, 26, "테스트관리자", "center", 12),
    ],
    "bo-testresult-list.jpg": [
        (1428, 6, 1510, 34, "테스트관리자", "center", 13),
    ],
    "bo-testresult-report.jpg": [
        (1428, 6, 1510, 34, "테스트관리자", "center", 13),
    ],
    "bo-testresult-longtext.jpg": [
        (1428, 6, 1510, 34, "테스트관리자", "center", 13),
    ],
    "bo-billing-domestic-list.jpg": [
        (1483, 4, 1550, 26, "테스트관리자", "center", 13),
        (243, 217, 280, 229, "Y01ABC", "left", 12),
        (290, 217, 362, 229, FAKE_DATA["cust_name"], "left", 12),
        (520, 216, 600, 229, "1,100,000", "right", 12),
        (612, 216, 683, 229, "1,000,000", "right", 12),
        (697, 216, 748, 229, "100,000", "right", 12),
        (777, 216, 846, 229, "1,100,000", "right", 12),
        (1243, 217, 1300, 229, "0000000001", "left", 12),
        (520, 239, 600, 252, "1,100,000", "right", 12),
        (612, 239, 683, 252, "1,000,000", "right", 12),
        (697, 239, 748, 252, "100,000", "right", 12),
        (777, 239, 846, 252, "1,100,000", "right", 12),
    ],
    "bo-billing-overseas-empty.jpg": [
        (1483, 4, 1550, 26, "테스트관리자", "center", 13),
    ],
    "bo-billing-deposit-empty.jpg": [
        (1483, 4, 1550, 26, "테스트관리자", "center", 13),
    ],
    "bo-billing-estimate-empty.jpg": [
        (1483, 4, 1550, 26, "테스트관리자", "center", 13),
    ],
    "bo-billing-cardinfo.jpg": [
        (1483, 4, 1550, 26, "테스트관리자", "center", 13),
    ],
    "bo-billing-bankinfo.jpg": [
        (465, 181, 560, 194, "110-223344-5566", "center", 12),
        (465, 204, 560, 217, "550-998877-6655", "center", 12),
        (1483, 4, 1550, 26, "테스트관리자", "center", 13),
    ],
    "bo-billing-status-empty.jpg": [
        (1483, 4, 1550, 26, "테스트관리자", "center", 13),
    ],
    "bo-billing-overseas-closed.jpg": [
        (232, top, 278, top + 13, FAKE_CUST_CODES[i], "left", 12)
        for i, top in enumerate([216, 240, 263, 285, 307, 330, 352, 374])
    ]
    + [
        (280, top, 460, top + 13, FAKE_CUST_NAMES[i], "left", 12)
        for i, top in enumerate([216, 240, 263, 285, 307, 330, 352, 374])
    ]
    + [
        (500, top, 630, top + 13, amt, "right", 12)
        for top, amt in zip(
            [216, 240, 263, 285, 307, 330, 352, 374],
            ["300,000", "250,000", "1,800,000", "9,500,000",
             "550,000", "480,000", "3,200,000", "1,200,000"],
        )
    ]
    + [
        (670, top, 800, top + 13, amt, "right", 12)
        for top, amt in zip(
            [216, 240, 263, 285, 307, 330, 352, 374],
            ["300,000", "250,000", "1,800,000", "9,500,000",
             "550,000", "480,000", "3,200,000", "1,200,000"],
        )
    ]
    + [
        (500, 386, 630, 399, "17,280,000", "right", 12),
        (670, 386, 800, 399, "17,280,000", "right", 12),
        (1490, 4, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-customer-list.jpg": [
        (262, round(210 + i * 22.7), 785, round(237 + i * 22.7), FAKE_CUST_NAMES[i], "center", 12)
        for i in range(len(FAKE_CUST_NAMES))
    ]
    + [
        (203, round(210 + i * 22.7), 258, round(237 + i * 22.7), FAKE_CUST_CODES[i], "center", 12)
        for i in range(len(FAKE_CUST_CODES))
    ]
    + [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sales-target-empty.jpg": [
        (1487, 4, 1552, 26, "테스트관리자", "center", 13),
    ],
    "bo-sales-byitem.jpg": [
        (1487, 4, 1552, 26, "테스트관리자", "center", 13),
    ],
    "bo-sales-bycustomer-empty.jpg": [
        (1487, 4, 1552, 26, "테스트관리자", "center", 13),
    ],
    "bo-sales-byregion-empty.jpg": [
        (1487, 4, 1552, 26, "테스트관리자", "center", 13),
    ],
    "bo-sales-exrate.jpg": [
        (1487, 4, 1552, 26, "테스트관리자", "center", 13),
    ],
    "bo-sales-labsclosing-empty.jpg": [
        (1487, 4, 1552, 26, "테스트관리자", "center", 13),
    ],
    "bo-sys-syscode.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-bizcode.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-bizcodedata.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-menu.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-roleauth.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-featureauth.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-usermenuauth-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-smslog-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-batchjob.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-batchresult.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-notice-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-template.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-alert-empty.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-useractivitylog.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-holiday.jpg": [
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-accesslog.jpg": [
        (285, 195, 325, 207, "999001", "center", 12),
        (285, 216, 325, 228, "999002", "center", 12),
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-user.jpg": [
        (255, 306, 300, 322, "999011", "center", 12),
        (378, 306, 412, 322, "김*수", "center", 12),
        (890, 306, 1000, 322, "test0011@gccorp.com", "center", 12),
        (1160, 306, 1240, 322, "010-1111-2222", "center", 12),
        (255, 442, 300, 459, "999012", "center", 12),
        (378, 442, 412, 459, "이*훈", "center", 12),
        (890, 442, 1000, 459, "test0012@gccorp.com", "center", 12),
        (1160, 442, 1240, 459, "010-2222-3333", "center", 12),
        (255, 460, 300, 478, "999013", "center", 12),
        (378, 460, 412, 478, "박*영", "center", 12),
        (890, 460, 1000, 478, "test0013@gccorp.com", "center", 12),
        (1160, 460, 1240, 478, "010-3333-4444", "center", 12),
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "bo-sys-department.jpg": [
        (455, 300, 505, 311, "999999", "center", 12),
        (550, 300, 580, 311, "김*수", "center", 12),
        (785, 300, 905, 311, "test0001@gccorp.com", "center", 12),
        (935, 300, 1020, 311, "010-1234-5678", "center", 12),
        (1487, 5, 1552, 25, "테스트관리자", "center", 13),
    ],
    "fo-testrequest-overseas-list.jpg": [
        (1195, 8, 1352, 29, "Sample DNA (HK) Ltd", "left", 13),
    ],
    "fo-testrequest-overseas-barcode.jpg": [
        (1195, 8, 1352, 29, "Sample DNA (HK) Ltd", "left", 13),
        (455, 342, 540, 354, "SAMPLE NAME", "left", 11),
        (1145, 340, 1222, 352, "2000-01-01", "left", 11),
        (745, 424, 802, 436, "SAMPLE NAME", "left", 11),
    ],
}


def sample_background(im, box):
    """Sample a background color just outside the left edge of the box,
    vertically centered, so the patch blends with the row's real background
    (striped tables, alternating row colors, etc.) instead of a fixed gray."""
    x0, y0, x1, y1 = box
    sample_x = max(0, x0 - 3)
    sample_y = min(im.height - 1, max(0, (y0 + y1) // 2))
    return im.getpixel((sample_x, sample_y))


def draw_overlay(im, box, text, align="left", font_size=None):
    x0, y0, x1, y1 = box
    x0 = max(0, x0); y0 = max(0, y0)
    x1 = min(im.width, x1); y1 = min(im.height, y1)
    if x1 <= x0 or y1 <= y0:
        return

    bg = sample_background(im, (x0, y0, x1, y1))
    draw = ImageDraw.Draw(im)
    draw.rectangle((x0, y0, x1 - 1, y1 - 1), fill=bg)

    box_h = y1 - y0
    if font_size is not None:
        size = font_size
    else:
        # Auto-size fallback: real UI text is usually much smaller than the
        # row height it sits in, so this is deliberately conservative. Pass
        # an explicit font_size (matched to the screenshot's real font) for
        # a look that's consistent with untouched columns.
        size = max(10, int(box_h * 0.42))
    font = get_font(size)

    bbox = draw.textbbox((0, 0), text, font=font)
    text_w = bbox[2] - bbox[0]
    text_h = bbox[3] - bbox[1]

    # Shrink font if the text is wider than the box (approximate binary step-down).
    while text_w > (x1 - x0 - 6) and size > 8:
        size -= 1
        font = get_font(size)
        bbox = draw.textbbox((0, 0), text, font=font)
        text_w = bbox[2] - bbox[0]
        text_h = bbox[3] - bbox[1]

    ty = y0 + (box_h - text_h) // 2 - bbox[1]
    if align == "right":
        tx = x1 - text_w - 4
    elif align == "center":
        tx = x0 + (x1 - x0 - text_w) // 2
    else:
        tx = x0 + 2

    # Pick readable text color against the sampled background (simple luminance check).
    luminance = 0.299 * bg[0] + 0.587 * bg[1] + 0.114 * bg[2]
    text_color = (30, 35, 45) if luminance > 140 else (235, 237, 240)
    draw.text((tx, ty), text, font=font, fill=text_color)


def process(fname, boxes):
    src = os.path.join(SRC_DIR, fname)
    if not os.path.exists(src):
        print("MISSING SRC", fname)
        return
    if fname.startswith("bo-"):
        dst_dir = os.path.join(ASSETS_DIR, "bo")
    elif fname.startswith("fo-en-"):
        dst_dir = os.path.join(ASSETS_DIR, "fo-en")
    elif fname.startswith("fo-"):
        dst_dir = os.path.join(ASSETS_DIR, "fo")
    else:
        dst_dir = ASSETS_DIR
    os.makedirs(dst_dir, exist_ok=True)
    # raw 원본이 png여도 산출물은 매뉴얼이 참조하는 jpg로 통일
    dst = os.path.join(dst_dir, os.path.splitext(fname)[0] + ".jpg")

    im = Image.open(src).convert("RGB")
    for box in boxes:
        x0, y0, x1, y1, text, align = box[:6]
        font_size = box[6] if len(box) > 6 else None
        draw_overlay(im, (x0, y0, x1, y1), text, align, font_size)
    im.save(dst, quality=92)
    print("done", fname)


if __name__ == "__main__":
    for fname, boxes in OVERLAYS.items():
        process(fname, boxes)
