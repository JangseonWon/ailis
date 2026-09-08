# AILIS 관측 스택 — 적용 절차

**작성자**: 조민현(chomh@gccorp.com)
**날짜**: 2026-08-06

Prometheus / Grafana / Alertmanager 를 클러스터에 올리는 절차다.
배포서버에서 사람이 직접 실행한다. 이 레포는 GitOps가 아니므로 git push만으로는 아무것도 반영되지 않는다.

---

## 구성 요약

| 항목 | 값 | 근거 |
|---|---|---|
| 차트 | upstream `prometheus-community/kube-prometheus-stack` | 팀 관행(superset·redis·strimzi 전부 upstream + values를 git에) |
| 네임스페이스 | `monitoring` (신규) | 컴포넌트별 전용 ns 관행 |
| 배치 | 관측 전용 노드 `k3s-monitoring` (`node-role=monitoring`) | 앱 노드와 자원·디스크 분리 |
| 스토리지 | `local-path` / Prometheus 80Gi | Prometheus 공식 문서가 NFS 미지원을 명시 |
| 보관 | 30일, `retentionSize: 60GB` | local-path가 용량을 강제하지 않아 상한 명시가 필수 |
| 스크랩 | ServiceMonitor, 앱 15초 / 인프라 30초 | `monitoring/scrape-decision.md` |
| Grafana | `grafana.gcgenome.com` (hosts 파일) | DNS 등록 한도 소진 + 열람자 소수 |

> ⚠️ Rancher(2.14.2)가 이 클러스터에 설치되어 있으나 사용하지 않는다.
> Rancher의 `rancher-monitoring` 차트를 **추가로 설치하면 안 된다.** 동일한
> `monitoring.coreos.com` CRD 소유권이 충돌하고 ServiceMonitor를 두 Prometheus가
> 중복 스크랩한다. 갈아탈 때는 한쪽을 완전히 제거한 뒤 설치할 것.

---

## 사전 요구사항

### 1. 관측 노드 — 준비 완료 (2026-08-06)

전용 노드가 이미 join되어 있다.

| 항목 | 값 |
|---|---|
| 노드명 | `k3s-monitoring` |
| CPU / 메모리 | 4 / 7.75Gi |
| 디스크 | 144Gi (여유 130Gi) |
| OS | Ubuntu 24.04.3 |
| 라벨 | `node-role=monitoring` |
| 테인트 | `dedicated=monitoring:NoSchedule` |
| `role` 라벨 | 없음 → 애플리케이션 파드가 오지 않음 |

values.yaml의 `nodeSelector`와 `tolerations`가 위 라벨·테인트에 맞춰져 있다.
**둘 중 하나라도 어긋나면 파드가 오류 없이 Pending에 머문다.**

테인트가 `NoSchedule`이므로 `nodeSelector`만 넣고 `tolerations`를 빠뜨리면
노드가 파드를 밀어내 스케줄 자체가 되지 않는다. 반드시 둘을 같이 둔다.

컴포넌트별 배치:

| 컴포넌트 | 배치 | 이유 |
|---|---|---|
| Prometheus | 관측 노드 고정 | `local-path` 데이터가 노드에 묶임 |
| Alertmanager | 관측 노드 고정 | 침묵 설정 PVC |
| Grafana | 관측 노드 고정 | 대시보드 PVC |
| Prometheus Operator | 관측 노드 고정 | 앱 노드에서 축출되면 CR 변경이 조용히 미반영됨 |
| kube-state-metrics | 관측 노드 고정 | 앱 노드에 두면 그 노드가 죽을 때 같이 죽어, 정작 필요한 순간에 클러스터 상태 지표에 공백이 생김 |
| **node-exporter** | **전 노드 (DaemonSet)** | 노드별 지표가 목적이므로 모든 노드에 떠야 한다. 모든 taint를 허용(`operator: Exists`)한다 |

노드를 교체하거나 추가할 경우:

```bash
kubectl label node <노드명> node-role=monitoring
kubectl taint node <노드명> dedicated=monitoring:NoSchedule
```

**`role=primary` 또는 `role=secondary` 라벨은 붙이지 말 것.**
붙이면 애플리케이션 파드가 이 노드로 스케줄된다(전 Deployment 템플릿에 해당 nodeAffinity가 걸려 있다).

권장 사양(신규 노드 추가 시 참고):

