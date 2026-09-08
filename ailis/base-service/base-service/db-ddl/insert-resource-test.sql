INSERT INTO base_scm.csy_resource
(resource_nm, resource_type_cd, path, depth, selector, method, auth_cd, creator, create_dtime, updater, update_dtime)
VALUES
-- 사용자 관리 화면
('사용자 관리', 'MENU', '/system/user', 2, null, 'GET', 'USER_MNG_AUTH', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP),

-- 부서 관리 API
('부서 목록 조회', 'API', '/api/base/departments', 3, null, 'GET', 'AUTH_ANY_AUTH', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP),

-- 사용자 조회 API
('사용자 조회', 'API', '/api/base/users', 3, null, 'GET', 'USER_MNG_AUTH', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP);
