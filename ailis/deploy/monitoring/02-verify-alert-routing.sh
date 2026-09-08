#!/bin/bash
#
# 알림 라우팅 · 억제 규칙 검증
#
#   bash 02-verify-alert-routing.sh            라우팅 + 억제 검증 (Teams 로 안 나감)
#   bash 02-verify-alert-routing.sh --teams    위 + Teams 도달까지 확인 (dev 채널로 1건 발송)
#
# 실행 위치: 어디서든 된다.
#
# ── 왜 필요한가 ───────────────────────────────────────────────────────────
#
# 라우팅과 억제는 "설정은 정상 로드되고 알림도 나가는데 엉뚱한 채널로 가거나
# 조용히 삼켜지는" 유형의 대표다. 파드는 Running 이고 오류도 없다.
# 채널을 대조해보기 전에는 알 수 없다.
#
#   routes 는 첫 일치에서 멈춘다. namespace 분기가 severity 분기보다 아래로
#   내려가면 dev 알림이 운영 채널로 새어 나간다.
#
# 그리고 억제 규칙은 지금까지 한 번도 동작을 확인한 적이 없다.
#
# ── 어떻게 확인하는가 ─────────────────────────────────────────────────────
#
# [A] 라우팅  amtool 로 '어느 수신기로 갈지' 만 계산한다. 아무것도 안 보낸다.
# [B] 억제    가짜 알림을 주입하고 API 의 status.inhibitedBy 를 읽는다.
#             ⚠️ 주입 전에 침묵(silence)을 먼저 건다. 안 그러면 group_wait 30초 뒤
#                Teams 로 실제 발송된다. 침묵과 억제는 별개로 기록되므로
#                침묵을 걸어도 억제 여부는 그대로 관찰된다.
# [C] 도달    --teams 일 때만. 침묵 없이 1건 보내고 사람이 눈으로 확인한다.
#
# ── 실제 알림에 영향을 주지 않는다 ────────────────────────────────────────
#
# 가짜 알림의 namespace 를 실제로 존재하지 않는 zz-* 로 둔다.
# 억제 규칙은 equal: [namespace ...] 로 묶이므로, 이 알림들은 서로에게만
# 영향을 주고 운영 중인 알림은 건드리지 않는다.

set -e

NAMESPACE="monitoring"
PORT=9093
MODE="${1:-}"

# 가짜 알림 식별자. 눈에 띄고 실제 알림명과 겹치지 않는 이름으로 둔다.
PFX="ZZ_VERIFY"
NS_A="zz-verify-a"      # 존재하지 않는 네임스페이스
NS_B="zz-verify-b"

PASS=0
FAIL=0
ok()  { PASS=$((PASS+1)); echo "  ✓ $1"; }
bad() { FAIL=$((FAIL+1)); echo "  ✗ $1"; }

echo "=========================================="
echo "알림 라우팅 · 억제 검증"
echo "=========================================="

for c in jq curl kubectl; do
    command -v "$c" >/dev/null || { echo "✗ ${c} 가 필요합니다."; exit 1; }
done

AM_POD=$(kubectl get pods -n ${NAMESPACE} -l app.kubernetes.io/name=alertmanager \
         -o jsonpath='{.items[0].metadata.name}' 2>/dev/null || true)
if [ -z "${AM_POD}" ]; then
    echo "✗ Alertmanager 파드를 찾을 수 없습니다."
    exit 1
fi
echo "Alertmanager: ${AM_POD}"

# ==========================================================================
# [A] 라우팅 — 계산만 한다. 아무것도 보내지 않는다.
# ==========================================================================
echo ""
echo "------------------------------------------"
echo "[A] 라우팅 (dry-run, 발송 없음)"
echo "------------------------------------------"

# Prometheus Operator 가 렌더링한 설정 파일. 버전에 따라 경로가 다를 수 있어 탐색한다.
AM_CFG=""
for p in /etc/alertmanager/config_out/alertmanager.env.yaml \
         /etc/alertmanager/config_out/alertmanager.yaml \
         /etc/alertmanager/config/alertmanager.yaml; do
    if kubectl exec -n ${NAMESPACE} "${AM_POD}" -c alertmanager -- test -f "$p" 2>/dev/null; then
        AM_CFG="$p"; break
    fi
done

