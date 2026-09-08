# 관측·관제 현황

**이 문서가 "지금 상태"의 단일 출처입니다.** 10줄만 읽으면 파악되게 유지합니다.
설계 근거나 절차는 여기 쓰지 않습니다 — 아래 "어느 문서를 볼 것인가" 참고.

---

## 지금 상태 (2026-09-01)

| 영역 | 상태 |
|---|---|
| 관측 스택 (Prometheus/Grafana/Alertmanager) | ✅ 운영 중 |
| 로그 수집 (Loki + Fluent Bit) | ✅ 5개 노드 정상. 디스크 상한 적용됨 |
| 앱 계측 (micrometer) | ✅ dev 12개 + **prod 12개 전부** (9/1 실측 — 공백 종결, 아래 참고) |
| 스크랩 타겟 | ✅ **dev + prod 15타겟(12서비스) 전부 `up=1`. 실패 0개** (9/1 실측) |
| 알림 → Teams 전달 | ✅ 발송·해소 모두 확인됨 |
| 커스텀 알림 규칙 | ✅ 8개 로드됨 |
| Layer 1 (컨텍스트 수집기) | ✅ `04-incident-report.sh` 동작 확인 |
| Layer 2 (진단 에이전트) | ✅ **가동 중** (2026-08-20) — k8s-manager crontab 10분, 소넷, 자동업데이트 고정. 채점 통과(필수 7/7), Teams 배선 확인 |
| 외부 서버 관측 — **5대** | ✅ aries·taurus·gemini(DB M)·pisces(DB S)·lims(Lims1) **전부 가동(8/31)** — 지표+데몬 로그+알림 25종. TV 관제 월 대시보드 포함 |

## ✅ prod 관측 공백 — 종결 (2026-09-01 실측 확인)

**prod 12개 서비스 전부 수집 중이다.** `up{namespace="ailis-prod"}` 15타겟(12서비스,
블루/그린·복수 인스턴스 포함) 전원 `1`. fo-base 파드 직접 조회로 `/actuator/prometheus` 200 +
지표 정상도 확인했다(누적 27k회 스크랩 흔적 — 약 열흘 전부터 수집되고 있었음).

8/19 시점의 "6개 미수집(404/401/500)" 표는 그 사이 해소됐는데 **이 문서가 갱신되지 않았다.**
단일 출처 문서가 실물보다 낡아 있던 사례 — 공백을 닫은 사람이 여기도 같이 고쳐야 한다.
(당시 표와 500 조사 기록은 git 이력 `4279e19` 이전 판 참고)

## 다음 할 일 (우선순위)

1. `kafka-dev` 브로커 OOM — Kafka CR 의 resources/jvmOptions 검토.
   ⚠️ `strimzi-cluster-operator` 가 살아 있어야 CR 변경이 반영된다(현재 정상).
2. **Aries서버* 알림 임계값 실측 조정** — 9/4 께 일주일치 기준선을 보고. 특히 메모리(5%)와
   스왑활동(1000 pages/s)은 추측 초안이다.
3. **lims 서버 후속 (팀장 답변 대기)** — 메모리 기준선 5% 수용 여부(임계 조정 vs 서버 조치),
   failed 데몬 19개 LIMS 파트 인계(cassandra 최우선, free/test 는 정리 대상).
4. **에이전트 Layer 3 (간단한 일 자동화)** — 날짜가 아니라 **데이터 트리거로 착수**:
   `agent/automation-candidates.md` 참고. 선행 작업은 조치기록 습관(현재 기록률 ~17%).
   후보 1위 ImagePullBackOff→rollout undo 는 3회 반복으로 트리거 절반 충족.

## 완료 (2026-08-28)

