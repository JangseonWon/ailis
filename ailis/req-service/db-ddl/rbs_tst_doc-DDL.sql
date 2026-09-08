-- =====================================================================================
-- 검사의뢰 제출서류(의뢰서/동의서) S3 매핑 테이블
--
-- 대상 : dev  172.19.207.212:30432 / DB ailis / schema tst_scm
--        (prod 는 gemini:5432 / DB aris - DB명이 달라 혼동 위험은 낮다)
--
-- 배경
--   기존에는 의뢰서/동의서를 203 온프레미스 서버(NFS)와 LIMS 양쪽에서 각각 보관해
--   정합성이 깨질 수 있었다. 보관 주체를 LIMS(S3)로 일원화하고 ARIS 는 조회만 한다.
--   따라서 이 테이블은 "파일"을 갖지 않고 "의뢰 <-> S3 객체 매핑"만 보관한다.
--
--   적재/삭제는 LIMS 가 Create/Delete API 를 호출할 때만 발생한다.
--   ARIS 화면에서는 파일 CUD 를 하지 않는다.
--
-- 실행 특성
--   모든 구문에 IF NOT EXISTS 를 붙여 여러 번 실행해도 안전하다.
--   중간에 끊겨 인덱스가 일부만 생성된 경우 그대로 다시 실행하면 된다.
--   PostgreSQL 은 DDL 도 트랜잭션이므로, 확인 후 커밋하고 싶으면
--   BEGIN; ... 실행 ... 검증 ... COMMIT; (또는 ROLLBACK;) 으로 감싸면 된다.
--
-- 영향 범위
--   신규 테이블 생성만 한다. 기존 테이블 ALTER / DROP / TRUNCATE / DML 이 없다.
--   되돌리려면 이 파일 맨 아래 롤백 구문 한 줄이면 된다.
--   단, 적용 후에는 tst_scm 에서 jOOQ 를 생성하는 3개 레포
--   (req-service, tst-service, fo-tst-service)가 컴파일 시 RbsTstDoc 클래스를
--   새로 만들어 워킹트리에 변경이 생긴다. 빌드가 깨지는 것은 아니다.
--
-- 관련 문서
--   Obsidian ARIS/Issues/LIMS 의뢰서_동의서 S3 연동 - DDL 및 API 설계안.md
-- =====================================================================================

-- -------------------------------------------------------------------------------------
-- [0] 적용 전 확인 : 이미 있는지, 이름 충돌이 없는지
--     결과가 0건이어야 신규 생성이다.
-- -------------------------------------------------------------------------------------
-- SELECT table_name FROM information_schema.tables
--  WHERE table_schema = 'tst_scm' AND table_name = 'rbs_tst_doc';


-- -------------------------------------------------------------------------------------
-- [1] 테이블
-- -------------------------------------------------------------------------------------
create table if not exists tst_scm.rbs_tst_doc
(
    tst_doc_id   varchar(50)          not null primary key,
    tst_req_dt   date                 not null,
    tst_req_no   bigint               not null,
    tst_cd       varchar(50)          null,
    doc_div_cd   varchar(50)          not null,
    doc_seq      integer default 1    not null,
    bucket_nm    varchar(200)         not null,
    obj_key      varchar(500)         not null,
    obj_ver_id   varchar(200)         null,
    org_file_nm  varchar(300)         null,
    file_ext     varchar(10)          null,
    file_size    bigint               null,
    mime_type_cd varchar(100)         null,
    map_user     varchar(50)          null,
    map_dtime    timestamp            null,
    use_yn       boolean default true not null,
    creator      varchar(50)          not null,
    create_dtime timestamp            not null,
    updater      varchar(50)          not null,
    update_dtime timestamp            not null
);

comment on table tst_scm.rbs_tst_doc is '검사의뢰 (제출서류 S3 매핑)';

