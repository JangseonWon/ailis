# AILIS 장애 대응 런북

**작성자**: 조민현(chomh@gccorp.com)
**날짜**: 2026-08-11
**대상**: 팀 전체 (알림을 받은 사람 누구나)

알림이 왔을 때 **무엇을 확인하고 무엇을 하는지**를 알림별로 적어둔 문서입니다.

특정 담당자만 장애를 처리할 수 있는 상태를 없애는 것이 목적입니다. 알림을 본 사람이
이 문서를 열어 그대로 따라갈 수 있어야 하고, **자기가 해도 되는 일과 남겨둘 일을 구분할
수 있어야** 합니다.

---

## 이 문서가 정본입니다

같은 내용이 여러 곳에 있습니다. **고칠 때는 이 문서를 먼저 고치고**, 아래를 함께 맞춥니다.
한 곳만 고치면 며칠 뒤 "어느 게 맞는 절차냐"를 아는 사람이 한 명만 남습니다.

| 위치 | 무엇이 들어 있나 |
|---|---|
| **이 문서** | **정본. 절차 · 판단 기준 · 권한 경계** |
| `helm/monitoring/kube-prometheus-stack-values.yaml` | Teams 알림 본문의 한글 제목과 요약 (11종) |
| `helm/monitoring/prometheusrule-ailis.yaml` | 커스텀 알림 4종의 임계치와 조치 요약 |
| `helm/monitoring/dashboards/ailis-overview.json` | 각 패널 description 의 "빨간색이면 할 일" |
| vault `ARIS/Issues/Grafana 접속 및 사용 안내 (팀 공유)` | 접속 방법, 화면 보는 법 |

---

## 시작하기 전에 — 권한 등급

**조치마다 등급이 붙어 있습니다.** 자기 등급을 넘는 것은 하지 말고 넘기십시오.

| 등급 | 누가 | 할 수 있는 것 |
|---|---|---|
| **L0** | **누구나** | 읽기 전용. `kubectl get/describe/logs`, Grafana 조회. **아무것도 망가뜨릴 수 없습니다** |
| **L1** | 해당 서비스 개발자 | 자기 서비스의 파드 재시작, 재배포, 로그 레벨 조정 |
| **L2** | 인프라 담당(조민현) | 노드 작업, 디스크 확장, `helm upgrade`, 알림 규칙, 라벨·테인트 변경 |

> ⚠️ **L0 은 마음껏 하십시오.** 조사를 망설이는 것이 잘못된 조치보다 더 자주 문제를 키웁니다.
> 반대로 **L2 를 혼자 시도하는 것이 이 환경에서 가장 위험합니다** — 노드 라벨 하나로 앱
> 파드가 관측 노드로 쏟아지거나, 알림이 통째로 끊기는데 조용히 실패합니다.

### 어느 환경인지 먼저 봅니다

| 네임스페이스 | 급한가 |
|---|---|
| `ailis-prod` | **급합니다.** 실사용 영향 |
| `ailis-dev`, `kafka-dev`, `redis-dev` 등 `*-dev` | 급하지 않습니다. 배포·실험으로 깨지는 것이 정상입니다 |
| 비어 있음 | **노드·클러스터 알림입니다.** 노드 지표에는 `namespace` 라벨이 없어 항상 운영 채널로 갑니다. dev/prod 공통 문제이므로 의도한 동작입니다 |

---

## 어느 알림이든 처음 3분 (공통)

1. **Teams 알림 본문 맨 아래 `알림명`을 확인합니다.** 제목은 한글이지만 그 줄에 원본
   영문명이 있습니다. 이 문서에서 그 이름으로 찾습니다.
2. **개요 대시보드를 엽니다** — http://grafana.gcgenome.com/d/ailis-overview
   알림 시점 전후로 시간 범위를 맞춥니다.
3. **혼자 대응하지 않습니다.** 대응을 시작했다는 것만 팀에 남기십시오. 같은 알림을 두 명이
   각자 조치하는 것이 장애보다 위험할 때가 있습니다.

판단이 안 되면 **그대로 두고 공유하는 것이 정답입니다.** 늦게 보는 것보다 잘못 만지는
것이 나쁩니다.

---

## 알림 색인

