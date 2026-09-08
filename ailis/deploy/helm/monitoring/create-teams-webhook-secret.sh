#!/bin/bash
#
# Alertmanager가 쓸 Teams 웹훅 URL Secret 생성
#
# 기존 secret/create-sap-pwd-secret.sh 와 같은 방식이다.
# URL을 입력받아 Secret으로만 만들고 git에는 남기지 않는다.
#
# ⚠️ configmap/*.yaml 에 DB·JWT 비밀번호가 평문으로 들어 있는 것은 알려진 문제이며
#    따라야 할 선례가 아니다. 웹훅 URL은 절대 git에 커밋하지 말 것.
#
# 실행 시점: helm 설치 '전'. Alertmanager 파드가 이 Secret을 마운트하므로
#            없으면 파드가 뜨지 못한다.
#
# 실행 후 Alertmanager 파드에서의 경로:
#   /etc/alertmanager/secrets/alertmanager-teams-webhook/webhook-url

set -e

NAMESPACE="monitoring"
SECRET_NAME="alertmanager-teams-webhook"

echo "=========================================="
echo "Alertmanager Teams 웹훅 Secret 생성"
echo "=========================================="
echo ""
echo "웹훅 URL 3개를 입력받는다."
echo "  운영용 - prod 네임스페이스, 노드·클러스터 알림이 여기로 간다"
echo "  개발용 - *-dev 네임스페이스 알림이 여기로 간다"
echo "  LIMS용 - 외부 서버(aries/taurus/gemini/pisces/lims) 알림이 여기로 간다"
echo ""
echo "(입력 내용은 화면에 표시되지 않습니다)"
echo ""

read -sp "운영 Webhook URL: " TEAMS_WEBHOOK_URL
echo

if [ -z "${TEAMS_WEBHOOK_URL}" ]; then
    echo "오류: 운영 URL이 비어 있습니다. 중단합니다."
    exit 1
fi

echo ""
echo "개발용 URL이 아직 없으면 그냥 Enter 를 누르세요."
echo "운영 URL 로 대체되며, dev 알림도 같은 채널로 갑니다(분리만 안 될 뿐 동작합니다)."
read -sp "개발 Webhook URL (선택): " TEAMS_WEBHOOK_URL_DEV
echo

# 비어 있으면 운영 URL 로 폴백한다.
# 설정 파일은 항상 두 경로를 참조하므로, 파일이 없으면 Alertmanager 가 기동에
# 실패한다. 채널 분리보다 알림이 나가는 것이 우선이라 폴백을 둔다.
if [ -z "${TEAMS_WEBHOOK_URL_DEV}" ]; then
    TEAMS_WEBHOOK_URL_DEV="${TEAMS_WEBHOOK_URL}"
    echo "  → 개발용을 운영 URL 로 대체합니다. (dev/prod 같은 채널)"
fi

echo ""
echo "LIMS용 URL이 아직 없으면 그냥 Enter 를 누르세요. (운영 URL 로 대체)"
read -sp "LIMS Webhook URL (선택): " TEAMS_WEBHOOK_URL_LIMS
echo

if [ -z "${TEAMS_WEBHOOK_URL_LIMS}" ]; then
    TEAMS_WEBHOOK_URL_LIMS="${TEAMS_WEBHOOK_URL}"
    echo "  → LIMS용을 운영 URL 로 대체합니다. (LIMS/운영 같은 채널)"
fi

# 네임스페이스가 없으면 만든다. 이미 있으면 그대로 둔다.
kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -

# 재실행 시 갱신되도록 지운 뒤 만든다.
kubectl -n ${NAMESPACE} delete secret ${SECRET_NAME} --ignore-not-found

kubectl create secret generic ${SECRET_NAME} \
    --from-literal=webhook-url="${TEAMS_WEBHOOK_URL}" \
    --from-literal=webhook-url-dev="${TEAMS_WEBHOOK_URL_DEV}" \
    --from-literal=webhook-url-lims="${TEAMS_WEBHOOK_URL_LIMS}" \
    --namespace=${NAMESPACE}

echo ""
echo "=========================================="
echo "완료: ${NAMESPACE}/${SECRET_NAME}"
echo "=========================================="
echo ""
if [ "${TEAMS_WEBHOOK_URL}" = "${TEAMS_WEBHOOK_URL_DEV}" ]; then
    echo "※ 운영/개발이 같은 URL 입니다. 채널 분리는 아직 되지 않습니다."
    echo "  개발용 Power Automate 흐름을 만든 뒤 이 스크립트를 다시 실행하세요."
fi
echo ""
echo "※ 이미 Alertmanager가 떠 있는 상태에서 URL을 바꿨다면,"
echo "  마운트된 파일이 갱신될 때까지 최대 1분가량 걸립니다."
echo "  즉시 반영하려면 파드를 재시작하세요:"
echo "    kubectl -n ${NAMESPACE} rollout restart statefulset -l app.kubernetes.io/name=alertmanager"
