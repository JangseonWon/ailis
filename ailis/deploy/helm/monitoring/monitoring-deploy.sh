#!/bin/bash
#
# AILIS 관측 스택 배포 (kube-prometheus-stack)
#
# 구성: Prometheus / Alertmanager / Grafana / kube-state-metrics / node-exporter
# 대상: k3s v1.34.3+k3s3, 네임스페이스 monitoring
#
# 실행 위치: 배포서버 k8s-manager (172.19.207.198), 계정 k8s
#            ~/workspace/ailis-deploy/helm/monitoring 에서 실행할 것
#            (values 파일을 상대 경로로 참조한다)
#
# ⚠️ 이 레포는 GitOps가 아니다. git에 올려도 클러스터에 자동 반영되지 않으므로
#    배포서버에서 `git pull` 을 먼저 해야 최신 values를 읽는다.
#
# install / upgrade 겸용이다. 이미 설치되어 있으면 upgrade로 동작한다.

set -e

NAMESPACE="monitoring"
RELEASE_NAME="kube-prometheus-stack"
VALUES_FILE="kube-prometheus-stack-values.yaml"

# --- 버전 고정 --------------------------------------------------------------
#
# ⚠️ 이전에는 --version 이 없었다. 그 결과 누군가 이 스크립트를 재실행했을 때
#    88.1.5 -> 88.2.0 으로 아무도 모르게 올라갔다. 이번엔 마이너라 무해했지만
#    메이저였으면 알림 라우팅이나 CRD 가 통째로 깨질 수 있었다.
#
#    "설치 시점의 최신"은 재현 가능한 상태가 아니다. 같은 스크립트가 실행 시점에
#    따라 다른 결과를 내면 장애 시 "무엇이 바뀌었는가"를 추적할 수 없다.
#
# 아래 값은 현재 클러스터에 떠 있는 버전이다. 올리는 것은 별도 판단으로 한다.
# 선택 근거는 monitoring/version-decisions.md 참고.
CHART_VERSION="88.2.0"            # 앱 v0.93.0 (Prometheus Operator)

# 관측 스택을 올릴 노드의 라벨. values.yaml의 nodeSelector와 일치해야 한다.
# 대상 노드: k3s-monitoring (dedicated=monitoring:NoSchedule 테인트도 걸려 있음)
NODE_LABEL_KEY="node-role"
NODE_LABEL_VALUE="monitoring"

echo "=========================================="
echo "AILIS 관측 스택 배포"
echo "Namespace: ${NAMESPACE}"
echo "Release:   ${RELEASE_NAME}"
echo "=========================================="
echo ""

# ------------------------------------------------------------------
# [1/7] 사전 점검
#
# 아래 셋 중 하나라도 없으면 파드가 뜨지 못하거나 영원히 Pending에 걸린다.
# 설치를 시작한 뒤 발견하면 되돌리기가 번거로우므로 먼저 확인한다.
# ------------------------------------------------------------------
echo "[1/7] 사전 점검..."

# (a) values 파일이 실행 디렉터리에 있는가
if [ ! -f "${VALUES_FILE}" ]; then
    echo "  ✗ ${VALUES_FILE} 을 찾을 수 없습니다."
    echo "    helm/monitoring 디렉터리에서 실행하세요."
    exit 1
fi
echo "  ✓ values 파일 확인"

# (b) nodeSelector 대상 노드가 존재하는가
#     이 라벨이 붙은 노드가 없으면 Prometheus/Grafana/Alertmanager가
#     스케줄될 곳이 없어 Pending 상태로 멈춘다. 오류로 끝나지도 않아
#     원인을 찾기 어렵다.
TARGET_NODES=$(kubectl get nodes -l ${NODE_LABEL_KEY}=${NODE_LABEL_VALUE} --no-headers 2>/dev/null | wc -l)
if [ "${TARGET_NODES}" -eq 0 ]; then
    echo "  ✗ ${NODE_LABEL_KEY}=${NODE_LABEL_VALUE} 라벨이 붙은 노드가 없습니다."
    echo ""
    echo "    관측 스택을 올릴 노드에 라벨을 붙이세요:"
    echo "      kubectl label node <노드명> ${NODE_LABEL_KEY}=${NODE_LABEL_VALUE}"
    echo ""
    echo "    ※ role=primary/secondary 라벨은 붙이지 마세요."
    echo "      붙이면 애플리케이션 파드가 이 노드로 스케줄됩니다."
    exit 1