| 항목 | 권장 | 최소 |
|---|---|---|
| CPU | 2 | 2 |
| 메모리 | 8Gi | 4Gi |
| 디스크 | 100Gi | 60Gi |

디스크만 여유를 두는 이유: `local-path`는 볼륨 확장이 불가능하다. 부족해지면 PVC를 새로 만들고 데이터를 옮겨야 한다.

> Ubuntu Server를 LVM으로 설치하면 볼륨 그룹의 일부만 논리 볼륨에 할당된다.
> `vgs`로 미할당 공간을 확인하고 `lvextend -l +100%FREE` + `resize2fs`로 확장할 것.
> k3s-w2/w3가 47Gi로 보이던 것도 같은 원인이었다.
> `k3s-monitoring`은 144Gi가 정상 인식되어 조치가 불필요했다.

### 2. values.yaml — 미결 항목 없음

`TODO:` 로 검색해도 남은 항목이 없다. 모든 값이 확정되었다.

PVC는 80Gi, `retentionSize`는 60GB로 확정했다. `local-path`에서는 PVC의 용량 값에
강제력이 없으므로 실제 상한은 `retentionSize`이며, 보관 기간을 늘릴 때 PVC 재생성 없이
그 값만 조정하면 된다.

`nodeSelector`는 `node-role: monitoring` 라벨 기준이므로 노드 이름을 직접 적을 필요는 없다.
노드를 교체해도 같은 라벨만 붙이면 values 수정 없이 옮겨간다.

### 3-1. Teams 채널 분리 (운영 / 개발)

웹훅 URL을 2개 받는다. `create-teams-webhook-secret.sh` 가 둘 다 입력받아
하나의 Secret에 `webhook-url` / `webhook-url-dev` 두 키로 넣는다.

```
alertname = Watchdog        → teams-heartbeat   12h
namespace =~ ".*-dev"       → teams-dev         critical 12h / warning 24h / info 72h
그 외                        → teams             critical  4h / warning 24h / info 72h
```

`.*-dev` 는 `ailis-dev` 뿐 아니라 `kafka-dev`, `redis-dev`, `superset-dev` 도 잡는다.

> ⚠️ **routes 는 첫 일치에서 멈춘다.** namespace 분기가 severity 분기보다
> 아래로 내려가면 dev 알림이 운영 채널로 새어 나간다. 설정은 정상 로드되고
> 알림도 나가기 때문에 채널을 대조해보기 전에는 알아채기 어렵다.

> ⚠️ **노드·클러스터 지표에는 `namespace` 라벨이 없다.**
> `node_filesystem_avail_bytes`, `kube_node_status_condition` 등은 dev 분기에
> 걸리지 않고 운영 채널로 간다. **의도한 동작이다** — 노드 장애는 dev/prod
> 구분 없이 같은 문제이기 때문이다.
> "dev 라우팅을 넣었는데 노드 알람이 왜 계속 오지"의 답이 이것이다.

개발용 Power Automate 흐름이 아직 없으면 스크립트에서 Enter만 치면 된다.
운영 URL로 대체되어 라우팅은 동작하되 두 채널이 같은 곳으로 간다.
나중에 흐름을 만든 뒤 스크립트를 다시 실행하면 분리된다.

### 3-2. Teams 웹훅 — Power Automate Workflows로 확정 (2026-08-07)

`msteamsv2_configs` 를 사용한다. 구형 O365 커넥터용 `msteams_configs` 와는
페이로드 형식이 달라 서로 대체할 수 없다.

**⚠️ `msteamsv2_configs` 는 Alertmanager 0.28 이상에서만 지원된다.**

버전이 낮으면 Alertmanager가 설정 파싱에 실패해 `CrashLoopBackOff` 로 뜬다.
조용히 실패하지 않으므로 파드 로그를 보면 바로 원인이 나온다.

배포 스크립트가 설치 전 `[3/7]` 단계에서 차트가 쓸 이미지 태그를 출력한다.
직접 확인하려면:

```bash
helm template kube-prometheus-stack prometheus-community/kube-prometheus-stack \
  -f kube-prometheus-stack-values.yaml -n monitoring \
  | grep -oE 'quay.io/prometheus/alertmanager:[^"]+' | head -1
```

버전이 낮을 경우 대응 순서:

1. 차트 버전 상향을 먼저 검토한다 (가장 깔끔)
2. 그래도 안 되면 `msteamsv2_configs` 를 주석 처리하고 범용 `webhook_configs` +
   변환 브리지를 둔다

