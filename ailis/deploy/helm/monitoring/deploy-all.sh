#!/bin/bash
#
# 관측 스택 전체 배포 + 검증
#
#   bash deploy-all.sh          배포하고 검증한다
#   bash deploy-all.sh verify   배포 없이 검증만 한다
#
# 실행 위치: 어디서든 된다. 스크립트 자신의 위치를 기준으로 삼는다.
#            (이 레포에는 monitoring 디렉터리가 두 개라 상대 경로가 헷갈린다)
#
# ── 왜 이 스크립트가 있는가 ───────────────────────────────────────────────
#
# 배포 스크립트 3개를 순서대로 돌리는 것은 사람이 해도 된다. 이 스크립트의
# 값어치는 뒤쪽 '검증' 에 있다.
#
# 이 스택에서 지금까지 나온 결함은 거의 전부 같은 유형이었다.
#   - helm 은 성공한다
#   - 파드는 Running 이다
#   - 그런데 설정이 안 먹었거나, 먹었는데 딴 값을 가리킨다
#
# 실제 사례
#   values 에 넣은 라벨 이름이 안 먹어 지표↔로그 동선이 끊겼다
#   앱 로그의 필드가 k8s 라벨을 덮어써 다른 네임스페이스로 저장됐다
#   PVC 사용률 알림이 노드 파일시스템을 재고 있었다
#   Grafana 메모리 한도가 모자라 OOM 인데 알림이 하나도 없었다
#
# 전부 배포 직후에 확인했으면 잡혔을 것들이다. 그래서 배포와 검증을 붙여둔다.
#
# ⚠️ 이 레포는 GitOps 가 아니다. 먼저 git pull 을 해야 최신 values 를 읽는다.

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "${SCRIPT_DIR}"

NAMESPACE="monitoring"
MODE="${1:-deploy}"

PASS=0
FAIL=0
ok()   { PASS=$((PASS+1)); echo "  ✓ $1"; }
bad()  { FAIL=$((FAIL+1)); echo "  ✗ $1"; }
info() { echo "    $1"; }

banner() {
    echo ""
    echo "=========================================="
    echo "$1"
    echo "=========================================="
}

# ==========================================================================
# 배포
# ==========================================================================
if [ "${MODE}" != "verify" ]; then

    banner "[1/4] 관측 스택 (Prometheus / Grafana / Alertmanager)"
    bash monitoring-deploy.sh

    banner "[2/4] 로그 수집 (Loki / Fluent Bit)"
    bash loki-deploy.sh

    banner "[3/4] 대시보드"
    bash dashboards-deploy.sh

    # ------------------------------------------------------------------
    # Fluent Bit 재시작
    #
    # ⚠️ ConfigMap 이 바뀌어도 DaemonSet 파드는 자동으로 다시 뜨지 않는다.
    #    Fluent Bit 은 기동 시점에만 설정과 mask.lua 를 읽는다.
    #    그래서 "helm 은 성공했는데 옛 설정이 도는" 상태가 만들어진다.
    #
    #    로그를 잃지 않는다. tail 위치가 호스트의 DB(/var/log/flb_kube.db)에
    #    남아 있어 재시작 후 이어서 읽는다.
    # ------------------------------------------------------------------
    banner "[4/4] Fluent Bit 재시작 (설정 반영)"
    kubectl rollout restart daemonset/fluent-bit -n ${NAMESPACE}
    kubectl rollout status  daemonset/fluent-bit -n ${NAMESPACE} --timeout=180s

    # ------------------------------------------------------------------
    # Loki 가 다시 올라올 때까지 기다린다.
    #
    # ⚠️ helm upgrade 는 StatefulSet 을 갱신만 하고 즉시 반환한다. 그래서
    #    파드가 아직 종료 중인데 아래 검증이 시작된다. 검증은 ConfigMap 을
    #    읽으므로 '설정 반영됨' 이 나오고, Loki 가 못 올라와도 통과한다.
    #    첫 판이 정확히 그랬다 — 출력에 loki-0 0/2 Completed 가 찍혔는데
    #    검증은 11/11 통과였다(2026-08-13).
    #    설정이 파일에 있는 것과 그 설정으로 프로세스가 도는 것은 다르다.
    # ------------------------------------------------------------------
    echo ""
    echo "Loki 기동 대기..."
    kubectl rollout status statefulset/loki -n ${NAMESPACE} --timeout=180s

    echo ""
    echo "지표·로그가 다시 흐를 때까지 잠시 기다립니다..."
    sleep 20
