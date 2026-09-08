#!/bin/bash

# 개발용 Kafka Cluster 설치 스크립트
#
# 구성: 1 Broker (KRaft 모드) - 운영 대비 축소 스펙

set -e

# 설정 변수
OPERATOR_NAMESPACE="strimzi-operator"
STRIMZI_VERSION="0.50.1"
NAMESPACE="kafka-dev"
CLUSTER_NAME="kafka-cluster"

echo "=========================================="
echo "개발용 Kafka Cluster 설치 시작"
echo "Namespace: ${NAMESPACE}"
echo "=========================================="

# 1. Helm repo 추가
echo "[1/4] Helm repo 추가..."
helm repo add strimzi https://strimzi.io/charts/ 2>/dev/null || true
helm repo update

# 2. Strimzi Operator 설치 (이미 있으면 변경 없음)
echo "[2/4] Strimzi Operator 확인/설치..."
kubectl create namespace ${OPERATOR_NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -
kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -

helm upgrade strimzi-kafka-operator strimzi/strimzi-kafka-operator \
    --install \
    --namespace ${OPERATOR_NAMESPACE} \
    --version ${STRIMZI_VERSION} \
    --set watchAnyNamespace=true

kubectl wait --for=condition=available --timeout=120s deployment/strimzi-cluster-operator -n ${OPERATOR_NAMESPACE}

# 3. Kafka Cluster 배포
echo "[3/4] Kafka Cluster 배포..."
kubectl apply -f kafka-dev-cluster.yaml

echo "Kafka Cluster 준비 대기 (약 1-2분 소요)..."
kubectl wait kafka/${CLUSTER_NAME} --for=condition=Ready --timeout=600s -n ${NAMESPACE} || true

# 4. 설치 확인
echo "[4/4] 설치 확인..."
sleep 10
echo ""
echo "Pod 상태:"
kubectl get pods -n ${NAMESPACE}
echo ""
echo "Service 상태:"
kubectl get svc -n ${NAMESPACE}
echo ""
echo "Kafka Cluster 상태:"
kubectl get kafka -n ${NAMESPACE}

echo ""
echo "=========================================="
echo "개발용 Kafka Cluster 설치 완료!"
echo "=========================================="
echo ""
echo "접속 정보:"
echo "  - Bootstrap Service: ${CLUSTER_NAME}-kafka-bootstrap.${NAMESPACE}.svc.cluster.local:9092"
echo ""
echo "ConfigMap 설정값:"
echo "  kafka-endpoint: ${CLUSTER_NAME}-kafka-bootstrap.${NAMESPACE}.svc.cluster.local:9092"
echo ""
echo "유용한 명령어:"
echo "  # Topic 목록 확인"
echo "  kubectl exec -it ${CLUSTER_NAME}-kafka-0 -n ${NAMESPACE} -- bin/kafka-topics.sh --bootstrap-server localhost:9092 --list"
echo ""
echo "  # Topic 생성"
echo "  kubectl exec -it ${CLUSTER_NAME}-kafka-0 -n ${NAMESPACE} -- bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic test-topic --partitions 1 --replication-factor 1"