알림 본문은 `title`/`text` 를 직접 작성해 한글로 표시한다.

차트 88.1.5 기준 `alertmanager.tplConfig` 기본값이 `false` 라서, 설정이 `tpl` 없이
`toYaml` 로만 렌더링된다. 따라서 `{{ .Status }}` 같은 Go 템플릿이 Helm 에 먹히지
않고 Alertmanager 로 그대로 전달된다.

> ⚠️ `tplConfig` 를 `true` 로 바꾸면 Helm 이 템플릿을 먼저 해석해 알림 본문이
> 빈 값으로 나간다. **조용히 실패하는 유형이라 발견이 늦다.**
> 바꿔야 한다면 `{{ "{{" }} ... {{ "}}" }}` 로 전부 이스케이프할 것.

차트 기본 알림 134개는 문구가 영문이다. 규칙을 끄고 다시 쓰는 대신 템플릿에서
**제목과 조치 안내만 한글로 매핑**했다. `expr` 이 복잡해 옮겨 적다 틀리면 알림이
조용히 안 뜨는데, 그건 영문으로 뜨는 것보다 나쁘기 때문이다.
매핑에 없는 알림은 영문 알림명이 그대로 나오며, 자주 뜨는 것을 보고 늘리면 된다.

발생 시각은 `.StartsAt.Local` 로 찍고, `alertmanagerSpec.containers` 로
`TZ=Asia/Seoul` 을 병합해 KST 로 표시한다.

### 4. 이름 해석 — DNS 아님, 각 PC의 hosts 파일

```
172.19.208.113    grafana.gcgenome.com
```

**DNS에 등록하지 않았다.** 사내 DNS의 `gcgenome.com` 호스트 등록 한도(50개)가
소진되어 신규 등록이 불가했고, 열람자가 소수라 hosts로 충분하다고 판단했다.

`172.19.208.113`은 ingress-nginx의 externalIP다. `superset-aris.gcgenome.com`,
`kafkaui.gcgenome.com` 등 13개 도메인이 같은 IP를 쓴다. ingress-nginx가 Host
헤더로 구분하므로 IP만으로는 접속되지 않는다(404).

#### 각 PC 설정 (1회)

1. 메모장을 **관리자 권한으로 실행**
2. `C:\Windows\System32\drivers\etc\hosts` 열기
3. 맨 아래에 위 한 줄 추가 후 저장
4. `ipconfig /flushdns`

접속: `http://grafana.gcgenome.com` (ID `admin`)

#### 한계 — 언제 DNS로 넘어가야 하나

| 상황 | 판단 |
|---|---|
| 열람자 2~5명 | hosts로 충분 |
| 신규 인원 안내가 번거로워짐 | DNS 검토 |
| 휴대폰·태블릿에서 봐야 함 | DNS 필요 (hosts 설정 불가) |
| **Teams 알림에 Grafana 링크를 붙임** | **DNS 필요** — hosts 없는 사람은 클릭해도 안 열린다 |

DNS로 전환하게 되면 **각자 hosts 한 줄만 지우면 되고 서버 설정은 그대로**다.
호스트명이 같기 때문이다.

hosts 설정 없이 서버 쪽만 확인하려면:

```bash
curl -s -o /dev/null -w "%{http_code}\n" -H "Host: grafana.gcgenome.com" http://172.19.208.113/
```

`302`(로그인 리다이렉트)면 인그레스는 정상이다.

---

## 적용 절차

### 0) 배포서버 접속 및 최신화

```bash
ssh k8s@172.19.207.198
cd ~/workspace/ailis-deploy
git pull
cd helm/monitoring
```

**`git pull`을 빠뜨리면 이전 버전의 values로 배포된다.** 파이프라인 어디에도 pull이 없다.

### 1) Secret 생성 (helm 설치 전)

```bash
bash create-grafana-admin-secret.sh
bash create-teams-webhook-secret.sh
```

두 Secret이 없으면 파드가 뜨지 못한다. URL과 비밀번호는 git에 남지 않는다.

### 2) 배포

```bash
bash monitoring-deploy.sh
```

스크립트가 먼저 사전 점검을 수행한다 — values 파일 존재, 노드 라벨, Secret 2개. 하나라도 없으면 설치 전에 중단하고 조치 방법을 안내한다.

### 3) 확인

