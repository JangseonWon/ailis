#!/bin/bash
#
# 로그 수집 범위 검증
#
# 실행 위치: 어디서든 된다. 설정 파일을 스크립트 자신의 위치 기준으로 찾는다.
#
#   ⚠️ 현재 디렉터리 기준으로 찾으면 안 된다. 이 레포에는 monitoring 이 두 개다.
#      helm/monitoring 과 monitoring. 그래서 helm/monitoring 에서 `cd ../monitoring`
#      을 하면 같은 자리로 되돌아온다. 실제로 그렇게 안내해서 헛돌았다(2026-08-13).
#
# 읽기만 한다. 클러스터를 바꾸지 않는다.
#
# ── 무엇을 보는가 ─────────────────────────────────────────────────────────
#
# "jenkins 가 제외됐는가" 만 보면 안 된다. 그건 절반이다.
#
#   안 모아서 아쉬운 것  -> 되살릴 수 없다 (노드 로그는 순환 삭제된다)
#   과하게 모은 것        -> 나중에 줄이면 된다
#
# 회복이 한쪽으로만 된다. 그래서 진짜 위험은 "노이즈가 새는 것" 이 아니라
# "필요한 로그가 조용히 안 들어오는 것" 이다. 후자는 장애가 나서 로그를 찾는
# 그 순간에 발견되고, 그때는 이미 없다.
#
# 그래서 두 목록을 통째로 대조한다.
#   클러스터의 네임스페이스 전체  vs  Loki 에 실제로 들어온 네임스페이스
#
# ── 제외 규칙을 하드코딩하지 않는 이유 ────────────────────────────────────
#
# 여기에 정규식을 복사해두면 fluent-bit-values.yaml 을 고쳤을 때 이 스크립트만
# 옛 규칙을 보게 된다. 그러면 검사는 통과하는데 실제로는 안 맞는 상태가 된다.
# 설정 파일에서 직접 읽는다.

set -e

NAMESPACE="monitoring"

# 스크립트 자신의 위치를 기준으로 삼는다. 심볼릭 링크로 실행해도 동작한다.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
VALUES="${SCRIPT_DIR}/../helm/monitoring/fluent-bit-values.yaml"
LOOKBACK_HOURS=24     # 조용한 서비스도 잡히도록 넉넉히 본다
PORT=3100

echo "=========================================="
echo "로그 수집 범위 검증"
echo "=========================================="
echo ""

# ------------------------------------------------------------------
# [0] 사전 확인
# ------------------------------------------------------------------
if [ ! -f "${VALUES}" ]; then
    echo "✗ 설정 파일을 찾을 수 없습니다:"
    echo "    ${VALUES}"
    echo "  이 스크립트가 레포 안(monitoring/)에 있어야 합니다."
    exit 1
fi
for c in jq curl kubectl; do
    command -v "$c" >/dev/null || { echo "✗ ${c} 가 필요합니다."; exit 1; }
done

# ------------------------------------------------------------------
# [1] 설정에서 제외 규칙을 읽는다
# ------------------------------------------------------------------
# grep 필터의 Exclude 행에서 정규식만 뽑는다.
#   Exclude  $kubernetes['namespace_name'] ^jenkins$
#                                          ^^^^^^^^^ 이 부분
#
# ⚠️ $kubernetes 를 패턴에 직접 넣지 않는다. 셸 인용 단계를 거치면서
#    역슬래시가 어긋나 "Trailing backslash" 로 죽는다. 실제로 그렇게 만들었다가
#    조용히 0건을 뽑았다(2026-08-13). 'namespace_name' 만으로 충분히 특정된다.
# ⚠️ \s 대신 [[:space:]] 를 쓴다. \s 는 GNU 확장이라 이식성이 없다.
#
# ⚠️ || true 가 필요하다. set -e 하에서 VAR=$(...) 는 명령 치환의 종료 코드를
#    그대로 물려받는다. Exclude 행이 없으면 grep 이 1 을 반환하면서 스크립트가
#    여기서 죽고, 아래 안내문은 출력되지 않는다.
EXCLUDES=$(grep -E "Exclude[[:space:]]+.*namespace_name" "${VALUES}" \
           | sed -E "s/.*namespace_name.\][[:space:]]+//" | sed 's/[[:space:]]*$//' || true)

