#!/bin/bash
#
# Kafka consumer lag / ingress 사용자 관점 지표 — 사전 조사
#
#   bash 03-probe-kafka-ingress.sh
#
# 읽기만 한다. 클러스터를 바꾸지 않는다.
#
# ── 왜 조사부터 하는가 ────────────────────────────────────────────────────
#
# 두 작업 모두 '이미 있는 것을 켜면 되는가, 새로 붙여야 하는가' 에 따라
# 설계가 완전히 달라진다.
#
#   Kafka   Strimzi 의 Kafka CR 에 kafkaExporter 항목이 있다. 그게 켜져 있거나
#           켤 수 있으면 별도 배포가 필요 없다. 다만 Kafka CR 은 트랙 B 의
#           수정 범위 밖이라 누가 켜느냐가 달라진다.
#
#   ingress ingress-nginx 는 자체 Prometheus 지표를 낸다
#           (nginx_ingress_controller_requests / _request_duration_seconds).
#           그게 스크랩되고 있으면 로그 파싱은 할 이유가 없다.
#           히스토그램이라 분위수도 정확하고 비용도 훨씬 싸다.
#
# 추측으로 만들면 "설정은 했는데 값이 안 들어오는" 상태가 된다.
# 이번 주에 그 유형만 다섯 번 나왔다.

set -e

for c in jq kubectl; do
    command -v "$c" >/dev/null || { echo "✗ ${c} 가 필요합니다."; exit 1; }
done

hr() { echo "------------------------------------------"; }

echo "=========================================="
echo "사전 조사 — Kafka lag / ingress 지표"
echo "=========================================="

# ==========================================================================
# 1. Kafka
# ==========================================================================
echo ""
hr
echo "[1] Kafka (Strimzi)"
hr

if ! kubectl get crd kafkas.kafka.strimzi.io >/dev/null 2>&1; then
    echo "  ✗ Strimzi CRD 가 없습니다. Kafka 가 Strimzi 로 관리되지 않습니다."
    echo "    이 경우 standalone kafka-exporter 를 붙여야 합니다."
else
    echo "  Kafka 클러스터:"
    kubectl get kafka -A --no-headers 2>/dev/null \
      | awk '{print "    " $1 "/" $2}' || echo "    (없음)"

    echo ""
    echo "  kafkaExporter 설정 여부 (있으면 lag 지표를 Strimzi 가 직접 낸다):"
    kubectl get kafka -A -o json 2>/dev/null | jq -r '
      .items[] |
      "    \(.metadata.namespace)/\(.metadata.name)  kafkaExporter: " +
      (if .spec.kafkaExporter == null then "없음 (꺼져 있음)"
       else "있음  topicRegex=\(.spec.kafkaExporter.topicRegex // "미지정")  groupRegex=\(.spec.kafkaExporter.groupRegex // "미지정")"
       end)'

    echo ""
    echo "  리스너 (인증 설정 — exporter 접속 방식이 갈린다):"
    kubectl get kafka -A -o json 2>/dev/null | jq -r '
      .items[] as $k | $k.spec.kafka.listeners[]? |
      "    \($k.metadata.namespace)/\($k.metadata.name)  name=\(.name) port=\(.port) tls=\(.tls) auth=" +
      (if .authentication == null then "없음" else .authentication.type end)'

    echo ""
    echo "  exporter 파드가 이미 떠 있는지:"
    kubectl get pods -A --no-headers 2>/dev/null \
      | grep -iE "kafka-exporter|kafka.*exporter" \
      | awk '{print "    " $1 "/" $2 "  " $4}' || echo "    (없음)"
fi

echo ""
echo "  bootstrap 서비스 (standalone exporter 를 붙일 경우 접속 대상):"
kubectl get svc -A --no-headers 2>/dev/null \
  | grep -iE "kafka.*bootstrap" \
  | awk '{print "    " $1 "/" $2 "  " $6}' || echo "    (없음)"

echo ""
echo "  컨슈머 그룹이 실제로 있는지 — 없으면 lag 지표를 만들어도 볼 것이 없다:"
KPOD=$(kubectl get pods -A --no-headers 2>/dev/null \
       | grep -E "kafka-(dev|prod).*kafka-[0-9]" | head -1 | awk '{print $1" "$2}')
