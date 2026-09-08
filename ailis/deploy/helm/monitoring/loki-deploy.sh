#!/bin/bash
#
# AILIS 로그 수집 스택 배포 (Loki + Fluent Bit)
#
# 구성: Loki(저장·검색) + Fluent Bit(수집·전송) + Grafana 데이터소스
# 대상: k3s v1.34.3+k3s3, 네임스페이스 monitoring
#
# 실행 위치: 배포서버 k8s-manager (172.19.207.198), 계정 k8s
#            ~/workspace/ailis-deploy/helm/monitoring 에서 실행할 것
#            (values 파일을 상대 경로로 참조한다)
#
# ⚠️ 이 레포는 GitOps 가 아니다. 배포서버에서 `git pull` 을 먼저 해야
#    최신 values 를 읽는다.
#
# ⚠️ 앱을 건드리지 않는다. Fluent Bit 은 이미 쌓이고 있는 로그 파일을 읽을 뿐이라
#    앱 재배포도 설정 변경도 필요 없다.
#
# install / upgrade 겸용이다.

set -e

NAMESPACE="monitoring"

# --- 버전 고정 --------------------------------------------------------------
#
# ⚠️ --version 없이 설치하면 실행 시점의 최신 차트가 깔린다.
#    실제로 kube-prometheus-stack 이 88.1.5 -> 88.2.0 으로 아무도 모르게
#    올라간 일이 있었다. 같은 스크립트가 실행 시점에 따라 다른 결과를 내면
#    장애 시 "무엇이 바뀌었는가"를 추적할 수 없다.
#
# 선택 근거는 monitoring/version-decisions.md 참고.
LOKI_CHART_VERSION="7.3.0"        # 앱 3.6.12
FB_CHART_VERSION="0.57.9"         # 앱 5.0.9

LOKI_RELEASE="loki"
FB_RELEASE="fluent-bit"

# 관측 노드 라벨. loki-values.yaml 의 nodeSelector 와 일치해야 한다.
NODE_LABEL_KEY="node-role"
NODE_LABEL_VALUE="monitoring"

# Grafana 데이터소스가 가리키는 호스트. 배포 후 실제 서비스와 대조한다.
DATASOURCE_HOST="loki.${NAMESPACE}.svc.cluster.local"

echo "=========================================="
echo "AILIS 로그 수집 스택 배포"
echo "Namespace  : ${NAMESPACE}"
echo "Loki       : chart ${LOKI_CHART_VERSION}"
echo "Fluent Bit : chart ${FB_CHART_VERSION}"
echo "=========================================="
echo ""

# ------------------------------------------------------------------
# [1/6] 사전 점검
#
# 아래를 먼저 확인한다. 설치를 시작한 뒤 발견하면 되돌리기가 번거롭다.
# ------------------------------------------------------------------
echo "[1/6] 사전 점검..."

for f in loki-values.yaml fluent-bit-values.yaml grafana-datasource-loki.yaml; do
    if [ ! -f "$f" ]; then
        echo "  ✗ ${f} 을 찾을 수 없습니다."
        echo "    helm/monitoring 디렉터리에서 실행하세요."
        exit 1
    fi
done
echo "  ✓ values 파일 3개 확인"

# 관측 스택이 먼저 있어야 한다. Grafana 사이드카가 데이터소스를 읽어가고,
# ServiceMonitor CR 도 Prometheus Operator 가 있어야 의미가 있다.
if ! kubectl get deployment -n ${NAMESPACE} -l app.kubernetes.io/name=grafana &>/dev/null; then
    echo "  ✗ ${NAMESPACE} 에 Grafana 가 없습니다."
    echo "    먼저 bash monitoring-deploy.sh 로 관측 스택을 올리세요."
    exit 1
fi
echo "  ✓ 관측 스택 확인"

# nodeSelector 대상 노드. 없으면 Loki 가 오류 없이 Pending 에 머문다.
TARGET_NODES=$(kubectl get nodes -l ${NODE_LABEL_KEY}=${NODE_LABEL_VALUE} --no-headers 2>/dev/null | wc -l)
if [ "${TARGET_NODES}" -eq 0 ]; then
    echo "  ✗ ${NODE_LABEL_KEY}=${NODE_LABEL_VALUE} 라벨이 붙은 노드가 없습니다."
    echo "      kubectl label node <노드명> ${NODE_LABEL_KEY}=${NODE_LABEL_VALUE}"
    exit 1
fi
echo "  ✓ 대상 노드 ${TARGET_NODES}개 확인"

