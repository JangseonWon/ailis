#!/bin/bash
#
# 장애 스냅샷 리포트 — 클러스터의 지금 상태를 markdown 한 장으로 뽑는다
#
# 실행 위치: 어디서든. 배포서버 k8s-manager 기준으로 만들었다.
# 실행 방법:
#   bash 04-incident-report.sh > /tmp/incident.md
#   cat /tmp/incident.md
#
#   ⚠️ 표준출력만 리포트다. 진행 로그는 표준에러로 나간다. 섞으면 md 가 깨진다.
#
# ⚠️ 안전성: get / port-forward / HTTP GET 만 한다.
#            apply / create / delete / patch / scale 은 한 줄도 없다. 런북 기준 L0.
#
# ── 이 스크립트가 존재하는 이유 ────────────────────────────────────────────
#
# 2026-08-18 장애를 사람이 손으로 캐는 데 반나절이 걸렸다. 그런데 실제로 필요한
# 조회는 아래 몇 가지였고, 전부 결정론적이다. 매번 다시 캐지 않게 고정한다.
#
# 그날 결론을 낸 결정적 단서 4개를 그대로 절로 넣었다.
#
#   [2절] 노드 Condition 의 LastTransitionTime
#         DiskPressure 만 전이 시각이 최근이었다 -> 축출 원인이 디스크로 확정됐다.
#         Condition 의 현재값(False)만 보면 "문제 없음" 으로 읽힌다. 시각을 봐야 한다.
#
#   [1절] Evicted 의 두 종류 구분
#         "Pod was rejected" = kubelet 이 입주를 거부한 것. 실행조차 안 했고 IP 도 없다.
#         그날 52건이 전부 이것이었는데 처음에 "축출된 파드 52개" 로 읽어 규모를 오판했다.
#         실제 피해는 ContainerStatusUnknown 6건이었다.
#
#   [4절] 알림 발생 이력 (ALERTS 소급 조회)
#         "지금 뜬 알림" 만 보면 이미 해소된 것을 놓친다. 그날 노드디스크부족이
#         한 번도 안 뜬 사실, 그리고 원인 시점과 알림 시점이 5시간 반 벌어진 사실이
#         이 조회로만 드러났다. 리포트에서 가장 값이 큰 절이다.
#
#   [8절] kubectl 과 Prometheus 대조
#         에이전트 관점에서 데이터가 없는 것보다 틀린 것이 위험하다. 없으면 모른다고
#         답하지만, 틀리면 확신을 갖고 오진하고 사람이 검증할 수 없다.
#
# ── 만들면서 밟은 함정 (반복 금지) ─────────────────────────────────────────
#
# ⚠️ sort -u 를 한글에 쓰지 않는다.
#    GNU sort 는 로케일 콜레이션으로 비교한다. 서로 다른 한글 문자열이 같은 것으로
#    판정되어 -u 가 버린다. 실제로 알림 규칙 5개 중 2개가 사라져 "규칙이 로드되지
#    않았다" 고 오진했다. 이 스크립트는 LC_ALL=C 를 강제한다.
#
# ⚠️ node_uname_info{nodename="..."} 로 조인하지 않는다.
#    nodename 은 OS 호스트명이고 쿠버네티스 노드명과 다를 수 있다. 다르면 쿼리가
#    오류 없이 0건을 반환한다. 실제로 이 조인 때문에 "pmc 디스크 지표가 없다" 고
#    오진했다(2026-08-19).
#    -> node-exporter 지표는 instance(IP:포트) 로 두고, 노드 이름 매핑표를 따로 찍는다.
#
#    ⚠️ 이 클러스터에서 실제로 다른지는 확인하지 못했다. k8s 의 Hostname 주소는
#       노드명과 같게 채워지므로 그것으로는 OS 호스트명을 알 수 없다. 노드에서
#       hostname 을 직접 봐야 한다. 어느 쪽이든 조인을 안 쓰는 것이 맞다.
#
# ⚠️ grep -c 로 설정의 '위치' 를 판정하지 않는다. 개수는 위치를 말해주지 않는다.
#
# set -e 를 쓰지 않는다. "없는 것을 확인하는 것" 도 목적이라 NotFound 로 멈추면 안 된다.
set -u
export LC_ALL=C          # 위 sort 함정 방지. 전역으로 박는다.

NS_MON="monitoring"
PORT_PROM=19090          # 사람이 쓰는 9090 과 겹치면 남의 port-forward 를 훔쳐 읽는다
PORT_LOKI=13100

# ---------------------------------------------------------------------------
# 접속 방식 결정 — 클러스터 안(파드)에서 돌 때와 밖에서 돌 때가 다르다
#
# 파드로 띄우면 port-forward 가 아예 필요 없다. Service 이름으로 직접 붙는다.
# 그러면 오늘(2026-08-19) 두 번 깨진 실패 경로가 사라진다 —
# kill %N 으로 정리 실패, 기동 확인 없이 curl. 둘 다 port-forward 때문이었다.
#
# 우선순위: 환경변수 > in-cluster 자동판정 > port-forward
#   PROM_URL / LOKI_URL 을 주면 그것을 쓴다. 테스트나 예외 상황용이다.
#
# ⚠️ in-cluster 판정은 ServiceAccount 토큰 파일 존재로 한다.
#    kubectl 도 이 토큰을 자동으로 쓰므로 파드 안에서 kubeconfig 없이 동작한다.
# ---------------------------------------------------------------------------
# 토큰 경로를 변수로 뺀 이유: 이 분기는 파드 안에서만 켜지므로 그냥 두면
# 운영에서 처음 실행되는 '검증 불가한 코드' 가 된다. SA_TOKEN 을 임시 파일로
# 지정하면 클러스터 밖에서도 in-cluster 분기를 테스트할 수 있다.
SA_TOKEN="${SA_TOKEN:-/var/run/secrets/kubernetes.io/serviceaccount/token}"
IN_CLUSTER=0
[ -f "$SA_TOKEN" ] && IN_CLUSTER=1

if [ -n "${PROM_URL:-}" ]; then
  PROM_BASE="${PROM_URL%/}";  PROM_MODE="환경변수"
elif [ "$IN_CLUSTER" -eq 1 ]; then
  PROM_BASE="http://kube-prometheus-stack-prometheus.${NS_MON}.svc:9090"; PROM_MODE="in-cluster"
else
  PROM_BASE="http://localhost:${PORT_PROM}"; PROM_MODE="port-forward"
fi

if [ -n "${LOKI_URL:-}" ]; then
  LOKI_BASE="${LOKI_URL%/}";  LOKI_MODE="환경변수"
elif [ "$IN_CLUSTER" -eq 1 ]; then
  LOKI_BASE="http://loki.${NS_MON}.svc:3100"; LOKI_MODE="in-cluster"
else
  LOKI_BASE="http://localhost:${PORT_LOKI}"; LOKI_MODE="port-forward"
fi
LOOKBACK_H=48            # 알림 이력을 얼마나 거슬러 볼지
LOG_LINES=10
KUBE="kubectl --request-timeout=20s"