```bash
# 모든 파드가 Running 인지
kubectl get pods -n monitoring

# PVC가 Bound 인지 (Pending이면 노드 라벨 또는 디스크 문제)
kubectl get pvc -n monitoring

# 파드가 의도한 노드에 떴는지
kubectl get pods -n monitoring -o wide
```

Prometheus 스크랩 대상 확인:

```bash
kubectl port-forward -n monitoring svc/kube-prometheus-stack-prometheus 9090:9090
# 브라우저에서 http://localhost:9090/targets
```

> 트랙 A가 Service 템플릿에 `monitoring: ailis` 라벨을 붙이기 전까지는
> `ailis-services` 대상이 0개다. **정상이며 오류가 아니다.**

Grafana 접속:

```
http://grafana.gcgenome.com     (각 PC hosts 등록 후. 4절 참고)
```

hosts 설정 전이거나 사내망 밖이라면 SSH 터널로 우회한다. 노트북에서 한 줄이면 된다:

```bash
ssh -L 3000:localhost:3000 k8s@172.19.207.198 \
  'kubectl port-forward -n monitoring svc/kube-prometheus-stack-grafana 3000:80'
# 브라우저에서 http://localhost:3000
```

> 배포서버에서 `kubectl port-forward` 만 실행하면 그 서버의 localhost 에 묶여
> 내 PC 에서는 접속되지 않는다. 위처럼 SSH 로컬 포워딩과 함께 써야 한다.

### 4) 인그레스 서비스 이름 검증

`grafana-ingress.yaml`이 참조하는 서비스 이름이 실제와 다를 수 있다.

```bash
kubectl get svc -n monitoring | grep grafana
```

다르면 `grafana-ingress.yaml`의 `backend.service.name`을 고치고 다시 적용한다.

```bash
kubectl apply -f grafana-ingress.yaml
```

---

## 설치 후 검증 항목

관측 스택이 실제로 동작하는지 확인할 것들이다. 서비스 오픈 전이라 의도적으로 망가뜨려 볼 수 있는 시기다.

| # | 검증 | 방법 |
|---|---|---|
| 1 | not-ready 파드도 스크랩되는가 | 파드의 readiness를 일부러 실패시키고 지표가 계속 들어오는지 확인. `scrape-decision.md` 6절의 미확인 항목 |
| 2 | 노드 디스크 지표가 잡히는가 | `node_filesystem_avail_bytes` 쿼리. 앱 노드 디스크 문제를 잡아낼 지표다 |
| 3 | 파드 재시작이 잡히는가 | 파드를 강제 삭제하고 `kube_pod_container_status_restarts_total` 확인 |
| 4 | Teams 알림이 도달하는가 | 임의 알림 규칙을 만들어 발생시켜 확인 |
| 5 | Watchdog 신호가 오는가 | Teams에 12시간 간격으로 도착하는지. 이게 끊기면 관측 스택 이상 |

---

## 롤백

전부 지우고 다시 시작하려면:

```bash
helm uninstall kube-prometheus-stack -n monitoring
kubectl delete ns monitoring
```

CRD는 helm uninstall로 지워지지 않는다. 완전히 제거하려면:

```bash
kubectl get crd | grep monitoring.coreos.com | awk '{print $1}' | xargs kubectl delete crd
```

> ⚠️ CRD를 지우면 그 CRD로 만들어진 모든 리소스가 사라진다. 이 클러스터에는
> 관측 스택 외에 `monitoring.coreos.com` CR을 쓰는 것이 없음을 확인했으나,
> 실행 전에 `kubectl get servicemonitors -A` 로 다시 확인할 것.

`monitoring` 네임스페이스만 지우면 앱에는 영향이 없다. 되돌리기 쉬운 구성이다.

---

## 알려진 제약

| 제약 | 내용 | 대응 |
|---|---|---|
| **노드 장애 시 이력 소실** | `local-path`는 노드 로컬 디스크다. 노드가 죽으면 다른 노드에서 빈 TSDB로 시작한다 | 감수. NFS는 Prometheus가 지원하지 않아 대안이 아니다 |
| **볼륨 확장 불가** | `local-path`는 `ALLOWVOLUMEEXPANSION: false` | 처음부터 여유 있게 할당 |
| **관측 노드와 앱 노드가 같은 물리 호스트** | 호스트 장애 시 앱과 관측이 동시에 죽고 알림도 못 나간다 | Watchdog 알림으로 관측 스택 사망을 감지 |
| **배포 중 신규 색상 미관측** | ServiceMonitor는 스위칭 전 색상을 보지 못한다 | 필요해지면 PodMonitor 추가. `scrape-decision.md` 5절 |
| **PVC 크기가 추정 기반** | 파드당 시계열 개수를 약 600으로 추정 | 트랙 A 실측값으로 재계산 |

