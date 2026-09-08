#!/bin/bash
#
# 관측 스택(Prometheus/Grafana) 구축 전 클러스터 사전 조사 - 읽기 전용
#
# 목적: 아래 4가지를 "추측 없이" 확정한다.
#   (1) 이 클러스터가 진짜 OpenShift인가, 아니면 일반 k8s인가
#   (2) openshift-monitoring / User Workload Monitoring을 재활용할 수 있는가
#   (3) SCC(SecurityContextConstraints)가 node-exporter 같은 특권 파드를 막는가
#   (4) Prometheus Operator CRD가 이미 있는가 (Strimzi 등이 미리 깔았을 수 있음)
#
# 실행 위치: 배포서버 k8s-manager (172.19.207.198), 계정 k8s
# 실행 방법:
#   bash 00-cluster-probe.sh 2>&1 | tee /tmp/cluster-probe.txt
#   → /tmp/cluster-probe.txt 내용을 그대로 전달해주면 된다.
#
# ⚠️ 안전성: 이 스크립트는 get/describe/version/api-resources 만 호출한다.
#            apply / create / delete / patch / edit 는 단 한 줄도 없다.
#
# set -e 를 일부러 쓰지 않는다.
#   조회 대상이 "없는 것"을 확인하는 것도 이 스크립트의 목적이므로,
#   NotFound 로 인한 non-zero 종료에서 중단되면 안 된다.
set -u

# oc 가 있으면 oc, 없으면 kubectl. (배포서버는 kubectl 관행이나 OpenShift면 oc가 더 정확)
if command -v oc >/dev/null 2>&1; then
  HAS_OC="yes"
else
  HAS_OC="no"
fi
K="kubectl"

section() {
  echo ""
  echo "=============================================================="
  echo "== $1"
  echo "=============================================================="
}

# 실패해도 계속 진행하고, 무엇이 없는지 명시적으로 남긴다.
try() {
  local desc="$1"; shift
  echo "--- ${desc}"
  if ! "$@" 2>&1; then
    echo "    (조회 실패 또는 리소스 없음: $*)"
  fi
  echo ""
}

section "0. 조사 도구 및 접속 컨텍스트"
echo "oc 설치 여부      : ${HAS_OC}"
echo "kubectl 경로      : $(command -v kubectl 2>/dev/null || echo '없음')"
echo "helm 경로         : $(command -v helm 2>/dev/null || echo '없음')"
echo "helm 버전         : $(helm version --short 2>/dev/null || echo '없음')"
echo ""
try "현재 컨텍스트" $K config current-context
try "클라이언트/서버 버전" $K version

section "1. OpenShift 인가? (가장 중요 - 이 답에 따라 설계가 갈린다)"
# 판정 근거 3가지. 하나라도 나오면 OpenShift 계열이다.
#  (a) clusterversion CR  : OCP 전용. OKD 포함.
#  (b) *.openshift.io API : OpenShift 전용 API 그룹
#  (c) scc 리소스         : OpenShift 전용 (일반 k8s는 PSA를 씀)
try "(a) clusterversion (OCP 전용 CR)" $K get clusterversion
echo "--- (b) openshift.io API 그룹 개수"
$K api-resources 2>/dev/null | grep -c "openshift.io" || echo "0"
echo ""
echo "--- (b-2) openshift.io API 그룹 샘플 (최대 15줄)"
$K api-resources 2>/dev/null | grep "openshift.io" | head -15 || echo "    (없음 -> 일반 k8s 가능성 높음)"
echo ""
try "(c) SecurityContextConstraints 목록" $K get scc
echo "--- (d) openshift* 네임스페이스"
$K get ns 2>/dev/null | grep -i openshift || echo "    (없음 -> 일반 k8s 가능성 높음)"
echo ""
echo "--- (e) 노드 OS 이미지 (RHCOS면 OpenShift)"
$K get nodes -o wide 2>/dev/null || echo "    (조회 실패)"
echo ""

section "2. openshift-monitoring 재활용 가능성"
# OpenShift라면 여기가 살아있을 것이고, 그렇다면 UWM 활성화만으로 끝날 수도 있다.
try "openshift-monitoring 네임스페이스" $K get ns openshift-monitoring
try "openshift-monitoring 파드" $K get pods -n openshift-monitoring
try "cluster-monitoring-config (UWM 활성화 여부의 단일 출처)" \
    $K get configmap cluster-monitoring-config -n openshift-monitoring -o yaml
