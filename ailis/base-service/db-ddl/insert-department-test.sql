INSERT INTO base_scm.cco_dept (
    dept_cd, up_dept_cd, dept_nm, dept_abbr_nm, dept_eng_nm,
    dept_eng_abbr_nm, dept_lvl, sort_order, depthead_id, dept_type_cd,
    loc_div_cd, dept_open_dt, tel_no, use_yn,
    creator, create_dtime, updater, update_dtime
) VALUES
-- 최상위 부서
('D001', 'D001', '경영지원본부', '경영지원', 'Management Support Division',
 'MSD', 1, 1, 'USER001', 'MGMT',
 'SE', '2024-01-01', '02-1234-5671', 'Y',
 'ADMIN', CURRENT_TIMESTAMP, 'ADMIN', CURRENT_TIMESTAMP),

-- 하위 부서 1
('D002', 'D001', '인사팀', '인사', 'Human Resources Team',
 'HR', 2, 1, 'USER002', 'MGMT',
 'SE', '2024-01-01', '02-1234-5672', 'Y',
 'ADMIN', CURRENT_TIMESTAMP, 'ADMIN', CURRENT_TIMESTAMP),

-- 하위 부서 2
('D003', 'D001', '재무팀', '재무', 'Finance Team',
 'FIN', 2, 2, 'USER003', 'MGMT',
 'SE', '2024-01-01', '02-1234-5673', 'Y',
 'ADMIN', CURRENT_TIMESTAMP, 'ADMIN', CURRENT_TIMESTAMP);
