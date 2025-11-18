-- 메뉴테이블
CREATE TABLE base_scm.csy_menu (
    menu_id      BIGSERIAL    NOT NULL PRIMARY KEY,
    menu_nm      VARCHAR(200) NOT NULL,
    site_cd      VARCHAR(50)  NULL,
    up_menu_id   BIGINT       NULL,
    menu_desc    VARCHAR(200) NULL,
    depth        INT          NOT NULL,
    sort_order   INT          NOT NULL,
    menu_type    VARCHAR(50)  NOT NULL,
    menu_icon    VARCHAR(100) NULL,
    resource_id  BIGINT       NULL,
    use_yn       BOOLEAN      NOT NULL DEFAULT true,
    creator      VARCHAR(50)  NOT NULL,
    create_dtime TIMESTAMP    NOT NULL,
    updater      VARCHAR(50)  NOT NULL,
    update_dtime TIMESTAMP    NOT NULL
);

COMMENT ON TABLE base_scm.csy_menu IS '메뉴';
COMMENT ON COLUMN base_scm.csy_menu.menu_id IS '메뉴아이디';
COMMENT ON COLUMN base_scm.csy_menu.menu_nm IS '메뉴명';
COMMENT ON COLUMN base_scm.csy_menu.site_cd IS '사이트코드';
COMMENT ON COLUMN base_scm.csy_menu.up_menu_id IS '상위메뉴아이디';
COMMENT ON COLUMN base_scm.csy_menu.menu_desc IS '메뉴설명';
COMMENT ON COLUMN base_scm.csy_menu.depth IS '계층';
COMMENT ON COLUMN base_scm.csy_menu.sort_order IS '정렬순서';
COMMENT ON COLUMN base_scm.csy_menu.menu_type IS '메뉴유형';
COMMENT ON COLUMN base_scm.csy_menu.menu_icon IS '메뉴아이콘';
COMMENT ON COLUMN base_scm.csy_menu.resource_id IS '리소스아이디';
COMMENT ON COLUMN base_scm.csy_menu.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.csy_menu.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_menu.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_menu.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_menu.update_dtime IS '수정일시';

-- 외래키 제약조건
ALTER TABLE base_scm.csy_menu
    ADD CONSTRAINT FK_csy_menu_TO_csy_menu
        FOREIGN KEY (up_menu_id)
            REFERENCES base_scm.csy_menu (menu_id);

-- 시스템코드
CREATE TABLE base_scm.csy_system_code (
    cd           VARCHAR(50)   NOT NULL PRIMARY KEY,
    cd_nm        VARCHAR(100)  NOT NULL,
    cd_desc      VARCHAR(500)  NULL,
    cate_cd      VARCHAR(50)   NULL,
    depth        INT           NOT NULL,
    up_cd        VARCHAR(50)   NULL,
    sort_order   INT           NOT NULL,
    etc1         VARCHAR(200)  NULL,
    etc2         VARCHAR(200)  NULL,
    etc3         VARCHAR(200)  NULL,
    remark       VARCHAR(1000) NULL,
    use_yn       BOOLEAN       NOT NULL DEFAULT true,,
    creator      VARCHAR(50)   NOT NULL,
    create_dtime TIMESTAMP     NOT NULL,
    updater      VARCHAR(50)   NOT NULL,
    update_dtime TIMESTAMP     NOT NULL
);

COMMENT ON TABLE base_scm.csy_system_code IS '코드';
COMMENT ON COLUMN base_scm.csy_system_code.cd IS '코드';
COMMENT ON COLUMN base_scm.csy_system_code.cd_nm IS '코드명';
COMMENT ON COLUMN base_scm.csy_system_code.cd_desc IS '코드설명';
COMMENT ON COLUMN base_scm.csy_system_code.cate_cd IS '분류코드';
COMMENT ON COLUMN base_scm.csy_system_code.depth IS '계층';
COMMENT ON COLUMN base_scm.csy_system_code.up_cd IS '상위코드';
COMMENT ON COLUMN base_scm.csy_system_code.sort_order IS '정렬순서';
COMMENT ON COLUMN base_scm.csy_system_code.etc1 IS '특수한경우사용1';
COMMENT ON COLUMN base_scm.csy_system_code.etc2 IS '특수한경우사용2';
COMMENT ON COLUMN base_scm.csy_system_code.etc3 IS '특수한경우사용3';
COMMENT ON COLUMN base_scm.csy_system_code.remark IS '비고';
COMMENT ON COLUMN base_scm.csy_system_code.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.csy_system_code.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_system_code.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_system_code.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_system_code.update_dtime IS '수정일시';


-- 시스템분류코드
CREATE TABLE base_scm.csy_cate_code (
    cate_cd      VARCHAR(50)   NOT NULL PRIMARY KEY,
    cate_nm      VARCHAR(100)  NOT NULL,
    cate_cont    VARCHAR(500)  NULL,
    bz_div_cd    VARCHAR(50)   NULL,
    sort_order   INT           NULL,
    etc1         VARCHAR(200)  NULL,
    etc2         VARCHAR(200)  NULL,
    etc3         VARCHAR(200)  NULL,
    remark       VARCHAR(1000) NULL,
    use_yn       BOOLEAN       NOT NULL DEFAULT true,
    creator      VARCHAR(50)   NOT NULL,
    create_dtime TIMESTAMP     NOT NULL,
    updater      VARCHAR(50)   NOT NULL,
    update_dtime TIMESTAMP     NOT NULL
);

COMMENT ON TABLE base_scm.csy_cate_code IS '시스템코드 카테고리';
COMMENT ON COLUMN base_scm.csy_cate_code.cate_cd IS '분류코드';
COMMENT ON COLUMN base_scm.csy_cate_code.cate_nm IS '분류명';
COMMENT ON COLUMN base_scm.csy_cate_code.cate_cont IS '분류내용';
COMMENT ON COLUMN base_scm.csy_cate_code.bz_div_cd IS '업무구분코드';
COMMENT ON COLUMN base_scm.csy_cate_code.sort_order IS '정렬순서';
COMMENT ON COLUMN base_scm.csy_cate_code.etc1 IS '항목명01';
COMMENT ON COLUMN base_scm.csy_cate_code.etc2 IS '항목명02';
COMMENT ON COLUMN base_scm.csy_cate_code.etc3 IS '항목명03';
COMMENT ON COLUMN base_scm.csy_cate_code.remark IS '비고';
COMMENT ON COLUMN base_scm.csy_cate_code.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.csy_cate_code.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_cate_code.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_cate_code.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_cate_code.update_dtime IS '수정일시';