fi

# ==========================================================================
# 검증 — 조용히 실패하는 것들만 본다
# ==========================================================================
banner "검증"

# --- [1] Grafana 메모리 한도 ------------------------------------------------
#
# ⚠️ containers[0] 을 보면 안 된다. Grafana 파드는 컨테이너가 3개고
#    0번은 사이드카라 resources 가 비어 있다. 실제로 그렇게 보고
#    "한도가 반영 안 됐다" 고 오판했다(2026-08-13).
echo ""
echo "[1] Grafana 메모리 한도  (2026-08-13 OOM 재발 방지)"
GRAFANA_LIMIT=$(kubectl get pod -n ${NAMESPACE} -l app.kubernetes.io/name=grafana \
    -o jsonpath='{range .items[0].spec.containers[?(@.name=="grafana")]}{.resources.limits.memory}{end}' 2>/dev/null || true)
if [ "${GRAFANA_LIMIT}" = "1Gi" ]; then
    ok "limits.memory = ${GRAFANA_LIMIT}"
else
    bad "limits.memory 가 '${GRAFANA_LIMIT}' 다 (기대: 1Gi)"
    info "512Mi 면 대시보드를 고칠 때마다 OOMKilled 된다"
fi

# --- [2] 알림 규칙 ----------------------------------------------------------
echo ""
echo "[2] 커스텀 알림 규칙"
RULES=$(kubectl get prometheusrule -n ${NAMESPACE} ailis-rules \
    -o jsonpath='{range .spec.groups[*].rules[*]}{.alert}{"\n"}{end}' 2>/dev/null || true)
for r in 노드디스크부족 로그유입급증 로그수집중단 메모리부족종료; do
    if echo "${RULES}" | grep -qx "${r}"; then ok "${r}"; else bad "${r} 없음"; fi
done
# 걷어낸 규칙이 남아 있으면 옛 매니페스트가 적용된 것이다.
if echo "${RULES}" | grep -qx "Loki디스크부족"; then
    bad "Loki디스크부족 이 아직 있다 - 노드 파일시스템을 재는 잘못된 규칙이다"
fi

# --- [3] Loki 보관 기간 -----------------------------------------------------
echo ""
echo "[3] Loki"

# ⚠️ 설정 파일 검사 '전' 에 파드가 실제로 도는지 본다.
#    ConfigMap 만 보면 Loki 가 죽어 있어도 전부 ✓ 가 나온다.
LOKI_READY=$(kubectl get statefulset loki -n ${NAMESPACE} \
    -o jsonpath='{.status.readyReplicas}' 2>/dev/null || echo 0)
if [ "${LOKI_READY:-0}" -ge 1 ]; then
    ok "파드 기동 (readyReplicas=${LOKI_READY})"
else
    bad "Loki 파드가 Ready 가 아니다 - 설정이 맞아도 로그가 저장되지 않는다"
    info "kubectl get pods -n ${NAMESPACE} -l app.kubernetes.io/name=loki"
    info "kubectl logs -n ${NAMESPACE} loki-0 -c loki --tail=50"
fi

LOKI_CFG=$(kubectl get cm -n ${NAMESPACE} loki -o jsonpath='{.data.config\.yaml}' 2>/dev/null || true)
if [ -z "${LOKI_CFG}" ]; then
    bad "Loki ConfigMap 을 읽지 못했다"
else
    if echo "${LOKI_CFG}" | grep -q "retention_period: 720h"; then
        ok "retention_period = 720h (30일)"
    else
        bad "retention_period 가 720h 가 아니다"
        info "$(echo "${LOKI_CFG}" | grep retention_period || echo '  (항목 자체가 없음)')"
    fi

    if echo "${LOKI_CFG}" | grep -q "retention_enabled: true"; then
        ok "compactor.retention_enabled = true"
    else
        bad "retention_enabled 가 없다 - 보관 기간을 설정해도 삭제가 아예 안 된다"
    fi

    # structuredConfig 는 차트 템플릿 위에 덮어쓰는 경로다. 안 먹으면 조용하다.
    if echo "${LOKI_CFG}" | grep -q "log_queries_longer_than"; then
        ok "쿼리 로그 억제 반영됨 (structuredConfig)"
    else
        bad "log_queries_longer_than 이 없다 - structuredConfig 가 안 먹었다"
        info "모든 쿼리가 로그로 남아 용량을 먹고, 검색어가 자기 자신을 찾게 된다"
    fi
