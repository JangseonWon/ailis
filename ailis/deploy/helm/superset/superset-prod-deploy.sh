#!/bin/bash

# 운영용 Superset 배포 스크립트 (install + upgrade 통합)

set -e

NAMESPACE="superset-prod"

echo "=========================================="
echo "운영용 Superset 배포 시작"
echo "Namespace: ${NAMESPACE}"
echo "=========================================="

# Namespace 생성
kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -

# Helm repo 추가
helm repo add superset https://apache.github.io/superset 2>/dev/null || true
helm repo update

# 배포 (없으면 install, 있으면 upgrade)
helm upgrade superset superset/superset \
  --install \
  -f superset-prod-values.yaml \
  -n ${NAMESPACE}

echo ""
echo "=========================================="
echo "운영용 Superset 배포 완료!"
echo "=========================================="
echo "접속: superset.${NAMESPACE}.svc.cluster.local:8088"
echo "관리자: ailis / [비밀번호]"