-- 회사
CREATE TABLE base_scm.cco_company (
    comp_cd              BIGSERIAL     NOT NULL PRIMARY KEY,
    comp_nm              VARCHAR(50)   NOT NULL,
    eng_comp_nm          VARCHAR(100)  NULL,
    rprs_nm              VARCHAR(50)   NULL,
    comp_div_cd          VARCHAR(50)   NULL,
    comp_type_cd         VARCHAR(50)   NULL,
    bzse_nm              VARCHAR(100)  NULL,
    bztp_nm              VARCHAR(100)  NULL,
    tel_no               VARCHAR(50)   NULL,
    fax_no               VARCHAR(50)   NULL,
    zipcd                VARCHAR(10)   NULL,
    addr1                VARCHAR(500)  NULL,
    addr2                VARCHAR(500)  NULL,
    eng_addr1            VARCHAR(500)  NULL,
    eng_addr2            VARCHAR(500)  NULL,
    bizrno               VARCHAR(50)   NULL,
    comp_logo_img_path   VARCHAR(500)  NULL,
    hp_url               VARCHAR(500)  NULL,
    use_yn               BOOLEAN       NOT NULL DEFAULT true,,
    creator              VARCHAR(50)   NOT NULL,
    create_dtime         TIMESTAMP     NOT NULL,
    updater              VARCHAR(50)   NOT NULL,
    update_dtime         TIMESTAMP     NOT NULL
);

COMMENT ON TABLE base_scm.cco_company IS '회사';
COMMENT ON COLUMN base_scm.cco_company.comp_cd IS '회사코드';
COMMENT ON COLUMN base_scm.cco_company.comp_nm IS '회사명';
COMMENT ON COLUMN base_scm.cco_company.eng_comp_nm IS '회사영문명';
COMMENT ON COLUMN base_scm.cco_company.rprs_nm IS '대표자명';
COMMENT ON COLUMN base_scm.cco_company.comp_div_cd IS '회사구분코드';
COMMENT ON COLUMN base_scm.cco_company.comp_type_cd IS '회사유형코드';
COMMENT ON COLUMN base_scm.cco_company.bzse_nm IS '업종명';
COMMENT ON COLUMN base_scm.cco_company.bztp_nm IS '업태명';
COMMENT ON COLUMN base_scm.cco_company.tel_no IS '전화번호';
COMMENT ON COLUMN base_scm.cco_company.fax_no IS '팩스번호';
COMMENT ON COLUMN base_scm.cco_company.zipcd IS '우편번호';
COMMENT ON COLUMN base_scm.cco_company.addr1 IS '주소1';
COMMENT ON COLUMN base_scm.cco_company.addr2 IS '주소2';
COMMENT ON COLUMN base_scm.cco_company.eng_addr1 IS '영문주소1';
COMMENT ON COLUMN base_scm.cco_company.eng_addr2 IS '영문주소2';
COMMENT ON COLUMN base_scm.cco_company.bizrno IS '사업자등록번호';
COMMENT ON COLUMN base_scm.cco_company.comp_logo_img_path IS '회사로고이미지경로';
COMMENT ON COLUMN base_scm.cco_company.hp_url IS '홈페이지URL';
COMMENT ON COLUMN base_scm.cco_company.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.cco_company.creator IS '생성자';
COMMENT ON COLUMN base_scm.cco_company.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.cco_company.updater IS '수정자';
COMMENT ON COLUMN base_scm.cco_company.update_dtime IS '수정일시';


-- 기준공휴일
CREATE TABLE base_scm.csy_holy_stnd (
    holy_id      BIGSERIAL    NOT NULL PRIMARY KEY,
    holy_nm      VARCHAR(100) NOT NULL,
    holy_dt      DATE         NOT NULL,
    solar_yn     BOOLEAN      NULL,
    use_yn       BOOLEAN      NOT NULL DEFAULT true,
    creator      VARCHAR(50)  NOT NULL,
    create_dtime TIMESTAMP    NOT NULL,
    updater      VARCHAR(50)  NOT NULL,
    update_dtime TIMESTAMP    NOT NULL
);

COMMENT ON TABLE base_scm.csy_holy_stnd IS '기준공휴일';
COMMENT ON COLUMN base_scm.csy_holy_stnd.holy_id IS '공휴일아이디';
COMMENT ON COLUMN base_scm.csy_holy_stnd.holy_nm IS '공휴일명';
COMMENT ON COLUMN base_scm.csy_holy_stnd.holy_dt IS '공휴일일자';
COMMENT ON COLUMN base_scm.csy_holy_stnd.solar_yn IS '양력여부';
COMMENT ON COLUMN base_scm.csy_holy_stnd.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.csy_holy_stnd.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_holy_stnd.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_holy_stnd.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_holy_stnd.update_dtime IS '수정일시';


-- 연도별공휴일
CREATE TABLE base_scm.csy_holy_year (
    holy_id      BIGSERIAL    NOT NULL PRIMARY KEY,
    holy_nm      VARCHAR(100) NOT NULL,
    holy_dt      DATE         NOT NULL,
    apply_year   VARCHAR(4)   NOT NULL,
    use_yn       BOOLEAN      NOT NULL DEFAULT true,,
    creator      VARCHAR(50)  NOT NULL,
    create_dtime TIMESTAMP    NOT NULL,
    updater      VARCHAR(50)  NOT NULL,
    update_dtime TIMESTAMP    NOT NULL
);

