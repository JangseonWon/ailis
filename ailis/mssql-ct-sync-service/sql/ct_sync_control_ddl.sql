-- ============================================================
-- base_scm.ct_sync_control DDL
-- MSSQL Change Tracking 동기화 제어 테이블
-- ============================================================

CREATE TABLE IF NOT EXISTS base_scm.ct_sync_control
(
    table_name        VARCHAR(100)             NOT NULL,
    sync_group        VARCHAR(50)              NOT NULL,
    enabled           BOOLEAN                  NOT NULL DEFAULT false,
    last_sync_version BIGINT,
    last_sync_at      TIMESTAMP WITH TIME ZONE,
    baseline_version  BIGINT,
    baseline_at       TIMESTAMP WITH TIME ZONE,
    baseline_row_cnt  BIGINT,
    last_error        VARCHAR(500),
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),

    CONSTRAINT ct_sync_control_pkey PRIMARY KEY (table_name, sync_group)
);

COMMENT ON TABLE  base_scm.ct_sync_control                   IS 'MSSQL CT 동기화 제어';
COMMENT ON COLUMN base_scm.ct_sync_control.table_name        IS 'MSSQL 원본 테이블명';
COMMENT ON COLUMN base_scm.ct_sync_control.sync_group        IS '동기화 그룹 (PRE_LAUNCH / LIMS_BYPASS / MED_FOUND / OVERSEAS / EXTERNAL / MANUAL)';
COMMENT ON COLUMN base_scm.ct_sync_control.enabled           IS '폴링 활성화 여부 (베이스라인 완료 후 true)';
COMMENT ON COLUMN base_scm.ct_sync_control.last_sync_version IS '마지막 동기화 CT 버전';
COMMENT ON COLUMN base_scm.ct_sync_control.last_sync_at      IS '마지막 동기화 시각';
COMMENT ON COLUMN base_scm.ct_sync_control.baseline_version  IS '베이스라인 시점 CT 버전';
COMMENT ON COLUMN base_scm.ct_sync_control.baseline_at       IS '베이스라인 완료 시각';
COMMENT ON COLUMN base_scm.ct_sync_control.baseline_row_cnt  IS '베이스라인 적재 행수';
COMMENT ON COLUMN base_scm.ct_sync_control.last_error        IS '마지막 오류 메시지 (정상 시 NULL)';
COMMENT ON COLUMN base_scm.ct_sync_control.updated_at        IS '레코드 갱신 시각';

-- ============================================================
-- 초기 데이터 (enabled=false, 베이스라인 실행 후 자동으로 true 전환)
-- ============================================================

INSERT INTO base_scm.ct_sync_control (table_name, sync_group, enabled)
VALUES
    -- LIMS_BYPASS (결과 연동 관련)
    ('GeneDataResult',          'LIMS_BYPASS', false),
    ('LabRegFile',              'LIMS_BYPASS', false),
    ('LabRegResult',            'LIMS_BYPASS', false),
    ('LabRegUrl',               'LIMS_BYPASS', false),

    -- 의뢰 관련 (카테고리별 분리 — 병행 시 독립 on/off 가능)
    ('LabRegInfo',              'MED_FOUND',   false),
    ('LabRegInfo',              'OVERSEAS',    false),
    ('LabRegInfo',              'EXTERNAL',    false),
    ('LabRegInfo',              'MANUAL',      false),
    ('LabRegOrder',             'MED_FOUND',   false),
    ('LabRegOrder',             'OVERSEAS',    false),
    ('LabRegOrder',             'EXTERNAL',    false),
    ('LabRegOrder',             'MANUAL',      false),
    ('LabRegSample',            'MED_FOUND',   false),
    ('LabRegSample',            'OVERSEAS',    false),
    ('LabRegSample',            'EXTERNAL',    false),
    ('LabRegSample',            'MANUAL',      false),
    ('LabRegTest',              'MED_FOUND',   false),
    ('LabRegTest',              'OVERSEAS',    false),
    ('LabRegTest',              'EXTERNAL',    false),
    ('LabRegTest',              'MANUAL',      false),
    ('LabTransTotalCustomData', 'MED_FOUND',   false),
    ('LabTransTotalCustomData', 'OVERSEAS',    false),
    ('LabTransTotalCustomData', 'EXTERNAL',    false),
    ('LabTransTotalCustomData', 'MANUAL',      false),

    -- PARALLEL (기타 실시간)
    ('ProgCompOrderChange',     'PARALLEL',    false),

    -- PRE_LAUNCH (코드성 / 오픈 전 동기화)
    -- ※ 베이스라인 순서 주의: ProgCompCode 먼저 실행 → ProgCompSubCode (동일 테이블 scs_cust_mst 공유, SubCode는 TRUNCATE 안 함)
    ('LabOrderPrice',           'PRE_LAUNCH',  false),
    ('LabReportCustom',         'PRE_LAUNCH',  false),
    ('LabTestCode',             'PRE_LAUNCH',  false),
    ('LabTransMatchCode',       'PRE_LAUNCH',  false),
    ('ProgCompCode',            'PRE_LAUNCH',  false),
    ('ProgCompPriceExtra',      'PRE_LAUNCH',  false),
    ('ProgCompSubCode',         'PRE_LAUNCH',  false),
    ('ProgSendTotalSMSLog',     'PRE_LAUNCH',  false),

    -- 승인 이력 (ProgCompOrderChange 승인 로그 → scs_appr_info)
    ('ProgCompOrderChangeApprovalLog', 'PRE_LAUNCH', false),

    -- 사용자 마스터 (ProgMember → cco_user, 베이스라인 전용)
    -- 후행: sql/cco_user_restore.sql 수동 실행 (TOBE 전용 계정 복원)
    ('ProgMember', 'PRE_LAUNCH', false)

ON CONFLICT (table_name, sync_group) DO NOTHING;
