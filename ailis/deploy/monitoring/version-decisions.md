# 관측 스택 버전 선택 근거

**작성자**: 조민현(chomh@gccorp.com)
**날짜**: 2026-08-11

이 문서는 **"왜 이 버전에 멈춰 있는가"** 를 남기기 위한 것이다.
이유가 없으면 나중에 아무도 못 올린다. 반대로 이유가 있으면 그 전제가 아직
유효한지만 확인하면 된다.

---

## 고정 목록

| 차트 | 차트 버전 | 앱 버전 | 스크립트 |
|---|---|---|---|
| `prometheus-community/kube-prometheus-stack` | **88.2.0** | v0.93.0 | `monitoring-deploy.sh` |
| `grafana/loki` | **7.3.0** | 3.6.12 | `loki-deploy.sh` |
| `fluent/fluent-bit` | **0.57.9** | 5.0.9 | `loki-deploy.sh` |
| node_exporter (aries, 클러스터 밖 바이너리 설치) | — | **v1.12.1** | (수동 — 아래 참조) |
| fluent-bit (aries, podman/Quadlet 컨테이너) | — | **5.0.9** (이미지 태그) | (수동 — 아래 참조) |

## fluent-bit 5.0.9 — aries 는 RPM 이 아니라 컨테이너다 (2026-08-31)

클러스터와 **동일한 이미지**(`cr.fluentbit.io/fluent/fluent-bit:5.0.9`)를 podman Quadlet
(`/etc/containers/systemd/fluent-bit.container`)으로 상주시킨다.

RPM 을 포기한 이유 (실측):
- 공식 저장소가 404 — `packages.fluentbit.io/rocky/9/...`, `centos/9/...` 모두. 경로 추측을
  반복하는 대신 검증된 아티팩트(클러스터가 쓰는 그 이미지)로 갔다.
- Rocky 9 이 저장소의 SHA1 GPG 서명을 거부한다. 우회하려면 시스템 암호 정책을 낮춰야
  하는데(`update-crypto-policies`) 운영 서버라 하지 않았다.

부수 효과: 이미지 태그 = 버전 고정이라 "몰래 올라가는" 사고 경로 자체가 없다.
올릴 때: 클러스터 fluent-bit(helm `fluent/fluent-bit`)과 **같은 앱 버전으로 함께** 올리고,
Quadlet 의 `Image=` 태그만 바꾸면 된다.

## node_exporter v1.12.1 (aries — 클러스터 밖 서버, 2026-08-28)

**클러스터 안 DaemonSet 이 쓰는 버전과 동일하게 맞춘 것이다**
(`quay.io/prometheus/node-exporter:v1.12.1-distroless`, 실물 확인).
지표 이름·라벨이 완전히 같아져 대시보드·규칙을 공유할 때 차이가 안 생긴다.

- 설치 방식: GitHub 릴리스 바이너리 + systemd 서비스 (`/usr/local/bin/node_exporter`)
- 올릴 때: **클러스터 쪽 kube-prometheus-stack 의 node-exporter 버전을 먼저 확인**하고
  같은 버전으로 함께 올린다. 따로 놀면 라벨/지표 차이가 조용히 생긴다.
- 외부 서버가 늘면 전부 같은 버전으로 통일한다.

---

## 왜 고정하게 되었나 — 실제 사고

`monitoring-deploy.sh` 에 `--version` 이 없었다.

```bash
helm upgrade kube-prometheus-stack prometheus-community/kube-prometheus-stack \
    --install -f values.yaml        # 버전 미지정
```

며칠 뒤 확인하니 **88.1.5 → 88.2.0 으로 아무도 모르게 올라가 있었다.**
누군가 스크립트를 재실행했을 뿐인데 관측 스택 전체가 다른 버전이 된 것이다.

이번엔 마이너라 무해했지만 메이저였다면 알림 라우팅이나 CRD 가 통째로 깨질 수 있었다.
**"설치 시점의 최신"은 재현 가능한 상태가 아니다.** 같은 스크립트가 실행 시점에 따라
다른 결과를 내면, 장애가 났을 때 "무엇이 바뀌었는가"를 추적할 수 없다.

기존 팀 스크립트도 같은 상태였다 — `superset-prod-deploy.sh` 에 `--version` 이 없고,
`redis-cluster-deploy.sh` 는 오퍼레이터만 고정했다. 관측 스택 3개부터 바로잡는다.

---

## kube-prometheus-stack 88.2.0

**이건 "고른 것"이 아니라 "현재 떠 있는 것을 못박은 것"이다.**

올릴지 말지는 별도 판단으로 한다. 지금 상태를 고정하는 것이 먼저다.
버전을 바꾸는 것과 재현성을 확보하는 것은 다른 작업이고, 섞으면 문제가 생겼을 때
원인을 가릴 수 없다.

올릴 때 확인할 것:
- Alertmanager 앱 버전이 0.28 이상인가 (`msteamsv2_configs` 요구사항)
- `alertmanager.config` 의 기본 `inhibit_rules` / `InfoInhibitor` 라우팅이 바뀌었는가
  (이 파일은 통째로 덮어쓰고 있어 차트 기본값 변경을 자동으로 못 받는다)
- `alertmanager.tplConfig` 기본값이 여전히 `false` 인가
  (`true` 가 되면 Helm 이 Go 템플릿을 먼저 해석해 알림 본문이 빈 값이 된다)

---

## grafana/loki 7.3.0 (앱 3.6.12)

### 차트를 잘못 고르는 것이 버전보다 위험하다