COMMENT ON TABLE base_scm.csy_holy_year IS '연도별공휴일';
COMMENT ON COLUMN base_scm.csy_holy_year.holy_id IS '공휴일아이디';
COMMENT ON COLUMN base_scm.csy_holy_year.holy_nm IS '공휴일명';
COMMENT ON COLUMN base_scm.csy_holy_year.holy_dt IS '공휴일일자';
COMMENT ON COLUMN base_scm.csy_holy_year.apply_year IS '적용연도';
COMMENT ON COLUMN base_scm.csy_holy_year.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.csy_holy_year.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_holy_year.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_holy_year.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_holy_year.update_dtime IS '수정일시';


-- 사용자알림
CREATE TABLE base_scm.cco_user_ntcn (
    user_ntcn_id BIGSERIAL     NOT NULL PRIMARY KEY,
    user_id      VARCHAR(100)  NOT NULL,
    ntcn_type    VARCHAR(50)   NOT NULL,
    ntcn_title   VARCHAR(200)  NOT NULL,
    ntcn_cont    VARCHAR(1000) NULL,
    link_type    VARCHAR(50)   NULL,
    read_yn      BOOLEAN       NOT NULL DEFAULT false,
    use_yn       BOOLEAN       NOT NULL DEFAULT true,
    creator      VARCHAR(50)   NOT NULL,
    create_dtime TIMESTAMP     NOT NULL,
    updater      VARCHAR(50)   NOT NULL,
    update_dtime TIMESTAMP     NOT NULL
);

COMMENT ON TABLE base_scm.cco_user_ntcn IS '사용자알림';
COMMENT ON COLUMN base_scm.cco_user_ntcn.user_ntcn_id IS '사용자알림아이디';
COMMENT ON COLUMN base_scm.cco_user_ntcn.user_id IS '사용자아이디';
COMMENT ON COLUMN base_scm.cco_user_ntcn.ntcn_type IS '알림유형';
COMMENT ON COLUMN base_scm.cco_user_ntcn.ntcn_title IS '알림제목';
COMMENT ON COLUMN base_scm.cco_user_ntcn.ntcn_cont IS '알림내용';
COMMENT ON COLUMN base_scm.cco_user_ntcn.link_type IS '링크유형';
COMMENT ON COLUMN base_scm.cco_user_ntcn.read_yn IS '조회여부';
COMMENT ON COLUMN base_scm.cco_user_ntcn.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.cco_user_ntcn.creator IS '생성자';
COMMENT ON COLUMN base_scm.cco_user_ntcn.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.cco_user_ntcn.updater IS '수정자';
COMMENT ON COLUMN base_scm.cco_user_ntcn.update_dtime IS '수정일시';


-- 업무기준분류코드
CREATE TABLE base_scm.cco_bz_stnd_cd (
    cate_cd      VARCHAR(50)   NOT NULL PRIMARY KEY,
    cate_nm      VARCHAR(100)  NOT NULL,
    bz_div_cd    VARCHAR(100)  NOT NULL,
    cate_desc    JSONB         NULL,
    conf_val     TEXT          NULL,
    use_yn       BOOLEAN       NOT NULL DEFAULT true,,
    creator      VARCHAR(50)   NOT NULL,
    create_dtime TIMESTAMP     NOT NULL,
    updater      VARCHAR(50)   NOT NULL,
    update_dtime TIMESTAMP     NOT NULL
);

COMMENT ON TABLE base_scm.cco_bz_stnd_cd IS '공통업무기준대분류코드';
COMMENT ON COLUMN base_scm.cco_bz_stnd_cd.cate_cd IS '분류코드';
COMMENT ON COLUMN base_scm.cco_bz_stnd_cd.cate_nm IS '분류명';
COMMENT ON COLUMN base_scm.cco_bz_stnd_cd.bz_div_cd IS '업무구분코드';
COMMENT ON COLUMN base_scm.cco_bz_stnd_cd.cate_desc IS '분류설명';
COMMENT ON COLUMN base_scm.cco_bz_stnd_cd.conf_val IS '설정값(jason 타입으로 처리해야함)';
COMMENT ON COLUMN base_scm.cco_bz_stnd_cd.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.cco_bz_stnd_cd.creator IS '생성자';
COMMENT ON COLUMN base_scm.cco_bz_stnd_cd.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.cco_bz_stnd_cd.updater IS '수정자';
COMMENT ON COLUMN base_scm.cco_bz_stnd_cd.update_dtime IS '수정일시';


-- 업무기준데이터
CREATE TABLE base_scm.cco_bz_val (
    bz_val_id    VARCHAR(50)   NOT NULL PRIMARY KEY,
    cate_cd      VARCHAR(50)   NOT NULL,
    item_val01   VARCHAR(500)  NULL,
    item_val02   VARCHAR(500)  NULL,
    item_val03   VARCHAR(500)  NULL,
    item_val04   VARCHAR(500)  NULL,
    item_val05   VARCHAR(500)  NULL,
    item_val06   VARCHAR(500)  NULL,
    item_val07   VARCHAR(500)  NULL,
    item_val08   VARCHAR(500)  NULL,
    item_val09   VARCHAR(500)  NULL,
    item_val10   VARCHAR(500)  NULL,
    use_yn       BOOLEAN       NOT NULL DEFAULT true,
    creator      VARCHAR(50)   NOT NULL,
    create_dtime TIMESTAMP     NOT NULL,
    updater      VARCHAR(50)   NOT NULL,
    update_dtime TIMESTAMP     NOT NULL
);

COMMENT ON TABLE base_scm.cco_bz_val IS '업무기준데이타';
COMMENT ON COLUMN base_scm.cco_bz_val.bz_val_id IS '업무기준데이터아이디';
COMMENT ON COLUMN base_scm.cco_bz_val.cate_cd IS '분류코드';
COMMENT ON COLUMN base_scm.cco_bz_val.item_val01 IS '항목값(데이터)1';
COMMENT ON COLUMN base_scm.cco_bz_val.item_val02 IS '항목값(데이터)2';
COMMENT ON COLUMN base_scm.cco_bz_val.item_val03 IS '항목값(데이터)3';
COMMENT ON COLUMN base_scm.cco_bz_val.item_val04 IS '항목값(데이터)4';
COMMENT ON COLUMN base_scm.cco_bz_val.item_val05 IS '항목값(데이터)5';
COMMENT ON COLUMN base_scm.cco_bz_val.item_val06 IS '항목값(데이터)6';
COMMENT ON COLUMN base_scm.cco_bz_val.item_val07 IS '항목값(데이터)7';
COMMENT ON COLUMN base_scm.cco_bz_val.item_val08 IS '항목값(데이터)8';
COMMENT ON COLUMN base_scm.cco_bz_val.item_val09 IS '항목값(데이터)9';
COMMENT ON COLUMN base_scm.cco_bz_val.item_val10 IS '항목값(데이터)10';
COMMENT ON COLUMN base_scm.cco_bz_val.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.cco_bz_val.creator IS '생성자';
COMMENT ON COLUMN base_scm.cco_bz_val.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.cco_bz_val.updater IS '수정자';
COMMENT ON COLUMN base_scm.cco_bz_val.update_dtime IS '수정일시';


