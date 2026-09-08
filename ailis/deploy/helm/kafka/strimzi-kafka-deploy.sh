#!/bin/bash

# Strimzi Kafka Operator를 사용한 Kafka Cluster 설치 스크립트
# 참고: https://strimzi.io/docs/operators/latest/overview.html
#
# 구성: 3 Broker (KRaft 모드 - Zookeeper 없음)
# 자동 Failover 및 Replication 지원

set -e

# 설정 변수
OPERATOR_NAMESPACE="strimzi-operator"  # Strimzi Operator 전용 namespace
NAMESPACE="kafka-prod"                 # 운영 Kafka 클러스터 namespace
STRIMZI_VERSION="0.50.1"   # Strimzi Operator 버전
KAFKA_VERSION="4.0.0"      # Kafka 버전 (Strimzi 0.50.x는 Kafka 4.x만 지원)
CLUSTER_NAME="kafka-cluster"

echo "=========================================="
echo "Strimzi Kafka Cluster 설치 시작"
echo "Namespace: ${NAMESPACE}"
echo "Strimzi Version: ${STRIMZI_VERSION}"
echo "Kafka Version: ${KAFKA_VERSION}"
echo "=========================================="

# 1. Helm repo 추가
echo "[1/5] Helm repo 추가..."
helm repo add strimzi https://strimzi.io/charts/ 2>/dev/null || true
helm repo update

# 2. Strimzi Operator 설치
echo "[2/5] Strimzi Operator ${STRIMZI_VERSION} 설치..."
kubectl create namespace ${OPERATOR_NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -
kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -

# watchAnyNamespace=true: Operator가 모든 namespace의 Kafka CR을 감시
# 개발(kafka-dev), 운영(kafka-prod) 클러스터를 하나의 Operator로 관리
helm upgrade strimzi-kafka-operator strimzi/strimzi-kafka-operator \
    --install \
    --namespace ${OPERATOR_NAMESPACE} \
    --version ${STRIMZI_VERSION} \
    --set watchAnyNamespace=true

echo "Strimzi Operator 준비 대기..."
kubectl wait --for=condition=available --timeout=120s deployment/strimzi-cluster-operator -n ${OPERATOR_NAMESPACE}

# 3. Kafka Cluster 배포 (KRaft 모드)
echo "[3/5] Kafka Cluster 배포..."
kubectl apply -f kafka-cluster.yaml

# Kafka Cluster가 준비될 때까지 대기
echo "Kafka Cluster 준비 대기 (약 2-3분 소요)..."
kubectl wait kafka/${CLUSTER_NAME} --for=condition=Ready --timeout=600s -n ${NAMESPACE} || true

# 4. Kafka 내부 접속용 Service 확인
echo "[4/5] Service 생성 확인..."
sleep 10

# 5. 설치 확인
echo "[5/5] 설치 확인..."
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
echo "Strimzi Kafka Cluster 설치 완료!"
echo "=========================================="
echo ""
echo "접속 정보:"
echo "  - Bootstrap Service: ${CLUSTER_NAME}-kafka-bootstrap.${NAMESPACE}.svc.cluster.local:9092"
echo "  - 각 Broker 주소:"
echo "    - ${CLUSTER_NAME}-kafka-0.${CLUSTER_NAME}-kafka-brokers.${NAMESPACE}.svc.cluster.local:9092"
echo "    - ${CLUSTER_NAME}-kafka-1.${CLUSTER_NAME}-kafka-brokers.${NAMESPACE}.svc.cluster.local:9092"
echo "    - ${CLUSTER_NAME}-kafka-2.${CLUSTER_NAME}-kafka-brokers.${NAMESPACE}.svc.cluster.local:9092"
echo ""
echo "애플리케이션 설정 예시 (Spring Boot):"
echo "  spring.kafka.bootstrap-servers=${CLUSTER_NAME}-kafka-bootstrap.${NAMESPACE}.svc.cluster.local:9092"
echo ""
echo "유용한 명령어:"
echo "  # Operator 로그 확인"
echo "  kubectl logs -f deployment/strimzi-cluster-operator -n ${OPERATOR_NAMESPACE}"
echo ""
echo "  # Kafka Broker 로그 확인"
echo "  kubectl logs -f ${CLUSTER_NAME}-kafka-0 -n ${NAMESPACE}"
echo ""
echo "  # Topic 목록 확인"
echo "  kubectl exec -it ${CLUSTER_NAME}-kafka-0 -n ${NAMESPACE} -- bin/kafka-topics.sh --bootstrap-server localhost:9092 --list"
echo ""
echo "  # Topic 생성"
echo "  kubectl exec -it ${CLUSTER_NAME}-kafka-0 -n ${NAMESPACE} -- bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic test-topic --partitions 3 --replication-factor 3"
echo ""
echo "  # 메시지 생산 테스트"
echo "  kubectl exec -it ${CLUSTER_NAME}-kafka-0 -n ${NAMESPACE} -- bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic test-topic"
echo ""
echo "  # 메시지 소비 테스트"
echo "  kubectl exec -it ${CLUSTER_NAME}-kafka-0 -n ${NAMESPACE} -- bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic test-topic --from-beginning"
