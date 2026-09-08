"""
API 명세서 생성 스크립트
Kotlin Controller 파일 파싱 → 서비스별 Excel 생성
"""
import re
import glob
import os
from openpyxl import Workbook
from openpyxl.styles import PatternFill, Font, Alignment, Border, Side
from openpyxl.utils import get_column_letter

BASE_PATH = r"C:\Users\gcgn\IdeaProjects\ailis\ailis"

SERVICES = [
    "base-service",
    "data-coll-service",
    "fo-base-service",
    "fo-sales-service",
    "fo-tst-service",
    "req-service",
    "sales-service",
    "test-service",
]

HTTP_METHODS = {
    "GetMapping":    "GET",
    "PostMapping":   "POST",
    "PutMapping":    "PUT",
    "DeleteMapping": "DELETE",
    "PatchMapping":  "PATCH",
    "RequestMapping": "ANY",
}

# ── 스타일 ─────────────────────────────────────────────────
C_NAVY  = "1F3864"
C_BLUE  = "2E75B6"
C_GREEN = "375623"
C_LBLUE = "D6E4F0"
C_ALT   = "EBF3FB"
C_WHITE = "FFFFFF"
C_BORD  = "B0C4DE"

METHOD_COLORS = {
    "GET":    ("EBF5FB", "1A5276"),
    "POST":   ("EAFAF1", "1E8449"),
    "PUT":    ("FEF9E7", "9A7D0A"),
    "DELETE": ("FDEDEC", "922B21"),
    "PATCH":  ("F5EEF8", "6C3483"),
    "ANY":    ("F2F3F4", "566573"),
}

def _side(style="thin", color=C_BORD):
    return Side(style=style, color=color)

BORDER = Border(left=_side(), right=_side(), top=_side(), bottom=_side())

def _fill(color):   return PatternFill("solid", fgColor=color)
def _font(bold=False, color="000000", size=9):
    return Font(bold=bold, color=color, size=size, name="맑은 고딕")

ALIGN_C = Alignment(horizontal="center", vertical="center", wrap_text=False)
ALIGN_L = Alignment(horizontal="left",   vertical="center", wrap_text=True)


# ── 파싱 유틸 ──────────────────────────────────────────────

def _extract_annotation_value(text, key):
    """@Xxx(key = "value") 또는 @Xxx("value") 에서 값 추출"""
    # key = "..." or key = """..."""
    m = re.search(rf'{key}\s*=\s*"""([\s\S]*?)"""', text)
    if m:
        return m.group(1).strip()
    m = re.search(rf'{key}\s*=\s*"([^"]*)"', text)
    if m:
        return m.group(1).strip()
    return ""


def _extract_first_string(text):
    """@Annotation("value") 첫 번째 문자열 인수 추출"""
    m = re.search(r'"([^"]*)"', text)
    return m.group(1) if m else ""


def _extract_paths(annotation_text):
    """매핑 어노테이션에서 경로 목록 추출"""
    # value = ["/a", "/b"] 또는 "/a" 또는 없음
    arr = re.search(r'value\s*=\s*\[([^\]]*)\]', annotation_text)
    if arr:
        return [p.strip().strip('"') for p in arr.group(1).split(',') if p.strip()]
    single = re.search(r'(?:value\s*=\s*)?"/([^"]*)"', annotation_text)
    if single:
        return ["/" + single.group(1)]
    plain = re.search(r'"(/[^"]*)"', annotation_text)
    if plain:
        return [plain.group(1)]
    return [""]