-- 공지
CREATE TABLE base_scm.cco_noti (
    noti_id                  BIGSERIAL     NOT NULL PRIMARY KEY,
    noti_type_cd             VARCHAR(50)   NOT NULL,
    noti_title               VARCHAR(200)  NOT NULL,
    noti_cont                VARCHAR(4000) NOT NULL,
    putup_yn                 BOOLEAN       NOT NULL DEFAULT false,
    pop_noti_yn              BOOLEAN       NOT NULL DEFAULT false,
    top_putup_start_dt       DATE          NULL,
    top_putup_end_dt         DATE          NULL,
    read_cnt                 INT           NULL,
    rprs_img_file_grup_no    INT           NULL,
    noti_atch_file_grup_no   INT           NULL,
    use_yn                   BOOLEAN       NOT NULL DEFAULT true,,
    creator                  VARCHAR(50)   NOT NULL,
    create_dtime             TIMESTAMP     NOT NULL,
    updater                  VARCHAR(50)   NOT NULL,
    update_dtime             TIMESTAMP     NOT NULL
);

COMMENT ON TABLE base_scm.cco_noti IS '공지사항 테이블';
COMMENT ON COLUMN base_scm.cco_noti.noti_id IS '공지아이디';
COMMENT ON COLUMN base_scm.cco_noti.noti_type_cd IS '공지유형코드';
COMMENT ON COLUMN base_scm.cco_noti.noti_title IS '공지제목';
COMMENT ON COLUMN base_scm.cco_noti.noti_cont IS '공지내용';
COMMENT ON COLUMN base_scm.cco_noti.putup_yn IS '게시여부';
COMMENT ON COLUMN base_scm.cco_noti.pop_noti_yn IS '팝업공지여부';
COMMENT ON COLUMN base_scm.cco_noti.top_putup_start_dt IS '상단게시시작일자';
COMMENT ON COLUMN base_scm.cco_noti.top_putup_end_dt IS '상단게시종료일자';
COMMENT ON COLUMN base_scm.cco_noti.read_cnt IS '조회건수';
COMMENT ON COLUMN base_scm.cco_noti.rprs_img_file_grup_no IS '대표이미지파일그룹번호';
COMMENT ON COLUMN base_scm.cco_noti.noti_atch_file_grup_no IS '공지첨부파일그룹번호';
COMMENT ON COLUMN base_scm.cco_noti.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.cco_noti.creator IS '생성자';
COMMENT ON COLUMN base_scm.cco_noti.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.cco_noti.updater IS '수정자';
COMMENT ON COLUMN base_scm.cco_noti.update_dtime IS '수정일시';


-- SMS이메일템플릿관리
CREATE TABLE base_scm.csy_sms_email_tmpl_mgmt (
    tmpl_id      BIGSERIAL    NOT NULL PRIMARY KEY,
    tmpl_div_cd  VARCHAR(50)  NULL,
    tmpl_title   VARCHAR(200) NULL,
    tmpl_cont    TEXT         NULL,
    use_yn       BOOLEAN      NOT NULL DEFAULT true,
    creator      VARCHAR(50)  NOT NULL,
    create_dtime TIMESTAMP    NOT NULL,
    updater      VARCHAR(50)  NOT NULL,
    update_dtime TIMESTAMP    NOT NULL
);

COMMENT ON TABLE base_scm.csy_sms_email_tmpl_mgmt IS 'SMS템플릿관리';
COMMENT ON COLUMN base_scm.csy_sms_email_tmpl_mgmt.tmpl_id IS '템플릿아이디';
COMMENT ON COLUMN base_scm.csy_sms_email_tmpl_mgmt.tmpl_div_cd IS '템플릿구분코드';
COMMENT ON COLUMN base_scm.csy_sms_email_tmpl_mgmt.tmpl_title IS '템플릿제목';
COMMENT ON COLUMN base_scm.csy_sms_email_tmpl_mgmt.tmpl_cont IS '템플릿내용';
COMMENT ON COLUMN base_scm.csy_sms_email_tmpl_mgmt.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.csy_sms_email_tmpl_mgmt.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_sms_email_tmpl_mgmt.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_sms_email_tmpl_mgmt.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_sms_email_tmpl_mgmt.update_dtime IS '수정일시';


-- 배치작업정보
CREATE TABLE base_scm.csy_batch_job_info (
    batch_job_id   BIGSERIAL     NOT NULL PRIMARY KEY,
    batch_job_nm   VARCHAR(200)  NOT NULL,
    bz_div_cd      VARCHAR(50)   NULL,
    batch_job_desc VARCHAR(1000) NULL,
    job_id         VARCHAR(50)   NULL,
    batch_type_cd  VARCHAR(50)   NOT NULL,
    run_sche       VARCHAR(1000) NULL,
    pic_id         VARCHAR(50)   NULL,
    dup_run_yn     BOOLEAN       NOT NULL DEFAULT true,
    use_yn         BOOLEAN       NOT NULL DEFAULT true,
    creator        VARCHAR(50)   NOT NULL,
    create_dtime   TIMESTAMP     NOT NULL,
    updater        VARCHAR(50)   NOT NULL,
    update_dtime   TIMESTAMP     NOT NULL
);