---

---

## 로그 수집 (Loki + Fluent Bit)

지표와 별개의 파이프라인이다. 두 줄기는 Grafana 에서만 만난다.

```
[지표]  micrometer → /actuator/prometheus → Prometheus 가 긁어감 (pull)
[로그]  log4j2 → stdout → 노드 파일 → Fluent Bit 이 보냄 (push) → Loki
```

### 구성

| 컴포넌트 | 배치 | 이유 |
|---|---|---|
| **Loki** | `k3s-monitoring` 고정 | 데이터가 `local-path` 로 노드에 묶임 |
| **Fluent Bit** | **전 노드 (DaemonSet)** | 로그 파일이 각 노드에 있음. node-exporter 와 같은 논리 |

`helpdesk` 를 빼면 **ingress-nginx 요청 로그**를 잃는다. "화면이 안 떠요" 조사의 출발점이다.

### 설치

```bash
cd ~/workspace/ailis-deploy && git pull
cd helm/monitoring && bash loki-deploy.sh
```

**앱을 건드리지 않는다.** 이미 쌓이고 있는 로그 파일을 읽을 뿐이라 재배포·설정 변경이 없다.

### 수집 대상

넓게 모으고 확실한 것만 제외한다. **안 모은 로그는 되살릴 수 없지만**(노드 로그는 순환 삭제),
과하게 모은 것은 나중에 줄이면 되기 때문이다.

| 제외 | 이유 |
|---|---|
| `cattle-*`, `fleet-*`, `local`, `p-*` | Rancher 계열. 팀이 안 쓰는 도구라 필요해질 일이 없음 |
| `jenkins` | 빌드 로그에 자격증명이 찍힐 수 있음. Jenkins 자체 UI 에 로그가 남아 있음 |

제외는 `fluent-bit-values.yaml` 의 `grep` 필터 한 블록이다. 바꾸려면 그것만 지우고
DaemonSet 을 재시작하면 된다.

### ⚠️ Loki 에는 용량 기반 보관이 없다

Prometheus 의 `retentionSize` 에 해당하는 설정이 **없다.** 시간 기준만 가능하다.
같은 노드·같은 디스크를 Prometheus 와 공유하므로, Loki 가 디스크를 채우면
Prometheus 까지 죽는다.

보완 장치 3개:

1. `retention_period: 720h` (30일) + **`compactor.retention_enabled: true`**
   → 후자가 없으면 **설정만 있고 삭제가 아예 안 된다**
2. `ingestion_rate_mb: 2` — 로그 폭주 시 유입 자체를 막음
3. `Loki디스크부족` 알림 (80% / 30분) — 실질적인 마지막 안전장치

### ⚠️ Loki 가 죽어도 앱은 지킨다

```
Loki 다운 → Fluent Bit 이 버퍼링 → 상한 없으면 앱 노드 메모리를 위협
```

관측 도구가 앱을 죽이는 상황이라 반드시 막아야 한다.
`mem_buf_limit 10MB` + `storage.type filesystem` + `storage.backlog.mem_limit 16M` 로
**"로그를 잃더라도 앱은 지킨다"** 쪽으로 잡았다.

### 라벨 규칙

```
사용   namespace, pod, container, host, app, deploy
금지   trace_id, request_id, user_id 등 요청 단위 값
```

라벨 조합 하나가 스트림 하나다. 요청 단위 값이 들어가면 스트림이 무한히 늘어
Loki 성능이 붕괴한다. **본문에서 찾을 것은 라벨로 만들지 않는다.**

`pod` 를 포함한 이유: Prometheus 지표에도 `pod` 라벨이 있어서, 빼면
"이 파드 지표 → 이 파드 로그" 동선이 끊긴다. Loki 를 고른 최대 이유가 그 동선이다.

### 자격증명 마스킹

Fluent Bit 의 Lua 필터가 JWT / password / secret / Bearer 토큰을 치환한다.

**방어선이지 근본 해결이 아니다.** 근본은 애플리케이션이 비밀을 로그에 안 쓰는 것이다.
패턴이 조금만 달라도 새므로, 이걸 믿고 애플리케이션 수정을 미루면 안 된다.