- **KSM 632회 재시작 원인 규명·종결.** 8/10~8/18 API 서버 경로 간헐 단절
  (`no route to host` → 기동 즉시 exit 1). OOM 0회·CPU 스로틀링 0 교차확인, probe kill 아님.
  **8/18 09:31 KST 이후 재시작 0** — DNS 이관 네트워크 작업 즈음 해소 정황.
  rollout restart 로 카운터 리셋(만성 재시작 절 퇴장).
  **단일 노드 문제가 아니었다**: `kafka-dev` `entity-operator`(누적 194회, `helpdesk` 노드)도
  마지막 사망이 8/18 00:32:49Z — KSM(00:31:55Z, `k3s-monitoring` 노드)과 **1분 차 동시 종결**.
  서로 다른 노드의 두 만성 크래시가 같은 순간 끝났으므로 **클러스터 공통의 API 서버 연결
  문제**였고, entity-operator 만성 재시작도 같은 사건으로 함께 종결 처리한다.
- node-exporter `CPUThrottlingHigh` 반복 — limit `200m → 500m` 상향(에이전트 사건
  `0828-0604_monitoring`). **하루 관찰 후 스로틀링 잔존 시 제거 재논의.**
- 리포트 만성 재시작 표에 **"마지막 사망" 열 추가** — 누적 카운터를 현재진행형으로
  오독(에이전트가 휴면 이력을 "18일째 재시작 중"으로 보고)하는 문제의 구조적 재발 방지.

## 완료 (2026-08-31) — 대시보드 정리 + ARIS/Lims 분리

- 도움말/읽는법/한계 텍스트 패널 전부 제거(overview·services·pods·external — 팀 결정: 안 읽음),
  표기 통일: 상태 "정상"→"Green", 0 카운트→"-". agent 대시보드만 제외(접힌 행에 사건 목록과 한 몸).
- **ARIS 개요에서 Lims 오염 제거**: 알림 타일·표는 `server="" , job!~"scrapeConfig/.*"`,
  노드 디스크·CPU 는 `job="node-exporter"`. ⚠️ **개요에 새 패널을 만들 때 이 필터를 꼭 따라할 것** —
  지표 저장소가 하나라 필터 없는 쿼리는 Lims 서버가 섞인다. (Lims 쪽은 `server=~".+"` 로 반대 분리)
- 조사용 외부 서버 대시보드는 기본 자동새로고침 끔(로그 열람 스크롤 리셋 방지). TV 는 1m 유지.
- ~~Teams 채널 ARIS/Lims 공용~~ → **2026-09-01 분리 완료** (아래 절 참고)

## 완료 (2026-09-01) — LIMS 알림 채널 분리 + IP 접속 인그레스

- **teams-lims 수신자 + 라우팅 2갈래**: `server=~".+"`(커스텀 규칙) / `job=~"scrapeConfig/.*"`
  (외부 타겟 TargetDown). severity 분기보다 위(첫 일치 정지). **변이 검증 통과** —
  시험 알림이 LIMS 채널에만 도착, 운영 채널 무소식 확인.
- **예외 1개**: `로그유실` 은 sum() 이 라벨을 떨궈 클러스터/LIMS 구분 불가 — 운영 채널 유지
  (공용 파이프라인). LIMS 서버발 로그유실이 운영 채널에 뜨는 유일한 교차점.
- Secret 은 3키(webhook-url / -dev / -lims)가 됨. ⚠️ **재생성 시 URL 3개 전부 재입력** —
  스크립트가 지우고 새로 만든다. 미입력 키는 운영 URL 로 폴백(발송은 되고 분리만 안 됨).
- (부수) hosts 를 못 고치는 기기(아이패드 등)용 **Grafana 캐치올 인그레스** 추가
  (`grafana-catchall-ingress.yaml`) — 이름 없는 IP 직접 접속(172.19.208.113)을 Grafana 로.
  기존 이름 기반 라우팅 무영향, 외부(인터넷) 노출 없음(사설 IP), HTTP 평문 로그인은 기존 상태
  그대로라 TLS 도입은 별도 개선 후보.

## 완료 (2026-08-31) — 외부 서버 4대 확산 + TV 관제 월