if [ -z "${EXCLUDES}" ]; then
    echo "⚠️ 설정에서 제외 규칙을 못 찾았습니다. 필터 형식이 바뀌었는지 확인하세요."
    echo "   (그대로 진행하면 모든 네임스페이스를 '수집 대상' 으로 판정합니다)"
    echo ""
fi

echo "설정된 제외 규칙 (${VALUES}):"
echo "${EXCLUDES}" | sed 's/^/  /'
echo ""

# 여러 줄을 하나의 ERE 로 합친다.
EXCLUDE_RE=$(echo "${EXCLUDES}" | paste -sd'|' -)

is_excluded() {
    [ -n "${EXCLUDE_RE}" ] && echo "$1" | grep -qE "${EXCLUDE_RE}"
}

# ------------------------------------------------------------------
# [2] 제외 대상에 실제로 로그를 내는 파드가 있는가
#
# 파드가 없으면 "Loki 에 없다" 는 사실이 아무것도 증명하지 못한다.
# 제외가 동작해서 없는 것인지, 애초에 만들 로그가 없었던 것인지 구분이 안 된다.
# ------------------------------------------------------------------
echo "------------------------------------------"
echo "[1] 제외 대상에 살아있는 파드가 있는가"
echo "------------------------------------------"

ALL_NS=$(kubectl get ns -o jsonpath='{range .items[*]}{.metadata.name}{"\n"}{end}' | sort)
VACUOUS=1
for ns in ${ALL_NS}; do
    if is_excluded "${ns}"; then
        n=$(kubectl get pods -n "${ns}" --field-selector=status.phase=Running \
              --no-headers 2>/dev/null | wc -l)
        printf "  %-24s Running 파드 %s개\n" "${ns}" "${n}"
        # ⚠️ `[ ... ] && VACUOUS=0` 로 쓰지 않는다. set -e 하에서 조건이 거짓일 때의
        #    동작이 셸 구현에 따라 미묘하다. 명시적 if 가 안전하다.
        if [ "${n}" -gt 0 ]; then VACUOUS=0; fi
    fi
done

if [ "${VACUOUS}" -eq 1 ]; then
    echo ""
    echo "  ⚠️ 제외 대상에 Running 파드가 하나도 없습니다."
    echo "     이 경우 아래 결과로는 '제외가 동작한다' 를 증명할 수 없습니다."
    echo "     (로그를 만드는 것이 없으므로 Loki 에 없는 것이 당연합니다)"
fi
echo ""

# ------------------------------------------------------------------
# [3] Loki 에 실제로 들어온 네임스페이스
# ------------------------------------------------------------------
echo "------------------------------------------"
echo "[2] Loki 조회 (최근 ${LOOKBACK_HOURS}시간)"
echo "------------------------------------------"

kubectl port-forward -n ${NAMESPACE} svc/loki ${PORT}:3100 >/dev/null 2>&1 &
PF_PID=$!
# 스크립트가 어떻게 끝나든 포트포워딩을 정리한다.
trap 'kill ${PF_PID} 2>/dev/null || true' EXIT
sleep 4

START=$(( $(date +%s) - LOOKBACK_HOURS * 3600 ))
# || true 인 이유는 위 EXCLUDES 와 같다. 조회 실패로 스크립트가 죽으면
# 아래의 원인 안내가 출력되지 않는다. 빈 결과는 아래에서 따로 처리한다.
LOKI_NS=$(curl -sG --max-time 20 "http://localhost:${PORT}/loki/api/v1/label/namespace/values" \
            --data-urlencode "start=${START}000000000" \
            --data-urlencode "end=$(date +%s)000000000" \
          | jq -r '.data[]? // empty' 2>/dev/null | sort || true)

if [ -z "${LOKI_NS}" ]; then
    echo "  ✗ Loki 가 네임스페이스를 하나도 반환하지 않았습니다."
    echo ""
    echo "    수집 자체가 안 되고 있거나 조회가 실패한 것입니다. 순서대로 확인하세요."
    echo "      kubectl get pods -n ${NAMESPACE} -l app.kubernetes.io/name=fluent-bit"
    echo "      kubectl logs  -n ${NAMESPACE} -l app.kubernetes.io/name=fluent-bit --tail=30"
    exit 1
fi
echo "  수집된 네임스페이스 $(echo "${LOKI_NS}" | wc -l)개"
echo ""