fi

# --- [4] Fluent Bit 라벨 보호 ------------------------------------------------
#
# Rename 은 대상 키가 있으면 건너뛴다. 앱이 로그에 namespace 필드를 쓰면
# 그 값이 라벨이 되어 다른 네임스페이스로 저장된다.
echo ""
echo "[4] Fluent Bit"
FB_CM=$(kubectl get cm -n ${NAMESPACE} -o yaml 2>/dev/null || true)

# ⚠️ 그냥 grep -c "Hard_rename" 하면 안 된다. 설정 안의 '주석' 에도 그 단어가
#    있어서, 실제 필터가 하나도 없어도 주석만으로 통과한다.
#    줄 머리에 오는 것만 센다(주석은 # 로 시작하므로 걸리지 않는다).
HR=$(echo "${FB_CM}" | grep -cE "^[[:space:]]*Hard_rename[[:space:]]+[^[:space:]]+[[:space:]]+[^[:space:]]+" || true)
if [ "${HR}" -eq 6 ]; then
    ok "라벨 변환이 Hard_rename (${HR}개)"
else
    bad "Hard_rename 필터가 ${HR}개다 (기대: 6개)"
    info "Rename 은 대상 키가 이미 있으면 건너뛴다. 앱 로그가 namespace 같은"
    info "필드를 쓰면 그 값이 라벨이 되어 다른 네임스페이스로 저장된다."
    info "오류도 안 나고 수집도 되며 라벨만 틀린다."
fi

# 피신 필터도 함께 본다. Hard_rename 만 있으면 라벨은 지켜지지만
# 앱이 쓴 값이 소리 없이 사라진다.
ESC=$(echo "${FB_CM}" | grep -cE "^[[:space:]]*Rename[[:space:]]+[a-z]+[[:space:]]+log_" || true)
if [ "${ESC}" -eq 6 ]; then
    ok "앱 필드 충돌 회피 (log_ 로 피신, ${ESC}개)"
else
    bad "앱 필드 피신 필터가 ${ESC}개다 (기대: 6개)"
fi

FB_READY=$(kubectl get daemonset fluent-bit -n ${NAMESPACE} \
    -o jsonpath='{.status.numberReady}' 2>/dev/null || echo 0)
NODES=$(kubectl get nodes --no-headers 2>/dev/null | wc -l)
if [ "${FB_READY}" = "${NODES}" ]; then
    ok "전 노드에 떠 있음 (${FB_READY}/${NODES})"
else
    bad "${FB_READY}/${NODES} 노드에만 떠 있다 - 나머지 노드 로그가 수집되지 않는다"
fi

# --- [5] 라벨 정합성 --------------------------------------------------------
#
# 설정이 맞아도 결과가 틀릴 수 있다. 실제로 들어온 것을 본다.
echo ""
echo "[5] 수집 범위 (클러스터 ↔ Loki 대조)"
if [ -x "${SCRIPT_DIR}/../../monitoring/01-verify-collection.sh" ] \
   || [ -f "${SCRIPT_DIR}/../../monitoring/01-verify-collection.sh" ]; then
    echo "    bash ../../monitoring/01-verify-collection.sh 로 별도 확인하십시오."
    info "조회 창이 24시간이라, 방금 고친 것은 즉시 반영되지 않을 수 있습니다."
else
    bad "01-verify-collection.sh 를 찾을 수 없다"
fi

# ==========================================================================
banner "결과"
echo "  통과 ${PASS} / 실패 ${FAIL}"
echo ""
if [ "${FAIL}" -gt 0 ]; then
    echo "  ✗ 배포는 됐지만 반영되지 않은 항목이 있습니다."
    echo "    이 스택에서 가장 흔한 실패 방식입니다 — 파드는 Running 인데 설정이 안 먹은 상태."
    echo "    위 ✗ 항목을 먼저 해결하십시오."
    exit 1
fi
echo "  ✓ 전부 반영되었습니다."
echo ""
echo "  다음:"
echo "    - 수집 범위:  bash ../../monitoring/01-verify-collection.sh"
echo "    - 대시보드:   http://grafana.gcgenome.com/d/ailis-overview"
echo "    - 실사용량:   runbook.md 5번 (노드에서 du)"