- **taurus(208.102)·gemini(208.171, DB Master)·pisces(208.172, DB Slave)**: Rocky 9.4 —
  aries 레시피 그대로(node_exporter 1.12.1 + IPAddressAllow + fluent-bit Quadlet 5.0.9).
- **lims(210.215, 팀장 호칭 Lims1)**: CentOS 7 — 변형 3가지: IPAddressAllow 미지원(노출 수용),
  `MemoryLimit=`(구 systemd 문법), fluent-bit 은 podman 없어 **docker run --restart=always**.
  돌아가는 앱 컨테이너 없음 확인(json-file 드라이버, 컨테이너는 우리 fluent-bit 뿐) —
  나중에 docker 로 앱 올리면 컨테이너 로그 수집을 별도로 붙일 것.
- 검증: `up{server=~".+"}` 5서버 × 2타겟 전부 1, 규칙 20개 로드, e2e 로그 4대 확인.
- 에러 로그 패널 교정: priority 기준 폐기(실측 — 앱 에러가 전부 priority 6) → 본문 키워드.
  Fluent Bit 3건 교정(UNIT 제거 / 자기 로그 제외 / drop_single_key raw)을 5대 공통 반영.
- **TV 관제 월**: `dashboards/external-servers-tv.json` (`uid: external-servers-tv`).
  변수 없음(5대 고정)·1분 갱신·에러로그 발생량·발생 중 알림 표.
  TV 띄우기: `http://grafana.gcgenome.com/d/external-servers-tv?kiosk` (TV PC 에 hosts 필요).

## 완료 (2026-08-31) — aries 데몬 로그 → Loki (Phase 2)

- **경로**: journald → Fluent Bit(aries) → `loki.gcgenome.com`(hosts 해석, ingress 172.19.208.113)
  → Loki. **push 경로만 개방**(`loki-push-ingress.yaml`, 조회는 404 — Loki 무인증이라 필수).
  라벨: `job=journal, host=aries` + `unit`(데몬명)·`priority`. e2e 검증 통과(logger → Grafana).
- **Fluent Bit 은 RPM 이 아니라 podman/Quadlet** (`/etc/containers/systemd/fluent-bit.container`,
  클러스터와 동일 이미지 5.0.9). RPM 저장소가 Rocky9 에서 404 + SHA1 서명 거부.
  설정은 `/etc/fluent-bit/fluent-bit.conf`. 자원 상한 + IPAddressAllow(아웃바운드 Loki 입구 포함) 적용.
- 🔍 **aries 의 journald 는 휘발 모드다** — `/var/log/journal` 이 없고 `/run/log/journal`(램)뿐.
  재부팅하면 서버 로그가 전량 소실되던 구성. Loki 30일 보관이 이를 처음으로 메웠다.
- 수집기 자체 감시: `external-servers-logging` 스크랩 타겟(:2020). **기존 `로그유실`(전체 합산)과
  TargetDown 이 자동으로 aries 를 덮어 신규 규칙 0개.**
  🔴 이 CR 이름에 "fluent-bit" 을 넣으면 `로그수집중단`(job 정규식 + 노드 수 비교)이 오염되어
  클러스터 수집기 사망에 침묵한다. 이름으로 회피했다 — 파일 주석 참조.
- 대시보드에 데몬 로그(전체/에러) 패널 추가. + Aries서버데몬실패 규칙 —
  **변이 검증 통과**(더미 유닛 failed → Teams 발생 → reset-failed → 해소, 대시보드 타일 반영 확인).

## 완료 (2026-08-28) — 외부 서버 aries 관측 편입 (Phase 1)

- **클러스터 밖 첫 관측 대상**: aries(172.19.208.101, Dell 물리/Rocky 9.5/KVM 호스트).
  node_exporter v1.12.1(클러스터와 동일 버전) + systemd 자원 상한 + `IPAddressAllow`
  접속 필터(허용: k3s-monitoring 172.19.207.217 만. 차단 검증 완료).
  9100 접속이 안 되면 aries 의 `/etc/systemd/system/node_exporter.service.d/ipallow.conf` 부터.
