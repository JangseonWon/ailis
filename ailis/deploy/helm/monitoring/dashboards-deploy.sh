#!/bin/bash
#
# Grafana 대시보드를 ConfigMap 으로 배포
#
# 실행 위치: 배포서버 ~/workspace/ailis-deploy/helm/monitoring
#
# ── 왜 ConfigMap 인가 ─────────────────────────────────────────────────────
#
# Grafana UI 에서 직접 만들면 Grafana 의 PVC 안에만 남는다.
# PVC 가 날아가거나 재설치하면 대시보드도 같이 사라진다.
#
# kube-prometheus-stack 의 Grafana 는 사이드카를 함께 띄우는데,
# grafana_dashboard=1 라벨이 붙은 ConfigMap 을 감시해 자동으로 읽어간다.
# 즉 git 에 JSON 을 두고 ConfigMap 으로 넣으면
#   - 재설치해도 살아남는다
#   - 변경 이력이 git 에 남는다
#   - 리뷰를 거칠 수 있다
#
# 파드 재시작도 필요 없다. 사이드카가 감지해서 반영한다.
#
# ── 주의 ──────────────────────────────────────────────────────────────────
#
# ⚠️ ConfigMap 한 개의 크기 상한은 약 1MB 다. 대시보드 JSON 이 커지면
#    나눠 담아야 한다. 지금은 파일당 하나씩 만들어 그 상황을 피한다.
#
# ⚠️ 대시보드가 Loki 패널을 포함하면 Loki 데이터소스가 먼저 있어야 한다.
#    없으면 패널만 비어 보이고 오류는 안 난다 - 조용히 반쪽이 되는 유형이다.

set -e

NAMESPACE="monitoring"
DASHBOARD_DIR="dashboards"

echo "=========================================="
echo "Grafana 대시보드 배포"
echo "=========================================="
echo ""

# ------------------------------------------------------------------
# 사전 점검
# ------------------------------------------------------------------
if [ ! -d "${DASHBOARD_DIR}" ]; then
    echo "✗ ${DASHBOARD_DIR}/ 디렉터리가 없습니다."
    echo "  helm/monitoring 디렉터리에서 실행하세요."
    exit 1
fi

COUNT=$(find "${DASHBOARD_DIR}" -name '*.json' | wc -l)
if [ "${COUNT}" -eq 0 ]; then
    echo "✗ ${DASHBOARD_DIR}/ 에 대시보드 JSON 이 없습니다."
    exit 1
fi
echo "대시보드 ${COUNT}개 발견"

# 사이드카가 없으면 ConfigMap 을 만들어도 아무 일도 일어나지 않는다.
# 조용히 실패하는 유형이라 먼저 확인한다.
if ! kubectl get deployment -n ${NAMESPACE} -l app.kubernetes.io/name=grafana \
     -o jsonpath='{.items[0].spec.template.spec.containers[*].name}' 2>/dev/null \
     | grep -q "sc-dashboard"; then
    echo ""
    echo "⚠️ Grafana 파드에 대시보드 사이드카(sc-dashboard)가 안 보입니다."
    echo "   ConfigMap 을 만들어도 반영되지 않을 수 있습니다."
    echo "   확인: kubectl get pods -n ${NAMESPACE} -l app.kubernetes.io/name=grafana \\"
    echo "           -o jsonpath='{.items[0].spec.containers[*].name}'"
    echo ""
    echo "   계속하려면 Enter, 중단하려면 Ctrl+C"
    read -r _
fi

# ------------------------------------------------------------------
# Loki 데이터소스 확인
#
# 대시보드에 Loki 패널이 있는데 데이터소스가 없으면 그 패널만 조용히 빈다.
# ------------------------------------------------------------------
if grep -qi '"type": *"loki"' ${DASHBOARD_DIR}/*.json 2>/dev/null; then
    if ! kubectl get svc loki -n ${NAMESPACE} &>/dev/null; then
        echo ""
        echo "⚠️ 대시보드에 Loki 패널이 있는데 Loki 가 아직 없습니다."
        echo "   대시보드는 올라가지만 로그 패널은 비어 보입니다(오류는 안 납니다)."
        echo "   bash loki-deploy.sh 를 먼저 실행하는 것을 권합니다."
        echo ""
    else
        echo "Loki 확인됨 - 로그 패널 정상 동작 예상"
    fi
fi

# ------------------------------------------------------------------
# 적용
#
# 파일당 ConfigMap 하나로 만든다. 하나에 몰면 1MB 상한에 걸릴 수 있고,
# 대시보드 하나를 고칠 때 전체가 갱신되어 변경 범위가 커진다.
# ------------------------------------------------------------------
echo ""
for f in ${DASHBOARD_DIR}/*.json; do
    name=$(basename "$f" .json)
    cm="grafana-dashboard-${name}"

    size=$(wc -c < "$f")
    if [ "${size}" -gt 900000 ]; then
        echo "  ✗ ${name}: ${size} bytes - ConfigMap 상한(약 1MB)에 근접합니다. 나눠야 합니다."
        continue
    fi

    kubectl create configmap "${cm}" \
        --from-file="${name}.json=${f}" \
        --namespace ${NAMESPACE} \
        --dry-run=client -o yaml \
      | kubectl label --local -f - grafana_dashboard=1 -o yaml \
      | kubectl apply -f -

    echo "  ✓ ${name}  (${size} bytes)"
done

echo ""
echo "=========================================="
echo "완료"
echo "=========================================="
echo ""
echo "확인:"
echo "  kubectl get cm -n ${NAMESPACE} -l grafana_dashboard=1"
echo ""
echo "  Grafana -> Dashboards 에 나타나는지 (사이드카가 읽어가는 데 1분 정도)"
echo "  안 보이면 사이드카 로그:"
echo "    kubectl logs -n ${NAMESPACE} -l app.kubernetes.io/name=grafana -c grafana-sc-dashboard --tail=30"
echo ""
echo "※ UI 에서 대시보드를 고쳐도 저장되지 않습니다. ConfigMap 이 원본입니다."
echo "  고치려면 dashboards/*.json 을 수정하고 이 스크립트를 다시 실행하세요."