step() { echo ">> $*" >&2; }   # 진행 상황은 표준에러로

for c in kubectl jq curl; do
  command -v "$c" >/dev/null || { echo "x ${c} 가 필요합니다." >&2; exit 1; }
done

NOW_S=$(date +%s)
NOW_H=$(date '+%Y-%m-%d %H:%M:%S %Z')
START_S=$(( NOW_S - LOOKBACK_H * 3600 ))
FENCE='```'

# 파드 전체를 한 번만 받아 재사용한다. 절마다 다시 부르면 절 사이에 상태가 변해
# 리포트 안에서 앞뒤가 안 맞는다.
step "파드 조회"
PODS=$($KUBE get pods -A -o json 2>/dev/null || echo '{"items":[]}')
POD_N=$(echo "$PODS" | jq '[.items[]] | length')

if [ "$POD_N" -eq 0 ]; then
  echo "# x API 서버에 접근하지 못했습니다"
  echo ""
  echo "$FENCE"; echo "kubectl cluster-info"; echo "$FENCE"
  exit 1
fi

# ---------------------------------------------------------------------------
# 이상 파드 분류
#
# 세 갈래로 나눈다. 그날 이 구분이 없어서 규모를 오판했다.
#
#   rejected   status.reason=Evicted 이고 message 에 "rejected" 가 있다.
#              kubelet 이 입주를 거부. 실행 안 했고 IP 없음. 재시도 잡음이다.
#   lost       ContainerStatusUnknown 등. 실제로 돌다가 상태를 잃은 것. 진짜 피해.
#   broken     Running/Pending 인데 Ready 가 아니거나 대기 사유가 붙은 것.
#
# ⚠️ Succeeded(Completed) 는 제외한다. 잡 파드는 영원히 Ready 가 아니라서
#    안 걸러내면 리포트가 그것들로 뒤덮인다.
# ---------------------------------------------------------------------------
step "이상 파드 분류"
CLASSIFY='
  [ .items[]
    | . as $p
    | ($p.status.containerStatuses // []) as $cs
    | {
        ns:       $p.metadata.namespace,
        pod:      $p.metadata.name,
        phase:    ($p.status.phase // "-"),
        reason:   ($p.status.reason // ""),
        message:  ($p.status.message // ""),
        node:     ($p.spec.nodeName // "-"),
        ip:       ($p.status.podIP // ""),
        ready:    ([$cs[] | select(.ready)] | length),
        total:    ($p.spec.containers | length),
        restarts: ([$cs[].restartCount] | add // 0),
        waiting:  ([$cs[] | .state.waiting.reason // empty] | unique | join(",")),
        lastTerm: ([$cs[] | .lastState.terminated.reason // empty] | unique | join(",")),
        lastEnd:  ([$cs[] | .lastState.terminated.finishedAt // empty] | max // "")
      }
    | . + { kind:
        ( if (.reason == "Evicted" and (.message | test("reject"; "i"))) then "rejected"
          elif (.reason == "Evicted") then "lost"
          elif (.phase == "Failed") then "lost"
          elif (.phase == "Succeeded") then "ok"
          elif (.phase == "Running" or .phase == "Pending") then
            ( if (.ready < .total or .waiting != "") then "broken" else "ok" end )
          else "lost" end ) }
    | select(.kind != "ok")
  ]'

# ---------------------------------------------------------------------------
# 최근 재시작은 위 분류와 '별도로' 뽑는다.
#
# ⚠️ 첫 판에서 lastState.terminated.reason 을 분류 조건에 넣었다가 크게 틀렸다.
#    이 값은 한 번이라도 재시작한 파드에 영원히 남는다. 147일 전에 한 번 죽었다
#    되살아난 파드가 "지금 피해를 입은 것" 으로 나왔고, 실제 실행 결과 건강한 파드
#    24개가 전부 오탐이었다.
#
#    "데이터가 없는 것보다 틀린 것이 위험하다" 를 이 스크립트가 스스로 위반한 것이다.
#    -> lastTerm 은 판정에서 빼고, finishedAt 으로 '최근' 만 골라 참고 절로 옮겼다.
#
# 판정 기준은 '지금 상태' 만 쓴다. phase / ready / waiting / reason 이다.
# ---------------------------------------------------------------------------
RESTART_WINDOW_MIN=120
RECENT=$(echo "$PODS" | jq -c --argjson w "$RESTART_WINDOW_MIN" --arg now "$(date -u +%Y-%m-%dT%H:%M:%SZ)" '
  [ .items[]
    | . as $p | ($p.status.containerStatuses // []) as $cs
    | { ns: $p.metadata.namespace, pod: $p.metadata.name, node: ($p.spec.nodeName // "-"),
        ready: ([$cs[]|select(.ready)]|length), total: ($p.spec.containers|length),
        restarts: ([$cs[].restartCount] | add // 0),
        reason: ([$cs[] | .lastState.terminated.reason // empty] | unique | join(",")),
        endAt:  ([$cs[] | .lastState.terminated.finishedAt // empty] | max // "") }
    | select(.endAt != "")
    | select(((($now|fromdateiso8601) - (.endAt|fromdateiso8601)) / 60) <= $w)
  ]' 2>/dev/null || echo '[]')
N_RECENT=$(echo "$RECENT" | jq 'length' 2>/dev/null || echo 0)
BAD=$(echo "$PODS" | jq -c "$CLASSIFY")
N_REJ=$(echo "$BAD" | jq '[.[]|select(.kind=="rejected")]|length')
N_LOST=$(echo "$BAD" | jq '[.[]|select(.kind=="lost")]|length')
N_BRK=$(echo "$BAD" | jq '[.[]|select(.kind=="broken")]|length')

echo "# AILIS 장애 스냅샷"
echo ""
echo "**생성** ${NOW_H} | **전체 파드** ${POD_N} | **실행 실패(거부)** ${N_REJ} | **상태 상실** ${N_LOST} | **비정상 동작** ${N_BRK} | **최근 ${RESTART_WINDOW_MIN}분 재시작** ${N_RECENT}"
echo ""
echo "> 읽기 전용 조회입니다. 클러스터를 변경하지 않았습니다."
echo "> 대응 절차는 \`monitoring/runbook.md\`. 이 문서는 *어디가* 문제인지까지만 찍습니다."
echo ">"
echo "> **데이터 출처**: Prometheus \`${PROM_MODE}\` (\`${PROM_BASE}\`) · Loki \`${LOKI_MODE}\` (\`${LOKI_BASE}\`)"
echo "> 어디서 읽었는지가 결과 해석에 필요합니다. \`port-forward\` 로 읽었다면 그 터널이"
echo "> 실제로 떴는지가 전제입니다(이 스크립트는 \`Forwarding from\` 확인 후에만 조회합니다)."
echo ""

# ===========================================================================
echo "## 0. 한 눈에"
echo ""
echo "| 분류 | 개수 | 뜻 |"
echo "|---|---:|---|"
echo "| 실행 실패 (거부) | ${N_REJ} | **한 번도 실행되지 않음.** 노드가 입주를 거부. 재시도 잡음 |"
echo "| 상태 상실 | ${N_LOST} | **돌다가 죽음. 진짜 피해** |"
echo "| 비정상 동작 | ${N_BRK} | 떠 있으나 Ready 아님 / 기동 실패 |"
echo "| 최근 ${RESTART_WINDOW_MIN}분 재시작 | ${N_RECENT} | 참고용. 지금은 정상일 수 있음 |"
echo ""
if [ "$((N_REJ + N_LOST + N_BRK))" -eq 0 ]; then
  echo "**지금 이상 없습니다.** 아래 절은 참고 정보입니다."
  echo ""
  echo "> 판정은 **지금 상태**(phase / Ready / 대기 사유)만 씁니다. 과거에 재시작한 이력은"
  echo "> 판정에 넣지 않습니다 — \`lastState.terminated.reason\` 은 한 번 죽었다 살아난"
  echo "> 파드에 영원히 남아서, 그걸 판정에 쓰면 건강한 파드가 전부 피해로 나옵니다."
  echo ""
fi
if [ "$((N_REJ + N_LOST + N_BRK))" -gt 0 ]; then
  echo "**네임스페이스별**"
  echo ""
  echo "| 네임스페이스 | 거부 | 상실 | 비정상 |"
  echo "|---|---:|---:|---:|"
  echo "$BAD" | jq -r '
    group_by(.ns)[] |
    "| `\(.[0].ns)` | \([.[]|select(.kind=="rejected")]|length) | \([.[]|select(.kind=="lost")]|length) | \([.[]|select(.kind=="broken")]|length) |"'
  echo ""
  echo "> ⚠️ **거부 건수가 크더라도 그 자체는 피해가 아닙니다.** ReplicaSet 이 재시도할 때마다"
  echo "> 실패 파드 객체가 남아 숫자가 부풀어 보입니다. **상실 열을 먼저 보십시오.**"
fi
echo ""

# ===========================================================================
echo "## 1. 파드 이상 상세"
echo ""
for K in lost broken rejected; do
  CNT=$(echo "$BAD" | jq --arg k "$K" '[.[]|select(.kind==$k)]|length')
  case "$K" in
    lost)     TITLE="상태 상실 — 실제 피해"; ;;
    broken)   TITLE="비정상 동작"; ;;
    rejected) TITLE="실행 실패 (입주 거부) — 참고용"; ;;
  esac
  echo "### ${TITLE} (${CNT}건)"
  echo ""
  if [ "$CNT" -eq 0 ]; then echo "없음."; echo ""; continue; fi
  echo "| 네임스페이스 | 파드 | phase | Ready | 재시작 | 대기 사유 | 직전 종료 | 노드 |"
  echo "|---|---|---|---|---:|---|---|---|"
  # 거부는 수십~수백 건이 될 수 있으므로 상위 8건만. 자른 사실을 반드시 알린다.
  if [ "$K" = "rejected" ]; then LIM=8; else LIM=40; fi
  echo "$BAD" | jq -r --arg k "$K" --argjson lim "$LIM" '
    [.[]|select(.kind==$k)] | sort_by(.ns,.pod) | .[0:$lim][] |
    "| `\(.ns)` | `\(.pod)` | \(.phase) | \(.ready)/\(.total) | \(.restarts) | \(if .waiting=="" then "-" else "**"+.waiting+"**" end) | \(if .lastTerm=="" then "-" else .lastTerm end) | \(.node) |"'
  if [ "$CNT" -gt "$LIM" ]; then
    echo ""
    echo "_… 그 외 $((CNT - LIM))건 생략. 전체는_ \`kubectl get pods -A | grep Evicted\`"
  fi
  echo ""
done
echo "### 최근 ${RESTART_WINDOW_MIN}분 내 재시작 (${N_RECENT}건) — 참고용"
echo ""
echo "> ⚠️ **여기 있는 파드는 지금 정상일 수 있습니다.** 판정이 아니라 정황입니다."
echo "> 위 분류에 없고 여기만 있으면 이미 회복된 것입니다. 다만 반복 재시작 중이면"
echo "> \`재시작\` 횟수가 크게 나옵니다 — 그건 정상이 아닙니다."
echo ""
if [ "${N_RECENT:-0}" -eq 0 ]; then
  echo "없음."
else
  echo "| 네임스페이스 | 파드 | Ready | 재시작 | 종료 사유 | 종료 시각 | 노드 |"
  echo "|---|---|---|---:|---|---|---|"
  echo "$RECENT" | jq -r 'sort_by(.endAt) | reverse | .[0:20][] |
    "| `\(.ns)` | `\(.pod)` | \(.ready)/\(.total) | \(.restarts) | \(if .reason=="" then "-" else .reason end) | \(.endAt) | \(.node) |"'
fi
echo ""

# ---------------------------------------------------------------------------
# 만성 재시작. '최근' 과 다른 축이고 둘 다 필요하다.
#
# ⚠️ 왜 이 절을 따로 두는가 — 과소 교정을 막기 위해서다.
#    첫 판은 lastState 를 판정에 넣어 건강한 파드 24개를 피해로 오탐했다.
#    그걸 고치면서 kube-state-metrics 의 재시작 632회가 리포트에서 사라졌다.
#    지금 Running 1/1 이고 최근 재시작도 없으니 두 절 모두에 안 걸린다.
#
#    그런데 632회는 정상이 아니다. 특히 kube-state-metrics 는 kube_pod_* /
#    kube_node_* 지표의 출처이므로, 이것이 계속 죽으면 그 지표에 구멍이 생기고
#    거기서 나온 알림을 믿을 수 없게 된다.
#    실제로 "KubeNodePressure 가 20분만 떴다" 는 관찰이 조건이 20분만 유지된 것인지
#    KSM 데이터가 20분만 있었던 것인지 구분되지 않는다.
#
# 누적 재시작은 파드 나이에 비례해 늘어나므로 임계값은 넉넉히 잡는다.
# 정상 운영 중인 파드가 두 자릿수 재시작을 하는 일은 이 클러스터 규모에서는 없다.
# ---------------------------------------------------------------------------
CHRONIC_MIN=10
# lastEnd(마지막 사망 시각)가 이 표의 핵심이다. 누적 카운터만 보여주면 열흘 전에
# 끝난 크래시루프도 "지금도 재시작 중"으로 읽힌다 — 실제로 에이전트가 KSM 632회를
# 그렇게 오독했다(0828-0604_monitoring). 632회(마지막 사망 10일 전) = 휴면 이력이다.
CHRONIC=$(echo "$PODS" | jq -c --argjson t "$CHRONIC_MIN" '
  [ .items[]
    | . as $p | ($p.status.containerStatuses // []) as $cs
    | { ns: $p.metadata.namespace, pod: $p.metadata.name, node: ($p.spec.nodeName // "-"),
        phase: ($p.status.phase // "-"),
        ready: ([$cs[]|select(.ready)]|length), total: ($p.spec.containers|length),
        restarts: ([$cs[].restartCount] | add // 0),
        reason: ([$cs[] | .lastState.terminated.reason // empty] | unique | join(",")),
        lastEnd: ([$cs[] | .lastState.terminated.finishedAt // empty] | max // "-"),
        age: ($p.status.startTime // "-") }
    | select(.restarts >= $t)
  ] | sort_by(-.restarts)')
N_CHRONIC=$(echo "$CHRONIC" | jq 'length' 2>/dev/null || echo 0)

echo "### 만성 재시작 — 누적 ${CHRONIC_MIN}회 이상 (${N_CHRONIC}건)"
echo ""
echo "> ⚠️ **지금 \`Running\` 이어도 정상이 아닙니다.** 위 두 절에는 안 걸리는 유형입니다."
echo "> 특히 \`kube-state-metrics\` / \`node-exporter\` / \`kubelet\` 이 여기 있으면"
echo "> **그 지표에서 나온 모든 알림을 의심해야 합니다** — 지표에 구멍이 생깁니다."
echo ""
if [ "${N_CHRONIC:-0}" -eq 0 ]; then
  echo "없음."
else
  echo "| 네임스페이스 | 파드 | phase | Ready | **누적 재시작** | 직전 종료 | **마지막 사망** | 기동 시각 | 노드 |"
  echo "|---|---|---|---|---:|---|---|---|---|"
  echo "$CHRONIC" | jq -r '.[0:15][] |
    "| `\(.ns)` | `\(.pod)` | \(.phase) | \(.ready)/\(.total) | **\(.restarts)** | \(if .reason=="" then "-" else .reason end) | \(.lastEnd) | \(.age) | \(.node) |"'
  if [ "$N_CHRONIC" -gt 15 ]; then
    echo ""
    echo "_… 그 외 $((N_CHRONIC - 15))건 생략_"
  fi
  echo ""
  echo "**읽는 법 — 누적 횟수만 보고 '지금도 재시작 중'이라고 판단하지 마십시오.**"
  echo "누적은 파드 생성 이후의 총합입니다. **마지막 사망**이 리포트 시점 기준으로"
  echo "오래전(예: 24시간 이상)이면 이미 끝난 **휴면 이력**이며, 현재 진행형이라고"
  echo "말하려면 마지막 사망이 최근이어야 합니다."
  echo ""
  echo "**지표 출처가 여기 있는지 먼저 확인하십시오.** 있으면 이 리포트의 3~7절 자체를"
  echo "신뢰할 수 없습니다. 그 경우 1·2·8절(kubectl 기준)만 사실로 취급하십시오."
  echo "단, 휴면 이력이면 '그 기간(마지막 사망 이전)의 지표'만 의심 대상입니다."
fi
echo ""

if [ "$N_LOST" -gt 0 ] || [ "$N_BRK" -gt 0 ]; then
  echo "**읽는 법**"
  echo ""
  echo "| 값 | 뜻 | 런북 |"
  echo "|---|---|---|"
  echo "| \`CrashLoopBackOff\` | 떴다 죽기 반복. 원인은 죽기 직전 로그 | 1 |"
  echo "| \`CreateContainerConfigError\` | ConfigMap/Secret 키 없음. **git 에만 올리고 apply 안 한 경우** | 2 |"
  echo "| \`ImagePullBackOff\` | 이미지가 레지스트리에 없음 | 2 |"
  echo "| \`Running\` 인데 Ready 0/1 | **readiness 실패.** 의존 대상에 못 붙는 상태 | 2 |"
  echo "| \`Pending\` | 배치 자체가 안 됨. 자원 또는 nodeAffinity | 6 |"
  echo "| 직전 종료 \`OOMKilled\` | 메모리 한도 초과 강제 종료 | 11 |"
  echo ""
fi

# ===========================================================================
# 2절 — 이 리포트에서 가장 중요한 절.
#
# Condition 의 '현재값' 만 보면 전부 False 라 문제없어 보인다. 그런데
# LastTransitionTime 이 최근인 항목이 곧 방금 일어난 사건이다.
# 2026-08-18 에 DiskPressure 만 전이 시각이 최근이어서 원인을 특정할 수 있었다.
# ===========================================================================
echo "## 2. 노드 — Condition 전이 시각"
echo ""
echo "> ⚠️ **현재값이 아니라 전이 시각을 보십시오.** 전부 \`False\` 여도, 어느 하나의"
echo "> 전이 시각만 최근이면 **그 직전까지 \`True\` 였다는 뜻**이고 그것이 원인입니다."
echo ""
step "노드 조회"
NODES=$($KUBE get nodes -o json 2>/dev/null || echo '{"items":[]}')
echo "| 노드 | Ready | MemoryPressure | DiskPressure | PIDPressure | 마지막 전이 |"
echo "|---|---|---|---|---|---|"
echo "$NODES" | jq -r '
  .items[] | . as $n
  | ([$n.status.conditions[] | select(.type=="Ready")] | first) as $r
  | ([$n.status.conditions[] | select(.type=="MemoryPressure")] | first) as $m
  | ([$n.status.conditions[] | select(.type=="DiskPressure")] | first) as $d
  | ([$n.status.conditions[] | select(.type=="PIDPressure")] | first) as $p
  | ([$n.status.conditions[] | .lastTransitionTime] | max) as $last
  | "| `\($n.metadata.name)` | \($r.status) | \($m.status) | \(if $d.status=="True" then "**True**" else $d.status end) | \($p.status) | \($last) |"'
echo ""
echo "**전이 시각 상세** (같은 값끼리 묶여 있지 않은 노드가 최근에 무슨 일을 겪은 것입니다)"
echo ""
echo "$FENCE"
echo "$NODES" | jq -r '
  .items[] | "\(.metadata.name)",
  (.status.conditions[] | "    \(.type|.[0:16])  \(.status|.[0:5])   \(.lastTransitionTime)")'
echo "$FENCE"
echo ""
echo "**노드 ↔ instance 매핑** (아래 지표 절에서 \`instance\` 로 나오는 것을 여기서 찾습니다)"
echo ""
echo "| 쿠버네티스 노드명 | InternalIP | node-exporter instance |"
echo "|---|---|---|"
echo "$NODES" | jq -r '
  .items[] | ([.status.addresses[]|select(.type=="InternalIP")|.address]|join(",")) as $ip |
  "| `\(.metadata.name)` | \($ip) | `\($ip):9100` |"'
echo ""
echo "> node-exporter 지표의 \`instance\` 는 \`<InternalIP>:9100\` 입니다. 위 표로 노드명과 맞추십시오."
echo ""
echo "> ⚠️ **\`node_uname_info{nodename=...}\` 로 조인하지 마십시오.** \`nodename\` 은 OS 호스트명이라"
echo "> 쿠버네티스 노드명과 다를 수 있고, 다르면 쿼리가 오류 없이 0건을 반환합니다."
echo "> **이 표의 값으로는 OS 호스트명을 알 수 없습니다** — k8s 의 \`Hostname\` 주소는 노드명과"
echo "> 같게 채워지므로 검증에 쓸 수 없습니다. 필요하면 노드에서 \`hostname\` 을 직접 확인하십시오."
echo ""

# ===========================================================================
# Prometheus / Loki
#
# port-forward 는 뒤에서 한다. 장애 때 관측 스택 자체가 피해자일 수 있으므로
# 1~2절은 붙지 못해도 반드시 출력돼야 한다.
# ===========================================================================
# ⚠️ port-forward 를 쓸 때는 PID 를 잡고 기동을 확인한 뒤에만 결과를 쓴다.
#    kill %N 은 잡 번호가 예측 불가라 안 죽고, 그러면 포트를 점유한 채 남아
#    다음 조회가 엉뚱한 대상을 찌른다. 2026-08-19 에 실제로 그렇게 오진했다.
PF_PROM=""; PF_LOKI=""
trap '[ -n "$PF_PROM" ] && kill $PF_PROM 2>/dev/null; [ -n "$PF_LOKI" ] && kill $PF_LOKI 2>/dev/null; true' EXIT

if [ "$PROM_MODE" = "port-forward" ]; then
  step "Prometheus port-forward"
  $KUBE port-forward -n "$NS_MON" svc/kube-prometheus-stack-prometheus ${PORT_PROM}:9090 >/tmp/pf-prom.$$ 2>&1 &
  PF_PROM=$!
  for _ in 1 2 3 4 5 6; do sleep 1; grep -q "Forwarding from" /tmp/pf-prom.$$ 2>/dev/null && break; done
  rm -f /tmp/pf-prom.$$
else
  step "Prometheus 직접 접속 (${PROM_MODE})"
fi

PROM_OK=0
curl -s --max-time 8 "${PROM_BASE}/-/ready" >/dev/null 2>&1 && PROM_OK=1

pq()  { curl -s -G --max-time 25 "${PROM_BASE}/api/v1/query" --data-urlencode "query=$1" 2>/dev/null; }
pqr() { curl -s -G --max-time 40 "${PROM_BASE}/api/v1/query_range" \
          --data-urlencode "query=$1" --data-urlencode "start=${START_S}" \
          --data-urlencode "end=${NOW_S}" --data-urlencode "step=${2:-600}" 2>/dev/null; }

if [ "$PROM_OK" -eq 0 ]; then
  echo "## 3~8. Prometheus 에 붙지 못했습니다"
  echo ""
  echo "**관측 스택 자체가 피해자일 수 있습니다.** 먼저 확인하십시오."
  echo ""
  echo "$FENCE"; echo "kubectl -n ${NS_MON} get pods"; echo "$FENCE"
  echo ""
else

# ===========================================================================
echo "## 3. 지금 발생 중인 알림"
echo ""
echo "> 침묵·억제가 **반영되지 않은** 목록입니다. 개요 대시보드와 같은 기준이고 더 많이"
echo "> 보이는 쪽이라 판단 근거로 안전합니다. **Teams 가 조용한 것을 해결됨으로 읽지 마십시오** —"
echo "> warning 재발송 주기가 24시간입니다."
echo ""
FIRING=$(pq 'ALERTS{alertstate="firing"}')
FN=$(echo "$FIRING" | jq '[.data.result[]?]|length')
if [ "${FN:-0}" -eq 0 ]; then
  echo "없음."
  echo ""
  echo "⚠️ 1절에 피해가 있는데 여기가 0건이면 **규칙이 이 상황을 못 잡는 것**입니다. 4절과 8절을 보십시오."
else
  echo "| 심각도 | 알림명 | 네임스페이스 | 대상 |"
  echo "|---|---|---|---|"
  echo "$FIRING" | jq -r '
    [.data.result[]?.metric] | sort_by(.severity != "critical", .alertname)[] |
    "| \(.severity // "-") | `\(.alertname)` | \(if .namespace then "`"+.namespace+"`" else "_(노드·클러스터)_" end) | \(.pod // .node // .instance // .job // "-") |"'
fi
echo ""

# ---------------------------------------------------------------------------
# 3절 부록 — 앱 에러 맥락. 트리거가 아니라 증거다.
#
# 범위 결정(2026-08-20): 서비스 내부 exception 은 알림 트리거로 쓰지 않는다.
#   - dev 의 exception 은 정상 운영의 일부다(배포·실험으로 깨지는 것이 정상)
#   - 개별 exception 은 그 서비스 개발자(L1)의 영역이다. 스택트레이스를 읽으면
#     끝나는 문제에 상관관계 분석은 필요 없다
#   - 트리거로 넣으면 알림 피로를 재생산한다. 8/18 에 6시간을 놓친 원인이
#     장애가 아니라 알림 피로였다
#
# 대신 '증거' 로는 넓힌다. 인프라 알림이 터졌을 때 "그 직전부터 어느 서비스의
# 에러가 튀고 있었나" 는 인과 분석에 결정적이다. 8/18 의 상류가 data-coll 의
# 리밸런스 폭주였는데, 이 절이 있었으면 1단 분석이 입력에서 직접 봤을 것이다.
#
# 지표 이름은 2026-08-20 살아있는 Prometheus 에서 확인했다:
#   log4j2_events_total (누적 1,023,337) / http_server_requests_seconds_count (1,929,758)
#
# ⚠️ 서비스 오픈 전이라 절대값이 작다. 값의 크기보다 "알림 시각과 겹치는 급등" 을 본다.
# ---------------------------------------------------------------------------
echo "### 앱 에러 맥락 (최근 1시간) — 트리거가 아니라 증거"
echo ""
echo "> 서비스 내부 오류는 알림을 만들지 않습니다(범위 결정, STATUS.md 참고)."
echo "> 이 표는 위 알림들과 **시간이 겹치는 앱 이상**을 찾기 위한 맥락 정보입니다."
echo ""
ERR_5XX=$(pq 'topk(10, sum by (namespace, job) (rate(http_server_requests_seconds_count{status=~"5.."}[1h])) > 0)')
N_5XX=$(echo "$ERR_5XX" | jq '[.data.result[]?]|length')
echo "**5xx 응답률 상위** (건/초)"
echo ""
if [ "${N_5XX:-0}" -eq 0 ]; then
  echo "_최근 1시간 5xx 없음._"
else
  echo "| 네임스페이스 | 서비스 | 5xx/초 |"
  echo "|---|---|---:|"
  echo "$ERR_5XX" | jq -r '.data.result[] | "| `\(.metric.namespace // "-")` | `\(.metric.job // "-")` | \(.value[1] | tonumber | . * 10000 | round / 10000) |"'
fi
echo ""
ERR_LOG=$(pq 'topk(10, sum by (namespace, job) (rate(log4j2_events_total{level=~"error|fatal"}[1h])) > 0)')
N_ELOG=$(echo "$ERR_LOG" | jq '[.data.result[]?]|length')
echo "**에러 로그율 상위** (건/초, log4j2 error·fatal)"
echo ""
if [ "${N_ELOG:-0}" -eq 0 ]; then
  # ⚠️ "에러 0" 과 "라벨이 달라서 못 잡음" 을 가른다. 빈 결과를 정상으로 읽지 않는다.
  ANY_LOG=$(pq 'count(log4j2_events_total)' | jq -r '.data.result[0].value[1] // "0"')
  if [ "${ANY_LOG%.*}" -gt 0 ] 2>/dev/null; then
    echo "_최근 1시간 error/fatal 로그 없음 (지표 자체는 ${ANY_LOG%.*}개 시계열 존재 — 조용한 것이 맞음)._"
  else
    echo "_⚠️ log4j2_events_total 지표가 없습니다. 에러가 없는 것이 아니라 **볼 수 없는 것**입니다._"
  fi
else
  echo "| 네임스페이스 | 서비스 | 에러로그/초 |"
  echo "|---|---|---:|"
  echo "$ERR_LOG" | jq -r '.data.result[] | "| `\(.metric.namespace // "-")` | `\(.metric.job // "-")` | \(.value[1] | tonumber | . * 10000 | round / 10000) |"'
fi
echo ""

# ===========================================================================
# 4절 — 가장 값이 큰 절.
#
# "지금 뜬 알림" 만 보면 이미 해소된 것을 통째로 놓친다. 2026-08-18 에
# 노드디스크부족이 48시간 내내 한 번도 뜨지 않은 사실과, 원인 시점(19:12)과
# 첫 알림(00:47) 사이가 5시간 35분 벌어진 사실이 이 조회로만 드러났다.
# ===========================================================================
echo "## 4. 최근 ${LOOKBACK_H}시간 알림 발생 이력"
echo ""
echo "> **여기가 이 리포트의 핵심입니다.** 이미 해소된 알림은 3절에 안 나옵니다."
echo "> 원인이 언제 시작됐고 알림이 언제 왔는지의 **간격**을 보십시오. 간격이 크면"
echo "> 규칙의 \`for:\` 가 너무 길거나, 뜬 알림이 원인이 아니라 결과입니다."
echo ""
HIST=$(pqr 'ALERTS{alertstate="firing"}' 600)
HN=$(echo "$HIST" | jq '[.data.result[]?]|length')
if [ "${HN:-0}" -eq 0 ]; then
  echo "이력 없음. (TSDB 보관 기간을 넘겼거나 실제로 조용했습니다)"
else
  # ⚠️ 창 경계 처리. 첫 샘플 시각이 조회 창 시작과 같으면 '그 전부터 켜져 있던 것' 이고
  #    실제 시작 시각이 아니다. 첫 판에서 이걸 안 하고 창 시작 시각을 그대로 찍어
  #    "1330분 지속" 같은 잘린 값을 사실처럼 보여줬다.
  #
  # ⚠️ 대상 라벨은 .node 를 먼저 본다. kube-state-metrics 에서 나온 알림은 지표를
  #    내보낸 KSM 파드의 pod 라벨을 물고 오므로, .pod 를 먼저 보면 KubeNodePressure 의
  #    대상이 pmc 가 아니라 kube-state-metrics-xxx 로 나온다(첫 판의 오류).
  #
  # 같은 알림·같은 대상이 여러 시계열로 갈라져 표에 똑같은 줄이 반복되는 것을 합친다.
  echo "| 알림명 | 심각도 | 대상 | 처음 | 마지막 | 지속 |"
  echo "|---|---|---|---|---|---|"
  echo "$HIST" | jq -r --argjson w "$START_S" '
    [ .data.result[]
      | { name: .metric.alertname, sev: (.metric.severity // "-"),
          tgt: (.metric.node // .metric.pod // .metric.job // .metric.namespace // .metric.instance // "-"),
          s: (.values[0][0]), e: (.values[-1][0]) } ]
    | group_by([.name, .sev, .tgt])
    | map({ name: .[0].name, sev: .[0].sev, tgt: .[0].tgt, n: length,
            s: ([.[].s]|min), e: ([.[].e]|max) })
    | sort_by(.s)[]
    | ( if (.s - $w) < 900 then "**이전부터**" else (.s|todate) end ) as $st
    | ( if (.s - $w) < 900 then "\(((.e - .s)/60)|floor)분+" else "\(((.e - .s)/60)|floor)분" end ) as $dur
    | "| `\(.name)`\(if .n > 1 then " ×\(.n)" else "" end) | \(.sev) | \(.tgt) | \($st) | \(.e|todate) | \($dur) |"'
  echo ""
  echo "> ⚠️ **\"이전부터\"** 는 조회 창(${LOOKBACK_H}시간) 시작 전에 이미 켜져 있었다는 뜻입니다."
  echo "> 그 행의 지속 시간(\`분+\`)은 **잘린 값**이고 실제로는 더 깁니다."
  echo "> ⚠️ 한 행에 **서로 다른 에피소드가 병합**돼 있을 수 있습니다(해소 후 재발이 이어져 보임)."
  echo "> 행 하나를 '연속 N시간 지속' 의 근거로 쓰지 마십시오 — 실제로 2026-08-20 에"
  echo "> 이틀 전 해소된 TargetDown 과 새 TargetDown 이 한 행으로 합쳐져 \"48시간 지속\" 오진을 만들었습니다."
  echo "> \`×N\` 은 같은 알림·대상이 여러 시계열로 갈라진 것을 합친 개수입니다."
fi
echo ""
echo "**우리 커스텀 규칙이 이 기간에 떴는지** (안 떴으면 그 자체가 결함일 수 있습니다)"
echo ""
echo "| 규칙 | 발생 |"
echo "|---|---|"
for A in 노드디스크부족 로그유입급증 로그수집중단 로그유실 메모리부족종료; do
  R=$(pqr "ALERTS{alertname=\"${A}\"}" 600 | jq -r 'if (.data.result|length)==0 then "**한 번도 안 뜀**" else ([.data.result[].metric.alertstate]|unique|join(",")) end')
  echo "| \`${A}\` | ${R} |"
done
echo ""

# ===========================================================================
# 5절 — 로그 파이프라인. 2026-08-18 에 여기가 44시간 동안 조용히 고장나 있었다.
# 지표 이름은 전부 살아있는 Prometheus 에서 확인한 것만 쓴다.
# ===========================================================================
echo "## 5. 로그 파이프라인 건강도"
echo ""
echo "> ⚠️ **파드가 Running 인 것은 로그가 들어오는 것과 다릅니다.** 2026-08-18 에"
echo "> Fluent Bit 이 44시간 동안 Loki 에 못 보내면서도 전부 Running 이었습니다."
echo ""
echo "| 항목 | 값 | 뜻 |"
echo "|---|---:|---|"
FB_UP=$(pq 'sum(up{job=~".*fluent-bit.*"})' | jq -r '.data.result[0].value[1] // "없음"')
NODE_N=$(pq 'count(kube_node_info)' | jq -r '.data.result[0].value[1] // "없음"')
echo "| 수집기 수 / 노드 수 | ${FB_UP} / ${NODE_N} | 다르면 일부 노드 로그가 안 모임 |"
for M in \
  "fluentbit_output_dropped_records_total|버려진 로그(누적)|되돌릴 수 없음" \
  "fluentbit_output_retries_failed_total|재시도 소진(누적)|전달 실패" \
  "fluentbit_output_errors_total|출력 오류(누적)|" \
  "loki_discarded_samples_total|Loki 거부(누적)|한도 초과" \
  "fluentbit_storage_fs_chunks|디스크 백로그 청크|많으면 밀려 있음"; do
  Q="${M%%|*}"; REST="${M#*|}"; LBL="${REST%%|*}"; NOTE="${REST#*|}"
  V=$(pq "sum(${Q})" | jq -r '.data.result[0].value[1] // "지표 없음"')
  echo "| ${LBL} | ${V} | ${NOTE} |"
done
CAP=$(pq 'min(fluentbit_output_chunk_available_capacity_percent)' | jq -r '.data.result[0].value[1] // "지표 없음"')
echo "| 버퍼 여유율(최저) | ${CAP} | 낮으면 상한(5G)에 근접 |"
echo ""
echo "> ⚠️ **'누적' 은 지금 떠 있는 파드 기준입니다.** Fluent Bit 카운터는 파드가 재시작하면"
echo "> 0 으로 초기화됩니다. 즉 여기가 0 이어도 과거에 유실이 없었다는 뜻이 아닙니다."
echo "> 기간 기준으로 보려면 아래를 쓰십시오."
echo ">"
echo "> \`increase(fluentbit_output_dropped_records_total[${LOOKBACK_H}h])\`"
echo ""
DROP_RATE=$(pq 'sum(rate(fluentbit_output_dropped_records_total[10m]))' | jq -r '.data.result[0].value[1] // "0"')
DROP_48=$(pq "sum(increase(fluentbit_output_dropped_records_total[${LOOKBACK_H}h]))" | jq -r '.data.result[0].value[1] // "0"')
echo "**지금 버려지고 있는가**: \`${DROP_RATE}\` 건/초"
echo ""
echo "**최근 ${LOOKBACK_H}시간 유실 추정**: \`${DROP_48}\` 건 (파드 재시작 구간은 누락될 수 있음)"
echo ""
echo "> 0 이 아니면 지금 로그를 잃고 있습니다. 원인 3갈래 — Loki 거부(한도) / 버퍼 상한 도달 /"
echo "> Loki 무응답. \`로그유실\` 알림의 description 에 구분 쿼리가 있습니다."
echo ""

# ===========================================================================
echo "## 6. 지표 수집 실패 타겟"
echo ""
echo "> ⚠️ \`job\` 라벨에 \"ailis\" 가 없습니다. 실제 값은 Service 이름(\`base-svc\` 등)입니다."
echo "> \`up{job=~\".*ailis.*\"}\` 는 문법이 맞고 0건이 나옵니다."
echo ""
DOWN=$(pq 'up == 0')
DN=$(echo "$DOWN" | jq '[.data.result[]?]|length')
if [ "${DN:-0}" -eq 0 ]; then
  echo "전부 정상."
else
  echo "| 네임스페이스 | job | 대상 |"
  echo "|---|---|---|"
  echo "$DOWN" | jq -r '[.data.result[]?.metric] | sort_by(.namespace // "", .job)[] |
    "| \(.namespace // "-") | `\(.job // "-")` | \(.pod // .instance // "-") |"'
  echo ""
  echo "> **게이트웨이가 여기 있으면 401 일 가능성이 높습니다.** Spring Security permitAll 목록에"
  echo "> \`/actuator/prometheus\` 가 있어야 스크랩이 됩니다. dev 는 2026-08-19 에 적용했고,"
  echo "> **prod 는 그 배포가 끝났는지 확인하십시오** — 코드는 develop 에 있습니다."
  echo ">"
  echo "> 확인:  kubectl -n <ns> exec deploy/<게이트웨이> -- sh -c 'curl -s -o /dev/null -w \"%{http_code}\" localhost:<포트>/actuator/prometheus'"
  echo "> 401 이면 배포 미적용, 200 이면 다른 원인입니다."
  echo ">"
  echo "> 파드가 죽어서 나온 것과 구분하십시오 — 1절에 같은 파드가 있으면 그쪽이 원인입니다."
fi
echo ""

# ===========================================================================
# 8절 — 계측 신뢰도. 이 리포트의 존재 이유 중 하나.
# kubectl 과 완전히 같은 필터를 Prometheus 쪽에도 걸어야 대조가 성립한다.
# phase 필터가 없으면 Completed 파드가 섞여 항상 불일치로 나온다.
# ===========================================================================
echo "## 7. 계측 신뢰도 — kubectl 과 Prometheus 대조"
echo ""
echo "> 같은 사실을 두 곳에서 각각 세어 비교합니다. **다르면 지표를 믿을 수 없다는 뜻**이고,"
echo "> 사람이 대시보드를 봐서는 발견할 수 없는 종류의 결함입니다."
echo ""
PNR=$(pq 'count by (namespace) ((kube_pod_status_ready{condition="true"} == 0) * on (namespace, pod) group_left () (max by (namespace, pod) (kube_pod_status_phase{phase=~"Running|Pending"}) == 1))')
echo "| 네임스페이스 | kubectl | kube-state-metrics | 판정 |"
echo "|---|---:|---:|---|"
CMP=$({
  echo "$BAD" | jq -r '.[]|select(.kind=="broken" and .ready < .total)|.ns'
  echo "$PNR" | jq -r '.data.result[]?.metric.namespace'
} | sort | uniq | grep -v '^$')
if [ -z "$CMP" ]; then
  echo "| _(대조 대상 없음)_ | 0 | 0 | Ready 아닌 파드가 양쪽 모두 0 건 |"
  echo ""
  echo "> 대조할 것이 없다는 뜻이고, **일치를 확인한 것은 아닙니다.** 이상 파드가 생기면"
  echo "> 이 표에 값이 채워집니다."
else
  echo "$CMP" | while read -r ns; do
    KN=$(echo "$BAD" | jq --arg ns "$ns" '[.[]|select(.kind=="broken" and .ns==$ns and .ready < .total)]|length')
    PN=$(echo "$PNR" | jq -r --arg ns "$ns" '.data.result[]? | select(.metric.namespace==$ns) | .value[1]' | head -1)
    PN=${PN:-0}; PN=${PN%.*}
    if [ "$KN" = "$PN" ]; then V="일치"; else V="**x 불일치 — 지표를 믿을 수 없음**"; fi
    echo "| \`${ns}\` | ${KN} | ${PN} | ${V} |"
  done
fi
echo ""
# OOM 지표는 실제로 한쪽이 틀린 전례가 있다. cgroup v2 에서 container_oom_events_total
# 이 채워지지 않아 Grafana OOM 을 놓쳤다. 두 지표를 나란히 찍는다.
OOM_A=$(pq 'sum(container_oom_events_total)' | jq -r '.data.result[0].value[1] // "지표 없음"')
OOM_B=$(pq 'count(kube_pod_container_status_last_terminated_reason{reason="OOMKilled"} == 1)' | jq -r '.data.result[0].value[1] // "0"')
echo "**OOM 지표 교차 확인** — cgroup v2 에서 한쪽이 0 을 반환한 전례가 있습니다."
echo ""
echo "| 지표 | 값 |"
echo "|---|---:|"
echo "| \`container_oom_events_total\` | ${OOM_A} |"
echo "| \`kube_pod_container_status_last_terminated_reason{reason=\"OOMKilled\"}\` | ${OOM_B} |"
echo ""
echo "1절 '직전 종료' 에 \`OOMKilled\` 이 있는데 위 둘이 모두 0 이면 **지표 결함**입니다."
echo ""
fi   # PROM_OK

# ===========================================================================
echo "## 8. 의존 컴포넌트"
echo ""
echo "> 앱이 못 뜨는 원인이 앱 바깥에 있는 경우입니다. **의존 대상이 죽어 있으면"
echo "> 앱 파드 쪽은 결과이고 원인이 아닙니다.**"
echo ""
echo "| 네임스페이스 | 파드 | phase | Ready | 재시작 | 노드 |"
echo "|---|---|---|---|---:|---|"
echo "$PODS" | jq -r '
  .items[]
  | select((.metadata.namespace + "/" + .metadata.name)
           | test("redis|kafka|zookeeper|config|strimzi|mssql|mongo|elastic"; "i"))
  | . as $p | ($p.status.containerStatuses // []) as $cs
  | "| `\($p.metadata.namespace)` | `\($p.metadata.name)` | \($p.status.phase) | \([$cs[]|select(.ready)]|length)/\($p.spec.containers|length) | \([$cs[].restartCount]|add // 0) | \($p.spec.nodeName // "-") |"' \
  | sort
echo ""
echo "> ⚠️ **재시작 횟수를 보십시오.** \`Running\` 이라도 재시작이 수백 회면 정상이 아닙니다."
echo "> 목록만 보면 안 걸리는 유형입니다."
echo ""
echo "> ⚠️ **오퍼레이터가 \`Completed\` 이면 죽은 것입니다.** 컨트롤러는 상주 프로세스입니다."
echo "> \`strimzi-cluster-operator\` 가 없으면 Kafka CR 을 바꿔도 조용히 무시됩니다."
echo ""

# ===========================================================================
# 9절 — 이상 파드의 로그. Loki 를 쓰는 이유는 이미 사라진 파드의 로그도 나오기 때문이다.
# ===========================================================================
echo "## 9. 피해 파드의 로그 (Loki)"
echo ""
if [ "$LOKI_MODE" = "port-forward" ]; then
  step "Loki port-forward"
  $KUBE port-forward -n "$NS_MON" svc/loki ${PORT_LOKI}:3100 >/tmp/pf-loki.$$ 2>&1 &
  PF_LOKI=$!
  for _ in 1 2 3 4 5 6; do sleep 1; grep -q "Forwarding from" /tmp/pf-loki.$$ 2>/dev/null && break; done
  rm -f /tmp/pf-loki.$$
else
  step "Loki 직접 접속 (${LOKI_MODE})"
fi
LOKI_OK=0
curl -s --max-time 8 "${LOKI_BASE}/ready" >/dev/null 2>&1 && LOKI_OK=1

if [ "$LOKI_OK" -eq 0 ]; then
  echo "x Loki 에 붙지 못했습니다. 로그 절을 건너뜁니다."
elif [ "$((N_LOST + N_BRK))" -eq 0 ]; then
  echo "대상 없음."
else
  # 거부(rejected)는 실행조차 안 했으므로 로그가 없다. 조회 대상에서 제외한다.
  L_START=$(( NOW_S - 3600 ))
  echo "$BAD" | jq -r '.[]|select(.kind=="lost" or .kind=="broken")|"\(.ns) \(.pod)"' | head -12 | while read -r ns pod; do
    step "로그 ${ns}/${pod}"
    # 2단계로 조회한다.
    #   1차: 오류로 보이는 줄만. 정상 로그에 묻히지 않게 한다.
    #   2차: 1차가 0건이면 그냥 마지막 줄.
    #
    # ⚠️ 2차가 반드시 있어야 한다. 1차만 두면 "오류 없음" 과 "쿼리가 안 먹음" 을
    #    구분할 수 없다. 2차도 0건이면 그때는 정말 로그가 없는 것이다.
    RES=""; USED=""
    for MODE in filtered raw; do
      if [ "$MODE" = "filtered" ]; then
        Q="{namespace=\"${ns}\", pod=\"${pod}\"} |~ \"(?i)(error|exception|refused|timeout|unknown host|cannot|unable|fatal|caused by)\""
      else
        Q="{namespace=\"${ns}\", pod=\"${pod}\"}"
      fi
      RES=$(curl -sG --max-time 25 "${LOKI_BASE}/loki/api/v1/query_range" \
              --data-urlencode "query=${Q}" --data-urlencode "start=${L_START}000000000" \
              --data-urlencode "end=${NOW_S}000000000" --data-urlencode "limit=${LOG_LINES}" \
              --data-urlencode "direction=backward" 2>/dev/null \
            | jq -r '[.data.result[]?.values[]?] | sort_by(.[0]) | .[] | .[1]' 2>/dev/null)
      USED="$MODE"
      [ -n "$RES" ] && break
    done
    echo "### \`${ns}/${pod}\`"
    echo ""
    if [ -z "$RES" ]; then
      echo "_로그 0건. 오류 필터와 전체 조회 모두 비었습니다._"
      echo ""
      echo "> 파드가 너무 짧게 떠서 수집 전에 사라졌거나, 이 파드의 로그가 Loki 에"
      echo "> 들어오지 않고 있습니다. 후자면 5절을 보십시오."
    elif [ "$USED" = "filtered" ]; then
      echo "_오류 패턴에 걸린 마지막 ${LOG_LINES}줄_"
      echo ""
      echo "$FENCE"; echo "$RES" | cut -c1-300; echo "$FENCE"
    else
      echo "_오류 패턴 0건. 최근 ${LOG_LINES}줄을 그대로 싣습니다 (이 파드는 조용합니다)_"
      echo ""
      echo "$FENCE"; echo "$RES" | cut -c1-300; echo "$FENCE"
    fi
    echo ""
  done
fi
echo ""

# ===========================================================================
echo "## 10. 다음 단계"
echo ""
echo "1. **2절 전이 시각을 먼저 봅니다.** 최근에 전이한 Condition 이 곧 원인입니다."
echo "2. **1절은 '상실' 열부터.** '거부' 는 숫자가 커도 재시도 잡음입니다."
echo "3. **4절에서 원인 시점과 알림 시점의 간격을 봅니다.** 간격이 크면 뜬 알림은 결과입니다."
echo "4. **5절 '지금 버려지고 있는가' 가 0 이 아니면** 지금 로그를 잃고 있습니다. 조사 자료가 사라집니다."
echo "5. **7절이 불일치면 별건으로 알려주십시오.** 장애와 무관하게 계측을 고쳐야 합니다."
echo "6. 조치는 \`runbook.md\`. **L2(노드·helm·알림규칙)는 혼자 하지 않습니다.**"
echo ""
echo "---"
echo ""
echo "_\`04-incident-report.sh\` / 읽기 전용 / ${NOW_H}_"

step "완료"