comment on column tst_scm.rbs_tst_doc.tst_doc_id is 'UUID';
comment on column tst_scm.rbs_tst_doc.tst_req_dt is '의뢰일자';
comment on column tst_scm.rbs_tst_doc.tst_req_no is '의뢰번호';
comment on column tst_scm.rbs_tst_doc.tst_cd is '검사코드 (NULL이면 의뢰 단위 서류)';
comment on column tst_scm.rbs_tst_doc.doc_div_cd is '서류구분코드 (TST_REQ_DOC / 10:동의서 20:의뢰서 12:통합문서)';
comment on column tst_scm.rbs_tst_doc.doc_seq is '동일구분 내 연번 (의뢰서_1, 의뢰서_2)';
comment on column tst_scm.rbs_tst_doc.bucket_nm is 'S3 버킷명';
comment on column tst_scm.rbs_tst_doc.obj_key is 'S3 오브젝트 키 (PATH)';
comment on column tst_scm.rbs_tst_doc.obj_ver_id is 'S3 오브젝트 버전 (NULL이면 최신)';
comment on column tst_scm.rbs_tst_doc.org_file_nm is '원본 파일명';
comment on column tst_scm.rbs_tst_doc.file_ext is '파일확장자';
comment on column tst_scm.rbs_tst_doc.file_size is '파일크기(byte)';
comment on column tst_scm.rbs_tst_doc.mime_type_cd is 'MIME유형코드';
comment on column tst_scm.rbs_tst_doc.map_user is 'LIMS 매핑 수행자';
comment on column tst_scm.rbs_tst_doc.map_dtime is 'LIMS 매핑 일시';
comment on column tst_scm.rbs_tst_doc.use_yn is '사용여부 (소프트 삭제)';
comment on column tst_scm.rbs_tst_doc.creator is '생성자';
comment on column tst_scm.rbs_tst_doc.create_dtime is '생성일시';
comment on column tst_scm.rbs_tst_doc.updater is '수정자';
comment on column tst_scm.rbs_tst_doc.update_dtime is '수정일시';


-- -------------------------------------------------------------------------------------
-- [2] 인덱스
--
-- 전부 부분 인덱스(where use_yn = true)로 만든다.
--   [1] 소프트 삭제된 행이 인덱스에서 빠져 조회가 가벼워진다.
--   [2] uk1 의 경우 "해제 후 같은 객체 재등록"을 허용하는 효과가 있다.
--       (use_yn = false 로 내려간 행은 유니크 판정에서 제외된다)
-- -------------------------------------------------------------------------------------

-- 멱등성: 같은 S3 객체를 두 번 등록하는 것을 DB 레벨에서 차단한다.
-- coalesce 를 쓰는 이유: PostgreSQL 은 NULL 을 서로 다른 값으로 취급하므로
-- 그냥 유니크를 걸면 obj_ver_id 가 NULL 인 행끼리는 중복이 막히지 않는다.
create unique index if not exists rbs_tst_doc_uk1 on tst_scm.rbs_tst_doc
    (bucket_nm, obj_key, coalesce(obj_ver_id, '')) where use_yn = true;

-- 의뢰별 문서 목록 조회
create index if not exists rbs_tst_doc_ix1 on tst_scm.rbs_tst_doc
    (tst_req_dt, tst_req_no) where use_yn = true;

-- 의뢰서/동의서 등록여부(Y/N) 계산 및 검색 조건용.
-- rbs_patient.req_reg_yn / agmt_reg_yn 플래그를 쓰지 않고 이 테이블로 판정한다.
create index if not exists rbs_tst_doc_ix2 on tst_scm.rbs_tst_doc
    (tst_req_dt, tst_req_no, doc_div_cd) where use_yn = true;


-- -------------------------------------------------------------------------------------
-- [3] 소유자 / 권한
--     ailis_user 로 접속했다면 이미 소유자이므로 사실상 no-op 이다.
--     superuser 로 실행하는 경우를 위해 남겨둔다.
-- -------------------------------------------------------------------------------------
alter table tst_scm.rbs_tst_doc owner to ailis_user;

grant all on table tst_scm.rbs_tst_doc to ailis_user;


-- =====================================================================================
-- [4] 적용 후 검증 (아래를 실행해 결과를 확인한다)
-- =====================================================================================
-- -- 컬럼 20개가 나와야 한다
-- SELECT ordinal_position, column_name, data_type, character_maximum_length, is_nullable, column_default
--   FROM information_schema.columns
--  WHERE table_schema = 'tst_scm' AND table_name = 'rbs_tst_doc'
--  ORDER BY ordinal_position;
--
-- -- 인덱스 4개(PK + uk1 + ix1 + ix2)가 나와야 한다
-- SELECT indexname, indexdef
--   FROM pg_indexes
--  WHERE schemaname = 'tst_scm' AND tablename = 'rbs_tst_doc'
--  ORDER BY indexname;
--
-- -- 코멘트가 붙었는지
-- SELECT obj_description('tst_scm.rbs_tst_doc'::regclass) AS table_comment;


-- =====================================================================================
-- [5] 롤백 (되돌릴 때만)
-- =====================================================================================
-- DROP TABLE IF EXISTS tst_scm.rbs_tst_doc;
