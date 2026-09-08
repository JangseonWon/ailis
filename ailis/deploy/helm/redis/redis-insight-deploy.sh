#!/bin/bash

# RedisInsight 배포 스크립트
# Redis 클러스터 데이터 확인용 웹 UI

set -e

NAMESPACE="redis-ot"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "==========================================="
echo "RedisInsight 배포 시작"
echo "Namespace: ${NAMESPACE}"
echo "==========================================="

# 배포
echo "[1/2] RedisInsight 배포..."
kubectl apply -f "${SCRIPT_DIR}/redis-insight-deploy.yaml"

# 대기
echo "[2/2] Pod 준비 대기..."
kubectl wait --for=condition=ready --timeout=120s pod -l app=redis-insight -n ${NAMESPACE}

echo ""
echo "==========================================="
echo "RedisInsight 배포 완료!"
echo "==========================================="
echo ""
echo "접속 방법:"
echo ""
echo "1. Port Forward (개발용 - 가장 간단):"
echo "   kubectl port-forward svc/redis-insight 5540:5540 -n ${NAMESPACE}"
echo "   브라우저: http://localhost:5540"
echo ""
echo "2. Ingress (운영용):"
echo "   redis-insight-deploy.yaml의 Ingress host 설정 후 해당 도메인으로 접속"
echo ""
echo "Redis 연결 설정 (RedisInsight UI에서):"
echo "  - Host: redis-cluster-leader-headless.${NAMESPACE}.svc.cluster.local"
echo "  - Port: 6379"
echo "  - Password: (redis-password-secret에 저장된 값)"
echo "  - Cluster 모드 선택"
echo ""
echo "또는 개별 노드로 연결:"
echo "  - redis-cluster-leader-0.redis-cluster-leader-headless.${NAMESPACE}.svc.cluster.local:6379"
echo "  - redis-cluster-leader-1.redis-cluster-leader-headless.${NAMESPACE}.svc.cluster.local:6379"
echo "  - redis-cluster-leader-2.redis-cluster-leader-headless.${NAMESPACE}.svc.cluster.local:6379"
echo ""