# 노드 디스크 여유. Loki PVC 30Gi + Prometheus 가 같은 디스크를 쓴다.
NODE=$(kubectl get nodes -l ${NODE_LABEL_KEY}=${NODE_LABEL_VALUE} -o jsonpath='{.items[0].metadata.name}')
AVAIL=$(kubectl get --raw "/api/v1/nodes/${NODE}/proxy/stats/summary" 2>/dev/null \
        | grep -o '"availableBytes":[0-9]*' | head -1 | cut -d: -f2)
if [ -n "${AVAIL}" ]; then
    AVAIL_GI=$((AVAIL / 1073741824))
    echo "  ✓ ${NODE} 디스크 여유 ${AVAIL_GI}Gi"
    if [ "${AVAIL_GI}" -lt 50 ]; then
        echo "    ⚠️ 50Gi 미만입니다. Loki PVC 30Gi + Prometheus 와 함께 쓰기에 빠듯합니다."
        echo "       계속하려면 Ctrl+C 로 중단하고 loki-values.yaml 의 size 를 조정하세요."
        sleep 5
    fi
fi

# ------------------------------------------------------------------
# [2/6] Helm repo
# ------------------------------------------------------------------
echo ""
echo "[2/6] Helm repo 추가..."
helm repo add grafana https://grafana.github.io/helm-charts 2>/dev/null || true
helm repo add fluent  https://fluent.github.io/helm-charts  2>/dev/null || true
helm repo update grafana fluent

# ------------------------------------------------------------------
# [3/6] Loki
#
# ⚠️ grafana/loki 다. grafana/loki-stack 이 아니다.
#    loki-stack 은 Promtail(지원 종료)이 묶여 있고 차트 자체도 deprecated 다.
# ------------------------------------------------------------------
echo ""
echo "[3/6] Loki 배포 (chart ${LOKI_CHART_VERSION})..."
helm upgrade ${LOKI_RELEASE} grafana/loki \
    --install \
    --version ${LOKI_CHART_VERSION} \
    --namespace ${NAMESPACE} \
    -f loki-values.yaml

# ------------------------------------------------------------------
# [4/6] Fluent Bit
# ------------------------------------------------------------------
echo ""
echo "[4/6] Fluent Bit 배포 (chart ${FB_CHART_VERSION})..."
helm upgrade ${FB_RELEASE} fluent/fluent-bit \
    --install \
    --version ${FB_CHART_VERSION} \
    --namespace ${NAMESPACE} \
    -f fluent-bit-values.yaml

# ------------------------------------------------------------------
# [5/6] Grafana 데이터소스
# ------------------------------------------------------------------
echo ""
echo "[5/6] Grafana 데이터소스 적용..."
kubectl apply -f grafana-datasource-loki.yaml

# ------------------------------------------------------------------
# [6/6] 확인
# ------------------------------------------------------------------
echo ""
echo "[6/6] 상태 확인..."
echo ""
echo "파드:"
kubectl get pods -n ${NAMESPACE} -l 'app.kubernetes.io/name in (loki,fluent-bit)' -o wide
echo ""
echo "PVC:"
kubectl get pvc -n ${NAMESPACE} -l app.kubernetes.io/name=loki

# 데이터소스가 가리키는 호스트가 실제 서비스와 맞는지 대조한다.
#
# helm 릴리스 이름을 바꾸면 서비스 이름이 바뀌는데, 데이터소스는 문자열이라
# 자동으로 따라가지 않는다. 어긋나도 Grafana 화면은 정상이고 로그 조회만
# 조용히 실패하므로 발견이 늦다.
echo ""
echo "데이터소스 연결 대조:"
EXPECT_SVC="${DATASOURCE_HOST%%.*}"
if kubectl get svc "${EXPECT_SVC}" -n ${NAMESPACE} &>/dev/null; then
    echo "  ✓ 서비스 '${EXPECT_SVC}' 존재. 데이터소스 URL 과 일치합니다."
else
    echo "  ✗ 서비스 '${EXPECT_SVC}' 가 없습니다."
    echo "    실제 서비스 목록:"
    kubectl get svc -n ${NAMESPACE} -l app.kubernetes.io/name=loki --no-headers | awk '{print "      " $1}'
    echo "    grafana-datasource-loki.yaml 의 url 을 실제 이름으로 고치고 다시 apply 하세요."
fi