COMMENT ON TABLE base_scm.csy_batch_job_info IS '배치작업정보 테이블';
COMMENT ON COLUMN base_scm.csy_batch_job_info.batch_job_id IS '배치작업아이디';
COMMENT ON COLUMN base_scm.csy_batch_job_info.batch_job_nm IS '배치작업명';
COMMENT ON COLUMN base_scm.csy_batch_job_info.bz_div_cd IS '업무구분코드';
COMMENT ON COLUMN base_scm.csy_batch_job_info.batch_job_desc IS '배치작업설명';
COMMENT ON COLUMN base_scm.csy_batch_job_info.job_id IS '작업아이디';
COMMENT ON COLUMN base_scm.csy_batch_job_info.batch_type_cd IS '배치유형코드';
COMMENT ON COLUMN base_scm.csy_batch_job_info.run_sche IS '실행스케줄';
COMMENT ON COLUMN base_scm.csy_batch_job_info.pic_id IS '담당자아이디';
COMMENT ON COLUMN base_scm.csy_batch_job_info.dup_run_yn IS '중복실행여부';
COMMENT ON COLUMN base_scm.csy_batch_job_info.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.csy_batch_job_info.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_batch_job_info.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_batch_job_info.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_batch_job_info.update_dtime IS '수정일시';


-- 배치실행결과
CREATE TABLE base_scm.csy_batch_run_rslt (
    batch_job_run_id BIGSERIAL   NOT NULL PRIMARY KEY,
    batch_job_id     BIGINT      NOT NULL,
    batch_stat_cd    VARCHAR(50) NOT NULL,
    start_dtime      TIMESTAMP   NULL,
    end_dtime        TIMESTAMP   NULL,
    proc_cnt         INT         NULL,
    batch_run_rslt   TEXT        NULL,
    creator          VARCHAR(50) NOT NULL,
    create_dtime     TIMESTAMP   NOT NULL,
    updater          VARCHAR(50) NOT NULL,
    update_dtime     TIMESTAMP   NOT NULL
);

COMMENT ON TABLE base_scm.csy_batch_run_rslt IS '배치실행결과 테이블';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.batch_job_run_id IS '배치작업실행아이디';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.batch_job_id IS '배치작업아이디';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.batch_stat_cd IS '배치상태코드';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.start_dtime IS '시작일시';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.end_dtime IS '종료일시';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.proc_cnt IS '처리건수';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.batch_run_rslt IS '배치실행결과';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_batch_run_rslt.update_dtime IS '수정일시';


-- 권한그룹별자원접근제어
CREATE TABLE base_scm.csy_auth_resource_access (
    auth_resource_access_id BIGSERIAL PRIMARY KEY, -- 권한리소스접근아이디
    auth_cd                 VARCHAR(50),        -- 권한코드
    resource_id             BIGINT NOT NULL,    -- 리소스아이디
    access_yn               BOOLEAN       NOT NULL DEFAULT false,   -- 접근여부
    creator                 VARCHAR(50) NOT NULL, -- 생성자
    create_dtime            TIMESTAMP NOT NULL, -- 생성일시
    updater                 VARCHAR(50) NOT NULL, -- 수정자
    update_dtime            TIMESTAMP NOT NULL  -- 수정일시
);

COMMENT ON TABLE base_scm.csy_auth_resource_access IS '권한그룹별자원접근제어';
COMMENT ON COLUMN base_scm.csy_auth_resource_access.auth_resource_access_id IS '권리소스접근아이디';
COMMENT ON COLUMN base_scm.csy_auth_resource_access.auth_cd IS '권한코드';
COMMENT ON COLUMN base_scm.csy_auth_resource_access.resource_id IS '리소스아이디';
COMMENT ON COLUMN base_scm.csy_auth_resource_access.access_yn IS '접근여부';
COMMENT ON COLUMN base_scm.csy_auth_resource_access.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_auth_resource_access.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_auth_resource_access.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_auth_resource_access.update_dtime IS '수정일시';


-- 첨부파일
CREATE TABLE base_scm.csy_atch_file (
    atch_file_id   VARCHAR(50) PRIMARY KEY,  -- 첨부파일아이디
    atch_grup_id   VARCHAR(50) NOT NULL,     -- 첨부그룹번호
    file_type_cd   VARCHAR(50) NOT NULL, -- 파일유형코드
    file_path      VARCHAR(200),        -- 파일경로
    file_nm        VARCHAR(200) NOT NULL, -- 파일명
    origin_file_nm VARCHAR(200) NOT NULL, -- 원래파일명
    file_ext       VARCHAR(10) NOT NULL,  -- 파일확장자
    file_size      VARCHAR(500) NOT NULL, -- 파일크기
    mime_type_cd   VARCHAR(50) NOT NULL,  -- MIME유형코드
    use_yn         BOOLEAN     NOT NULL DEFAULT false, -- 사용여부
    creator        VARCHAR(50) NOT NULL, -- 생성자
    create_dtime   TIMESTAMP NOT NULL,   -- 생성일시
    updater        VARCHAR(50) NOT NULL, -- 수정자
    update_dtime   TIMESTAMP NOT NULL    -- 수정일시
);

COMMENT ON TABLE base_scm.csy_atch_file IS '첨부파일';
COMMENT ON COLUMN base_scm.csy_atch_file.atch_file_id IS '첨부파일아이디';
COMMENT ON COLUMN base_scm.csy_atch_file.atch_grup_id IS '첨부그룹번호';
COMMENT ON COLUMN base_scm.csy_atch_file.file_type_cd IS '파일유형코드';
COMMENT ON COLUMN base_scm.csy_atch_file.file_path IS '파일경로';
COMMENT ON COLUMN base_scm.csy_atch_file.file_nm IS '파일명';
COMMENT ON COLUMN base_scm.csy_atch_file.origin_file_nm IS '원래파일명';
COMMENT ON COLUMN base_scm.csy_atch_file.file_ext IS '파일확장자';
COMMENT ON COLUMN base_scm.csy_atch_file.file_size IS '파일크기';
COMMENT ON COLUMN base_scm.csy_atch_file.mime_type_cd IS 'MIME유형코드';
COMMENT ON COLUMN base_scm.csy_atch_file.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.csy_atch_file.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_atch_file.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_atch_file.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_atch_file.update_dtime IS '수정일시';


