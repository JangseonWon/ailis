INSERT INTO base_scm.cco_user (
    user_id, user_nm, dept_cd, emp_no, lang_type_cd,
    natn_cd, user_eng_nm, ofpo_cd, jbpo_cd, email_addr,
    bz_mobl_phno, mobl_phno, offc_tel_no, offc_extn_tel_no,
    empl_div_cd, user_stat, pswd, pswd_intl_yn, login_fail_num,
    ecny_dt, basic_role_cd, use_yn,
    creator, create_dtime, updater, update_dtime
) VALUES (
             'TEST001', '홍길동', '80032467', 'EMP001', 'KR',
             'KR', 'Hong Gil Dong', 'P003', 'J002', 'test001@company.com',
             '010-1234-5678', '010-1234-5678', '02-1234-5671', '1234',
             'ED_RE', 'ES_CW', '{bcrypt}$2a$10$hgHWWdz.z/QMGAdFf6WgAOm3YYa5.O9G3MFEkxO3D5d11YM8CXtU.', 'Y', 0,
             '2024-01-01', 'RO_DPP', 'Y',
             'ADMIN', CURRENT_TIMESTAMP, 'ADMIN', CURRENT_TIMESTAMP
         );