if [ -z "${AM_CFG}" ]; then
    bad "Alertmanager 설정 파일을 찾지 못해 라우팅 검증을 건너뜁니다"
    echo "     kubectl exec -n ${NAMESPACE} ${AM_POD} -c alertmanager -- ls /etc/alertmanager/config_out/"
else
    echo "  설정: ${AM_CFG}"
    echo ""

    # route_test <기대수신기> <라벨...>
    route_test() {
        local want="$1"; shift
        local got
        got=$(kubectl exec -n ${NAMESPACE} "${AM_POD}" -c alertmanager -- \
              amtool config routes test --config.file="${AM_CFG}" "$@" 2>/dev/null | tr -d '\r' | head -1 || true)
        if [ "${got}" = "${want}" ]; then
            ok "$(printf '%-52s -> %s' "$*" "${got}")"
        else
            bad "$(printf '%-52s -> %s  (기대: %s)' "$*" "${got:-조회실패}" "${want}")"
        fi
    }

    # ⚠️ 첫 일치에서 멈추므로 '순서' 가 곧 동작이다. 아래 조합이 그 순서를 검증한다.
    route_test teams-heartbeat alertname=Watchdog
    route_test null            alertname=InfoInhibitor
    route_test teams-dev       alertname=KubePodCrashLooping namespace=ailis-dev severity=critical
    route_test teams-dev       alertname=노드디스크부족       namespace=ailis-dev severity=warning
    # ailis 가 아닌 *-dev 도 잡혀야 한다. 이게 안 되면 kafka-dev 알림이 운영 채널로 간다.
    route_test teams-dev       alertname=KubePodNotReady    namespace=kafka-dev  severity=critical
    route_test teams           alertname=KubePodCrashLooping namespace=ailis-prod severity=critical
    route_test teams           alertname=노드디스크부족       namespace=ailis-prod severity=warning
    # 노드·클러스터 알림에는 namespace 라벨이 없다. 항상 운영 채널로 가는 것이 의도한 동작이다.
    route_test teams           alertname=노드디스크부족       severity=warning
fi

# ==========================================================================
# [B] 억제 — 가짜 알림 주입 후 상태 확인
# ==========================================================================
echo ""
echo "------------------------------------------"
echo "[B] 억제 규칙"
echo "------------------------------------------"

kubectl port-forward -n ${NAMESPACE} svc/kube-prometheus-stack-alertmanager ${PORT}:9093 >/dev/null 2>&1 &
PF_PID=$!
API="http://localhost:${PORT}/api/v2"

SIL_ID=""
cleanup() {
    # 순서가 중요하다. 알림을 먼저 해제하고 침묵을 나중에 푼다.
    # 반대로 하면 해제 알림이 Teams 로 나간다(send_resolved: true).
    #
    # ⚠️ sleep 으로 넘기지 않는다. 첫 판은 resolve 요청 후 3초만 기다리고
    #    침묵을 지웠는데, 실측(2026-08-18)에서 가짜 알림이 그대로 active 로
    #    남아 있었다. 침묵이 풀린 채 살아 있는 가짜 알림은 다음 flush 에
    #    운영 채널로 나간다. zz-* 는 .*-dev 에 안 걸려 teams 로 간다.
    #
    #    '사라졌는지 확인하고' 지운다. 안 사라지면 침묵을 남겨두는 편이
    #    안전하므로 지우지 않고 사람에게 알린다.
    if [ -n "${SIL_ID}" ]; then
        resolve_all 2>/dev/null || true
        local left=99 i=0
        while [ "${i}" -lt 12 ]; do
            sleep 5
            left=$(curl -s "${API}/alerts?active=true&silenced=true&inhibited=true" 2>/dev/null \
                   | jq -r --arg p "${PFX}" '[.[] | select(.labels.alertname | startswith($p))] | length' 2>/dev/null || echo 99)
            [ "${left:-99}" -eq 0 ] && break
            i=$((i+1))
        done
        if [ "${left:-99}" -eq 0 ]; then
            curl -s -X DELETE "${API}/silence/${SIL_ID}" >/dev/null 2>&1 || true
            echo ""
            echo "  정리 완료 — 가짜 알림 해제됨, 침묵 해제됨"
        else
            echo ""
            echo "  ⚠️ 가짜 알림 ${left}건이 아직 남아 있어 침묵을 유지합니다."
            echo "     침묵 ID: ${SIL_ID}  (10분 뒤 자동 만료)"
            echo "     남은 것 확인:"
            echo "       kubectl exec -n ${NAMESPACE} ${AM_POD} -c alertmanager -- \\"
            echo "         amtool alert --alertmanager.url=http://localhost:9093 | grep ${PFX}"
            echo "     ⚠️ 침묵이 만료되기 전에 사라지지 않으면 운영 채널로 나갑니다."
        fi
    fi
    kill ${PF_PID} 2>/dev/null || true
}
trap cleanup EXIT
sleep 4