fi
echo "  ✓ 대상 노드 ${TARGET_NODES}개 확인"
kubectl get nodes -l ${NODE_LABEL_KEY}=${NODE_LABEL_VALUE} --no-headers | awk '{print "      - " $1}'

# (c) Secret 2개가 준비되었는가
for SECRET in grafana-admin alertmanager-teams-webhook; do
    if ! kubectl get secret ${SECRET} -n ${NAMESPACE} &>/dev/null; then
        echo "  ✗ Secret '${SECRET}' 이 없습니다."
        echo ""
        echo "    먼저 아래를 실행하세요:"
        echo "      bash create-grafana-admin-secret.sh"
        echo "      bash create-teams-webhook-secret.sh"
        exit 1
    fi
done
echo "  ✓ Secret 2개 확인"

# (d) 웹훅 Secret 안에 키가 둘 다 있는가
#
#     dev/prod 채널 분리를 넣으면서 webhook-url-dev 키가 추가로 필요해졌다.
#     Secret 자체는 예전에 만들어져 있으므로 (c) 는 통과하는데, 키가 없으면
#     Alertmanager 가 참조 경로에서 파일을 찾지 못해 기동에 실패한다.
#     설치가 끝난 뒤 CrashLoopBackOff 로 발견하게 되므로 여기서 먼저 막는다.
for KEY in webhook-url webhook-url-dev; do
    if ! kubectl get secret alertmanager-teams-webhook -n ${NAMESPACE} \
         -o jsonpath="{.data.${KEY}}" 2>/dev/null | grep -q .; then
        echo "  ✗ Secret 'alertmanager-teams-webhook' 에 '${KEY}' 키가 없습니다."
        echo ""
        echo "    dev/prod 채널 분리가 추가되면서 키가 2개 필요해졌습니다."
        echo "    아래를 다시 실행하세요 (운영 URL 도 다시 입력해야 합니다):"
        echo "      bash create-teams-webhook-secret.sh"
        echo ""
        echo "    기존 운영 URL 을 잃어버렸다면 여기서 꺼낼 수 있습니다:"
        echo "      kubectl get secret alertmanager-teams-webhook -n ${NAMESPACE} \\"
        echo "        -o jsonpath='{.data.webhook-url}' | base64 -d"
        exit 1
    fi
done
echo "  ✓ 웹훅 키 2개 확인 (운영/개발)"

# ------------------------------------------------------------------
# [2/7] Helm repo
# ------------------------------------------------------------------
echo ""
echo "[2/7] Helm repo 추가..."
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts 2>/dev/null || true
helm repo update prometheus-community

# ------------------------------------------------------------------
# [3/7] Alertmanager 버전 확인
#
# values.yaml 이 msteamsv2_configs 를 쓴다. Power Automate Workflows 웹훅용
# 설정이며 Alertmanager 0.28 이상에서만 지원된다. 버전이 낮으면 설정 파싱에
# 실패해 Alertmanager 가 CrashLoopBackOff 로 뜬다.
#
# 설치한 뒤 파드 로그를 보고 알아채는 것보다, 렌더링 단계에서 미리 보는 편이 낫다.
# 판단은 사람이 한다. 버전 문자열 형식이 바뀌어도 스크립트가 오판하지 않도록
# 여기서는 값을 보여주기만 하고 중단하지 않는다.
# ------------------------------------------------------------------
echo ""
echo "[3/7] Alertmanager 버전 확인..."
AM_IMAGE=$(helm template ${RELEASE_NAME} prometheus-community/kube-prometheus-stack \
    --version ${CHART_VERSION} \
    -f ${VALUES_FILE} -n ${NAMESPACE} 2>/dev/null \
    | grep -oE 'quay\.io/prometheus/alertmanager:[^"[:space:]]+' | head -1)