- 스크랩: `scrapeconfig-external-servers.yaml` (⚠️ `release: kube-prometheus-stack` 라벨 필수 —
  없으면 apply 성공 + 타겟만 조용히 미생성). 대시보드: `dashboards/external-servers.json`
  (`server` 라벨 변수 — 서버 추가 시 대시보드 수정 불필요).
- 알림: `prometheusrule-external-servers.yaml` — Aries서버{디스크부족·디스크소진예상·메모리부족·
  스왑활동지속} 4종. 수집 중단은 기본 TargetDown 이 외부 타겟도 잡는 것을 **변이 검증으로 확인**
  (node_exporter 정지 → Teams 도착 → 해소까지). 자작 중복 규칙 안 만듦.
- ~~관제 에이전트는 aries 알림에 반응하지 않는다(실측)~~ → 🔴 **틀린 기록이었다 (2026-09-01 정정).**
  8/28 시험 알림은 몇 분 만에 해소돼 10분 주기 에이전트가 물기 전에 끝났던 것.
  지속 알림(lims 데몬실패 18h+)이 생기자 물었고, 예측대로 클러스터 증거만으로 반쪽 분석을
  ARIS 채널에 올렸다. → **orchestrator.sh 의 IGNORE_ALERT_JQ 에 외부 서버 제외 추가**
  (server 라벨 / job=scrapeConfig 판별). 편입하려면 Layer 1 외부 서버 증거 추가 선행 — 후속 과제.
  교훈: "시험 중 반응 없음"을 "반응 안 함"으로 기록했다. 부정 관찰은 관찰 시간이 조건이다.

## 완료 (2026-08-19)

- 게이트웨이 401 해소 — dev bo·fo, prod bo. `TargetDown` 3일 연속 발생이 끝났다.
- `/actuator` 외부 차단 — dev·prod 503 확인.
- Fluent Bit 디스크 상한 `5G` 가 `[OUTPUT]` 에서 실제 동작(ConfigMap 확인).
- 알림 규칙 5개 → 8개. 디스크 감시를 추세 기반으로 전환.
- Layer 1 수집기 완성.

> prod 게이트웨이는 **`develop` → `main` 머지 후 배포**가 경로다. prod 파이프라인은 `main` 을 본다.
> 머지 전 `git log --oneline origin/main..origin/develop` 로 무엇이 같이 실려 가는지 확인할 것 —
> 지표 하나 고치려고 남의 미완성 작업을 prod 로 올리면 안 된다. 섞여 있으면 `main` 에서
> 갈라 체리픽하는 편이 안전하다.

## 미해결로 남긴 것

| 항목 | 왜 남겼나 |
|---|---|
| 트레이싱 전무 | 별도 이니셔티브. "A 장애인데 B/C/D 에서 알람" 은 이것 없이 못 푼다 |
| 노드 카오스 테스트 | 노드 5대 전부 못 건드린다. 파드 수준만 가능 |
| not-ready 파드 스크랩 지속 여부 | ServiceMonitor 가 실물로 잘 돌고 있어 후순위로 내렸다 |
| `send_resolved` 로 메시지 2배 | 지금은 조용해서 문제없다. 알림이 늘면 critical 만 남기는 것을 검토 |

---

## 에이전트 범위 원칙 (2026-08-20 결정) — 트리거는 좁게, 증거는 넓게

**"이 알림을 받은 사람이 여러 컴포넌트를 가로질러 판단해야 하는가?"** 가 기준이다.
그렇다 → 에이전트 영역. 아니다(스택트레이스 읽으면 끝) → 그 서비스 개발자(L1) 영역.

