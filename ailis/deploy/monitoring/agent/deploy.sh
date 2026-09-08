#!/bin/bash
#
# 관제 에이전트 v1 배포
#
# 실행: bash deploy.sh
#       bash deploy.sh --dry-run    적용하지 않고 무엇이 바뀌는지만 본다
#
# ⚠️ preflight.sh 를 먼저 통과해야 한다. 이미지에 kubectl/jq/curl 이 있는지,
#    파드에서 Service 이름으로 붙는지를 확인하지 않고 배포하면 파드가 죽고 나서
#    알게 된다.
#
# ── 스크립트를 ConfigMap 으로 넣는 이유와 그 함정 ──────────────────────────
#
# 이미지를 직접 빌드하지 않기로 했으므로(어제 장애가 ECR 토큰 만료였다) 스크립트는
# ConfigMap 으로 넣는다.
#
# ⚠️ 그러면 스크립트가 두 곳에 존재한다 — git 과 ConfigMap. 드리프트가 생긴다.
#    이 레포에서 실제로 같은 일을 겪었다: Service 템플릿에 라벨을 추가했는데
#    재적용하지 않은 prod 서비스 6개는 라벨이 없었고, 아무도 몰랐다.
#
#    -> 그래서 이 스크립트는 **항상 파일에서 ConfigMap 을 다시 만든다.**
#       손으로 kubectl edit 하지 말 것. 여기를 통해서만 바꾼다.
#       배포 후 실제 반영 여부를 [4] 에서 해시로 대조한다.
set -u

NS="monitoring"
CM="ops-agent-scripts"
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPORT="${HERE}/../04-incident-report.sh"
SNAP="${HERE}/snapshot.sh"
DRY=""
[ "${1:-}" = "--dry-run" ] && DRY="--dry-run=client"

echo "=========================================="
echo "관제 에이전트 v1 배포"
echo "=========================================="
echo "  네임스페이스  ${NS}"
echo "  ConfigMap    ${CM}"
[ -n "$DRY" ] && echo "  모드         DRY-RUN (적용하지 않음)"
echo ""

# ------------------------------------------------------------------
# [1] 파일 존재 확인
#
# ⚠️ 경로를 스크립트 위치 기준으로 잡는다. 현재 디렉터리 기준으로 하면
#    이 레포에 monitoring 이 두 개(helm/monitoring, monitoring)라서 헛돈다.
#    실제로 그렇게 안내해서 헛걸음한 적이 있다.
# ------------------------------------------------------------------
for f in "$REPORT" "$SNAP"; do
  if [ ! -f "$f" ]; then
    echo "x 파일이 없습니다: $f"
    exit 1
  fi
done
echo "[1] 스크립트 확인"
printf "    %-28s %s bytes\n" "04-incident-report.sh" "$(wc -c < "$REPORT")"
printf "    %-28s %s bytes\n" "snapshot.sh" "$(wc -c < "$SNAP")"

# 구문 검사를 먼저 한다. 깨진 스크립트를 ConfigMap 에 넣으면 10분 뒤 파드에서 터진다.
for f in "$REPORT" "$SNAP"; do
  if ! bash -n "$f" 2>/dev/null; then
    echo "x 구문 오류: $f"
    bash -n "$f"
    exit 1
  fi
done
echo "    구문 검사 통과"
echo ""

# ------------------------------------------------------------------
# [2] 권한 먼저 적용
#
# ⚠️ 순서가 중요하다. CronJob 이 먼저 뜨면 ServiceAccount 가 없어서
#    파드가 기동에 실패한다. RBAC -> ConfigMap -> CronJob 순이다.
# ------------------------------------------------------------------
echo "[2] 권한(RBAC) 적용"
kubectl apply $DRY -f "${HERE}/manifests/00-rbac.yaml"
echo ""

# ------------------------------------------------------------------
# [3] 스크립트 ConfigMap — 항상 파일에서 다시 만든다
# ------------------------------------------------------------------
echo "[3] 스크립트 ConfigMap 생성"
kubectl create configmap "$CM" -n "$NS" \
  --from-file="04-incident-report.sh=${REPORT}" \
  --from-file="snapshot.sh=${SNAP}" \
  --dry-run=client -o yaml | kubectl apply $DRY -f -
echo ""

# ------------------------------------------------------------------
# [4] CronJob 적용
# ------------------------------------------------------------------
echo "[4] CronJob 적용"
kubectl apply $DRY -f "${HERE}/manifests/10-cronjob.yaml"
echo ""

if [ -n "$DRY" ]; then
  echo "=========================================="
  echo "DRY-RUN 종료. 실제로 적용하려면 인수 없이 다시 실행하십시오."
  exit 0
fi

# ------------------------------------------------------------------
# [5] 드리프트 검증 — 파일과 ConfigMap 이 같은지 해시로 대조
#
# "적용했다" 와 "반영됐다" 는 다르다. 이 레포에서 그 차이로 여러 번 헛돌았다.
# ------------------------------------------------------------------
echo "[5] 반영 확인"
for pair in "04-incident-report.sh:${REPORT}" "snapshot.sh:${SNAP}"; do
  KEY="${pair%%:*}"; FILE="${pair#*:}"
  L=$(sha256sum "$FILE" | cut -c1-12)
  R=$(kubectl -n "$NS" get cm "$CM" -o jsonpath="{.data.${KEY//./\\.}}" 2>/dev/null | sha256sum | cut -c1-12)
  if [ "$L" = "$R" ]; then
    printf "    ok  %-28s %s\n" "$KEY" "$L"
  else
    printf "    x   %-28s 파일=%s  ConfigMap=%s  불일치\n" "$KEY" "$L" "$R"
    echo "        ConfigMap 이 파일과 다릅니다. 손으로 edit 한 흔적일 수 있습니다."
  fi
done
echo ""

echo "[6] CronJob 상태"
kubectl -n "$NS" get cronjob ops-agent-snapshot
echo ""

echo "=========================================="
echo "완료"
echo "=========================================="
cat <<'EOF'
  다음 주기를 기다리지 않고 지금 한 번 돌려보려면:

    kubectl -n monitoring create job ops-agent-manual-$(date +%s) \
      --from=cronjob/ops-agent-snapshot

  결과 보기 (파드 이름은 위 job 이름으로 시작한다):

    kubectl -n monitoring get pods -l app=ops-agent
    kubectl -n monitoring logs -l app=ops-agent --tail=200

  ⚠️ 첫 실행에서 "발생 중 알림 없음" 이 나오면 정상이다. 지금 클러스터가 깨끗하면
     스냅샷을 남기지 않는다. 동작을 보려면 임시 PrometheusRule 로 알림을 하나
     만들거나, 알림이 실제로 뜰 때까지 기다린다.

  Loki 에서 지난 스냅샷 찾기:

    {namespace="monitoring", app="ops-agent"}
EOF
