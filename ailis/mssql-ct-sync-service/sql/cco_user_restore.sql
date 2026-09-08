-- ============================================================
-- cco_user TOBE 전용 계정 복원 SQL (수동 실행)
-- 전제: ProgMember 베이스라인 완료 후 즉시 실행
-- ============================================================

-- ──────────────── 1단계: TOBE 전용 계정 복원 ────────────────
-- ASIS(ProgMember)에 없는 TOBE 전용 계정을 백업에서 복원
-- (테스트 계정, 관리자 계정 등)

INSERT INTO base_scm.cco_user
SELECT * FROM base_scm._mig_cco_user_full_bak
WHERE user_id NOT IN (SELECT user_id FROM base_scm.cco_user)
ON CONFLICT (user_id) DO NOTHING;

-- ──────────────── 2단계: 검증 ────────────────

-- 전체 건수
SELECT COUNT(*) AS total FROM base_scm.cco_user;

-- basic_role_cd 분포
SELECT basic_role_cd, COUNT(*)
FROM base_scm.cco_user
GROUP BY basic_role_cd
ORDER BY COUNT(*) DESC;

-- dept_cd NULL 확인
SELECT user_id, user_nm, basic_role_cd
FROM base_scm.cco_user
WHERE dept_cd IS NULL;

-- user_stat 분포
SELECT user_stat, COUNT(*)
FROM base_scm.cco_user
GROUP BY user_stat;

-- TOBE 전용 계정 복원 확인
SELECT user_id, user_nm, basic_role_cd
FROM base_scm.cco_user
WHERE user_id IN (
    SELECT user_id FROM base_scm._mig_cco_user_full_bak
    EXCEPT
    SELECT user_id FROM base_scm.cco_user WHERE creator = 'MIG'
);

-- 이전에 없던 사용자 확인 (신규 마이그 건)
SELECT user_id, user_nm, basic_role_cd, dept_cd
FROM base_scm.cco_user
WHERE user_id NOT IN (SELECT user_id FROM base_scm._mig_cco_user_full_bak);

-- ──────────────── 3단계: 백업 테이블 정리 (검증 완료 후) ────────────────

-- DROP TABLE IF EXISTS base_scm._mig_cco_user_full_bak;