echo ""
echo "=========================================="
echo "배포 완료"
echo "=========================================="
echo ""
echo "확인할 것:"
echo ""
echo "  1) 모든 파드가 Running 인지"
echo "     kubectl get pods -n ${NAMESPACE} -w"
echo "     ※ Fluent Bit 은 노드 수만큼(5개) 떠야 합니다."
echo ""
echo "  2) Fluent Bit 이 로그를 보내고 있는지"
echo "     kubectl logs -n ${NAMESPACE} -l app.kubernetes.io/name=fluent-bit --tail=20"
echo "     ※ 'error' 나 'retry' 가 반복되면 Loki 연결 문제입니다."
echo ""
echo "  3) Grafana 에서 조회"
echo "     Explore -> 데이터소스 Loki -> 아래 쿼리"
echo "       {namespace=\"ailis-prod\"}"
echo "       {namespace=\"ailis-prod\", app=\"actionlog-app\"} |= \"ERROR\""
echo ""
echo "  4) 라벨 이름이 정확한지 ★ 여기서 한 번 틀린 적이 있습니다"
echo "     kubectl port-forward -n ${NAMESPACE} svc/loki 3100:3100 >/dev/null 2>&1 &"
echo "     sleep 4; curl -s 'http://localhost:3100/loki/api/v1/labels' | jq -r '.data[]'; kill %1"
echo ""
echo "     기대: job namespace pod container node app deploy  (이 7개)"
echo ""
echo "     ※ k8s_namespace_name 처럼 접두사가 붙어 나오면 modify 필터가"
echo "        동작하지 않은 것입니다. label_keys 는 '레코드 키 이름'을 그대로"
echo "        라벨 이름으로 쓰므로, 이름이 어긋나면 Prometheus 지표와 짝이 안 맞아"
echo "        지표에서 로그로 넘어가는 동선이 끊깁니다."
echo "     ※ service_name 이 보이면 Loki 자동 추정이 켜진 것입니다."
echo "        loki-values.yaml 의 discover_service_name 을 확인하세요."
echo ""
echo "  4-b) 라벨이 '앱이 쓴 값'에 밀리지 않았는지 ★ 2026-08-13 실제 사고"
echo "     bash ../../monitoring/01-verify-collection.sh"
echo ""
echo "     '수집 대상인데 없음' 이 0건이어야 합니다."
echo ""
echo "     ※ 무슨 사고였나: Merge_Log 는 앱 JSON 의 키를 레코드 루트로 올립니다."
echo "        앱이 namespace 같은 필드를 쓰면 이름이 겹치고, modify 의 Rename 은"
echo "        대상 키가 있으면 건너뛰므로 앱이 쓴 값이 라벨이 됩니다."
echo "        ot-operators 의 파드가 namespace=redis-dev 로 들어가 있었습니다."
echo "        오류도 안 나고 수집도 되며 라벨만 틀립니다."
echo ""
echo "     ⚠️ 본문에서 k8s_namespace_name 을 '검색' 하는 방법은 쓰지 마세요."
echo "        Grafana 에 그 문자열을 입력하는 순간 ingress 액세스 로그(URL 쿼리스트링)와"
echo "        Loki 쿼리 로그에 남고, 그게 다음 검색의 결과가 됩니다."
echo "        검색어가 자기 자신을 찾습니다. 실제로 그렇게 오판했습니다(2026-08-13)."
echo ""
echo "  5) 제외가 동작하는지 (아무것도 안 나와야 정상)"
echo "       {namespace=\"jenkins\"}"
echo "       {namespace=~\"cattle-.*\"}"
echo ""
echo "  6) structuredConfig 가 실제로 반영됐는지"
echo "     차트가 frontend 블록을 자체 템플릿으로 렌더링하므로, values 에 넣어도"
echo "     무시될 수 있습니다. '설정은 했는데 아무 일도 안 일어나는' 유형입니다."
echo ""
echo "     kubectl get cm -n ${NAMESPACE} loki -o jsonpath='{.data.config\\.yaml}' \\"
echo "       | grep -A3 '^frontend:'"
echo ""
echo "     기대: log_queries_longer_than: 5s 가 보일 것"
echo ""
echo "  7) 실제 디스크 사용량 (보관 기간 판단의 근거)"
echo "     kubectl exec -n ${NAMESPACE} loki-0 -- df -h /var/loki"
echo ""
echo "     ※ 지표(loki_distributor_bytes_received_total)는 '압축 전 유입량' 입니다."
echo "        디스크에는 snappy 로 압축돼 저장되므로 실제 사용량은 그보다 작습니다."
echo "        보관 기간은 이 df 값으로 판단해야 합니다."