try "openshift-user-workload-monitoring 네임스페이스(=UWM 이미 켜짐)" \
    $K get ns openshift-user-workload-monitoring
try "UWM 파드" $K get pods -n openshift-user-workload-monitoring
try "Thanos Querier 서비스 (외부 Grafana가 붙을 지점)" \
    $K get svc thanos-querier -n openshift-monitoring

section "3. Prometheus Operator CRD가 이미 있는가"
# 이미 있으면 kube-prometheus-stack 설치 시 CRD 충돌을 신경써야 한다.
# (Strimzi는 ServiceMonitor CRD를 설치하지 않지만, 예제가 이를 참조하므로 누가 미리 깔았을 수 있다)
echo "--- monitoring.coreos.com CRD 목록"
$K get crd 2>/dev/null | grep "monitoring.coreos.com" || echo "    (없음 - 신규 설치 필요)"
echo ""
try "기존 ServiceMonitor 전체" $K get servicemonitors.monitoring.coreos.com -A
try "기존 PodMonitor 전체" $K get podmonitors.monitoring.coreos.com -A
try "기존 Prometheus CR 전체" $K get prometheuses.monitoring.coreos.com -A

section "4. 스토리지 (Prometheus TSDB PVC 설계용)"
try "StorageClass 목록 (default 표시 확인)" $K get storageclass
try "기존 PVC 전체 (용량 관행 참고)" $K get pvc -A
echo "--- NFS provisioner 파드 (nfs-subdir-external-provisioner)"
$K get pods -A 2>/dev/null | grep -i nfs || echo "    (없음)"
echo ""

section "5. 노드 용량 (node-exporter / 리소스 상한 설계용)"
try "노드 목록" $K get nodes --show-labels
try "노드 리소스 사용량 (metrics-server 있을 때만)" $K top nodes

section "6. 네임스페이스 및 기존 워크로드"
try "전체 네임스페이스" $K get ns
echo "--- PodSecurity(PSA) 라벨이 붙은 네임스페이스 (일반 k8s 판정 보조)"
$K get ns -o custom-columns='NAME:.metadata.name,ENFORCE:.metadata.labels.pod-security\.kubernetes\.io/enforce' 2>/dev/null || echo "    (조회 실패)"
echo ""

section "7. Ingress (Grafana 노출 경로 설계용)"
try "IngressClass" $K get ingressclass
try "전체 Ingress" $K get ingress -A
try "ingress-nginx 컨트롤러 서비스(외부 IP 확인)" $K get svc -n ingress-nginx

section "8. Helm 릴리스 현황 (설치 관행 확인)"
try "전체 helm 릴리스" helm list -A

section "9. 애플리케이션 메트릭 노출 현황 (트랙 A 진행도 참고)"
# 트랙 A가 micrometer 의존성을 넣기 전이면 404가 정상이다.
try "ailis-dev 서비스 목록" $K get svc -n ailis-dev
try "ailis-prod 서비스 목록" $K get svc -n ailis-prod
echo "--- actionlog /actuator/prometheus 응답 확인 (dev)"
echo "    ※ 아래는 파드 안에서 curl 하는 것이므로 클러스터 상태를 바꾸지 않는다."
POD=$($K get pods -n ailis-dev -l app=actionlog-app -o jsonpath='{.items[0].metadata.name}' 2>/dev/null)
if [ -n "${POD:-}" ]; then
  echo "    대상 파드: ${POD}"
  $K exec -n ailis-dev "${POD}" -- \
    sh -c 'curl -s -o /dev/null -w "HTTP %{http_code}\n" http://localhost:8410/actuator/prometheus' 2>&1 \
    || echo "    (curl 미설치 등으로 확인 불가 - 무시해도 됨)"
else
  echo "    (actionlog 파드 없음 - 건너뜀)"
fi
echo ""

section "조사 완료"
echo "이 출력 전체를 그대로 전달해주세요."
echo "특히 1번(OpenShift 여부)과 2번(openshift-monitoring) 결과가 설계를 결정합니다."
