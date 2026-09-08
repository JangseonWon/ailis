#!/bin/bash
#
# 에이전트 파드를 만들기 전 사전 확인
#
# 실행: bash preflight.sh
#
# ⚠️ 왜 이 스크립트가 따로 있는가
#    "이 이미지에 kubectl / jq / curl 이 들어있다" 는 것을 확인 없이 전제하면,
#    배포 후 파드가 죽고 나서야 알게 된다. 2026-08-18~19 에 확인 없이 단정해서
#    틀린 것이 여섯 번이었다. 상자 안을 먼저 열어본다.
#
# 읽기 전용이 아니다 — 확인용 파드를 하나 띄우고 지운다.
# 그 외에는 아무것도 바꾸지 않는다.
set -u

NS="monitoring"
IMAGE="${IMAGE:-alpine/k8s:1.31.1}"
POD="agent-preflight-$$"

echo "=========================================="
echo "에이전트 사전 확인"
echo "=========================================="
echo "  이미지     ${IMAGE}"
echo "  네임스페이스 ${NS}"
echo ""

cleanup() { kubectl -n "$NS" delete pod "$POD" --ignore-not-found --wait=false >/dev/null 2>&1; }
trap cleanup EXIT

# ---------------------------------------------------------------------------
# [1] 이미지에 필요한 명령이 들어있는가
#
# 이걸 확인하는 유일한 방법은 실제로 그 이미지를 띄워보는 것이다.
# 문서나 태그 이름으로 판단하면 안 된다.
# ---------------------------------------------------------------------------
echo "------------------------------------------"
echo "[1] 이미지에 kubectl / jq / curl 이 있는가"
echo "------------------------------------------"

kubectl -n "$NS" run "$POD" \
  --image="$IMAGE" --restart=Never --command -- sleep 120 >/dev/null 2>&1

echo "  파드 기동 대기..."
if ! kubectl -n "$NS" wait --for=condition=Ready "pod/$POD" --timeout=120s >/dev/null 2>&1; then
  echo "  x 파드가 안 떴습니다. 이미지를 못 받았을 가능성이 큽니다."
  echo ""
  kubectl -n "$NS" describe pod "$POD" 2>/dev/null | sed -n '/Events:/,$p' | tail -12
  echo ""
  echo "  이미지 이름이 맞는지, 노드가 외부 레지스트리에 나갈 수 있는지 확인하십시오."
  exit 1
fi

# ⚠️ 버전 확인 명령이 도구마다 다르다. kubectl 은 --version 이 아니라 version --client 다.
#    판정은 command -v 로 하므로 버전 문구가 틀려도 결론은 맞다. 그래도 증거로 에러
#    메시지를 보여주면 읽는 사람이 결론을 의심한다. 도구별로 맞춰준다.
MISSING=0
for c in kubectl jq curl; do
  if kubectl -n "$NS" exec "$POD" -- sh -c "command -v $c" >/dev/null 2>&1; then
    case "$c" in
      kubectl) VC="kubectl version --client 2>/dev/null | head -1" ;;
      *)       VC="$c --version 2>&1 | head -1" ;;
    esac
    V=$(kubectl -n "$NS" exec "$POD" -- sh -c "$VC" 2>/dev/null)
    printf "  ok  %-8s %s\n" "$c" "${V:-(버전 확인 실패. 존재는 확인됨)}"
  else
    printf "  x   %-8s 없음\n" "$c"
    MISSING=1
  fi
done

if [ "$MISSING" -eq 1 ]; then
  echo ""
  echo "  x 필요한 명령이 빠져 있습니다. 다른 이미지를 쓰거나 직접 빌드해야 합니다."
  echo "    IMAGE=<다른이미지> bash preflight.sh 로 다시 시도할 수 있습니다."
  exit 1
fi

# ---------------------------------------------------------------------------
# [2] 파드 안에서 Prometheus / Loki 에 Service 이름으로 붙는가
#
# in-cluster 모드의 전제다. 이게 안 되면 port-forward 를 없앤 의미가 없다.
# ---------------------------------------------------------------------------
echo ""
echo "------------------------------------------"
echo "[2] 파드에서 Service 이름으로 접속되는가"
echo "------------------------------------------"

check_url() {
  local label="$1" url="$2"
  local code
  code=$(kubectl -n "$NS" exec "$POD" -- \
           curl -s -o /dev/null -w '%{http_code}' --max-time 8 "$url" 2>/dev/null)
  if [ "$code" = "200" ]; then
    printf "  ok  %-12s %s\n" "$label" "$url"
  else
    printf "  x   %-12s %s  (HTTP %s)\n" "$label" "$url" "${code:-무응답}"
    return 1
  fi
}

NET=0
check_url "Prometheus" "http://kube-prometheus-stack-prometheus.${NS}.svc:9090/-/ready" || NET=1
check_url "Loki"       "http://loki.${NS}.svc:3100/ready" || NET=1

if [ "$NET" -eq 1 ]; then
  echo ""
  echo "  x Service 이름으로 못 붙습니다. 서비스 이름이 바뀌었는지 확인하십시오."
  echo "    kubectl -n ${NS} get svc"
fi

# ---------------------------------------------------------------------------
# [3] 기본 ServiceAccount 로는 조회가 막혀 있는가 (막혀 있어야 정상)
#
# 막혀 있는 것이 정상이다. 그래서 별도 ServiceAccount + 읽기 전용 Role 이 필요하다.
# 만약 기본 SA 로 전 클러스터가 다 보이면 그건 RBAC 설정이 느슨한 것이고
# 그 자체가 별건의 문제다.
# ---------------------------------------------------------------------------
echo ""
echo "------------------------------------------"
echo "[3] 기본 ServiceAccount 권한 (막혀 있어야 정상)"
echo "------------------------------------------"

R=$(kubectl -n "$NS" exec "$POD" -- kubectl get pods -A 2>&1 | head -2)
if echo "$R" | grep -qi "forbidden\|cannot list"; then
  echo "  ok  기본 SA 로는 조회 불가 — 예상된 동작입니다."
  echo "      -> 읽기 전용 ServiceAccount 를 별도로 만들어 붙입니다."
else
  echo "  ⚠️  기본 SA 로 전 클러스터 파드가 조회됩니다."
  echo "      RBAC 가 느슨한 상태이고, 이건 에이전트와 별개로 확인할 문제입니다."
  echo "$R" | sed 's/^/      /'
fi

echo ""
echo "=========================================="
echo "결과"
echo "=========================================="
if [ "$MISSING" -eq 0 ] && [ "$NET" -eq 0 ]; then
  echo "  ok 이미지와 네트워크 모두 통과. 에이전트 매니페스트를 적용해도 됩니다."
  echo ""
  echo "     확정된 이미지:  ${IMAGE}"
  echo "     이 값을 Deployment 에 그대로 넣습니다(버전 고정)."
else
  echo "  x 통과하지 못했습니다. 위 항목을 먼저 해결하십시오."
  exit 1
fi
