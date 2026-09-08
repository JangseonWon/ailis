# 관제 에이전트 v2 설치 — k8s-manager

**무엇이 만들어지는가**: 알림 발생 → Claude 가 사건 단위로 분석 → Teams 로 보고, 전부 무인.

```
[클러스터 안]  CronJob v1        알림 시점 스냅샷을 Loki 에 30일 보관 (블랙박스)
[k8s-manager]  orchestrator.sh   감지 → 분석(claude -p) → Teams 보고 (2분 cron)
```

⚠️ **이 에이전트는 팀 구독의 사용량 한도를 사람과 나눠 쓴다.** 그래서 orchestrator 에
삼중 방어(같은 사건 재분석 억제 6h / 시간당 3회 상한 / 실행 겹침 잠금)가 있다.
한도를 조이려면 crontab 주기나 `MAX_CALLS_PER_HOUR` 를 조절한다.
나중에 API 키가 생기면 `claude -p` 호출부만 curl 로 바뀐다 — 프롬프트·입출력은 동일하다.

## 1. Node.js + Claude Code 설치 (최초 1회)

```bash
# Node 20 이상이 필요하다
node --version 2>/dev/null || {
  curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
  sudo apt-get install -y nodejs
}

sudo npm install -g @anthropic-ai/claude-code
claude --version
```

## 2. 인증 (최초 1회, 대화형)

```bash
claude setup-token
```

브라우저 로그인으로 장기 토큰이 발급되어 홈 디렉터리에 저장된다.

⚠️ **누구 계정으로 로그인했는지가 곧 누구 사용량을 쓰는지다.** 가능하면 개인 좌석이
아니라 공용/서비스 좌석으로 로그인할 것. 토큰은 `~/.claude` 아래 저장되므로
k8s-manager 접근 권한 = 이 토큰 사용 권한이다.

## 3. Alertmanager 수신자 배포 (최초 1회)

분석 보고는 `alertname="관제에이전트분석"` 합성 알림으로 나가고, 전용 수신자
`teams-analysis`(해소 알림 없음)가 받는다. 이 수신자를 배포해야 한다.

```bash
cd ~/workspace/ailis-deploy/helm/monitoring
bash monitoring-deploy.sh      # kube-prometheus-stack values 반영 (helm upgrade)
```

## 4. 전제 조건 점검

```bash
cd ~/workspace/ailis-deploy/monitoring/agent
bash orchestrator.sh --verify
```

세 가지를 본다 — 파일 존재 / Prometheus 프록시 GET / claude 응답(최소 호출 1회).
전부 `ok` 여야 다음으로 간다.

## 5. 종단 테스트 — 8/18 케이스로

정답을 아는 사건으로 분석 품질을 먼저 확인한다. **Teams 로는 안 나간다.**

```bash
SNAPSHOT_FILE=testcases/2026-08-18-input.md NO_SEND=1 FORCE=1 bash orchestrator.sh
```

⚠️ `-input.md` 를 쓴다. `2026-08-18.md`(채점표 포함)를 넣으면 **정답지가 입력에 새서
검증이 무효가 된다.**

출력된 판정 JSON 을 `testcases/2026-08-18.md` 맨 아래 채점표(필수 7 / 품질 5 / 금지 4)로
채점하고, 결과를 그 표에 한 줄 남긴다. **필수 5/7 미만이면 crontab 에 걸지 말고
프롬프트부터 고친다.**

실전 형식 테스트(지금 알림이 있다면):

```bash
NO_SEND=1 FORCE=1 bash orchestrator.sh          # 실제 감지·수집·분석, 발송만 생략
FORCE=1 bash orchestrator.sh                    # Teams 발송까지. 채널에서 눈으로 확인
```

## 6. crontab 등록

```bash
mkdir -p ~/.ops-agent
crontab -e
```

```cron
*/2 * * * * DISABLE_AUTOUPDATER=1 OPS_AGENT_MODEL=sonnet bash /home/k8s/workspace/ailis-deploy/monitoring/agent/orchestrator.sh >> /home/k8s/.ops-agent/cron.log 2>&1
```

## 운영

| 무엇 | 어떻게 |
|---|---|
| 동작 로그 | `tail -f ~/.ops-agent/cron.log` |
| 분석 기록 | `ls ~/.ops-agent/history/` — 회차별 snapshot/input/판정 전부 보관 |
| 끄기 | `crontab -e` 에서 해당 줄 제거 |
| 모델 지정 | crontab 줄 앞에 `OPS_AGENT_MODEL=claude-opus-5 ` 추가 (기본: 계정 기본 모델) |
| 상한 조절 | `MAX_CALLS_PER_HOUR=2` 같은 식으로 환경변수 |