def parse_controller(filepath):
    with open(filepath, encoding="utf-8") as f:
        content = f.read()

    # ── 클래스 레벨 ───────────────────────────────────────
    tag_m = re.search(r'@Tag\s*\(([^)]*(?:\([^)]*\)[^)]*)*)\)', content, re.DOTALL)
    tag_name = _extract_annotation_value(tag_m.group(1), "name") if tag_m else ""
    tag_desc = _extract_annotation_value(tag_m.group(1), "description") if tag_m else ""

    base_m = re.search(r'@RequestMapping\s*\(([^)]*)\)', content, re.DOTALL)
    base_paths = _extract_paths(base_m.group(1)) if base_m else [""]

    is_inner = os.path.basename(filepath).endswith("InnerController.kt")

    # ── 메서드 레벨 ───────────────────────────────────────
    # 메서드 블록을 어노테이션 + 함수 선언 단위로 쪼개기
    # @XxxMapping ~ fun yyy( 패턴
    method_pattern = re.compile(
        r'(@(?:Get|Post|Put|Delete|Patch|Request)Mapping(?:\s*\([^)]*\))?)\s*'
        r'(?:@[^\n]+\n\s*)*'
        r'(?:(@Operation\s*\([\s\S]*?\))\s*)?'
        r'(?:@[^\n]+\n\s*)*'
        r'(?:(?:override|suspend|fun|\s)+fun\s+(\w+))',
        re.DOTALL
    )

    # 더 단순하고 정확한 접근: 줄 단위 파싱
    apis = []
    lines = content.splitlines()
    i = 0
    while i < len(lines):
        line = lines[i].strip()

        # @XxxMapping 탐지
        mapping_match = re.match(r'@(Get|Post|Put|Delete|Patch|Request)Mapping(.*)?$', line)
        if not mapping_match:
            i += 1
            continue

        http_verb = HTTP_METHODS.get(mapping_match.group(1) + "Mapping", "ANY")
        mapping_anno = mapping_match.group(2) or ""

        # 괄호가 닫히지 않은 경우 다음 줄까지 읽기
        j = i
        while mapping_anno.count('(') > mapping_anno.count(')') and j < len(lines) - 1:
            j += 1
            mapping_anno += " " + lines[j].strip()
        method_paths = _extract_paths(mapping_anno)

        # 이후 줄에서 @Operation 과 fun 선언 찾기
        summary = ""
        description = ""
        fun_name = ""
        k = j + 1
        while k < min(j + 20, len(lines)):
            l = lines[k].strip()
            if l.startswith("@Operation"):
                op_block = l
                while op_block.count('(') > op_block.count(')') and k < len(lines) - 1:
                    k += 1
                    op_block += " " + lines[k].strip()
                summary = _extract_annotation_value(op_block, "summary")
                description = _extract_annotation_value(op_block, "description")
                # description 정리
                description = re.sub(r'\s+', ' ', description).strip()
            fun_m = re.match(r'(?:override\s+)?(?:suspend\s+)?fun\s+(\w+)\s*\(', l)
            if fun_m:
                fun_name = fun_m.group(1)
                break
            k += 1

        for base_path in base_paths:
            for method_path in method_paths:
                full_path = (base_path.rstrip("/") + "/" + method_path.lstrip("/")).rstrip("/")
                if not full_path:
                    full_path = "/"
                apis.append({
                    "tag_name":    tag_name,
                    "tag_desc":    tag_desc,
                    "http_method": http_verb,
                    "path":        full_path,
                    "summary":     summary,
                    "description": description,
                    "fun_name":    fun_name,
                    "is_inner":    is_inner,
                })
        i = j + 1

    return apis


# ── Excel 생성 ─────────────────────────────────────────────

def write_index_sheet(ws, service_name, controller_list):
    ws.title = "목차"
    ws.column_dimensions["A"].width = 6
    ws.column_dimensions["B"].width = 40
    ws.column_dimensions["C"].width = 40
    ws.column_dimensions["D"].width = 10
    ws.column_dimensions["E"].width = 8

    ws.merge_cells("A1:E1")
    c = ws["A1"]
    c.value = f"{service_name}  API 명세서"
    c.fill = _fill(C_NAVY)
    c.font = _font(bold=True, color=C_WHITE, size=13)
    c.alignment = ALIGN_C
    c.border = BORDER
    ws.row_dimensions[1].height = 30

    headers = ["No", "컨트롤러", "Tag 설명", "API 수", "Inner"]
    for ci, h in enumerate(headers, 1):
        c = ws.cell(row=2, column=ci, value=h)
        c.fill = _fill(C_BLUE)
        c.font = _font(bold=True, color=C_WHITE)
        c.alignment = ALIGN_C
        c.border = BORDER
    ws.row_dimensions[2].height = 17

    for idx, (ctrl_name, tag_desc, api_count, is_inner) in enumerate(controller_list, 1):
        row = idx + 2
        fill = _fill(C_WHITE) if idx % 2 else _fill(C_ALT)
        for ci, val in enumerate([idx, ctrl_name, tag_desc, api_count, "Y" if is_inner else ""], 1):
            c = ws.cell(row=row, column=ci, value=val)
            c.fill = fill
            c.font = _font(size=9)
            c.alignment = ALIGN_C if ci in (1, 4, 5) else ALIGN_L
            c.border = BORDER
        ws.row_dimensions[row].height = 15