#### 검증 [1] — 패턴 단위 테스트 (클러스터에서 Lua 실행)

설정 검사는 "패턴이 존재하는지"만 본다. **실제로 치환되는지는 Lua 를 실행해야
알 수 있다.** 개발 PC 에 Lua 인터프리터가 없으므로 클러스터를 쓴다.

핵심은 **배포된 ConfigMap 에서 스크립트를 꺼내 테스트**한다는 점이다.
패턴을 테스트 파일에 복사해두면 설정과 조용히 어긋난다.

```bash
# [1] 실제로 도는 mask.lua 를 꺼낸다
CM=$(kubectl get cm -n monitoring -o name | grep -i lua | head -1)
kubectl get "$CM" -n monitoring -o jsonpath='{.data.mask\.lua}' > /tmp/mask.lua
wc -l /tmp/mask.lua        # 비어 있으면 ConfigMap 이름/키를 확인할 것

# [2] 테스트 케이스를 이어 붙여 클러스터에서 실행
#     ⚠️ helm/monitoring 디렉터리 안에서 실행한다. 경로가 현재 디렉터리 기준이다.
cat /tmp/mask.lua mask-test.lua \
  | kubectl run luatest -n monitoring --rm -i --restart=Never \
      --image=lua:5.4 -- lua -
```

**17케이스(양성 10 + 음성 7)** 를 검사한다. 음성 케이스가 중요하다 —
과잉 마스킹은 뒤 문장까지 먹어서 로그를 못 쓰게 만든다.

> 실제로 첫 배포에서 이쪽이 터졌다(2026-08-11).
> `keep passwd= empty should stay` → `keep passwd= ***MASKED*** should stay`
> 구분자 뒤의 `%s*` 가 공백을 건너뛰고 다음 단어를 값으로 잡았다.
> 당시 음성 케이스는 `passwd=` 로 문장이 끝나는 것뿐이라 이 결함을 못 잡았다.
> **뒤에 문장이 이어지는 형태**를 넣어야 걸린다.

> ⚠️ `lua:5.4` 는 Docker Hub 이미지다. 클러스터가 공개 레지스트리를 pull 할 수
> 있어야 한다. 관측 스택이 `quay.io` / `docker.io` 에서 받아온 전례가 있으므로
> 대개 문제없지만, 실패하면 아래로 확인한다.
>
> ```bash
> kubectl get pods -n monitoring -o jsonpath='{range .items[*]}{.spec.containers[*].image}{"\n"}{end}' | sort -u
> ```

패턴을 고칠 때마다 이 테스트를 돌린다. 마스킹은 이미 결함 3건이 나왔던 부분이라
회귀 검사가 필요하다.

#### 검증 [2] — 실물 로그로 종단 확인

패턴이 맞아도 필터가 연결되지 않았거나 필드를 놓칠 수 있다.
실제 로그를 흘려 Loki 까지 마스킹된 채로 들어가는지 본다.

> ⚠️ **`--rm -it` 로 짧게 띄우면 안 된다.**
>
> Fluent Bit 의 `Refresh_Interval` 이 10초다. 새 로그 파일을 10초마다 찾는다.
> 파드가 3초 만에 죽고 `--rm` 으로 삭제되면 **스캔 전에 파일이 사라져
> Loki 에 아무것도 안 들어간다.** 그런데 화면상으로는 "마스킹 실패" 와
> "수집 누락" 이 똑같이 보인다(둘 다 기대한 결과가 없음).
>
> 그리고 `-it` 로 붙으면 터미널에 파드 자신의 stdout 이 그대로 찍힌다.
> 그건 Fluent Bit 을 거치기 '전' 원본이라 판정 근거가 될 수 없다.
> 실제로 이걸 마스킹 결과로 오독한 적이 있다(2026-08-12).
>
> → **최소 60초 이상 살려두고, 판정은 Loki 조회 결과로만 한다.**

```bash
# 임시 파드로 테스트 로그를 흘린다 (실제 비밀번호를 쓰지 말 것)
# -it 없이 띄우고, Fluent Bit 이 파일을 발견할 시간을 준다.
kubectl run mask-test -n ailis-dev --restart=Never --image=busybox -- sh -c '
  echo "MASKTEST plain passwd=testpw1234 here"
  echo "MASKTEST json {\"adminId\":\"X\",\"passwd\":\"testpw5678\"}"
  echo "MASKTEST escaped {\\\"passwd\\\":\\\"testpw9999\\\"}"
  echo "MASKTEST jwt eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ4In0.abc123"
  echo "MASKTEST keep passwd= empty should stay"
  sleep 120
'
```