-- 활동로그
CREATE TABLE base_scm.csy_action_log (
    action_log_id   BIGSERIAL PRIMARY KEY, -- 활동로그아이디
    menu_id         BIGINT,             -- 메뉴아이디
    program_id      BIGINT,             -- 프로그램아이디
    program_path    VARCHAR(500),       -- 프로그램경로
    api_url         VARCHAR(1000),      -- API-URL
    api_method      VARCHAR(50),        -- API-METHOD
    req_param       VARCHAR(4000),      -- 요청(GET)파라미터
    access_ip_addr  VARCHAR(50),        -- 접근아이피주소
    access_mac_addr VARCHAR(50),        -- 접근MAC주소
    evnt_cont       VARCHAR(200),       -- 이벤트내용
    down_file_nm    VARCHAR(1000),      -- 다운로드파일명
    creator         VARCHAR(50) NOT NULL, -- 생성자
    create_dtime    TIMESTAMP NOT NULL  -- 생성일시
);

COMMENT ON TABLE base_scm.csy_action_log IS '활동로그';
COMMENT ON COLUMN base_scm.csy_action_log.action_log_id IS '활동로그아이디';
COMMENT ON COLUMN base_scm.csy_action_log.menu_id IS '메뉴아이디';
COMMENT ON COLUMN base_scm.csy_action_log.program_id IS '프로그램아이디';
COMMENT ON COLUMN base_scm.csy_action_log.program_path IS '프로그램경로';
COMMENT ON COLUMN base_scm.csy_action_log.api_url IS 'API-URL';
COMMENT ON COLUMN base_scm.csy_action_log.api_method IS 'API-METHOD';
COMMENT ON COLUMN base_scm.csy_action_log.req_param IS '요청(GET)파라미터';
COMMENT ON COLUMN base_scm.csy_action_log.access_ip_addr IS '접근아이피주소';
COMMENT ON COLUMN base_scm.csy_action_log.access_mac_addr IS '접근MAC주소';
COMMENT ON COLUMN base_scm.csy_action_log.evnt_cont IS '이벤트내용';
COMMENT ON COLUMN base_scm.csy_action_log.down_file_nm IS '다운로드파일명';
COMMENT ON COLUMN base_scm.csy_action_log.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_action_log.create_dtime IS '생성일시';


-- 리소스 테이블
CREATE TABLE base_scm.csy_resource (
                                       resource_id      BIGSERIAL          NOT NULL PRIMARY KEY,
                                       resource_nm      VARCHAR(100)       NOT NULL,
                                       resource_type_cd VARCHAR(50)        NOT NULL,
                                       path             VARCHAR(1000)      NOT NULL,
                                       depth            INTEGER            NULL,
                                       selector         VARCHAR(1000)      NULL,
                                       method           VARCHAR(50)        NULL,
                                       auth_cd          VARCHAR(50)        NOT NULL,
                                       use_yn           BOOLEAN            NOT NULL DEFAULT true,
                                       creator          VARCHAR(50)        NOT NULL,
                                       create_dtime     TIMESTAMP        NOT NULL,
                                       updater          VARCHAR(50)        NOT NULL,
                                       update_dtime     TIMESTAMP        NOT NULL
);

-- 리소스 테이블 컬럼 설명
COMMENT ON TABLE base_scm.csy_resource IS '리소스';
COMMENT ON COLUMN base_scm.csy_resource.resource_id IS '리소스아이디';
COMMENT ON COLUMN base_scm.csy_resource.resource_nm IS '리소스명';
COMMENT ON COLUMN base_scm.csy_resource.resource_type_cd IS '리소스유형코드';
COMMENT ON COLUMN base_scm.csy_resource.path IS '경로';
COMMENT ON COLUMN base_scm.csy_resource.depth IS '경로 depth';
COMMENT ON COLUMN base_scm.csy_resource.selector IS '선택자';
COMMENT ON COLUMN base_scm.csy_resource.method IS '메소드';
COMMENT ON COLUMN base_scm.csy_resource.auth_cd IS '권한코드';
COMMENT ON COLUMN base_scm.csy_resource.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.csy_resource.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_resource.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_resource.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_resource.update_dtime IS '수정일시';


-- 역할별권한코드맵핑 테이블
CREATE TABLE base_scm.csy_role_auth_mpg (
                                            role_auth_mpg_id  BIGSERIAL     NOT NULL PRIMARY KEY,
                                            role_cd           VARCHAR(50)   NOT NULL,
                                            role_div_cd       VARCHAR(50)   NULL,
                                            role_type_cd      VARCHAR(50)   NOT NULL,
                                            auth_cd_lst       VARCHAR(1000) NULL,
                                            creator           VARCHAR(50)   NOT NULL,
                                            create_dtime      TIMESTAMP   NOT NULL,
                                            updater           VARCHAR(50)   NOT NULL,
                                            update_dtime      TIMESTAMP   NOT NULL
);

-- 역할별권한코드맵핑 테이블 컬럼 설명
COMMENT ON TABLE base_scm.csy_role_auth_mpg IS '역할별권한코드맵핑';
COMMENT ON COLUMN base_scm.csy_role_auth_mpg.role_auth_mpg_id IS '권한맵핑아이디';
COMMENT ON COLUMN base_scm.csy_role_auth_mpg.role_cd IS '권한그룹코드';
COMMENT ON COLUMN base_scm.csy_role_auth_mpg.role_div_cd IS '권한그룹구문코드';
COMMENT ON COLUMN base_scm.csy_role_auth_mpg.role_type_cd IS '권한그룹유형코드 - 기본역할,추가역할';
COMMENT ON COLUMN base_scm.csy_role_auth_mpg.auth_cd_lst IS '권한코드목록';
COMMENT ON COLUMN base_scm.csy_role_auth_mpg.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_role_auth_mpg.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_role_auth_mpg.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_role_auth_mpg.update_dtime IS '수정일시';