# ------------------------------------------------------------------
# [4] 대조
# ------------------------------------------------------------------
echo "------------------------------------------"
echo "[3] 판정"
echo "------------------------------------------"
printf "  %-24s %-12s %s\n" "네임스페이스" "설정" "Loki"
printf "  %-24s %-12s %s\n" "------------------------" "------------" "--------"

LEAK=0      # 제외 대상인데 들어옴
MISS=0      # 수집 대상인데 안 들어옴

for ns in ${ALL_NS}; do
    if echo "${LOKI_NS}" | grep -qx "${ns}"; then IN="있음"; else IN="없음"; fi

    if is_excluded "${ns}"; then
        WANT="제외"
        if [ "${IN}" = "있음" ]; then MARK="✗ 새고 있음"; LEAK=$((LEAK+1)); else MARK="✓"; fi
    else
        WANT="수집"
        if [ "${IN}" = "있음" ]; then
            MARK="✓"
        else
            # 파드가 없으면 로그가 없는 것이 당연하다. 여기서 갈라야 한다.
            #
            # 처음 판에서는 이걸 전부 "? 확인 필요" 로 묶어 사람에게 되물었다.
            # 그런데 kube-node-lease, kube-public 처럼 설계상 파드가 없는
            # 네임스페이스가 매번 걸려서, 실제 누락과 섞여 신호가 흐려졌다.
            # 스크립트가 조회할 수 있는 것을 사람에게 묻지 않는다.
            np=$(kubectl get pods -n "${ns}" --field-selector=status.phase=Running \
                   --no-headers 2>/dev/null | wc -l)
            if [ "${np}" -eq 0 ]; then
                MARK="· Running 파드 0개. 정상"
            else
                MARK="✗ Running 파드 ${np}개인데 로그 없음"
                MISS=$((MISS+1))
            fi
        fi
    fi
    printf "  %-24s %-12s %-8s %s\n" "${ns}" "${WANT}" "${IN}" "${MARK}"
done

# 클러스터에 없는데 Loki 에는 있는 것 (지워진 네임스페이스의 보관 기간 내 로그)
for ns in ${LOKI_NS}; do
    if ! echo "${ALL_NS}" | grep -qx "${ns}"; then
        printf "  %-24s %-12s %-8s %s\n" "${ns}" "(삭제됨)" "있음" "· 보관 기간 내 잔존. 정상"
    fi
done

echo ""
echo "=========================================="
echo "요약"
echo "=========================================="
echo "  제외 대상인데 수집됨 : ${LEAK}건"
echo "  수집 대상인데 없음   : ${MISS}건"
echo ""

if [ "${LEAK}" -gt 0 ]; then
    echo "  ✗ 제외가 동작하지 않는 것이 있습니다."
    echo "    fluent-bit-values.yaml 의 grep 필터가 kubernetes 필터보다"
    echo "    '뒤' 에 있는지 확인하세요. 앞에 있으면 namespace_name 필드가"
    echo "    아직 없어서 Exclude 가 아무것도 걸러내지 못합니다."
    echo ""
fi

if [ "${MISS}" -gt 0 ]; then
    echo "  ✗ 파드가 살아 있는데 로그가 안 들어온 네임스페이스가 있습니다."
    echo "    파드 없음은 이미 걸러냈으므로, 남은 것은 둘 중 하나입니다."
    echo ""
    echo "    1) 그냥 조용한 것 — 최근 ${LOOKBACK_HOURS}시간 안에 로그를 냈는지 봅니다."
    echo "         kubectl logs -n <네임스페이스> <파드> --since=${LOOKBACK_HOURS}h | tail"
    echo "       출력이 없으면 정상입니다. 오퍼레이터류는 할 일이 없으면 조용합니다."
    echo ""
    echo "    2) 로그는 나오는데 Loki 에 없다 — 진짜 누락입니다."
    echo "       ⚠️ 장애가 나도 볼 로그가 없다는 뜻입니다. 가장 위험한 경우입니다."
    echo "         kubectl logs -n ${NAMESPACE} -l app.kubernetes.io/name=fluent-bit --tail=50"
    echo "       해당 노드의 Fluent Bit 이 죽어 있거나, 로그 파일 경로가 다를 수 있습니다."
    echo ""
fi

if [ "${LEAK}" -eq 0 ] && [ "${MISS}" -eq 0 ]; then
    echo "  ✓ 설정과 실제가 일치합니다."
fi