30초쯤 뒤 Grafana Explore 에서:

```logql
{namespace="ailis-dev"} |= "MASKTEST"
```

Grafana 를 안 열고 터미널에서 판정하려면:

```bash
kubectl port-forward -n monitoring svc/loki 3100:3100 >/dev/null 2>&1 &
sleep 4
curl -sG 'http://localhost:3100/loki/api/v1/query_range' \
  --data-urlencode 'query={namespace="ailis-dev"} |= "MASKTEST"' \
  --data-urlencode 'limit=50' \
  --data-urlencode "start=$(date -d '15 minutes ago' +%s)000000000" \
  | jq -r '.data.result[].values[][1]' | sort -u
kill %1

# 끝나면 정리
kubectl delete pod mask-test -n ailis-dev
```

> 출력이 **아무것도 없으면** 마스킹 문제가 아니라 **수집이 안 된 것**이다.
> 파드를 더 오래 살려두고 다시 하거나, Fluent Bit 로그를 먼저 본다.

기대 결과 (2026-08-11 실측으로 5줄 모두 확인함):

| 입력 | 기대 출력 |
|---|---|
| `plain passwd=testpw1234 here` | `plain passwd=***MASKED*** here` |
| `json {"adminId":"X","passwd":"testpw5678"}` | `"passwd":"***MASKED***"` |
| `escaped {\"passwd\":\"testpw9999\"}` | `\"passwd\":\"***MASKED***\"` |
| `jwt eyJ...` | `jwt ***JWT_MASKED***` |
| `keep passwd= empty should stay` | **그대로** (여기가 마스킹되면 과잉) |

| 이상 상황 | 판정 |
|---|---|
| `testpw1234` 가 그대로 보임 | ❌ 패턴이 안 맞는다. Lua 를 고쳐야 함 |
| 5번째 줄의 `empty` 가 마스킹됨 | ❌ 과잉 마스킹. 구분자 뒤 `%s*` 를 의심할 것 |
| 아무것도 안 나옴 | 수집 자체가 안 되는 것. Fluent Bit 로그 확인 |

**다섯 줄을 다 넣는 이유:**
- 이스케이프 형태와 평문 형태는 경로가 다르다. dev 는 JSON, prod 는 평문이라
  한쪽만 확인하면 다른 쪽이 새는 것을 못 본다.
- 마지막 줄은 **음성 케이스**다. 마스킹 검증은 "가려졌는가"만 보기 쉬운데,
  과잉 마스킹은 그 방식으로는 절대 안 잡힌다. 실제로 이 줄 하나가
  결함을 잡아냈다.

Fluent Bit 이 Lua 오류를 내고 있지는 않은지도 함께 본다.

```bash
kubectl logs -n monitoring -l app.kubernetes.io/name=fluent-bit --tail=50 | grep -i "lua\|error"
```

#### 검증 [3] — 로그 형식이 정상화됐는지 (트랙 A 요청)

`logging.config` 제거 전에는 log4j2 가 설정 로드에 실패해 **DefaultConfiguration**
으로 폴백하고 있었다. 제거 후 Spring Boot 기본 설정이 쓰이면 팀 패턴이 적용된다.

수집된 로그의 **첫 글자**로 구분한다.

```
정상   2026-08-11 14:23:45 [thread] INFO ...     ← 날짜로 시작. 팀 패턴
폴백   14:23:45.123 [thread] INFO ...            ← 시각만. log4j2 기본
```

Grafana Explore 에서:

```logql
{namespace="ailis-dev", app="actionlog-app"}
```

몇 달간 폴백 상태였던 서비스가 정상화됐는지 보는 지표다.
`ailis-prod` 는 원래 팀 패턴이었으므로 변화가 없어야 한다 — 양쪽이 같아지면 성공이다.

### 로그 형식 — dev / prod 모두 평문으로 통일됨 (2026-08-11)

수집기는 로그 본문을 파싱하지 않으므로 형식이 바뀌어도 설정 변경이 없다.
다만 아래 경위는 같은 곳을 다시 잘못 짚지 않도록 남긴다.

**한때 dev 만 JSON 이었고, 그중 `actionlog-service` 하나만 평문이었다.**