def write_controller_sheet(wb, ctrl_name, tag_name, tag_desc, apis, is_inner):
    sheet_name = (ctrl_name[:28] + ("(I)" if is_inner else ""))[:31]
    ws = wb.create_sheet(title=sheet_name)

    # 컨트롤러 헤더
    ws.merge_cells("A1:G1")
    c = ws["A1"]
    c.value = f"  {ctrl_name}"
    c.fill = _fill(C_NAVY)
    c.font = _font(bold=True, color=C_WHITE, size=11)
    c.alignment = ALIGN_L
    c.border = BORDER
    ws.row_dimensions[1].height = 22

    ws.merge_cells("A2:G2")
    c = ws["A2"]
    c.value = f"  {tag_desc or tag_name or '(설명 없음)'}"
    c.fill = _fill(C_LBLUE)
    c.font = _font(color=C_NAVY, size=9)
    c.alignment = ALIGN_L
    c.border = BORDER
    ws.row_dimensions[2].height = 16

    # 컬럼 헤더
    headers   = ["No", "Method", "URL", "Summary", "Description", "Function", "비고"]
    col_widths = [5,    9,        45,    28,         45,            28,         12   ]
    for ci, (h, w) in enumerate(zip(headers, col_widths), 1):
        c = ws.cell(row=3, column=ci, value=h)
        c.fill = _fill(C_BLUE)
        c.font = _font(bold=True, color=C_WHITE)
        c.alignment = ALIGN_C
        c.border = BORDER
        ws.column_dimensions[get_column_letter(ci)].width = w
    ws.row_dimensions[3].height = 17

    for idx, api in enumerate(apis):
        row = idx + 4
        bg, fg = METHOD_COLORS.get(api["http_method"], ("F2F3F4", "566573"))
        base_fill = _fill(C_WHITE) if idx % 2 == 0 else _fill(C_ALT)

        row_data = [
            idx + 1,
            api["http_method"],
            api["path"],
            api["summary"],
            api["description"],
            api["fun_name"],
            "",
        ]
        for ci, val in enumerate(row_data, 1):
            c = ws.cell(row=row, column=ci, value=val)
            c.border = BORDER
            if ci == 2:  # Method 셀은 메서드별 색상
                c.fill = _fill(bg)
                c.font = _font(bold=True, color=fg, size=9)
                c.alignment = ALIGN_C
            else:
                c.fill = base_fill
                c.font = _font(size=9)
                c.alignment = ALIGN_C if ci == 1 else ALIGN_L
        ws.row_dimensions[row].height = 15

    ws.freeze_panes = "A4"


def process_service(service):
    service_path = os.path.join(BASE_PATH, service)
    pattern = os.path.join(service_path, "**", "*Controller.kt")
    files = glob.glob(pattern, recursive=True)

    if not files:
        print(f"  [{service}] 컨트롤러 없음, 스킵")
        return

    print(f"\n[{service}] {len(files)}개 컨트롤러 처리 중...")

    wb = Workbook()
    ws_index = wb.active
    controller_list = []

    for filepath in sorted(files):
        ctrl_name = os.path.basename(filepath).replace(".kt", "")
        apis = parse_controller(filepath)
        if not apis:
            print(f"  {ctrl_name} → API 없음, 스킵")
            continue

        is_inner = ctrl_name.endswith("InnerController")
        tag_name = apis[0]["tag_name"]
        tag_desc = apis[0]["tag_desc"]

        print(f"  {ctrl_name} → {len(apis)}개 API")
        controller_list.append((ctrl_name, tag_desc or tag_name, len(apis), is_inner))
        write_controller_sheet(wb, ctrl_name, tag_name, tag_desc, apis, is_inner)

    write_index_sheet(ws_index, service, controller_list)

    out = f"{service}_api_spec.xlsx"
    wb.save(out)
    print(f"  → 저장: {out}")


def main():
    for service in SERVICES:
        process_service(service)
    print("\n✓ 완료")


if __name__ == "__main__":
    main()
