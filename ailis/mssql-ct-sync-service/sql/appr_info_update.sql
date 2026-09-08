-- ============================================================
-- 승인 정보 갱신 SQL (수동 실행)
-- 전제: ProgCompOrderChangeApprovalLog 베이스라인 완료 후 실행
-- ============================================================

-- ──────────────── 1단계: rbs_amt_chg.appr_info_no 갱신 ────────────────
-- ct_appr_no_map을 통해 실제 appr_info_no로 교체
-- TOBE에서 생성된 값(appr_info_no > 2)은 보호

UPDATE tst_scm.rbs_amt_chg a
SET appr_info_no  = m.appr_info_no,
    curr_appr_seq = sub.max_seq,
    update_dtime  = now()
FROM sales_scm.ct_appr_no_map m
JOIN LATERAL (
    SELECT COALESCE(MAX(appr_seq), 1) AS max_seq
    FROM sales_scm.scs_appr_info
    WHERE appr_info_no = m.appr_info_no
) sub ON true
WHERE a.amt_chg_id = m.order_change_id
  AND (a.appr_info_no IS NULL OR a.appr_info_no IN (1, 2));  -- TOBE 생성분 보호

-- 검증: 고정값(1,2) 잔존 확인
SELECT appr_info_no, COUNT(*)
FROM tst_scm.rbs_amt_chg
GROUP BY appr_info_no
ORDER BY COUNT(*) DESC
LIMIT 20;


-- ──────────────── 2단계: scs_cust_charge 승인 정보 매핑 ────────────────
-- rbs_amt_chg → rbs_patient(cust_cd) → scs_cust_charge 조인
-- 같은 수가에 여러 금액변경 건이 매칭될 수 있으므로 가장 최근 승인 건 사용
-- ※ 1단계 완료 후 실행

UPDATE sales_scm.scs_cust_charge c
SET appr_info_no     = latest.appr_info_no,
    curr_appr_seq    = latest.max_seq,
    last_appr_stat_cd = 'LAST_C',
    update_dtime     = now()
FROM (
    SELECT DISTINCT ON (c2.cust_charge_id)
           c2.cust_charge_id,
           a.appr_info_no,
           sub.max_seq
    FROM sales_scm.scs_cust_charge c2
    JOIN tst_scm.rbs_patient p
        ON p.cust_cd = c2.cust_cd
    JOIN tst_scm.rbs_amt_chg a
        ON a.tst_req_dt = p.tst_req_dt
        AND a.tst_req_no = p.tst_req_no
        AND a.tst_cd = c2.tst_cd
    JOIN LATERAL (
        SELECT COALESCE(MAX(appr_seq), 1) AS max_seq
        FROM sales_scm.scs_appr_info
        WHERE appr_info_no = a.appr_info_no
    ) sub ON true
    WHERE a.tst_req_dt BETWEEN c2.apply_start_dt AND c2.apply_end_dt
      AND a.appr_info_no IS NOT NULL
      AND a.appr_info_no > 2  -- 갱신된 값만
    ORDER BY c2.cust_charge_id, a.appr_info_no DESC  -- 가장 최근 appr_info_no
) latest
WHERE c.cust_charge_id = latest.cust_charge_id
  AND (c.appr_info_no IS NULL);  -- TOBE 승인 프로세스 거친 건 보호

-- 검증: scs_cust_charge 승인 정보 매핑 결과
SELECT
    CASE WHEN appr_info_no IS NULL THEN 'NULL' ELSE 'SET' END AS status,
    COUNT(*)
FROM sales_scm.scs_cust_charge
GROUP BY CASE WHEN appr_info_no IS NULL THEN 'NULL' ELSE 'SET' END;