if [ -n "${KPOD}" ]; then
    set -- ${KPOD}
    echo "    조회 대상: $1/$2"
    kubectl exec -n "$1" "$2" -- bin/kafka-consumer-groups.sh \
        --bootstrap-server localhost:9092 --list 2>/dev/null \
        | head -20 | sed 's/^/      /' || echo "      (조회 실패 — 컨테이너 경로나 포트를 확인하세요)"
else
    echo "    (Kafka 브로커 파드를 찾지 못함)"
fi

# ==========================================================================
# 2. ingress-nginx
# ==========================================================================
echo ""
hr
echo "[2] ingress-nginx"
hr

echo "  서비스와 포트 (metrics 포트 10254 가 노출돼 있는지):"
kubectl get svc -n ingress-nginx -o json 2>/dev/null | jq -r '
  .items[] | "    \(.metadata.name)  " +
  ([.spec.ports[] | "\(.name // "-"):\(.port)"] | join(" "))' || echo "    (ingress-nginx 네임스페이스 없음)"

echo ""
echo "  컨트롤러가 지표를 켜고 있는지 (--enable-metrics):"
kubectl get deploy,ds -n ingress-nginx -o json 2>/dev/null | jq -r '
  .items[] | .metadata.name as $n | .spec.template.spec.containers[] |
  "    \($n)  " + ((.args // []) | map(select(test("metrics"))) | if length==0 then "관련 인자 없음(기본값 활성일 수 있음)" else join(" ") end)'

echo ""
echo "  ServiceMonitor 가 이미 있는지:"
kubectl get servicemonitor -A --no-headers 2>/dev/null \
  | grep -i ingress | awk '{print "    " $1 "/" $2}' || echo "    (없음)"

echo ""
echo "  Prometheus 에 지표가 실제로 들어오는지 ★ 이게 판단의 핵심입니다"
kubectl port-forward -n monitoring svc/kube-prometheus-stack-prometheus 9090:9090 >/dev/null 2>&1 &
PF=$!
trap 'kill ${PF} 2>/dev/null || true' EXIT
sleep 4
for m in nginx_ingress_controller_requests nginx_ingress_controller_request_duration_seconds_bucket; do
    n=$(curl -sG 'http://localhost:9090/api/v1/query' --data-urlencode "query=count(${m})" 2>/dev/null \
        | jq -r '.data.result[0].value[1] // "0"')
    printf "    %-56s %s개\n" "${m}" "${n}"
done

echo ""
echo "  참고 — 로그는 이미 수집 중입니다. 형식은 아래로 확인합니다."
echo "    Grafana Explore(Loki):  {namespace=\"ingress-nginx\"}"

# ==========================================================================
echo ""
hr
echo "판단 기준"
hr
cat <<'GUIDE'

  [Kafka]
    kafkaExporter 있음        -> 추가 배포 불필요. ServiceMonitor 만 붙이면 됨
    kafkaExporter 없음 + 인증 없음
                              -> monitoring 네임스페이스에 standalone
                                 kafka-exporter 를 붙인다 (트랙 B 범위 안)
    인증 있음                 -> exporter 에 자격증명이 필요하다. Secret 설계 먼저
    컨슈머 그룹 0개           -> 지표를 만들어도 볼 것이 없다. 서비스 오픈 후로 미룬다

  [ingress]
    지표 개수 > 0             -> 이미 스크랩 중. 로그 파싱 불필요.
                                 대시보드 패널만 추가하면 끝
    지표 0 + metrics 포트 있음 -> ServiceMonitor 만 추가하면 됨 (가장 흔한 경우)
    지표 0 + metrics 포트 없음 -> 컨트롤러 설정 변경 필요.
                                 ingress-nginx 는 트랙 B 범위 밖이라 담당자 협의.
                                 그동안은 로그 파싱으로 대체 가능

  ⚠️ 지표(히스토그램)가 로그 파싱보다 낫습니다.
     분위수가 정확하고, 조회 비용이 수십 배 싸며, 24시간 범위도 즉시 나옵니다.
     로그 파싱은 지표를 못 쓸 때의 차선책입니다.
GUIDE
