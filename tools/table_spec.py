"""
테이블 명세서 생성 스크립트
스키마별 Excel 파일 생성 / 테이블별 시트
"""
import psycopg2
from openpyxl import Workbook
from openpyxl.styles import PatternFill, Font, Alignment, Border, Side
from openpyxl.utils import get_column_letter

DB_CONFIG = {
    "host": "172.19.207.210",
    "port": 30432,
    "dbname": "ailis",
    "user": "ailis_user",
    "password": "ailis!2025",
}

TARGET_SCHEMAS = ["base_scm", "sales_scm", "tst_scm"]

# ── 컬러 팔레트 ───────────────────────────────────────────
C_NAVY   = "1F3864"   # 헤더 배경
C_BLUE   = "2E75B6"   # 컬럼헤더 배경
C_LBLUE  = "D6E4F0"   # 테이블 정보 행 배경
C_ALT    = "EBF3FB"   # 짝수 행 배경
C_WHITE  = "FFFFFF"
C_BORDER = "B0C4DE"
C_TEXT   = "1F3864"   # 진한 글자색

def _side(style="thin", color=C_BORDER):
    return Side(style=style, color=color)

BORDER = Border(
    left=_side(), right=_side(), top=_side(), bottom=_side()
)
BORDER_THICK_BOTTOM = Border(
    left=_side(), right=_side(), top=_side(), bottom=_side("medium", C_NAVY)
)

def _fill(color):
    return PatternFill("solid", fgColor=color)

def _font(bold=False, color="000000", size=9, italic=False):
    return Font(bold=bold, color=color, size=size, italic=italic, name="맑은 고딕")

ALIGN_CENTER = Alignment(horizontal="center", vertical="center", wrap_text=False)
ALIGN_LEFT   = Alignment(horizontal="left",   vertical="center", wrap_text=False)
ALIGN_LEFT_W = Alignment(horizontal="left",   vertical="center", wrap_text=True)


def fetch_tables(cur, schema):
    cur.execute("""
        SELECT
            t.table_name,
            COALESCE(obj_description(pc.oid), '') AS table_comment
        FROM information_schema.tables t
        JOIN pg_class      pc ON pc.relname  = t.table_name
        JOIN pg_namespace  pn ON pn.oid      = pc.relnamespace
                              AND pn.nspname  = t.table_schema
        WHERE t.table_type   = 'BASE TABLE'
          AND t.table_schema = %s
        ORDER BY t.table_name
    """, (schema,))
    return cur.fetchall()


def fetch_columns(cur, schema, table):
    cur.execute("""
        SELECT
            c.ordinal_position,
            c.column_name,
            CASE
                WHEN c.data_type = 'character varying'
                    THEN 'VARCHAR(' || c.character_maximum_length || ')'
                WHEN c.data_type = 'character'
                    THEN 'CHAR(' || c.character_maximum_length || ')'
                WHEN c.data_type = 'numeric'
                    THEN CASE
                        WHEN c.numeric_precision IS NOT NULL
                        THEN 'NUMERIC(' || c.numeric_precision || ',' || COALESCE(c.numeric_scale::text,'0') || ')'
                        ELSE 'NUMERIC' END
                ELSE UPPER(c.data_type)
            END                                          AS data_type,
            CASE WHEN c.is_nullable = 'NO' THEN 'N' ELSE 'Y' END AS nullable,
            COALESCE(c.column_default, '')               AS col_default,
            COALESCE(pgd.description, '')                AS col_comment,
            EXISTS (
                SELECT 1 FROM information_schema.key_column_usage kcu
                JOIN information_schema.table_constraints tc
                  ON tc.constraint_name = kcu.constraint_name
                 AND tc.table_schema    = kcu.table_schema
                WHERE tc.constraint_type = 'PRIMARY KEY'
                  AND kcu.table_schema   = c.table_schema
                  AND kcu.table_name     = c.table_name
                  AND kcu.column_name    = c.column_name
            ) AS is_pk
        FROM information_schema.columns c
        JOIN pg_class     pc ON pc.relname  = c.table_name
        JOIN pg_namespace pn ON pn.oid      = pc.relnamespace
                             AND pn.nspname  = c.table_schema
        LEFT JOIN pg_description pgd
               ON pgd.objoid    = pc.oid
              AND pgd.objsubid  = c.ordinal_position
        WHERE c.table_schema = %s
          AND c.table_name   = %s
        ORDER BY c.ordinal_position
    """, (schema, table))
    return cur.fetchall()


