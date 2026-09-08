> ⚠️ **이 문서는 동결됐습니다 (2026-08-19).** 결정 기록으로만 읽으십시오.
>
> 여기 적힌 "트랙 A 작업 요청" 항목은 전부 완료됐고, 트랙 A/B 구분 자체가 없어졌습니다.
> **현재 상태와 다음 할 일은 `STATUS.md`** 를 보십시오. 이 문서를 현황으로 읽으면 안 됩니다.
>
> 아직 유효한 부분: ServiceMonitor 를 고른 이유, 스크랩 제외 대상, `job` 라벨이
> Service 이름이라는 사실. 그 외 진행 상황 서술은 낡았습니다.

---

# 스크랩 대상 등록 방식 결정 — ServiceMonitor

**작성자**: 조민현(chomh@gccorp.com)
**날짜**: 2026-08-06
**대상**: 트랙 A (애플리케이션 계측 담당)
**상태**: 결정 완료 / 트랙 A 작업 요청 (**완료됨 — 위 배너 참고**)

---

## 결론

**ServiceMonitor 방식으로 확정.**
트랙 A는 **Service 템플릿에 라벨 1줄**만 추가하면 된다. 포트·경로는 이미 준비되어 있어 손댈 것이 없다.

이 결정은 **클러스터 조사 결과와 무관하게 유효**하다. 아래 3절 참고.

---

## 1. 트랙 A가 해야 할 일

### 1-1. Service 템플릿에 라벨 추가 (필수)

대상: `ailis-deploy/ailis/auto-service-temp/*.template`

```yaml
apiVersion: v1
kind: Service
metadata:
  name: actionlog-svc
  namespace: ailis-REPLACE_PROFILE
  labels:
    monitoring: ailis        # ← 이 줄만 추가
spec:
  selector:
    ...
```

**적용 순서** (트랙 A 회신 반영, 2026-08-06):

1단계는 `actionlog-service.template` 하나만 적용한다. 스크랩이 정상 동작하고 지표가
Grafana에 뜨는 것을 확인한 뒤 나머지로 확산한다.

ServiceMonitor는 라벨로 대상을 찾으므로 **부분 적용에 아무 문제가 없다.**
라벨이 붙은 Service만 스크랩되고, 나중에 라벨을 추가하면 자동으로 대상에 들어온다.
관측 스택 쪽은 확산 시에도 수정할 것이 없다.

**제외 대상 4개** — 4절 참고:

```
❌ bo-ui-service.template          actuator 없음 (Node/Next.js)
❌ fo-ui-service.template          actuator 없음 (Node/Next.js)
❌ mssql-ct-sync-service.template  컨텍스트 패스가 /ct-sync 라 경로가 다름 → 별도 CR
   (mssql-cdc-sync)                Service 템플릿 자체가 없음 → ServiceMonitor 불가
```

따라서 공용 ServiceMonitor의 최종 대상은 **14개**다.

### 1-2. 컨테이너 포트에 이름 추가 (권장)

대상: `ailis-deploy/ailis/auto-deploy-temp/*.template`

```yaml
        ports:
        - containerPort: 8410
          name: http         # ← 이 줄만 추가
```

**지금 당장은 쓰이지 않는다.** 나중에 PodMonitor를 추가할 때 필요하다(5절). 그때 15개 파일을 다시 건드리지 않으려고 미리 넣어두는 것이다.

파드 템플릿의 `labels`가 아니라 `ports`에 넣는 것이므로 `spec.selector`(불변 필드)와 무관하다. 안전한 변경이다.

### 1-3. ex-gateway 설정 수정 (필수) — 4절 함정 1

`ailis-app-config/ex-gateway.yml`의 `exposure.include`에 `prometheus`를 추가한다.

### 1-4. 변경 불필요한 것

아래는 이미 준비되어 있어 **손대지 않아도 된다.**

| 항목 | 현재 상태 |
|---|---|
| Service 포트 이름 | 17개 전부 `name: http`로 통일됨 |
| actuator 포트 | `management.server.port` 오버라이드 없음 → 서비스 포트와 동일 |
| actuator 경로 | 공용 대상 14개는 전부 `/actuator/prometheus` (`mssql-ct-sync` 제외 — 4절) |
| 서비스 구분 태그 | `application.yml`에 `management.metrics.tags.application` 이미 있음 |

---

## 2. 트랙 B가 만드는 것

참고용. 트랙 A가 만들 필요 없다.

```yaml
apiVersion: monitoring.coreos.com/v1
kind: ServiceMonitor
metadata:
  name: ailis-services
  namespace: monitoring
spec:
  namespaceSelector:
    matchNames: [ailis-dev, ailis-prod]
  selector:
    matchLabels:
      monitoring: ailis          # ← 트랙 A가 붙이는 라벨
  endpoints:
    - port: http                 # ← 이미 통일되어 있는 포트 이름
      path: /actuator/prometheus
      interval: 15s
```

**ServiceMonitor 1개가 15개 서비스를 전부 커버한다.** 서비스가 늘어나도 라벨만 붙이면 자동 등록되며, 관측 스택 쪽은 수정이 필요 없다.