NOW=$(date -u +%Y-%m-%dT%H:%M:%S.000Z)
END=$(date -u -d '+3 minutes' +%Y-%m-%dT%H:%M:%S.000Z)
SIL_END=$(date -u -d '+10 minutes' +%Y-%m-%dT%H:%M:%S.000Z)

# --- 침묵 먼저 --------------------------------------------------------------
#
# ⚠️ 이게 없으면 group_wait(30초) 뒤 Teams 로 실제 발송된다.
#    침묵은 status.silencedBy 에, 억제는 status.inhibitedBy 에 따로 기록되므로
#    침묵을 걸어도 억제 판정에는 영향이 없다.
SIL_ID=$(curl -s -X POST "${API}/silences" -H 'Content-Type: application/json' -d "{
  \"matchers\": [{\"name\":\"alertname\",\"value\":\"${PFX}.*\",\"isRegex\":true,\"isEqual\":true}],
  \"startsAt\": \"${NOW}\", \"endsAt\": \"${SIL_END}\",
  \"createdBy\": \"02-verify-alert-routing.sh\",
  \"comment\": \"검증용 가짜 알림이 Teams 로 나가지 않게 막는다\"
}" | jq -r '.silenceID // empty')

if [ -z "${SIL_ID}" ]; then
    echo "  ✗ 침묵 생성 실패. Teams 로 알림이 나갈 수 있어 중단합니다."
    exit 1
fi
echo "  침묵 생성됨 (${SIL_ID:0:8}...) - Teams 로 나가지 않습니다"

alert() {  # alert <alertname> <namespace> <severity> [marker]
    local sev_part=""
    [ -n "$3" ] && sev_part=",\"severity\":\"$3\""
    local mk=""
    [ -n "$4" ] && mk=",\"verify_case\":\"$4\""
    echo "{\"labels\":{\"alertname\":\"$1\",\"namespace\":\"$2\"${sev_part}${mk}},
           \"annotations\":{\"summary\":\"라우팅·억제 검증용 가짜 알림입니다. 무시하십시오.\"},
           \"startsAt\":\"${NOW}\",\"endsAt\":\"${END}\"}"
}

resolve_all() {
    local past
    past=$(date -u -d '-1 minute' +%Y-%m-%dT%H:%M:%S.000Z)
    curl -s -X POST "${API}/alerts" -H 'Content-Type: application/json' -d "[
      $(alert "${PFX}_A" "${NS_A}" critical    | sed "s|${END}|${past}|"),
      $(alert "${PFX}_A" "${NS_A}" warning  t1 | sed "s|${END}|${past}|"),
      $(alert "${PFX}_A" "${NS_B}" warning  t2 | sed "s|${END}|${past}|"),
      $(alert "${PFX}_B" "${NS_A}" warning     | sed "s|${END}|${past}|"),
      $(alert "${PFX}_B" "${NS_A}" info     t3 | sed "s|${END}|${past}|"),
      $(alert "InfoInhibitor" "${NS_A}" ''     | sed "s|${END}|${past}|"),
      $(alert "${PFX}_C" "${NS_A}" info     t4 | sed "s|${END}|${past}|")
    ]" >/dev/null 2>&1
}

echo "  가짜 알림 주입..."
curl -s -X POST "${API}/alerts" -H 'Content-Type: application/json' -d "[
  $(alert "${PFX}_A" "${NS_A}" critical),
  $(alert "${PFX}_A" "${NS_A}" warning  t1),
  $(alert "${PFX}_A" "${NS_B}" warning  t2),
  $(alert "${PFX}_B" "${NS_A}" warning),
  $(alert "${PFX}_B" "${NS_A}" info     t3),
  $(alert "InfoInhibitor" "${NS_A}" ''),
  $(alert "${PFX}_C" "${NS_A}" info     t4)
]" > /dev/null

sleep 6
ALERTS=$(curl -s "${API}/alerts?silenced=true&inhibited=true&active=true" || echo '[]')