`application-dev.yml` 의 `logging.config: classpath:log4j2-json.yaml` 때문인데,
12개 서비스 중 11개는 정상 로드되어 JSON 을 냈고 `actionlog-service` 만
`DefaultConfiguration` 으로 폴백했다.

원인은 **파서 부재**다. log4j2 가 `.yaml` 설정을 읽으려면
`jackson-dataformat-yaml` 이 필요한데, 어느 서비스도 이를 직접 선언하지 않고
전부 다른 라이브러리의 전이 의존성으로 들어온다. 유입 경로가 서비스마다 달라
의존성이 가장 적은 `actionlog-service` 에서 빠졌다.

> ⚠️ **"Config Server 속성이 늦게 도착해 `logging.config` 가 무시된다"는 설명은
> 틀렸다.** 초기에 그렇게 추정했으나 폐기했다.
> `logging.config` 와 `logging.level.*` 은 모두 `LoggingApplicationListener` 가
> `ApplicationEnvironmentPreparedEvent` 에서 처리하며, 실제로 도착해서 읽혔다.
> 11개 서비스가 로드에 성공한 것이 그 증거다.
> **갈린 것은 도착 시점이 아니라 형식 대비 파서 존재 여부였다.**

**해결은 `application-dev.yml` 에서 `logging.config` 를 제거하는 것**으로 했다.
파서를 추가하는 방향은 지금 12개는 고치지만 새 서비스에서 재발한다.
지정을 없애면 "로드 실패" 상태 자체가 사라지고 Spring Boot 기본 log4j2 설정이
쓰여 팀 패턴이 적용된다.

> `log4j2-json.yaml` 이라는 파일명은 log4j2 자동탐색 대상이 아니다
> (`log4j2.yaml` / `log4j2.xml` / `log4j2-spring.xml` 등이 표준).
> 따라서 12개 레포에 파일이 남아 있어도 아무것도 로드되지 않는다.
> **다만 누가 `log4j2.yaml` 로 리네임하면 그 서비스만 JSON 이 되고
> 파서 문제가 되살아난다.** 마스킹의 `Merge_Log` 대응을 남겨둔 이유가 이것이다.

---

## 관련 문서

- `monitoring/runbook.md` — **알림별 장애 대응 절차. 알림을 받은 사람이 여는 문서다**

---

## Grafana 대시보드 — git 으로 관리한다

```bash
cd helm/monitoring && bash dashboards-deploy.sh
```

`dashboards/*.json` 을 `grafana_dashboard=1` 라벨이 붙은 ConfigMap 으로 만든다.
Grafana 사이드카가 그 라벨을 감시해 자동으로 읽어간다. 파드 재시작이 필요 없다.

**UI 에서 만들면 Grafana PVC 안에만 남는다.** PVC 가 날아가거나 재설치하면
같이 사라지고, 누가 언제 무엇을 바꿨는지도 알 수 없다.

> ⚠️ **UI 에서 대시보드를 고쳐도 저장되지 않는다.** ConfigMap 이 원본이다.
> 고치려면 `dashboards/*.json` 을 수정하고 스크립트를 다시 실행한다.
> UI 에서 실험한 뒤 JSON 을 내보내(Share → Export) 커밋하는 흐름이 편하다.

> ⚠️ 대시보드에 Loki 패널이 있으면 **Loki 데이터소스가 먼저 있어야 한다.**
> 없으면 그 패널만 조용히 비어 보이고 오류는 안 난다. 스크립트가 미리 경고한다.

ConfigMap 하나의 크기 상한은 약 1MB 다. 파일당 하나씩 만들어 그 상황을 피하고,
900KB 를 넘으면 스크립트가 건너뛰며 알린다.
- `monitoring/scrape-decision.md` — 스크랩 방식 결정 근거, 트랙 A 작업 명세
- `monitoring/version-decisions.md` — **차트 버전 선택 근거와 고정 이유**
- `monitoring/00-cluster-probe.sh` — 클러스터 조사 스크립트 (읽기 전용)

구축 중 발견한 인프라 이슈(플랫폼 문서 오류 / 앱 노드 디스크 / role 라벨 제한 /
control-plane 단일화)는 관측 스택 코드와 결합되지 않고 읽을 대상도 인프라 담당자이므로
Obsidian vault에 정리했다.

```
ARIS/Issues/AILIS k8s 클러스터 구조 조사 및 인프라 이슈 정리.md
```