---

## 3. 왜 ServiceMonitor인가

### 3-1. 조사 결과와 무관하게 안전한 선택이었다

결정 시점에 "이 클러스터가 OpenShift인가"가 미확정이었다. 그런데 ServiceMonitor는 어느 쪽이든 동일하게 동작한다.

| 관측 스택 | ServiceMonitor | 파드 어노테이션 |
|---|---|---|
| kube-prometheus-stack | 표준 방식 | 기본 미지원 |
| OpenShift User Workload Monitoring | 표준 방식 | 지원 안 함 |

그래서 조사 완료를 기다리지 않고 트랙 A에 먼저 전달할 수 있었다.

> 참고: 조사 결과 이 클러스터는 **OpenShift가 아니라 k3s v1.34.3 + Rancher 2.14.2** 였다. 작업지시 문서와 기존 메모리의 "OpenShift" 전제는 사실이 아니다. 관측 스택은 upstream kube-prometheus-stack으로 확정했다.

### 3-2. 변경 표면이 가장 작다

Service 포트 이름이 17개 템플릿에 **이미 `http`로 통일**되어 있다. 따라서 ServiceMonitor는 라벨 1줄이면 끝난다.

반면 PodMonitor는 컨테이너 포트 이름을 기준으로 찾는데, 현재 **컨테이너 포트에는 이름이 없다**. 포트 번호가 서비스마다 다르므로(8410, 8200, 8001 ...) 이름 없이 가려면 CR을 서비스 수만큼 만들어야 한다.

### 3-3. 파드 어노테이션 방식은 이 환경에서 이득이 없다

`prometheus.io/scrape` 어노테이션 방식은 kube-prometheus-stack이 기본 지원하지 않는다. 쓰려면 `additionalScrapeConfigs`에 relabel 규칙을 raw 텍스트로 Secret에 넣어야 하며:

- CR이 아니라 문자열이라 유효성 검사가 안 된다 (오타 시 조용히 대상 누락)
- Operator의 자동 리로드·검증 이점을 포기한다
- 트랙 A의 작업량도 오히려 늘어난다 (라벨 1줄 vs 어노테이션 여러 줄)

어노테이션 방식의 장점은 "서비스마다 포트·경로가 제각각일 때 유연함"인데, 이 환경은 **전부 동일**하므로 그 장점이 성립하지 않는다.

---

## 4. 함정 3가지 — 반드시 확인할 것

### 함정 1: ex-gateway는 라벨을 붙여도 동작하지 않는다

`ailis-app-config/ex-gateway.yml:19-23`

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics      # ← prometheus 가 없다
```

`application.yml`의 전역 설정은 `health,info,prometheus`이지만, **서비스별 파일이 이를 덮어쓴다**(Spring Cloud Config에서 서비스별 파일이 우선).

→ micrometer 의존성을 넣어도 `/actuator/prometheus`가 404가 된다.
→ `include`에 `prometheus`를 추가해야 한다. `metrics`는 JSON 형식이라 Prometheus가 파싱하지 못한다.

`exposure.include`를 정의한 곳은 전 파일 중 `application.yml`과 `ex-gateway.yml` 두 곳뿐임을 확인했다.

### 함정 2: UI 서비스 2개는 제외해야 한다

`bo-ui`, `fo-ui`는 Node/Next.js라 `/actuator/prometheus`가 존재하지 않는다.

라벨을 붙이면 **영구 DOWN 타겟**이 되어 스크랩 실패 알림이 계속 발생한다. 반드시 제외한다.

> **2026-08-10 종결** — `mssql-ct-sync` / `mssql-cdc-sync` 두 서비스 모두 곧 폐기된다고
> 팀에서 확인되어 **확산 대상에서 영구 제외**한다. 별도 ServiceMonitor 도 PodMonitor 도
> 만들지 않는다. 아래 함정 3·4는 그 판단의 근거로만 남긴다.

### 함정 3: mssql-ct-sync는 컨텍스트 패스가 다르다 (확인 완료)

트랙 A 회신으로 제기되어 배포 템플릿에서 확인했다.

`auto-deploy-temp/mssql-ct-sync-deployment.template:87-96`

```yaml
        readinessProbe:
          httpGet:
            path: /ct-sync/actuator/health/readiness    # ← 컨텍스트 패스 /ct-sync
```

`ct-sync-prod-ingress.yaml`도 `path: /ct-sync`를 `rewrite-target` 없이 그대로 전달한다.
다른 인그레스들이 `rewrite-target: /`를 붙이는 것과 다르다.

→ 이 서비스의 actuator는 **`/ct-sync/actuator/prometheus`** 다.
→ 공용 ServiceMonitor(`path: /actuator/prometheus`)에 넣으면 404가 되어 영구 DOWN 타겟이 된다.
→ **라벨을 붙이지 말 것.** 필요해지면 별도 ServiceMonitor를 만든다(아래 참고).

이 서비스는 `ailis-app-config`에 설정 파일이 없다. 따라서 Spring Cloud Config에서는
`application.yml`의 전역 설정만 적용되므로 `exposure.include`는 `prometheus`를 포함한다.
컨텍스트 패스는 이미지에 포함된 설정에서 오는 것으로 **추정**되며 미확인이다.

별도 CR이 필요해지면:

```yaml
apiVersion: monitoring.coreos.com/v1
kind: ServiceMonitor
metadata:
  name: ailis-mssql-ct-sync
  namespace: monitoring