| 차트 | 판정 |
|---|---|
| `grafana/loki` | ✅ 이걸 쓴다 |
| `grafana/loki-stack` | ❌ **Promtail 이 묶여 있다.** Promtail 은 지원 종료(후속은 Grafana Alloy). 차트 자체도 deprecated |

검색하면 `loki-stack` 이 먼저 보이는 경우가 많다. Fluent Bit 을 쓰기로 한 결정과
정면 충돌하므로 주의.

### 왜 7.x 인가 — 신규 구축이라 마이그레이션 빚이 없다

조회 시점 후보:

```
차트 7.3.0  → 앱 3.6.12
차트 7.0.0  → 앱 3.6.7
차트 6.55.0 → 앱 3.6.7     ← 앱 버전이 7.0.0 과 같다
```

**앱이 같은데 차트 메이저가 올라갔다는 것은 바뀐 것이 `values` 구조라는 뜻이다.**

6.x 를 고르면 언젠가 7.x 로 올려야 하고, 그때 values 를 다시 써야 한다.
지금은 신규 구축이라 옮길 데이터도 없으므로 처음부터 7.x 로 가는 것이 싸다.

### 왜 7.3.0 인가 — `.0` 은 피한다

메이저·마이너의 첫 릴리스는 회귀가 잦다. 7.3.0 은 7.x 라인의 4번째(7.0/7.1/7.2/7.3)라
초기 문제는 정리됐다고 판단했다.

### 무엇을 확인했나

values 구조를 실제로 조회해 아래를 확인한 뒤 결정했다. 추측하지 않았다.

| 항목 | 기본값 | 조치 | 안 했으면 |
|---|---|---|---|
| `deploymentMode` | `SimpleScalable` | `SingleBinary` 로 변경 | write/read/backend 3종이 떠서 7.75Gi 노드에 과함 |
| `singleBinary.replicas` | **0** | `1` 로 변경 | **Loki 가 아예 안 뜬다** |
| `chunksCache.enabled` | **true** | `false` | memcached 가 큰 메모리를 요청해 영원히 Pending |
| `resultsCache.enabled` | **true** | `false` | 동일 |
| `minio.enabled` | false | 그대로 | — |

### 알아둘 제약 — Loki 에는 용량 기반 보관이 없다

Prometheus 의 `retentionSize` 에 해당하는 것이 **없다.** 시간 기준만 있다.

따라서 디스크를 지키는 장치가 약하다. 대신 세 가지로 보완한다.

1. `retention_period: 336h` (14일) + `compactor.retention_enabled: true`
2. `ingestion_rate_mb` / `per_stream_rate_limit` — 폭주 시 유입 자체를 막는다
3. 디스크 사용량 알림 (별도 추가 예정)

> ⚠️ `compactor.retention_enabled` 가 없으면 `retention_period` 를 설정해도
> 데이터가 영원히 삭제되지 않는다. 설정은 성공하고 조용히 안 지워지다가 디스크가 찬다.
> Prometheus 의 `retentionSize` 누락과 같은 유형의 함정이다.

---

## fluent/fluent-bit 0.57.9 (앱 5.0.9)

### 왜 Fluent Bit 인가 — 수집기 후보 비교

| | 판정 |
|---|---|
| **Promtail** | ❌ **지원 종료.** 후속은 Grafana Alloy |
| **Grafana Alloy** | △ Promtail 후계지만 Grafana 종속. 메모리도 5배(약 150MB) |
| **Fluent Bit** | ✅ **벤더 무관**(CNCF). 약 30MB. 목적지를 바꾸려면 output 플러그인만 교체 |

로그 수집을 Loki 로 결정할 때 **"되돌리기 어렵지 않다 — 목적지만 바꾸면 된다"** 가
근거 중 하나였다. **그 퇴로를 실제로 가능하게 하는 것이 Fluent Bit 의 중립성이다.**
Alloy 를 쓰면 그 전제가 약해진다.

### 왜 0.57.9 인가

```
차트 0.57.9 → 앱 5.0.9    ← 5.0 라인에 패치 9개
차트 0.56.0 → 앱 4.2.3
```

5.0 은 새 메이저다. 패치가 9개 나왔으면 초기 문제는 정리됐다고 판단했다.

### 무엇을 확인했나

Fluent Bit 은 설정 형식을 classic `.conf` 에서 YAML 로 옮기는 중이었다.
5.0 에서 강제 전환됐다면 설정을 전부 다시 써야 하므로 확인이 필요했다.

```
config:
  service: |     ← classic .conf 형식 유지됨
  inputs: |
  filters: |
  outputs: |
luaScripts: {}   ← 마스킹 스크립트용
```

**classic 형식 그대로였다.** 전환 부담 없음.

`daemonSetVolumes` / `daemonSetVolumeMounts` 키도 확인했다.
기본값이 `/var/log` 를 커버하므로 별도 지정이 필요 없다.

---

## 올릴 때의 원칙

1. **한 번에 하나만 올린다.** 세 개를 같이 올리면 문제가 생겼을 때 원인을 못 가린다
2. **`helm show values <차트> --version <새버전>` 으로 구조 변경을 먼저 본다.**
   메이저 범프는 values 재작성을 의미하는 경우가 많다
3. **`helm history` 로 이전 리비전을 확인해둔다.** `helm rollback` 이 가능하다
4. 올린 뒤 이 문서의 "무엇을 확인했나" 표를 갱신한다

---

## 관련

- `monitoring/README.md` — 적용 절차
- `monitoring/scrape-decision.md` — 스크랩 방식 결정
- Obsidian `ARIS/Issues/로그 수집 저장소 결정 - Loki vs Elasticsearch.md` — Loki 채택 근거
