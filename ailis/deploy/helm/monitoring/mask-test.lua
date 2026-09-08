-- 마스킹 패턴 회귀 테스트
--
-- ⚠️ 이 파일은 단독으로 실행되지 않는다. 실제 mask.lua 뒤에 이어 붙여 실행한다.
--    패턴을 여기에 복사해두면 설정과 어긋나므로 일부러 복사하지 않았다.
--    scrub() 은 mask.lua 에 정의된 것을 그대로 쓴다.
--
-- 실행 방법은 monitoring/README.md 참고. 요약하면
--   배포된 ConfigMap 에서 mask.lua 를 꺼내 + 이 파일을 이어 붙여
--   클러스터에서 lua:5.4 이미지로 돌린다.
--   즉 "지금 실제로 도는 스크립트"를 검사한다.
--
-- 케이스를 [[ ]] 긴 문자열로 쓰는 이유: 이스케이프 처리가 없어
-- \"passwd\":\"x\" 같은 입력을 눈에 보이는 그대로 적을 수 있다.

local pass, fail = 0, 0

-- 마스킹되어야 하는 것
local function must_mask(name, input)
    local out = scrub(input)
    if out == input then
        fail = fail + 1
        print(string.format('FAIL [%s] 마스킹 안 됨\n       입력: %s', name, input))
    else
        pass = pass + 1
        print(string.format('OK   [%s]\n       -> %s', name, out))
    end
end

-- 마스킹되면 안 되는 것 (과잉 마스킹 검출)
local function must_keep(name, input)
    local out = scrub(input)
    if out ~= input then
        fail = fail + 1
        print(string.format('FAIL [%s] 과잉 마스킹\n       입력: %s\n       출력: %s', name, input, out))
    else
        pass = pass + 1
        print(string.format('OK   [%s] 그대로 유지', name))
    end
end

print('=== 마스킹되어야 하는 것 ===')

-- 실제로 유출됐던 필드명. password/pwd 패턴으로는 안 걸렸다.
must_mask('passwd 평문',      [[admin reqStr >>>>> : {adminId=X, passwd=test1234}]])
must_mask('passwd JSON',      [[{"adminId":"X","passwd":"test1234"}]])

-- Log4j2 JSON 레이아웃일 때의 형태. 마스킹이 빗나갔던 바로 그 케이스다.
-- 평문으로 통일한 뒤에는 자연 발생하지 않으므로 여기서만 검증된다.
must_mask('passwd 이스케이프', [[msg: {\"adminId\":\"X\",\"passwd\":\"test1234\"}]])

must_mask('password 평문',    [[login password=secret1234 ok]])
must_mask('pwd 단독',         [[db pwd=abc123]])
must_mask('secret',           [[client_secret: mysecretvalue]])
must_mask('token',            [[refresh token=abcdef123456]])
must_mask('JWT',              [[Resolved: eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ4In0.SflKxwRJSMeKKF2QT4]])
must_mask('Bearer 헤더',      [[Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ4In0.abc]])

-- 여러 줄. 자바 스택트레이스는 multiline 파서가 한 필드로 합쳐서 보낸다.
-- Lua 의 $ 는 '줄 끝'이 아니라 '문자열 끝'이라, 줄 단위로 나눠 적용하지 않으면
-- 마지막 줄이 아닌 중간 줄의 'key: 값' 형태를 통째로 놓친다.
-- [[ ]] 대신 '' 를 쓰는 이유: 긴 문자열에는 \n 이스케이프가 없다.
must_mask('여러 줄 중간',
    'ERROR login failed\npassword: hunter2\n\tat com.gc.Foo.bar(Foo.java:42)')

print('')
print('=== 마스킹되면 안 되는 것 ===')

-- 값이 없는데 마스킹하면 뒤 문장을 먹는다
must_keep('빈 passwd',        [[passwd= ]])
must_keep('passwd 뒤 없음',   [[user passwd=]])

-- ★ 클러스터 실측에서 실제로 터진 과잉 마스킹(2026-08-11).
--   구분자 뒤의 %s* 가 공백을 건너뛰고 다음 단어 'empty' 를 값으로 먹었다.
--   위 두 케이스는 뒤에 문장이 없어서 이 결함을 못 잡았다.
must_keep('빈 passwd + 뒷문장', [[keep passwd= empty should stay]])

-- 여러 줄에서도 같은 일이 일어난다. %s 는 줄바꿈을 포함하므로
-- 줄 단위로 나누지 않으면 다음 줄 첫 단어를 값으로 먹는다.
must_keep('여러 줄 경계',
    'config passwd=\nSTACKTRACE_START marker line')

-- passw 가 아니라 pass 로 끝나는 단어. %a* 가 과하게 먹으면 안 된다
must_keep('passed 오탐',      [[validation passed=true]])

-- 값이 아니라 설명문
must_keep('password 언급',    [[password reset requested by admin]])

-- JWT 형태가 아닌 base64
must_keep('eyJ 만 있음',      [[prefix eyJhbGciOiJIUzI1NiJ9 no dots]])

print('')
print(string.format('=== 결과: 통과 %d / 실패 %d ===', pass, fail))
if fail > 0 then
    os.exit(1)
end
