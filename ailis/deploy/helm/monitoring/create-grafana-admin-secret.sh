#!/bin/bash
#
# Grafana 관리자 계정 Secret 생성
#
# 기존 secret/create-sap-pwd-secret.sh 와 같은 방식이다.
# 비밀번호를 입력받아 Secret으로만 만들고 git에는 남기지 않는다.
#
# ⚠️ helm/superset/superset-prod-values.yaml 에는 관리자 비밀번호가 평문으로
#    들어 있다. 알려진 문제이며 따라야 할 선례가 아니다.
#
# 실행 시점: helm 설치 '전'. values.yaml이 이 Secret을 참조하므로
#            없으면 Grafana 파드가 뜨지 못한다.

set -e

NAMESPACE="monitoring"
SECRET_NAME="grafana-admin"
ADMIN_USER="admin"

echo "=========================================="
echo "Grafana 관리자 Secret 생성"
echo "=========================================="
echo ""
echo "계정: ${ADMIN_USER}"
echo "비밀번호를 입력하세요. (화면에 표시되지 않습니다)"
echo ""

read -sp "Password: " GRAFANA_PASSWORD
echo
read -sp "Password (확인): " GRAFANA_PASSWORD_CONFIRM
echo

if [ -z "${GRAFANA_PASSWORD}" ]; then
    echo "오류: 비밀번호가 비어 있습니다. 중단합니다."
    exit 1
fi

if [ "${GRAFANA_PASSWORD}" != "${GRAFANA_PASSWORD_CONFIRM}" ]; then
    echo "오류: 두 입력이 일치하지 않습니다. 중단합니다."
    exit 1
fi

kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -

kubectl -n ${NAMESPACE} delete secret ${SECRET_NAME} --ignore-not-found

kubectl create secret generic ${SECRET_NAME} \
    --from-literal=admin-user="${ADMIN_USER}" \
    --from-literal=admin-password="${GRAFANA_PASSWORD}" \
    --namespace=${NAMESPACE}

echo ""
echo "=========================================="
echo "완료: ${NAMESPACE}/${SECRET_NAME}"
echo "=========================================="
echo ""
echo "※ 이미 Grafana가 떠 있는 상태에서 비밀번호를 바꿨다면,"
echo "  Grafana는 기동 시에만 이 값을 읽으므로 파드를 재시작해야 합니다."
echo "  (단, 최초 기동 이후에는 Grafana 내부 DB의 값이 우선입니다."
echo "   그때는 grafana-cli 로 변경하세요)"