spec:
  namespaceSelector:
    matchNames: [ailis-dev, ailis-prod]
  selector:
    matchLabels:
      monitoring: ailis-ct-sync      # 공용 라벨과 다른 값을 쓸 것
  endpoints:
    - port: http
      path: /ct-sync/actuator/prometheus
      interval: 15s
```

### 함정 4: mssql-cdc-sync는 Service 자체가 없다 (확인 완료)

`auto-deploy-temp/mssql-cdc-sync-deployment.template`은 있으나
`auto-service-temp`에 대응하는 Service 템플릿이 **없다.**

**ServiceMonitor는 Service의 Endpoints를 통해 대상을 찾으므로 원리적으로 불가능하다.**

이 서비스의 특징:

| 항목 | 값 |
|---|---|
| 컨테이너 포트 | 8500 (probe 경로에 접두사 없음 → 컨텍스트 패스 없음) |
| 네임스페이스 | `ailis-prod` 하드코딩 (dev 없음) |
| replicas | 1 |
| 파드 라벨 | `app: mssql-cdc-sync-app`, `deploy: <색상>` |

선택지:

1. **제외** (1단계 권장) — CDC 동기화 워커이며 확산 후 판단해도 늦지 않다
2. **PodMonitor** — Service 없이 파드 라벨로 직접 찾는다. 1-2절에서 요청한
   컨테이너 포트 `name: http` 만 있으면 바로 가능하다
3. Service 템플릿 신규 작성 — 관측만을 위해 Service를 만드는 것은 과하다

**1단계에서는 제외하고, 확산 시 2번(PodMonitor)으로 처리하는 것을 권장한다.**

---

## 5. 알려진 한계 — blue/green 스위칭 구간

**ServiceMonitor는 스위칭 전의 신규 색상 파드를 보지 못한다.**

Service의 selector에 배포 색상이 포함되어 있기 때문이다.

```yaml
  selector:
    app: actionlog-app
    deploy: REPLACE_TAG      # ← 활성 색상만 선택
```

`ailis/lb/switchingLb.sh`의 실제 순서:

```
1. Jenkins가 신규 색상(green) Deployment 배포
2. 스크립트가 green의 readyReplicas == replicas 될 때까지 대기   ← 이 구간
3. Service를 green으로 apply → 이때부터 Endpoints에 포함됨
4. 구 색상(blue) Deployment 삭제
```

2번 구간에서 green 파드는 Service selector에 걸리지 않으므로 Endpoints에 없고, 따라서 스크랩되지 않는다.

**이 한계가 중요한 이유**: `switchingLb.sh`의 대기 루프에는 타임아웃이 없다. 신규 색상이 뜨지 못하면 배포 잡이 무한히 대기하며 실패로 끝나지도 않는다. 바로 그 상황에서 신규 색상의 지표가 필요한데 ServiceMonitor로는 볼 수 없다.

**대응**: 배포 중 관측이 필요해지면 PodMonitor를 **추가로** 붙인다. ServiceMonitor와 배타적이지 않다. 1-2절에서 컨테이너 포트 이름을 미리 요청한 것이 이 때문이다.

정상 운영 구간(배포 중이 아닌 대부분의 시간)에는 두 방식의 결과가 동일하다.

---

## 6. 미확인 사항

추정으로 단정하지 않고 남겨둔다.

1. **not-ready 파드의 스크랩 지속 여부** — Endpoints의 `notReadyAddresses`로 남아 스크랩이 유지되는 것이 일반적이나, Prometheus Operator의 relabel 기본값에 따라 달라질 수 있다. 설치 후 파드를 의도적으로 unhealthy 상태로 만들어 검증한다(카오스 테스트 항목).
2. **mssql-ct-sync의 컨텍스트 패스 출처** — `/ct-sync`인 것은 배포 템플릿의 probe 경로로 확정했으나, 그 설정이 어디서 오는지(이미지 내장 추정)는 미확인이다. 별도 CR을 만들 때 실제 응답으로 확인할 것.
3. **실제 시계열 개수** — 파드당 약 600개로 추정했으나 실측 필요. **트랙 A가 actionlog 기동 후 측정해 전달하기로 함(2026-08-06 회신).** 이 값이 Prometheus 스토리지 용량(현재 PVC 80Gi, `retentionSize` 60GB) 산정의 입력값이 된다.

```bash
kubectl exec -n ailis-dev <actionlog파드> -- \
  curl -s localhost:8410/actuator/prometheus | grep -cv '^#'
```

**이 숫자를 트랙 B에 알려주면 스토리지 용량을 확정할 수 있다.**