**"분석이 안 왔다" 를 판단하는 법** — 세 가지가 다르다:

```
알림 자체가 없었다        cron.log 에 "발생 중 알림 없음"
같은 사건이라 억제됐다     cron.log 에 "같은 지문 ... 건너뜀"   ← 정상
분석이 실패했다           cron.log 에 "x ..." + Teams 에 "분석 실패" 통지
```

⚠️ 스크립트를 고치면 **git 에서 고친다.** k8s-manager 에서 직접 수정하면
다음 `git pull` 이 덮거나 충돌한다. 이 레포의 배포 드리프트 사고(prod Service
라벨 6개 누락)와 같은 유형이다.

## 7. 2단(심층)·3단(반대) — 2026-08-20 추가

기본으로 켜져 있다. 흐름과 호출 수:

```
1단 상관관계 (1회) → 사건마다: 2단 심층 (원인 순위 + 권장 조치 + runbook 장)
                              → 3단 반대 (결론 반박 시도)
호출 수: 1 + 2 × min(사건 수, DEEP_MAX=2)  = 실행당 최대 5회
소요:   사건 2개면 10분 이상 걸릴 수 있다. 다음 cron 회차는 flock 이 건너뛴다(정상)
```

- 3단이 "반박" 이거나 에스컬레이션을 요청하면 Teams 제목에 **⚠️ 이견 있음** 이 붙는다.
  그 경우 조치 실행 전에 `refute_*.json` 을 사람이 본다. 3차 분석은 설계상 하지 않는다.
- 2·3단만 끄기: crontab 줄에 `DEEP_DISABLE=1` 추가 (1단 보고는 유지됨)
- 2단 프롬프트에 이 환경 고유 지식(blue/green 롤백, ConfigMap apply, pmc/helpdesk 금지 등)이
  하드코딩되어 있다 — **환경이 바뀌면 02-deepdive.prompt.md 를 고칠 것.**

## 8. 사건 기억 (Layer 4) — 2026-08-21 추가

에이전트가 종결된 과거 사건을 계속 다시 파내던 문제의 해법이자, 나중에 가벼운
조치를 에이전트가 하게 되는 토대다.

```
~/.ops-agent/incidents.md      사건 기억 (append-only)
  [발생]      자동 — 분석할 때 사건명·알림·판정 기록
  [해소]      자동 — 알림이 전부 꺼진 틱에서 감지해 기록
  [조치기록]  사람 — bash resolve.sh "<사건명>" "<해결 방법 한 줄>"
```

- 기억(최근 40줄)은 1단·2단 입력에 자동으로 붙는다. 종결 사건의 잔상은 무시하고,
  같은 패턴이 재발하면 과거 [조치기록] 을 조치 후보로 인용한다.
- 수동 시험(SNAPSHOT_FILE)은 기억에 기록하지 않는다 — 시험이 기억을 오염시키면 안 된다.
- ⚠️ 한계: 해소 감지는 "모든 알림이 꺼진 틱" 기준이다. 사건 A 가 끝나도 사건 B 가
  계속 울리는 동안에는 A 의 해소가 기록되지 않는다(전부 꺼질 때 함께 기록됨).
- Layer 3(자동 조치)로 가는 길: [조치기록] 이 충분히 쌓이면 되돌리기 있는 L1급
  조치부터 화이트리스트로 검토한다. 그때도 실행 권한은 지금의 읽기 전용 SA 가 아니라
  **새 SA + 사람 승인 게이트**로 만든다 (00-rbac.yaml 주석의 원칙).

## 9. 관망(settle)과 사건 연속성 — 2026-08-21 추가

리허설에서 같은 사건이 속보 2번으로 갈라지는 문제(알림들의 `for` 시차 합류)를 고쳤다.

```
관망:     새 알림 조합을 보면 6분(SETTLE_SEC=360) 관망 후, 조합이 안정됐을 때 분석.
          360초인 이유: TargetDown(for 10m)과 KubePodNotReady(for 15m)의 합류 시차가 5분.
          부수 효과: 관망 중 스스로 꺼지는 깜빡임은 분석 없이 지나간다.
연속성:   지금 조합이 열린 사건의 상위집합이면 새 사건이 아니라 확장 —
          사건명 유지 + [속보·갱신]/[상보·갱신] 으로 표시.
대가:     첫 보고가 ~4분 늦어진다 (실측 13분 → 예상 ~17-20분). 대신 첫 보고가
          완전한 그림이고, 같은 사건이 여러 개로 갈라지지 않는다.
상태 파일: ~/.ops-agent/open.d/ (열린 사건), ~/.ops-agent/pending (관망)
```
