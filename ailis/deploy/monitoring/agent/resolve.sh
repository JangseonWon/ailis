#!/bin/bash
#
# 사람이 사건의 해결 방법을 기억에 남긴다 — 한 줄이면 된다
#
#   bash resolve.sh "0820-1422_ailis-dev" "이미지 태그 오타. rollout undo 로 복구"
#   bash resolve.sh 56c184e54b3f "카오스 테스트였음. 조치 불필요"
#
# 첫 인자는 사건명이든 지문이든 상관없다 — 사람이 기억을 읽을 때 찾을 수 있으면 된다.
#
# ── 왜 이 한 줄이 중요한가 ──────────────────────────────────────────────────
#
# 에이전트는 [발생]과 [해소]는 스스로 기록하지만 "사람이 무엇을 해서 해결됐는지" 는
# 알 수 없다. 이 [조치기록] 이 쌓이면:
#   지금:  같은 패턴 재발 시 2단(심층)이 과거 해결 방법을 조치 후보로 인용한다
#   나중:  데이터가 충분해지면 가벼운 조치(되돌리기 있는 L1급)의 자동 실행을
#          검토한다 — Layer 3. 그때도 이 기록이 화이트리스트의 근거가 된다.
#
# 즉 오늘 남기는 한 줄이 미래 자동화의 학습 데이터다.
set -u
export LC_ALL=C

STATE_DIR="${STATE_DIR:-$HOME/.ops-agent}"
MEM_FILE="$STATE_DIR/incidents.md"

if [ $# -lt 2 ]; then
  echo "사용법: bash resolve.sh <사건명|지문> \"<해결 방법 한 줄>\""
  echo ""
  echo "최근 사건 (참고):"
  tail -n 10 "$MEM_FILE" 2>/dev/null || echo "  (기억 파일이 아직 없습니다: $MEM_FILE)"
  exit 1
fi

TARGET="$1"; shift
METHOD="$*"

mkdir -p "$STATE_DIR"
echo "- [조치기록] ${TARGET} — ${METHOD} (기록: $(whoami), $(date '+%F %H:%M'))" >> "$MEM_FILE"

echo "기록됐습니다:"
tail -n 1 "$MEM_FILE"
echo ""
echo "이 사건과 같은 패턴이 재발하면 에이전트가 이 방법을 조치 후보로 인용합니다."
