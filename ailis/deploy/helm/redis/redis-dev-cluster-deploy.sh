#!/bin/bash

# 개발용 Redis Cluster 설치 스크립트
# OT-Container-Kit Redis Operator 사용 (Operator는 ot-operators에 이미 설치되어 있어야 함)
#
# 구성: 3 Leader + 3 Follower (총 6개 Pod) - 운영 대비 축소 스펙

set -e

# 설정 변수
NAMESPACE="redis-dev"
RELEASE_NAME="redis-cluster"
REDIS_PASSWORD="comm-on-dev-2024"

echo "=========================================="
echo "개발용 Redis Cluster 설치 시작"
echo "Namespace: ${NAMESPACE}"
echo "=========================================="

# 1. Helm repo 확인
echo "[1/5] Helm repo 확인..."
helm repo add ot-helm https://ot-container-kit.github.io/helm-charts/ 2>/dev/null || true
helm repo update

# 2. Redis Operator 설치 확인
echo "[2/5] Redis Operator 확인..."
if ! kubectl get deployment redis-operator -n ot-operators &>/dev/null; then
    echo "ERROR: Redis Operator가 ot-operators namespace에 설치되어 있지 않습니다."
    echo "먼저 운영용 redis-cluster-deploy.sh를 실행하여 Operator를 설치하세요."
    exit 1
fi
echo "Redis Operator가 이미 설치되어 있습니다."

# 3. Namespace 생성
echo "[3/5] Namespace 생성: ${NAMESPACE}..."
kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -

# 4. Redis 비밀번호 Secret 생성
echo "[4/5] Redis Secret 생성..."
kubectl create secret generic redis-password-secret \
    --from-literal=password=${REDIS_PASSWORD} \
    --namespace ${NAMESPACE} \
    --dry-run=client -o yaml | kubectl apply -f -

# 5. Redis Cluster 배포
echo "[5/5] Redis Cluster 배포..."
helm upgrade ${RELEASE_NAME} ot-helm/redis-cluster \
    --install \
    --namespace ${NAMESPACE} \
    -f redis-dev-cluster-values.yaml

# Redis Cluster가 준비될 때까지 대기
echo "Redis Cluster 준비 대기..."
sleep 30
kubectl wait --for=condition=ready --timeout=300s pod -l app=${RELEASE_NAME}-leader -n ${NAMESPACE} || true
kubectl wait --for=condition=ready --timeout=300s pod -l app=${RELEASE_NAME}-follower -n ${NAMESPACE} || true

# 설치 확인
echo ""
echo "Pod 상태:"
kubectl get pods -n ${NAMESPACE}
echo ""
echo "Service 상태:"
kubectl get svc -n ${NAMESPACE}

echo ""
echo "=========================================="
echo "개발용 Redis Cluster 설치 완료!"
echo "=========================================="
echo ""
echo "접속 정보:"
echo "  - Cluster Service: ${RELEASE_NAME}-leader.${NAMESPACE}.svc.cluster.local:6379"
echo "  - Password: ${REDIS_PASSWORD}"
echo ""
echo "ConfigMap 설정값:"
echo "  redis-cluster-server: ${RELEASE_NAME}-leader.${NAMESPACE}.svc.cluster.local"
echo "  redis-cluster-port: 6379"
echo "  redis-pwd: ${REDIS_PASSWORD}"