if [ -n "${AM_IMAGE}" ]; then
    echo "  차트가 사용할 이미지: ${AM_IMAGE}"
    echo "  ※ msteamsv2_configs 는 0.28 이상 필요. 낮으면 Alertmanager 가 기동 실패한다."
    echo "    그 경우 values.yaml 의 msteamsv2_configs 를 주석 처리하고 차트 버전 상향을 검토할 것."
else
    echo "  (이미지 태그를 확인하지 못했다. 설치 후 아래로 직접 확인할 것)"
    echo "    kubectl get pods -n ${NAMESPACE} -l app.kubernetes.io/name=alertmanager \\"
    echo "      -o jsonpath='{.items[0].spec.containers[0].image}'"
fi

# ------------------------------------------------------------------
# [4/7] 네임스페이스
# ------------------------------------------------------------------
echo ""
echo "[4/7] Namespace 생성..."
kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -

# ------------------------------------------------------------------
# [5/7] 배포
#
# --wait 를 쓰지 않는다. Prometheus는 초기 기동에 시간이 걸리고,
# 실패해도 원인은 파드 상태를 봐야 알 수 있어 대기가 도움이 되지 않는다.
# ------------------------------------------------------------------
echo ""
echo "[5/7] kube-prometheus-stack 배포..."
helm upgrade ${RELEASE_NAME} prometheus-community/kube-prometheus-stack \
    --install \
    --version ${CHART_VERSION} \
    --namespace ${NAMESPACE} \
    -f ${VALUES_FILE}

# ------------------------------------------------------------------
# [6/7] 부가 매니페스트
#
# helm 차트가 관리하지 않는 것들이다.
#  - ServiceMonitor:  애플리케이션 스크랩 대상
#  - PrometheusRule:  이 환경 전용 알림 규칙 (차트 기본 134개와 별개)
#  - Ingress:         기존 팀 관행에 맞춰 차트 밖에서 관리
# ------------------------------------------------------------------
echo ""
echo "[6/7] ServiceMonitor / PrometheusRule / Ingress 적용..."
kubectl apply -f servicemonitor-ailis.yaml
kubectl apply -f prometheusrule-ailis.yaml
kubectl apply -f grafana-ingress.yaml

# ------------------------------------------------------------------
# [7/7] 확인
# ------------------------------------------------------------------
echo ""
echo "[7/7] 상태 확인..."
echo ""
echo "파드:"
kubectl get pods -n ${NAMESPACE}
echo ""
echo "PVC:"
kubectl get pvc -n ${NAMESPACE}
echo ""
echo "서비스:"
kubectl get svc -n ${NAMESPACE}

echo ""
echo "=========================================="
echo "배포 완료"
echo "=========================================="
echo ""
echo "확인할 것:"
echo ""
echo "  1) 모든 파드가 Running 인지"
echo "     kubectl get pods -n ${NAMESPACE} -w"
echo ""
echo "  2) Grafana 접속"
echo "     http://grafana.gcgenome.com"
echo "     ※ DNS A레코드(-> 172.19.208.113)가 등록되어 있어야 합니다."
echo "     ※ 인그레스가 안 되면 우회: kubectl port-forward -n ${NAMESPACE} svc/${RELEASE_NAME}-grafana 3000:80"
echo ""
echo "  3) 스크랩 대상 상태 (트랙 A 작업 전이면 ailis 대상은 0개가 정상)"
echo "     kubectl port-forward -n ${NAMESPACE} svc/${RELEASE_NAME}-prometheus 9090:9090"
echo "     -> http://localhost:9090/targets"
echo ""
echo "  4) 인그레스가 참조하는 서비스 이름이 실제와 맞는지"
echo "     kubectl get svc -n ${NAMESPACE} | grep grafana"
echo "     다르면 grafana-ingress.yaml 을 수정 후 재적용하세요."