def write_index_sheet(ws, schema, table_rows):
    """목차 시트"""
    ws.title = "목차"

    # 타이틀
    ws.merge_cells("A1:D1")
    tc = ws["A1"]
    tc.value = f"{schema}  테이블 명세서"
    tc.fill = _fill(C_NAVY)
    tc.font = _font(bold=True, color=C_WHITE, size=13)
    tc.alignment = ALIGN_CENTER
    tc.border = BORDER
    ws.row_dimensions[1].height = 30

    # 헤더
    headers = ["No", "테이블명", "설명", "컬럼수"]
    widths  = [6, 35, 45, 8]
    for ci, (h, w) in enumerate(zip(headers, widths), 1):
        c = ws.cell(row=2, column=ci, value=h)
        c.fill = _fill(C_BLUE)
        c.font = _font(bold=True, color=C_WHITE, size=9)
        c.alignment = ALIGN_CENTER
        c.border = BORDER
        ws.column_dimensions[get_column_letter(ci)].width = w
    ws.row_dimensions[2].height = 17

    for idx, (table_name, comment, col_count) in enumerate(table_rows, 1):
        row = idx + 2
        fill = _fill(C_WHITE) if idx % 2 else _fill(C_ALT)
        for ci, val in enumerate([idx, table_name, comment, col_count], 1):
            c = ws.cell(row=row, column=ci, value=val)
            c.fill = fill
            c.font = _font(size=9)
            c.alignment = ALIGN_CENTER if ci in (1, 4) else ALIGN_LEFT
            c.border = BORDER
        ws.row_dimensions[row].height = 15


def write_table_sheet(wb, schema, table_name, comment, columns):
    """테이블별 시트"""
    sheet_name = table_name[:31]  # Excel 시트명 31자 제한
    ws = wb.create_sheet(title=sheet_name)

    # ── 테이블 정보 헤더 ──────────────────────────────────
    # 행1: 테이블명 타이틀
    ws.merge_cells("A1:G1")
    c = ws["A1"]
    c.value = f"  {schema}.{table_name}"
    c.fill = _fill(C_NAVY)
    c.font = _font(bold=True, color=C_WHITE, size=11)
    c.alignment = ALIGN_LEFT
    c.border = BORDER
    ws.row_dimensions[1].height = 22

    # 행2: 테이블 설명
    ws.merge_cells("A2:G2")
    c = ws["A2"]
    c.value = f"  {comment}" if comment else "  (설명 없음)"
    c.fill = _fill(C_LBLUE)
    c.font = _font(italic=bool(not comment), color=C_TEXT, size=9)
    c.alignment = ALIGN_LEFT
    c.border = BORDER_THICK_BOTTOM
    ws.row_dimensions[2].height = 16

    # ── 컬럼 헤더 ─────────────────────────────────────────
    col_headers = ["No", "PK", "컬럼명", "데이터타입", "NULL", "기본값", "설명"]
    col_widths   = [5,    5,    30,       18,           7,      22,      35  ]
    for ci, (h, w) in enumerate(zip(col_headers, col_widths), 1):
        c = ws.cell(row=3, column=ci, value=h)
        c.fill = _fill(C_BLUE)
        c.font = _font(bold=True, color=C_WHITE, size=9)
        c.alignment = ALIGN_CENTER
        c.border = BORDER
        ws.column_dimensions[get_column_letter(ci)].width = w
    ws.row_dimensions[3].height = 17

    # ── 컬럼 데이터 ───────────────────────────────────────
    for idx, (pos, col_name, data_type, nullable, default, col_comment, is_pk) in enumerate(columns):
        row = idx + 4
        fill = _fill(C_WHITE) if idx % 2 == 0 else _fill(C_ALT)
        row_data = [
            pos,
            "●" if is_pk else "",
            col_name,
            data_type,
            nullable,
            default,
            col_comment,
        ]
        for ci, val in enumerate(row_data, 1):
            c = ws.cell(row=row, column=ci, value=val)
            c.fill = fill
            c.font = _font(
                size=9,
                bold=(ci == 3 and is_pk),
                color=("C00000" if ci == 2 and is_pk else "000000"),
            )
            c.alignment = ALIGN_CENTER if ci in (1, 2, 4, 5) else ALIGN_LEFT_W
            c.border = BORDER
        ws.row_dimensions[row].height = 15

    ws.freeze_panes = "A4"


def process_schema(cur, schema):
    print(f"\n[{schema}] 처리 중...")
    tables = fetch_tables(cur, schema)
    if not tables:
        print(f"  → 테이블 없음, 스킵")
        return

    wb = Workbook()
    ws_index = wb.active

    table_rows_for_index = []
    for table_name, comment in tables:
        columns = fetch_columns(cur, schema, table_name)
        print(f"  {table_name} ({len(columns)}컬럼)")
        table_rows_for_index.append((table_name, comment, len(columns)))
        write_table_sheet(wb, schema, table_name, comment, columns)

    write_index_sheet(ws_index, schema, table_rows_for_index)

    out = f"{schema}_table_spec.xlsx"
    wb.save(out)
    print(f"  → 저장: {out}")


def main():
    print("DB 연결 중...")
    conn = psycopg2.connect(**DB_CONFIG)
    cur = conn.cursor()

    for schema in TARGET_SCHEMAS:
        process_schema(cur, schema)

    cur.close()
    conn.close()
    print("\n✓ 완료")


if __name__ == "__main__":
    main()