# case_check <케이스> <설명> <inhibited 기대(y/n)>
case_check() {
    local mk="$1" desc="$2" want="$3"
    local found inh
    found=$(echo "${ALERTS}" | jq -r --arg m "$mk" '[.[] | select(.labels.verify_case==$m)] | length')
    if [ "${found}" = "0" ]; then
        bad "${desc} — 주입한 알림이 조회되지 않음 (검증 불가)"
        return
    fi
    # max 는 빈 배열에서 null 을 낸다. 그대로 [ -gt ] 에 넣으면 문법 오류로 죽는다.
    inh=$(echo "${ALERTS}" | jq -r --arg m "$mk" \
        '[.[] | select(.labels.verify_case==$m) | (.status.inhibitedBy | length)] | max // 0')
    [ "${inh}" = "null" ] && inh=0
    if [ "${want}" = "y" ] && [ "${inh}" -gt 0 ]; then
        ok "${desc}"
    elif [ "${want}" = "n" ] && [ "${inh}" -eq 0 ]; then
        ok "${desc}"
    elif [ "${want}" = "y" ]; then
        bad "${desc} — 억제되지 않았다"
    else
        bad "${desc} — 억제되면 안 되는데 억제됐다"
    fi
}

echo ""
case_check t1 "critical 이 같은 namespace·alertname 의 warning 을 억제"        y
# ⚠️ 음성 케이스. 이게 없으면 '전부 억제하는' 잘못된 규칙도 통과한다.
case_check t2 "namespace 가 다르면 억제하지 않음 (equal 조건이 실제로 동작)"     n
case_check t3 "warning 이 같은 namespace·alertname 의 info 를 억제"            y
case_check t4 "InfoInhibitor 가 같은 namespace 의 info 를 억제 (alertname 무관)" y

# ==========================================================================
# [C] Teams 도달 — --teams 일 때만
# ==========================================================================
if [ "${MODE}" = "--teams" ]; then
    echo ""
    echo "------------------------------------------"
    echo "[C] Teams 도달 (개발 채널로 1건 발송)"
    echo "------------------------------------------"
    echo "  ⚠️ 실제로 Teams 개발 채널에 알림이 갑니다."
    T_END=$(date -u -d '+2 minutes' +%Y-%m-%dT%H:%M:%S.000Z)
    curl -s -X POST "${API}/alerts" -H 'Content-Type: application/json' -d "[{
      \"labels\":{\"alertname\":\"라우팅검증\",\"namespace\":\"ailis-dev\",\"severity\":\"warning\"},
      \"annotations\":{\"summary\":\"트랙 B 알림 경로 검증용입니다. 조치할 것 없습니다.\"},
      \"startsAt\":\"${NOW}\",\"endsAt\":\"${T_END}\"}]" > /dev/null
    echo "  발송함. group_wait 30초 + 전송 지연이 있으니 1분쯤 기다리십시오."
    echo ""
    echo "  확인할 것:"
    echo "    - 개발 채널에 도착했는가 (운영 채널이면 라우팅이 틀린 것)"
    echo "    - 본문 시각이 KST 인가"
    echo "    - 맨 아래 '알림명' 줄에 라우팅검증 이 보이는가"
    echo ""
    echo "  2분 뒤 자동 해제되며 해제 알림이 한 번 더 갑니다(send_resolved: true)."
fi

# ==========================================================================
echo ""
echo "=========================================="
echo "결과: 통과 ${PASS} / 실패 ${FAIL}"
echo "=========================================="
if [ "${FAIL}" -gt 0 ]; then
    echo ""
    echo "  라우팅이 틀렸다면 kube-prometheus-stack-values.yaml 의 route 순서를 봅니다."
    echo "  routes 는 첫 일치에서 멈추므로 순서가 곧 동작입니다."
    echo ""
    echo "  억제가 틀렸다면 inhibit_rules 의 equal 목록을 봅니다."
    echo "  equal 이 비면 서로 무관한 알림까지 삼킵니다."
    exit 1
fi
echo ""
echo "  가짜 알림은 자동 해제되고 침묵도 해제했습니다."
echo "  남아 있는지 확인하려면:"
echo "    kubectl exec -n ${NAMESPACE} ${AM_POD} -c alertmanager -- amtool alert --alertmanager.url=http://localhost:9093"