| 알림명 (Teams 제목) | 심각도 | 등급 | 항목 |
|---|---|---|---|
| `KubePodCrashLooping` (파드 반복 재시작) | critical | L0→L1 | [1](#1-kubepodcrashlooping--파드-반복-재시작) |
| `KubePodNotReady` (파드 준비 안 됨) | critical | L0→L1 | [2](#2-kubepodnotready--kubecontainerwaiting--파드가-뜨지-못함) |
| `KubeContainerWaiting` (컨테이너 기동 실패) | warning | L0→L1 | [2](#2-kubepodnotready--kubecontainerwaiting--파드가-뜨지-못함) |
| `KubeDeploymentReplicasMismatch` (배포 replica 불일치) | warning | L0→L1 | [3](#3-kubedeploymentreplicasmismatch--배포-replica-불일치--bluegreen-정체) |
| `TargetDown` (지표 수집 실패) | warning | L0→L2 | [4](#4-targetdown--지표-수집-실패) |
| `노드디스크부족` / `NodeFilesystemAlmostOutOfSpace` | warning | L0→L2 | [5](#5-노드디스크부족--nodefilesystemalmostoutofspace) |
| `KubeNodeNotReady` / `KubeNodeUnreachable` (노드 다운) | critical | L0→L2 | [6](#6-kubenodenotready--kubenodeunreachable--노드-다운) |
| `KubeMemoryOvercommit` / `KubeCPUOvercommit` | warning | L0→L2 | [7](#7-kubememoryovercommit--kubecpuovercommit--초과-예약) |
| `로그수집중단` | warning | L0→L2 | [8](#8-로그수집중단) |
| `로그유입급증` / `KubePersistentVolumeFillingUp` | warning | L0→L2 | [9](#9-로그유입급증--kubepersistentvolumefillingup) |
| **알림이 12시간 넘게 아무것도 안 옴** | — | L0→L2 | [10](#10-watchdog-신호-끊김--관측-스택-사망-의심) |
| `메모리부족종료` (컨테이너 OOMKilled) | warning | L0→L1 | [11](#11-메모리부족종료--컨테이너-oomkilled) |

---

## 1. KubePodCrashLooping — 파드 반복 재시작

**무슨 뜻인가**: 컨테이너가 죽고 살아나기를 반복하고 있습니다. 쿠버네티스가 자동으로
되살리기 때문에 **화면은 정상으로 보일 수 있습니다.**

### 확인 (L0)

```bash
# 어느 파드인지
kubectl get pods -n <네임스페이스> | grep -v Running

# ⭐ 죽기 직전 로그 — 원인은 거의 항상 여기 있습니다
kubectl logs -n <네임스페이스> <파드명> --previous --tail=100

# OOMKilled 인지
kubectl describe pod -n <네임스페이스> <파드명> | grep -A 5 "Last State"
```

> ⚠️ **`--previous` 가 핵심입니다.** 이걸 빼면 방금 살아난 깨끗한 로그가 나와서
> "이상 없다"고 결론내게 됩니다. 실제로 자주 발생하는 오판입니다.

Grafana 쿼리:

```promql
increase(kube_pod_container_status_restarts_total{namespace="ailis-prod"}[10m])
```

로그로 원인을 볼 때 (Explore → Loki):

```logql
{namespace="ailis-prod", pod="<파드명>"} |~ "ERROR|Exception"
```

### 판단 기준

| 상황 | 판단 |
|---|---|
| 배포 직후 1~2회 | **정상입니다.** 넘어갑니다 |
| `Last State: OOMKilled` | 메모리 부족. limit 조정이 필요합니다 → L2 와 협의 |
| 로그에 DB/Kafka 연결 실패 | 의존 대상이 원인. 그쪽을 먼저 봅니다 |
| 로그에 앱 예외(NPE, Bean 생성 실패 등) | 코드·설정 문제 → 해당 서비스 개발자(L1) |
| dev 환경 | 급하지 않습니다. 배포 중일 가능성이 큽니다 |

### 조치

1. **(L0)** 위 로그를 확보해 팀에 공유합니다. **여기까지만 해도 대응의 절반입니다.**
2. **(L1)** 원인이 자기 서비스 코드·설정이면 수정 후 재배포합니다.
3. **(L1)** 직전 배포가 원인으로 보이면 이전 버전으로 되돌리는 것을 먼저 검토합니다.
4. **(L2)** 메모리 limit 조정, 노드 자원 문제는 인프라와 함께 처리합니다.

---

## 2. KubePodNotReady / KubeContainerWaiting — 파드가 뜨지 못함

**무슨 뜻인가**: 파드가 살아는 있지만 트래픽을 받을 준비가 안 됐거나(NotReady), 컨테이너가
시작조차 못 하고 있습니다(ContainerWaiting).

### 확인 (L0)

```bash
# ⭐ Events 에 원인이 그대로 적혀 있습니다. 여기부터 봅니다
kubectl describe pod -n <네임스페이스> <파드명>
```

`Events` 항목의 메시지로 갈라집니다.

| Events 메시지 | 뜻 | 다음 |
|---|---|---|
| `Insufficient memory` / `cpu` | 노드에 자리가 없음 | [7번](#7-kubememoryovercommit--kubecpuovercommit--초과-예약) |
| `ImagePullBackOff` / `ErrImagePull` | 이미지 태그·레지스트리 문제 | L1. 배포 파이프라인 확인 |
| `CreateContainerConfigError` | ConfigMap/Secret 누락 | L1. `ailis-app-config` 확인 |
| `Readiness probe failed` | 앱이 기동 중이거나 의존 대상에 못 붙음 | 로그 확인 (아래) |
| `node(s) had untolerated taint` | 스케줄 대상 노드가 없음 | L2 |

```bash
# readiness 실패면 앱 로그를 봅니다
kubectl logs -n <네임스페이스> <파드명> --tail=100
```

### 판단 기준

- **배포 중이면 정상일 수 있습니다.** Jenkins에 진행 중인 배포가 있는지 먼저 확인하십시오.
- **10분 이상 지속되면 정상이 아닙니다.** blue/green 스위칭은 타임아웃이 없어서 Jenkins가
  실패로 끝나지 않고 계속 기다립니다([3번](#3-kubedeploymentreplicasmismatch--배포-replica-불일치--bluegreen-정체) 참고).
- 우리 서비스는 전부 WebFlux 라서 DB(R2DBC)·Kafka에 붙지 못하면 readiness가 실패합니다.
  **파드 문제가 아니라 의존 대상 문제인 경우가 흔합니다.**

### 조치

1. **(L0)** `describe` 의 Events 와 로그를 공유합니다.
2. **(L1)** 이미지·설정 문제면 수정 후 재배포합니다.
3. **(L2)** taint/스케줄 문제, 노드 자원 부족은 인프라가 처리합니다.

---

## 3. KubeDeploymentReplicasMismatch — 배포 replica 불일치 / blue/green 정체

**무슨 뜻인가**: 원하는 파드 수와 실제 수가 다릅니다. **배포 중에는 정상적으로 발생합니다.**

### 확인 (L0)

```bash
kubectl get deploy -n <네임스페이스>
kubectl get pods -n <네임스페이스> -o wide
```

```promql
kube_deployment_status_replicas_unavailable{namespace="ailis-prod"} > 0
```

### 판단 기준 — 이 환경 고유의 함정

blue/green 배포는 이 순서로 진행됩니다.

```
1. Jenkins 가 신규 색상(green) 배포
2. switchingLb.sh 가 green 이 다 뜰 때까지 대기      ← 여기서 멈추면 무한 대기
3. Service 를 green 으로 전환
4. 구 색상(blue) 삭제
```

> ⚠️ **2번 대기 루프에는 타임아웃이 없습니다.** 신규 색상이 뜨지 못하면 배포 잡이 영원히
> 돌면서 **실패로도 끝나지 않습니다.** 실제로 겪은 사고입니다.
>
> 게다가 이 구간의 green 파드는 Service selector 에 걸리지 않아 **지표가 수집되지
> 않습니다.** 정작 필요한 순간에 그래프가 없으므로, 이때는 `kubectl` 과 로그로 봅니다.

| 상황 | 판단 |
|---|---|
| 배포 중 + 5분 이내 | 정상 |
| 배포 중 + 10분 이상 | **정체입니다.** Jenkins 잡이 대기 중일 뿐 진행되지 않습니다 |
| 배포와 무관 | [2번](#2-kubepodnotready--kubecontainerwaiting--파드가-뜨지-못함)으로 원인을 찾습니다 |

### 조치

1. **(L0)** Jenkins 콘솔에서 해당 잡이 대기 중인지 확인하고 공유합니다.
2. **(L0)** `kubectl get pods -o wide` 로 신규 색상 파드의 상태를 확인합니다.
   ```bash
   kubectl logs -n <네임스페이스> <신규색상파드> --tail=100
   ```
3. **(L1)** 원인이 앱이면 수정 후 재배포합니다. 배포 잡은 취소해야 합니다(자동 종료되지 않습니다).
4. **(L2)** 노드 자원 부족이면 인프라와 함께 처리합니다.

---

## 4. TargetDown — 지표 수집 실패

**무슨 뜻인가**: Prometheus 가 대상에서 지표를 긁지 못하고 있습니다.

> ⚠️ **이 알림이 떠 있는 동안은 다른 지표와 대시보드를 믿을 수 없습니다.**
> 지표가 안 들어오는 것과 "정상"은 화면에서 구분되지 않습니다. 그래서 개요 대시보드에서도
> 이 값을 맨 위에 둡니다.

### 확인 (L0)

```promql
up{namespace=~"ailis-.*|monitoring"} == 0
```

```bash
# 파드가 아예 죽은 것인지 (그렇다면 그게 원인이고 이 알림은 결과입니다)
kubectl get pods -n <네임스페이스>
```

Prometheus 대상 화면 (L0, 배포서버 접근 필요):

```bash
kubectl port-forward -n monitoring svc/kube-prometheus-stack-prometheus 9090:9090
# 브라우저: http://localhost:9090 → Status → Target health
```

### 판단 기준

| 상황 | 판단 |
|---|---|
| 배포 직후 1~2분 | 정상. 파드 교체 중입니다 |
| 특정 서비스 하나 | 그 파드가 죽었거나 actuator 응답이 없습니다 |
| 여러 대상이 동시에 | 노드 문제일 수 있습니다 → [6번](#6-kubenodenotready--kubenodeunreachable--노드-다운) |
| `bo-ui` / `fo-ui` 가 대상에 있음 | **설정 오류입니다.** Node/Next.js 라 actuator 가 없어 영구 DOWN 이 됩니다. 라벨을 떼야 합니다 → L2 |
| 5분 이상 지속 | 공유합니다 |

### 조치

1. **(L0)** 파드 상태를 확인해 공유합니다.
2. **(L1)** 자기 서비스 파드가 죽어 있으면 [1번](#1-kubepodcrashlooping--파드-반복-재시작)·[2번](#2-kubepodnotready--kubecontainerwaiting--파드가-뜨지-못함) 절차로 갑니다.
3. **(L2)** ServiceMonitor·라벨 설정 문제는 인프라가 처리합니다. `monitoring: ailis` 라벨이
   붙은 Service 만 대상이 되므로, 새 서비스를 추가했다면 라벨 유무를 확인합니다.

---

## 5. 노드디스크부족 / NodeFilesystemAlmostOutOfSpace

**무슨 뜻인가**: 노드의 루트 파일시스템 여유가 줄고 있습니다. 임계치가 두 단계입니다.

| 알림 | 임계치 | 의미 |
|---|---|---|
| `노드디스크부족` (우리가 추가) | **15% 미만, 1시간 지속** | 조치할 시간이 남아 있는 단계 |
| `NodeFilesystemAlmostOutOfSpace` (차트 기본) | 5% / 3% | **이미 늦은 단계** |

> ⚠️ **kubelet 은 여유가 10% 아래로 떨어지면 파드를 강제로 종료하기 시작합니다.**
> 차트 기본 알림(5%)만 있으면 첫 알림 시점에 이미 앱이 죽고 있습니다. 그래서 15% 알림을
> 따로 넣었습니다. 2026-08-06 조사 때 k3s-w2/w3 가 여유 17% 까지 떨어져 있었는데 아무도
> 모르고 있었습니다.

### 확인 (L0)

```promql
# 여유 기준 — 알림 규칙과 같은 방향입니다 (15% 미만이 알림 발생선)
100 * node_filesystem_avail_bytes{mountpoint="/"} / node_filesystem_size_bytes{mountpoint="/"}

# 사용률 기준 — 개요 대시보드와 같은 방향입니다 (85% 초과가 같은 선)
100 * (1 - node_filesystem_avail_bytes{mountpoint="/"} / node_filesystem_size_bytes{mountpoint="/"})
```

> 대시보드는 **사용률**(막대가 길수록 나쁨), 알림과 이 문서는 **여유**를 씁니다.
> 여유 15% = 사용률 85% 로 같은 지점입니다.

```bash
# 어디가 차지하고 있는지
kubectl describe node <노드명> | grep -A 5 "Allocated resources"
```

### 조치

1. **(L0)** 개요 대시보드의 `노드 디스크 사용률` 패널에서 어느 노드인지, 몇 %인지 확인해
   공유합니다. **90%(여유 10%)에 가까우면 급합니다.**
2. **(L2)** 아래는 인프라 담당이 배포서버에서 진행합니다.
   ```bash
   crictl rmi --prune              # 안 쓰는 컨테이너 이미지 정리 (가장 효과가 큽니다)
   journalctl --disk-usage         # 시스템 로그 용량 확인
   vgs                             # LVM 미할당 공간 확인
   # VFree 가 남아 있으면 확장 가능합니다
   lvextend -l +100%FREE /dev/<vg>/<lv> && resize2fs /dev/<vg>/<lv>
   ```
   > Ubuntu Server 를 LVM 으로 설치하면 볼륨 그룹의 일부만 할당됩니다. k3s-w2/w3 가
   > 이 방법으로 47Gi → 100Gi 가 됐습니다. **디스크를 추가하지 않고도 해결되는 경우가 많습니다.**

### 관측 노드(`k3s-monitoring`)라면

Prometheus(60GB)와 Loki 가 같은 디스크를 씁니다. 로그가 원인인지는 [9번](#9-로그유입급증--kubepersistentvolumefillingup)에서 유입량으로 확인합니다.

> ⚠️ **이 노드 디스크 알림이 로그·지표 저장소의 유일한 실제 안전장치입니다.**
> `local-path` 는 PVC 용량을 강제하지 않아 Loki 나 Prometheus 가 선언한 크기를
> 넘어 노드 디스크를 채울 수 있습니다. PVC 단위로 보는 지표(`kubelet_volume_stats_*`)는
> local-path 에서 파일시스템 전체를 보고하므로 구분에 쓸 수 없습니다.
> **무엇이 채우고 있는지는 노드에서 직접 봐야 합니다.**
>
> ```bash
> kubectl debug node/<노드명> -it --image=busybox -- sh
> du -sh /host/var/lib/rancher/k3s/storage/* 2>/dev/null | sort -h | tail
> exit
> kubectl get pods -n default | grep node-debugger    # 끝나면 정리할 것
> ```
**`local-path` 는 볼륨 확장이 불가능합니다.** 보관 기간을 줄이는 것이 현실적인 조치입니다.

---

## 6. KubeNodeNotReady / KubeNodeUnreachable — 노드 다운

**무슨 뜻인가**: 노드가 응답하지 않습니다. 그 위의 파드는 다른 노드로 재배치됩니다.

> ⚠️ **이 환경에서 특히 중요합니다.** 앱 파드는 `role=primary/secondary` 라벨이 붙은
> **k3s-w2 / k3s-w3 두 대에만** 뜹니다. 한 대가 죽으면 나머지 한 대가 그 파드를 전부
> 받아야 하는데, 자리가 없으면 **파드가 Pending 으로 남아 서비스가 복구되지 않습니다.**

### 확인 (L0)

```bash
kubectl get nodes
kubectl get pods -A -o wide | grep -E "Pending|<노드명>"
kubectl describe node <노드명> | tail -20
```

```promql
# 지금 다른 한 대가 받을 여력이 있는가
100 * sum by (node) (kube_pod_container_resource_requests{resource="memory", namespace=~"ailis-.*"})
  / on(node) group_left() kube_node_status_allocatable{resource="memory"}
```

### 판단 기준

| 상황 | 판단 |
|---|---|
| Pending 파드 없음 | 재배치가 성공했습니다. 서비스는 살아 있습니다 |
| Pending 파드 있음 | **서비스 일부가 죽어 있습니다.** 즉시 공유 |
| 관측 노드(`k3s-monitoring`)가 다운 | 알림·지표가 함께 멈춥니다. Watchdog 도 끊깁니다 → [10번](#10-watchdog-신호-끊김--관측-스택-사망-의심) |

> 관측 노드는 앱 노드와 **같은 물리 호스트**에 있습니다. 호스트 장애 시 앱과 관측이 동시에
> 죽고 알림도 나가지 않습니다. 알려진 제약입니다.

### 조치

1. **(L0)** `kubectl get nodes` 와 Pending 파드 목록을 공유합니다. **여기서 멈추십시오.**
2. **(L2)** 노드 복구, 파드 재배치, 자원 조정은 인프라가 처리합니다.

> ⚠️ **노드 관련 조치를 L0/L1 이 시도하면 안 됩니다.** 라벨 하나로 앱 파드가 관측 노드로
> 쏟아지고, 그러면 관측 스택까지 함께 죽습니다.

---

## 7. KubeMemoryOvercommit / KubeCPUOvercommit — 초과 예약

**무슨 뜻인가**: 파드들이 예약(requests)한 자원 합계가 노드 여력에 근접했습니다.
**지금 장애는 아닙니다.** "한 대가 죽으면 버티지 못한다"는 경고입니다.

### 확인 (L0)

개요 대시보드의 `노드별 메모리 예약률` 패널을 봅니다.

```promql
100 * sum by (node) (kube_pod_container_resource_requests{resource="memory", namespace=~"ailis-.*"})
  / on(node) group_left() kube_node_status_allocatable{resource="memory"}
```

### 판단 기준

| 값 | 판단 |
|---|---|
| 50% 미만 | 정상. 한 대가 죽어도 나머지가 받을 수 있습니다 |
| **50% 초과** | **이중화가 사실상 없는 상태입니다.** 한 대가 죽으면 파드가 Pending 으로 남습니다 |
| 70% 초과 | 신규 배포도 실패할 수 있습니다 |

### 조치

1. **(L0)** 값을 확인해 공유합니다.
2. **(L2)** 노드 증설, requests 조정, 파드 재배치를 검토합니다. **파드를 임의로 옮기지 마십시오.**

---

## 8. 로그수집중단

**무슨 뜻인가**: Fluent Bit 이 일부 노드에서 동작하지 않습니다. DaemonSet 이라 노드 수만큼
떠 있어야 합니다.

> ⚠️ **그 노드의 로그는 지금 버려지고 있으며, 되살릴 수 없습니다.** 노드 로그는 순환
> 삭제됩니다. 장애 조사 중에 "그 시간대 로그가 없네"를 발견하는 상황이 이것입니다.

### 확인 (L0)

```bash
kubectl get pods -n monitoring -l app.kubernetes.io/name=fluent-bit -o wide
kubectl get nodes                    # 노드 수와 대조합니다
kubectl logs -n monitoring -l app.kubernetes.io/name=fluent-bit --tail=30
```

```promql
sum(up{job=~".*fluent-bit.*"}) / count(kube_node_info)
```

### 판단 기준

| 상황 | 원인 |
|---|---|
| 특정 노드에 파드가 아예 없음 | 새로 추가된 노드의 taint. tolerations 가 모든 taint 를 허용해야 합니다(`operator: Exists`) |
| 파드는 있는데 CrashLoop | Lua 마스킹 스크립트 오류 가능성. 로그에 `lua` 검색 |
| 파드는 Running 인데 지표가 없음 | ServiceMonitor 문제 → [4번](#4-targetdown--지표-수집-실패) |

### 조치

1. **(L0)** 위 명령 결과를 공유합니다.
2. **(L2)** tolerations·설정 수정은 인프라가 처리합니다.

---

## 9. 로그유입급증 / KubePersistentVolumeFillingUp

**무슨 뜻인가**: 로그가 평소(약 1.9 GiB/일)의 5배 이상 들어오고 있습니다(30분 지속).

> ⚠️ **디스크가 차기 전에 오는 알림입니다.** 지금 조치하면 됩니다.
> 실제로 디스크가 차면 [5번 노드디스크부족](#5-노드디스크부족--nodefilesystemalmostoutofspace) 이 옵니다.
>
> **Loki 에는 용량 기반 보관 설정이 없습니다.** Prometheus 의 `retentionSize` 에 해당하는
> 것이 없고 시간 기준(30일)만 가능합니다. 그리고 **Prometheus 와 같은 노드·같은 디스크를
> 씁니다. Loki 가 디스크를 채우면 Prometheus 까지 죽습니다.**

### 확인 (L0)

```promql
# 지금 유입량 (GiB/일)
sum(rate(loki_distributor_bytes_received_total[30m])) * 86400 / 1024/1024/1024

# 실제 디스크 여유는 '노드' 기준으로 봅니다 (아래 상자 참고)
100 * (1 - node_filesystem_avail_bytes{mountpoint="/", fstype!~"tmpfs|overlay|squashfs"}
         / node_filesystem_size_bytes{mountpoint="/", fstype!~"tmpfs|overlay|squashfs"})
```

> ⚠️ **`kubelet_volume_stats_*` 로 Loki 사용량을 보지 마십시오.**
> `local-path` 볼륨에서는 PVC 가 아니라 **그 디렉터리가 속한 파일시스템 전체**가
> 보고됩니다. 실측(2026-08-13)에서 PVC 는 30Gi 인데 capacity 가 **144GiB**(노드 디스크)로
> 나왔고, 사용량 그래프에는 Prometheus 의 2시간 TSDB 압축 주기가 그대로 찍혔습니다.
>
> 예전 `Loki디스크부족` 알림이 그 식을 쓰고 있었습니다. 노드디스크부족(85%)과
> **같은 숫자를 80% 에서 먼저** 울렸고, 그래서 노드 디스크 문제를 Loki 문제로 가리켰습니다.
> 그 알림은 걷어냈습니다. 용량을 강제하는 StorageClass 로 옮기면 그때 되살립니다.

**어느 서비스가 로그를 많이 만드는지** (Explore → Loki):

```logql
topk(5, sum by (namespace, app) (rate({namespace=~"ailis-.*"}[5m])))
```

**에러 루프인지** — 같은 예외가 반복되면 스택트레이스가 폭증합니다:

```logql
topk(5, sum by (app, ex) (count_over_time(
  {namespace=~"ailis-.*"} | regexp `(?P<ex>[A-Za-z]+(?:Exception|Error))` [10m])))
```

### 판단 기준

- 특정 서비스가 압도적이면 **DEBUG 레벨이 켜져 있는지** 의심합니다. 가장 흔한 원인입니다.
- 같은 예외가 반복되면 **그 장애가 진짜 문제**입니다. 로그량은 증상일 뿐입니다.
- 배포·장애 중이면 일시적으로 5배가 정상일 수 있습니다. 30분 이상 지속되는지 봅니다.
- 전체가 고르게 늘고 있으면 보관 기간(30일) 자체를 줄여야 합니다.

### 조치

1. **(L0)** 위 `topk` 결과를 공유합니다. 원인 서비스 특정이 절반입니다.
2. **(L1)** 자기 서비스의 로그 레벨을 조정합니다(DEBUG → INFO). 앱 재배포가 필요합니다.
3. **(L2)** `loki-values.yaml` 의 `retention_period` 를 줄이고 재배포합니다(30일 → 14일).
   `local-path` 는 볼륨 확장이 불가능하므로 늘리는 것은 선택지가 아닙니다.

---

## 10. Watchdog 신호 끊김 — 관측 스택 사망 의심

**무슨 뜻인가**: `Watchdog` 은 **조건 없이 항상 발생하는 알림**이며, 12시간마다 Teams 로
`💚 관측 스택 정상` 신호가 옵니다.

**이 신호가 12시간 넘게 오지 않으면 관측 스택 자체가 죽은 것입니다.**
즉 **"알림이 안 온다"와 "장애가 없다"를 구분하는 유일한 장치**입니다.

### 확인 (L0)

Teams 에서 `Watchdog` 또는 `관측 스택 정상` 으로 검색합니다.

> 참고: 과거 알림 본문에 영문 알림명이 없어 `watchdog` 검색으로는 안 나오던 시기가
> 있었습니다(2026-08-10 수정 완료). 지금은 모든 알림 본문 맨 아래에 원본 알림명이 있습니다.

```bash
kubectl get pods -n monitoring
```

### 조치

1. **(L0)** 파드 상태를 확인해 공유합니다. **관측 노드나 물리 호스트 장애일 수 있어 급합니다.**
2. **(L2)** Alertmanager·Prometheus 복구, Teams 웹훅 확인.
   ```bash
   # 파드 안에서 실행한다 (amtool 이 이미지에 포함되어 있다)
   kubectl exec -n monitoring alertmanager-kube-prometheus-stack-alertmanager-0 -- \
     amtool config routes test alertname=Watchdog --alertmanager.url=http://localhost:9093

   # 전송 실패가 있었는지
   kubectl exec -n monitoring alertmanager-kube-prometheus-stack-alertmanager-0 -- \
     wget -qO- http://localhost:9093/metrics | grep alertmanager_notifications_failed_total
   ```

---

## 알림이 안 오는데 이상할 때

**알림이 없다고 정상인 것은 아닙니다.** 아래 경우에는 알림이 뜨지 않습니다.

| 상황 | 왜 알림이 없나 |
|---|---|
| **Kafka consumer lag 증가** | **지표 자체가 없습니다.** 파드는 전부 Healthy 라 probe 로도 안 잡힙니다. 현재 최대 사각지대이며 kafka-exporter 도입 중입니다 |
| 응답이 느려짐 | micrometer 계측이 일부 서비스만 적용되어 있고, 응답시간 히스토그램이 아직 없습니다 |
| DB 커넥션 풀 고갈 | R2DBC 풀 지표 노출 여부가 미확인입니다 |
| 같은 대상에 critical 이 이미 발생 | **억제 규칙** 때문에 warning/info 가 묶여 나가지 않습니다(같은 `namespace`+`alertname`) |
| info 레벨 알림 | 같은 네임스페이스에 다른 문제가 없으면 `InfoInhibitor` 가 숨깁니다. 진짜 문제와 겹칠 때만 표시됩니다 |
| 누군가 침묵(silence)을 걸어둠 | Alertmanager 에서 확인해야 합니다. **개요 대시보드의 알림 표는 Prometheus 기준이라 침묵·억제가 반영되지 않습니다** → 화면엔 보이는데 Teams 엔 안 온 경우가 이것입니다 |
| 재알림 주기 안 | prod critical 4h / warning 24h, dev critical 12h / warning 24h 간격입니다. 첫 알림 후 조용해도 해소된 것이 아닙니다 |

**이상하다고 느끼면 그 자체를 공유하십시오.** 근거가 없는 의심이 다음에 붙일 지표의 근거가
됩니다. 실제로 지금 감시 항목의 절반이 그렇게 추가됐습니다.

---

## 대시보드 패널 → 이 문서 매핑

개요 대시보드(http://grafana.gcgenome.com/d/ailis-overview)에서 빨간 패널을 보고 여기로 옵니다.

| 패널 | 항목 |
|---|---|
| 발생 중 알림 (critical/warning) | 알림명으로 색인에서 찾습니다 |
| 지표 수집 실패 대상 | [4](#4-targetdown--지표-수집-실패) |
| 로그 수집 정상 노드 | [8](#8-로그수집중단) |
| 떠 있어야 하는데 없는 파드 | [3](#3-kubedeploymentreplicasmismatch--배포-replica-불일치--bluegreen-정체) → [2](#2-kubepodnotready--kubecontainerwaiting--파드가-뜨지-못함) |
| 최근 10분 재시작 | [1](#1-kubepodcrashlooping--파드-반복-재시작) |
| 준비되지 않은 파드 | [2](#2-kubepodnotready--kubecontainerwaiting--파드가-뜨지-못함) |
| 노드 디스크 사용률 | [5](#5-노드디스크부족--nodefilesystemalmostoutofspace) |
| 노드별 메모리 예약률 | [7](#7-kubememoryovercommit--kubecpuovercommit--초과-예약) |
| 에러 로그 발생률 | 튀는 서비스의 로그로 이동 → [1](#1-kubepodcrashlooping--파드-반복-재시작) 또는 [2](#2-kubepodnotready--kubecontainerwaiting--파드가-뜨지-못함) |

---

## 관제 에이전트 도입 시 (설계 메모)

이 문서는 사람용이면서 **에이전트의 지식 베이스**로 쓰기 위한 형식입니다.

```
확인 쿼리   → 에이전트가 상태를 판단하는 입력
판단 기준   → 조치 발동 조건
조치        → 실행할 명령
권한 등급   → 자동 실행 / 사람 승인 요청의 경계
```

**L0 만 에이전트에게 먼저 허용하는 것이 안전합니다.** 조사·수집·요약까지를 자동화하면
"장애가 났는데 아무도 아직 안 봤다"는 구간이 사라집니다. 그것만으로 이 문서의 목적은
대부분 달성됩니다.

L1/L2 자동화는 별도 판단이 필요합니다. 특히 아래는 **자동화하면 안 됩니다.**

| 조치 | 이유 |
|---|---|
| 노드 라벨·테인트 변경 | 앱 파드가 관측 노드로 쏟아지면 관측 스택까지 죽습니다 |
| 파드 강제 삭제 | blue/green 스위칭 중이면 배포 상태를 깨뜨립니다 |
| `helm upgrade` | 알림 라우팅이 조용히 깨질 수 있습니다 |
| 보관 기간 축소 | 조사 중인 장애의 로그를 지울 수 있습니다 |

에이전트 도입 전 선행 과제:

1. **Kafka consumer lag 지표** — 지금 안 보이는 것은 에이전트도 대응할 수 없습니다
2. **앱 계측 확산** — 15개 중 1개 상태로는 원인 서비스를 좁힐 수 없습니다
3. **읽기 전용 RBAC** — L0 범위만 가진 ServiceAccount 를 먼저 만듭니다

---

## 이 문서를 고칠 때

- **알림을 추가·수정하면 이 문서를 함께 고칩니다.** 알림만 늘면 "이게 뭐냐"를 아는 사람이
  한 명만 남습니다.
- **실제로 대응한 뒤 절차가 달랐다면 고쳐 주십시오.** 처음 쓴 절차가 완전할 리 없습니다.
  대응한 사람이 고치는 것이 이 문서가 살아 있게 하는 유일한 방법입니다.
- 알림 본문·대시보드 description 과 어긋나면 **이 문서를 기준으로** 그쪽을 맞춥니다.

## 관련 문서

- `monitoring/README.md` — 관측 스택 적용 절차·검증·롤백
- `monitoring/scrape-decision.md` — 스크랩 대상 등록 방식과 제외 대상
- `monitoring/version-decisions.md` — helm 차트 버전 고정 근거
- `helm/monitoring/prometheusrule-ailis.yaml` — 커스텀 알림 규칙 3종
- vault `ARIS/Issues/Grafana 접속 및 사용 안내 (팀 공유)` — 접속 방법, 화면 보는 법

---

## 11. 메모리부족종료 — 컨테이너 OOMKilled

컨테이너가 **자기 메모리 한도(`limits.memory`)를 넘어** 커널에 강제 종료된 것입니다.
노드 메모리가 부족한 것이 아닙니다. 그건 다른 알림(`KubeNodeNotReady`, 노드 축출)입니다.

> ⚠️ **로그에 오류가 남지 않습니다.** 정상 동작하다가 그냥 끊깁니다.
> "All modules healthy" 까지 찍고 끝나는 식입니다.
> 로그만 보면 원인을 못 찾습니다. **종료 사유를 봐야 합니다.**

### 확인 (L0)

```bash
# ⭐ exit 137 + Reason: OOMKilled 이면 확정입니다
kubectl describe pod -n <네임스페이스> <파드> | grep -A6 "Last State"

# 죽기 직전 로그 (재시작 전 컨테이너). 원인이 아니라 '무엇을 하다가' 를 봅니다
kubectl logs -n <네임스페이스> <파드> --previous --tail=50

# 현재 한도와 실사용량
kubectl get pod -n <네임스페이스> <파드> \
  -o jsonpath='{.spec.containers[*].resources}{"\n"}'
```

Grafana Explore(Prometheus):

```promql
# 한도 대비 사용률. 100% 에 붙어 있었으면 한도 문제입니다
100 * container_memory_working_set_bytes{namespace="<ns>", container="<컨테이너>"}
  / container_spec_memory_limit_bytes{namespace="<ns>", container="<컨테이너>"}
```

### 판단 기준

| 상황 | 판단 |
|---|---|
| 한 번뿐 + 평소 사용량이 한도 근처 | 한도가 작은 것입니다. 올립니다 |
| 반복 + 사용량이 계단식으로 증가 | **누수입니다.** 한도만 올리면 주기가 길어질 뿐입니다 |
| 특정 작업(배포·인덱싱·대량 조회) 직후에만 | 스파이크입니다. 그 작업의 최대치를 받아낼 한도가 필요합니다 |

### 조치 (L1)

**한도를 올리기 전에 노드의 limits 합계를 먼저 봅니다.**

```promql
# 노드별 limits 합계 / 할당 가능량
sum by (node) (kube_pod_container_resource_limits{resource="memory"})
  / on (node) kube_node_status_allocatable{resource="memory"}
```

합계가 100% 를 넘으면 **다 같이 spike 할 때 노드가 죽고, 그때는 kubelet 이
아무거나 고릅니다.** 한 컨테이너의 OOM 을 막으려다 노드 전체를 위험에 놓는
교환이 됩니다. 넘는다면 다른 컴포넌트의 과다한 한도부터 줄입니다.

관측 스택은 `helm/monitoring/kube-prometheus-stack-values.yaml` 에서 고치고
`monitoring-deploy.sh` 로 반영합니다. 앱은 `ailis/auto-deploy-temp/*.template` 입니다.

### 이 알림이 왜 별도로 있는가

차트 기본 규칙에는 OOM 전용 알림이 없습니다. `KubePodCrashLooping` 은
`for: 15m` 이라 **짧게 죽었다 살아나면 아무 알림 없이 지나갑니다.**

> **2026-08-13, 실제로 그렇게 지나갈 뻔했습니다.**
> Grafana 가 `limits.memory: 512Mi` 를 넘겨 4회 OOMKilled 되며 503 이 났는데,
> 인덱스가 캐시에 안정화되면서 자연 회복되어 알림이 하나도 오지 않았습니다.
> 방아쇠는 대시보드 ConfigMap 투입이었습니다 — 사이드카가 파일을 쓰면 Grafana 가
> 검색 인덱스를 메모리에서 재구축합니다(`bleve-backend: Building index using memory`).
> 대시보드를 고칠 때마다 재현되는 구조였습니다.

### ⚠️ 이 알림이 `container_oom_events_total` 을 쓰지 않는 이유

**그 지표는 cgroup v2 에서 채워지지 않습니다.** 위 Grafana 건에서 실제로
OOMKilled 됐는데 `container_oom_events_total{container="grafana"}` 은 **0** 이었습니다.

그걸로 규칙을 만들면 **OOM 이 나도 알림이 조용합니다.** 알림이 없는 것보다
나쁩니다 — "알림이 안 왔으니 OOM 은 없었다" 고 믿게 되기 때문입니다.

그래서 kube-state-metrics 의 `kube_pod_container_status_last_terminated_reason`
을 씁니다. 실측으로 값이 채워지는 것을 확인한 경로입니다.

새 지표로 알림을 만들 때는 **그 지표가 이 환경에서 실제로 값을 갖는지 먼저
확인하십시오.** 쿼리가 문법적으로 맞는 것과 값이 들어오는 것은 다른 문제입니다.
