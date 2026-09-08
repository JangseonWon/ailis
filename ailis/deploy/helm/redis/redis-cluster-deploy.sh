#!/bin/bash

# OT-Container-Kit Redis Operator를 사용한 Redis Cluster 설치 스크립트
# 참고: https://ot-container-kit.github.io/redis-operator/guide/redis-cluster-config.html
#
# 구성: 3 Leader + 3 Follower (총 6개 Pod)
# 자동 Failover 및 샤딩 지원

set -e

# 설정 변수
NAMESPACE="redis-ot"
OPERATOR_VERSION="0.23.0"
RELEASE_NAME="redis-cluster"
REDIS_PASSWORD="comm-on-2024"  # 실제 운영시는 별도 관리 권장

echo "=========================================="
echo "Redis Cluster 설치 시작"
echo "Namespace: ${NAMESPACE}"
echo "Operator Version: ${OPERATOR_VERSION}"
echo "=========================================="

# 1. Helm repo 추가
echo "[1/6] Helm repo 추가..."
helm repo add ot-helm https://ot-container-kit.github.io/helm-charts/ 2>/dev/null || true
helm repo update

# 2. Redis Operator 설치 확인 및 설치
# featureGates.GenerateConfigInInitContainer=true: FQDN으로 cluster-announce-hostname 설정
# 참고: https://github.com/OT-CONTAINER-KIT/redis-operator/issues/1603
echo "[2/6] Redis Operator ${OPERATOR_VERSION} 설치..."
kubectl create namespace ot-operators --dry-run=client -o yaml | kubectl apply -f -
if ! kubectl get deployment redis-operator -n ot-operators &>/dev/null; then
    helm upgrade redis-operator ot-helm/redis-operator \
        --install \
        --namespace ot-operators \
        --version ${OPERATOR_VERSION} \
        --set featureGates.GenerateConfigInInitContainer=true

    echo "Redis Operator 준비 대기..."
    kubectl wait --for=condition=available --timeout=120s deployment/redis-operator -n ot-operators
else
    echo "Redis Operator가 이미 설치되어 있습니다."
fi

# 3. Redis namespace 생성
echo "[3/6] Namespace 생성: ${NAMESPACE}..."
kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -

# 4. Redis 비밀번호 Secret 생성
echo "[4/6] Redis Secret 생성..."
kubectl create secret generic redis-password-secret \
    --from-literal=password=${REDIS_PASSWORD} \
    --namespace ${NAMESPACE} \
    --dry-run=client -o yaml | kubectl apply -f -

# 5. Redis Cluster 배포
echo "[5/6] Redis Cluster 배포..."
helm upgrade ${RELEASE_NAME} ot-helm/redis-cluster \
    --install \
    --namespace ${NAMESPACE} \
    -f redis-cluster-values.yaml

# Redis Cluster가 준비될 때까지 대기
echo "Redis Cluster 준비 대기..."
sleep 30
kubectl wait --for=condition=ready --timeout=300s pod -l app=${RELEASE_NAME}-leader -n ${NAMESPACE} || true
kubectl wait --for=condition=ready --timeout=300s pod -l app=${RELEASE_NAME}-follower -n ${NAMESPACE} || true

# 6. 설치 확인
echo "[6/6] 설치 확인..."
echo ""
echo "Pod 상태:"
kubectl get pods -n ${NAMESPACE}
echo ""
echo "Service 상태:"
kubectl get svc -n ${NAMESPACE}
echo ""
echo "Cluster 노드 확인:"
sleep 5
kubectl exec -it ${RELEASE_NAME}-leader-0 -n ${NAMESPACE} -- redis-cli -a ${REDIS_PASSWORD} CLUSTER NODES 2>/dev/null || echo "  (Cluster 초기화 중...)"

echo ""
echo "=========================================="
echo "Redis Cluster 설치 완료!"
echo "=========================================="
echo ""
echo "접속 정보:"
echo "  - Cluster Service: ${RELEASE_NAME}-leader.${NAMESPACE}.svc.cluster.local:6379"
echo "  - Headless Service: ${RELEASE_NAME}-leader-headless.${NAMESPACE}.svc.cluster.local:6379"
echo "  - Password: redis-password-secret에 저장됨"
echo ""
echo "애플리케이션 설정 예시 (Redisson):"
echo "  useClusterServers()"
echo "    .addNodeAddress(\"redis://${RELEASE_NAME}-leader-0.${RELEASE_NAME}-leader-headless.${NAMESPACE}.svc.cluster.local:6379\")"
echo "    .addNodeAddress(\"redis://${RELEASE_NAME}-leader-1.${RELEASE_NAME}-leader-headless.${NAMESPACE}.svc.cluster.local:6379\")"
echo "    .addNodeAddress(\"redis://${RELEASE_NAME}-leader-2.${RELEASE_NAME}-leader-headless.${NAMESPACE}.svc.cluster.local:6379\")"
echo "    .setPassword(\"${REDIS_PASSWORD}\")"
echo ""
echo "유용한 명령어:"
echo "  # Operator 로그 확인"
echo "  kubectl logs -f deployment/redis-operator -n ot-operators"
echo ""
echo "  # Cluster 상태 확인"
echo "  kubectl exec -it ${RELEASE_NAME}-leader-0 -n ${NAMESPACE} -- redis-cli -a ${REDIS_PASSWORD} CLUSTER INFO"
echo ""
echo "  # Cluster 노드 확인"
echo "  kubectl exec -it ${RELEASE_NAME}-leader-0 -n ${NAMESPACE} -- redis-cli -a ${REDIS_PASSWORD} CLUSTER NODES"