| | 결정 |
|---|---|
| 트리거 | 파드·노드·디스크·수집 파이프라인 (현행 유지). **에이전트 범위 = 알림 규칙 범위** — 규칙을 추가하면 자동 확장 |
| 증거 | 스냅샷 3절 부록에 **앱 에러율 맥락**(5xx율·에러로그율 상위) 포함. 트리거 아님 |
| dev exception | **영구 제외.** dev 가 깨지는 것은 정상. 넣으면 8/18 원인이었던 알림 피로 재생산 |
| **오픈 후 승격 2종** | **prod 에러율 급증** + **Kafka consumer lag** — 초안·근거·선행조건은 `helm/monitoring/prometheusrule-ailis.yaml` 맨 아래 "서비스 오픈 후 승격할 규칙" 블록 |

⚠️ 오픈 후 승격 시 임계값은 반드시 **실측 기준선**으로 정한다. 미오픈 상태에서 추측으로
잡은 임계값은 이 프로젝트에서 전부 틀렸다(`노드디스크부족 for: 1h` 사례).

## Layer 2 설계 — 알림 단위가 아니라 사건 단위

⚠️ **"알림 하나당 에이전트 하나" 는 구조적으로 안 된다.** 2026-08-18 사건이 증명했다.
알림 16개가 떴고 각각 단독으로는 그럴듯한 결론이 나오지만 전부 틀린다.
특히 `로그수집중단` 단독 분석은 "파드 재시작" 이라는 **해로운 조치**를 낸다
(백로그가 그대로라 다시 죽는다).

```
알림 N개  --[5분 디바운스]-->  1단 상관관계 (전체 스냅샷 1회)
                                "하나의 사건으로 묶이는가? 시간 순서와 인과는?"
                                출력: 사건 M개 (보통 1~2)  ※ "별개다" 라고 답할 수 있어야 한다
                                  |
                                  +-- 2단 심층 (사건당 1회, 관련 부분만 입력)
                                  |
                                  +-- 3단 반대 (사건당 1회) "이 결론을 반박해봐라"
                                        |
                                        +-- 두 의견이 갈리면 사람에게 에스컬레이션
```

**에이전트에 넣을 절**: 1(파드 이상) · 2(Condition 전이) · 4(알림 이력) · 5(파이프라인) · 7(계측 신뢰도).
나머지는 사람용. 2026-08-18 에 실제로 판단 근거가 된 것이 이 5개다.

**비용 방어** (이게 설계의 절반이다)
- 웹훅마다 호출하지 않는다. 디바운스로 묶는다.
- 시간당 호출 상한. 넘으면 "분석 생략" 을 Teams 로 **통보**한다(조용히 넘기지 않는다).
- 의견이 갈릴 때 3차 호출을 하지 않는다. 사람에게 넘긴다.

---

## 이 클러스터에서 반복된 결함 유형

**"쿼리는 맞는데 값이 안 들어온다"** 가 이 프로젝트의 지배적 실패 모드다.
알림이 조용한 것을 정상으로 읽게 되므로, **지표가 없는 것보다 틀린 것이 위험하다.**

| 사례 | 무엇이 틀렸나 |
|---|---|
| `container_oom_events_total` = 0 | cgroup v2 에서 채워지지 않는다. 실제 OOM 을 놓쳤다 |
| `노드디스크부족` 발생 0건 | `for: 1h` 인데 압박이 20분만 유지됐다 |
| Fluent Bit `storage.total_limit_size` | `[SERVICE]` 에 두면 조용히 무시된다 |
| `로그수집중단` | 타겟이 전부 사라지면 빈 결과가 되어 침묵한다(`or vector(0)` 로 고침) |
| kube-state-metrics 632회 재시작 | 지표 출처가 불안정하면 그 지표의 알림 전부를 의심해야 한다 |

**검사 방법 자체가 오염된 사례도 같은 빈도로 나왔다.**

