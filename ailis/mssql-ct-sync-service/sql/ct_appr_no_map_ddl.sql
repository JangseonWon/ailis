-- ============================================================
-- sales_scm.ct_appr_no_map DDL
-- ProgCompOrderChangeID(UUID) → appr_info_no(BIGINT) 매핑 테이블
-- ProgCompOrderChangeApprovalLog → scs_appr_info 동기화 시
-- 같은 ProgCompOrderChangeID에 속한 승인 로그를 하나의 appr_info_no로 그룹핑
-- ============================================================

CREATE TABLE IF NOT EXISTS sales_scm.ct_appr_no_map
(
    order_change_id VARCHAR(50) NOT NULL,
    appr_info_no    BIGINT      NOT NULL,

    CONSTRAINT ct_appr_no_map_pkey PRIMARY KEY (order_change_id)
);

COMMENT ON TABLE  sales_scm.ct_appr_no_map                  IS 'CT 동기화용 ProgCompOrderChangeID → appr_info_no 매핑';
COMMENT ON COLUMN sales_scm.ct_appr_no_map.order_change_id  IS 'MSSQL ProgCompOrderChangeID (UUID)';
COMMENT ON COLUMN sales_scm.ct_appr_no_map.appr_info_no     IS 'PG scs_appr_info 결재정보번호 (시퀀스 채번)';

ALTER TABLE IF EXISTS sales_scm.ct_appr_no_map OWNER TO ailis_user;