-- 부서 테이블
CREATE TABLE base_scm.cco_dept (
                                   dept_cd          VARCHAR(50)  NOT NULL PRIMARY KEY,
                                   up_dept_cd       VARCHAR(50)  NULL,
                                   dept_nm          VARCHAR(200) NOT NULL,
                                   dept_abbr_nm     VARCHAR(200) NULL,
                                   dept_eng_nm      VARCHAR(200) NULL,
                                   dept_eng_abbr_nm VARCHAR(200) NULL,
                                   dept_lvl         INTEGER      NOT NULL,
                                   sort_order       INTEGER      NOT NULL,
                                   depthead_id      VARCHAR(50)  NULL,
                                   dept_type_cd     VARCHAR(50)  NOT NULL,
                                   loc_div_cd       VARCHAR(50)  NULL,
                                   dept_open_dt     DATE         NULL,
                                   dept_close_dt    DATE         NULL,
                                   tel_no           VARCHAR(50)  NULL,
                                   fax_no           VARCHAR(50)  NULL,
                                   zipcd            VARCHAR(10)  NULL,
                                   addr1            VARCHAR(500) NULL,
                                   addr2            VARCHAR(500) NULL,
                                   bzoffi_cd        VARCHAR(10),
                                   use_yn           BOOLEAN      NOT NULL DEFAULT true,
                                   creator          VARCHAR(50)  NOT NULL,
                                   create_dtime     TIMESTAMP  NOT NULL,
                                   updater          VARCHAR(50)  NOT NULL,
                                   update_dtime     TIMESTAMP  NOT NULL
);

COMMENT ON TABLE base_scm.cco_dept IS '부서 마스터 테이블';
COMMENT ON COLUMN base_scm.cco_dept.dept_cd IS '부서코드';
COMMENT ON COLUMN base_scm.cco_dept.up_dept_cd IS '현재 부서의 상위부서 연결을 위한 코드';
COMMENT ON COLUMN base_scm.cco_dept.dept_nm IS '부서명';
COMMENT ON COLUMN base_scm.cco_dept.dept_abbr_nm IS '부서약어명';
COMMENT ON COLUMN base_scm.cco_dept.dept_eng_nm IS '부서 영문명';
COMMENT ON COLUMN base_scm.cco_dept.dept_eng_abbr_nm IS '부서영문 약어명';
COMMENT ON COLUMN base_scm.cco_dept.dept_lvl IS '부서를 Tree로 표기하기 위한 부서 레벨';
COMMENT ON COLUMN base_scm.cco_dept.sort_order IS '정렬순서';
COMMENT ON COLUMN base_scm.cco_dept.depthead_id IS '부서장의 사용자아이디';
COMMENT ON COLUMN base_scm.cco_dept.dept_type_cd IS '부서유형코드 - 검사/영업/외부';
COMMENT ON COLUMN base_scm.cco_dept.loc_div_cd IS '지역구분코드';
COMMENT ON COLUMN base_scm.cco_dept.dept_open_dt IS '부서개설일자';
COMMENT ON COLUMN base_scm.cco_dept.dept_close_dt IS '부서폐쇄일자';
COMMENT ON COLUMN base_scm.cco_dept.tel_no IS '전화번호';
COMMENT ON COLUMN base_scm.cco_dept.fax_no IS '팩스번호';
COMMENT ON COLUMN base_scm.cco_dept.zipcd IS '우편번호';
COMMENT ON COLUMN base_scm.cco_dept.addr1 IS '주소1';
COMMENT ON COLUMN base_scm.cco_dept.addr2 IS '주소2';
COMMENT ON COLUMN base_scm.cco_dept.bzoffi_cd IS '영업소코드';
COMMENT ON COLUMN base_scm.cco_dept.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.cco_dept.creator IS '생성자';
COMMENT ON COLUMN base_scm.cco_dept.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.cco_dept.updater IS '수정자';
COMMENT ON COLUMN base_scm.cco_dept.update_dtime IS '수정일시';

-- 부서 테이블 인덱스
CREATE INDEX T_DEPT_IDX02 ON base_scm.cco_dept(dept_type_cd);
CREATE INDEX T_DEPT_IDX01 ON base_scm.cco_dept(up_dept_cd);


-- 사용자 테이블
CREATE TABLE base_scm.cco_user (
                                   user_id          VARCHAR(50)        NOT NULL PRIMARY KEY,
                                   user_nm          VARCHAR(100)       NOT NULL,
                                   dept_cd          VARCHAR(50)        NULL,
                                   emp_no           VARCHAR(50)        NULL,
                                   lang_type_cd     VARCHAR(50)        NULL,
                                   natn_cd          VARCHAR(50)        NULL,
                                   user_eng_nm      VARCHAR(100)       NULL,
                                   ofpo_cd          VARCHAR(50)        NULL,
                                   jbpo_cd          VARCHAR(50)        NULL,
                                   email_addr       VARCHAR(100)       NULL,
                                   bz_mobl_phno     VARCHAR(50)        NULL,
                                   mobl_phno        VARCHAR(50)        NULL,
                                   offc_tel_no      VARCHAR(50)        NULL,
                                   offc_extn_tel_no VARCHAR(4)         NULL,
                                   empl_div_cd      VARCHAR(50)        NOT NULL,
                                   user_stat        VARCHAR(50)        NOT NULL,
                                   login_poss_yn    BOOLEAN            NOT NULL DEFAULT true,
                                   pswd             VARCHAR(100)       NULL,
                                   pswd_chng_dtime  TIMESTAMP        NULL,
                                   pswd_intl_yn     BOOLEAN            NOT NULL DEFAULT false,
                                   login_fail_num   INTEGER            NOT NULL,
                                   last_login_dtime TIMESTAMP        NULL,
                                   ecny_dt          DATE               NOT NULL,
                                   lcny_dt          DATE               NULL,
                                   basic_role_cd    VARCHAR(50)        NULL,
                                   add_role_lst     VARCHAR(500)       NULL,
                                   remark           VARCHAR(2000)      NULL,
                                   use_yn           BOOLEAN            NOT NULL DEFAULT true,
                                   creator          VARCHAR(50)        NOT NULL,
                                   create_dtime     TIMESTAMP        NOT NULL,
                                   updater          VARCHAR(50)        NOT NULL,
                                   update_dtime     TIMESTAMP        NOT NULL
);