| 사례 | 교훈 |
|---|---|
| Grafana 검색어가 ingress·Loki 로그에 남아 자기 자신을 찾음 | 조회 흔적을 조회 대상에서 제외 |
| `sort -u` 가 한글을 중복 판정해 규칙 2개를 버림 | `LC_ALL=C` 강제 |
| `grep -c` 로 설정의 '위치' 를 판정 | 개수는 위치를 말해주지 않는다 |
| `node_uname_info{nodename=}` 조인이 0건 | `nodename` 은 OS 호스트명. 노드명과 다를 수 있다 |
| `lastState.terminated.reason` 을 판정에 사용 | 한 번 재시작한 파드에 영원히 남는다. 건강한 파드 24개 오탐 |
| `kill %1` 로 port-forward 정리 | 잡 번호는 예측 불가다. **PID(`$!`)를 잡아야 한다.** 첫 것이 안 죽어 포트를 점유하고, 이후 5회가 전부 같은 파드를 찔러 결과가 무의미했다 |
| port-forward 기동 확인 없이 curl | `Forwarding from` 을 확인한 뒤에만 결과를 쓴다. 안 뜬 상태의 curl 결과는 옆 포트의 값이다 |

**공통 교훈: 검사가 스스로 실패했을 때 "정상" 으로 보이지 않게 만들어야 한다.**
빈 결과·0건·기본값이 "문제 없음" 과 구별되지 않는 검사는 없는 것보다 나쁘다.
그래서 알림 규칙에는 `or vector(0)` 을, 리포트에는 대조군(positive control)과
"대조 대상 없음 ≠ 일치" 문구를, 스크립트에는 기동 확인을 넣었다.

---

## 어느 문서를 볼 것인가

| 목적 | 문서 |
|---|---|
| **지금 상태 / 다음 할 일** | **이 문서** |
| 장애가 났다. 무엇부터 보나 | `04-incident-report.sh` 실행 → 그다음 `runbook.md` |
| 알림별 대응 절차 | `runbook.md` |
| 적용 절차 · 알려진 제약 · 검증 항목 | `README.md` |
| 차트/이미지 버전과 그 선택 이유 | `version-decisions.md` |
| 스크랩 방식을 왜 그렇게 정했나 | `scrape-decision.md` (**동결**. 현황은 이 문서) |
| 2026-08-18 장애 전말 | Obsidian `ARIS/Issues/AILIS 클러스터 장애 현행 분석 (2026-08-18).md` |

**스크립트**

| 스크립트 | 용도 | 안전성 |
|---|---|---|
| `00-cluster-probe.sh` | 클러스터 사전 조사 | 읽기 전용 |
| `01-verify-collection.sh` | 로그 수집 범위 검증 | 읽기 전용 |
| `02-verify-alert-routing.sh` | 라우팅·억제 검증 | 가짜 알림 주입(격리됨). `--teams` 없으면 발송 없음 |
| `03-probe-kafka-ingress.sh` | Kafka/ingress 사전 조사 | 읽기 전용 |
| `04-incident-report.sh` | **장애 스냅샷 리포트 (Layer 1)** | 읽기 전용 |

---

## 트랙 구분은 없어졌다 (2026-08-19)

원래 트랙 A(앱 계측) / 트랙 B(관측 스택)로 나눠 별개 세션으로 진행했다.
**Layer 1 이 본질적으로 가로지르는 작업이라 주제 경계가 무의미해졌다** —
Fluent Bit 설정 하나를 고치려고 Loki 한도, 알림 라우팅, 노드 구성을 다 알아야 했다.
같은 파일을 양쪽이 수정해 브랜치가 두 번 갈라졌고 중복 작업이 발생했다.

**지금 규칙**
- `ailis-deploy` 쓰기는 한 곳에서만 한다.
- 병렬이 필요하면 **읽기 전용 작업만 위임**한다(조사·검증·측정). 충돌이 구조적으로 불가능하다.
- ⚠️ `helm/monitoring/` 은 사람(장선님)도 수정한다. 커밋 전 `git status -sb` 로 브랜치 확인,
  `git add <경로>` 로 경로 지정(`git add -A` 는 남의 미추적 파일을 삼킨다),
  push 전 `git log --oneline origin/main..HEAD` 로 무엇이 실려 가는지 확인.

~~`track-a-status.md`~~ / ~~`track-b-reply.md`~~ 는 이 문서로 통합하고 삭제했다(git 이력에 남아 있다).