COMMENT ON TABLE base_scm.cco_user IS '사용자 마스터 테이블';
COMMENT ON COLUMN base_scm.cco_user.user_id IS '사용자아이디';
COMMENT ON COLUMN base_scm.cco_user.user_nm IS '사용자명';
COMMENT ON COLUMN base_scm.cco_user.dept_cd IS '부서코드';
COMMENT ON COLUMN base_scm.cco_user.emp_no IS '사번';
COMMENT ON COLUMN base_scm.cco_user.lang_type_cd IS '사용자의 언어유형 (예 : 한국이름의 경우 KR)';
COMMENT ON COLUMN base_scm.cco_user.natn_cd IS '사용자의 국가';
COMMENT ON COLUMN base_scm.cco_user.user_eng_nm IS '영문이름';
COMMENT ON COLUMN base_scm.cco_user.ofpo_cd IS '직급코드';
COMMENT ON COLUMN base_scm.cco_user.jbpo_cd IS '직책코드';
COMMENT ON COLUMN base_scm.cco_user.email_addr IS '이메일주소';
COMMENT ON COLUMN base_scm.cco_user.bz_mobl_phno IS '업무용휴대폰번호';
COMMENT ON COLUMN base_scm.cco_user.mobl_phno IS '휴대폰번호';
COMMENT ON COLUMN base_scm.cco_user.offc_tel_no IS '사무실전화번호';
COMMENT ON COLUMN base_scm.cco_user.offc_extn_tel_no IS '사무실내선번호';
COMMENT ON COLUMN base_scm.cco_user.empl_div_cd IS '직원구분코드 : 정직원,계약직,외부직원';
COMMENT ON COLUMN base_scm.cco_user.user_stat IS '사용자 상태 : 임시, 재직, 휴직, 퇴직';
COMMENT ON COLUMN base_scm.cco_user.login_poss_yn IS '로그인가능여부';
COMMENT ON COLUMN base_scm.cco_user.pswd IS '사용자의 비밀번호';
COMMENT ON COLUMN base_scm.cco_user.pswd_chng_dtime IS '비밀번호 변경한 일시';
COMMENT ON COLUMN base_scm.cco_user.pswd_intl_yn IS '비밀번호의 초기화 여부 디폴트 false';
COMMENT ON COLUMN base_scm.cco_user.login_fail_num IS '로그인실패횟수';
COMMENT ON COLUMN base_scm.cco_user.last_login_dtime IS '마지막로그인일시';
COMMENT ON COLUMN base_scm.cco_user.ecny_dt IS '입사일자';
COMMENT ON COLUMN base_scm.cco_user.lcny_dt IS '퇴사일자';
COMMENT ON COLUMN base_scm.cco_user.basic_role_cd IS '기본역할코드';
COMMENT ON COLUMN base_scm.cco_user.add_role_lst IS '추가역할목록';
COMMENT ON COLUMN base_scm.cco_user.remark IS '비고';
COMMENT ON COLUMN base_scm.cco_user.use_yn IS '사용여부';
COMMENT ON COLUMN base_scm.cco_user.creator IS '생성자';
COMMENT ON COLUMN base_scm.cco_user.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.cco_user.updater IS '수정자';
COMMENT ON COLUMN base_scm.cco_user.update_dtime IS '수정일시';

-- 사용자 테이블 인덱스
CREATE INDEX T_USER_IDX01 ON base_scm.cco_user(email_addr);
CREATE INDEX T_USER_IDX02 ON base_scm.cco_user(dept_cd);
CREATE INDEX T_USER_IDX03 ON base_scm.cco_user(user_nm);


-- 로그인로그 테이블
CREATE TABLE base_scm.csy_login_log (
                                        login_log_id   BIGSERIAL    NOT NULL PRIMARY KEY,
                                        user_id        VARCHAR(50)  NOT NULL,
                                        dept_nm        VARCHAR(200) NULL,
                                        user_nm        VARCHAR(100) NULL,
                                        access_ip_addr VARCHAR(50)  NULL,
                                        mac_addr       VARCHAR(50)  NULL,
                                        login_dtime    TIMESTAMP  NULL,
                                        logout_dtime   TIMESTAMP  NULL,
                                        creator        VARCHAR(50)  NOT NULL,
                                        create_dtime   TIMESTAMP  NOT NULL,
                                        updater        VARCHAR(50)  NOT NULL,
                                        update_dtime   TIMESTAMP  NOT NULL
);

COMMENT ON TABLE base_scm.csy_login_log IS '사용자의 로그인 로그 이력 관리';
COMMENT ON COLUMN base_scm.csy_login_log.login_log_id IS '로그인로그아이디';
COMMENT ON COLUMN base_scm.csy_login_log.user_id IS '사용자아이디';
COMMENT ON COLUMN base_scm.csy_login_log.dept_nm IS '로그인한 사용자의 부서명';
COMMENT ON COLUMN base_scm.csy_login_log.user_nm IS '로그인한 사용자명';
COMMENT ON COLUMN base_scm.csy_login_log.access_ip_addr IS '접속자의 IP주소';
COMMENT ON COLUMN base_scm.csy_login_log.mac_addr IS '접속자의 MAC 주소';
COMMENT ON COLUMN base_scm.csy_login_log.login_dtime IS '로그인일시';
COMMENT ON COLUMN base_scm.csy_login_log.logout_dtime IS '로그아웃일시';
COMMENT ON COLUMN base_scm.csy_login_log.creator IS '생성자';
COMMENT ON COLUMN base_scm.csy_login_log.create_dtime IS '생성일시';
COMMENT ON COLUMN base_scm.csy_login_log.updater IS '수정자';
COMMENT ON COLUMN base_scm.csy_login_log.update_dtime IS '수정일시';

-- 외래키 제약조건
ALTER TABLE base_scm.cco_user
    ADD CONSTRAINT FK_cco_dept_TO_cco_user
        FOREIGN KEY (dept_cd)
            REFERENCES base_scm.cco_dept (dept_cd);

ALTER TABLE base_scm.cco_dept
    ADD CONSTRAINT FK_cco_dept_TO_cco_dept
        FOREIGN KEY (up_dept_cd)
            REFERENCES base_scm.cco_dept (dept_cd);
