import win32com.client
import json

PST_PATH = r"C:\Users\gcgn\IdeaProjects\ailis\mail\file\backup.pst"
OUTPUT = "parsed_emails.json"

SENT_FOLDERS = {"보낸 편지함", "Sent Items", "Sent"}

# 인덱싱 불필요한 폴더 (메일 내용 없거나 스팸/시스템 폴더)
SKIP_FOLDERS = {
    "지운 편지함",          # 휴지통
    "보낼 편지함",          # 임시발송
    "임시 보관함",
    "작업",
    "일정", "한국의 공휴일", "생일",   # 캘린더
    "대화 내용", "팀 채팅",
    "연락처", "회사", "PeopleCentricConversation Buddies",
    "Organizational Contacts", "Recipient Cache", "GAL Contacts",
    "ExternalContacts",
    "{A9E2BC46-B3A0-4243-B315-60D991004455}",
    "{06967759-274D-40B2-A3EB-D7F9E73727D7}",
    "파일",
    "정크 메일",            # 스팸
    "업무 일지", "메모",
    "Conversation Action Settings",
    "Yammer 루트", "아웃바운드", "인바운드", "피드",
    "동기화 문제", "충돌", "로컬 오류", "서버 오류",
    "RSS 피드",
    "빠른 단계 설정",
    "Social Activity Notifications",
    "EventCheckPoints",
}

def extract_folder(folder, results):
    if folder.Name in SKIP_FOLDERS:
        print(f"  폴더 건너뜀: {folder.Name}")
        return

    is_sent = folder.Name in SENT_FOLDERS
    print(f"  폴더 읽는 중: {folder.Name} ...")
    try:
        for item in folder.Items:
            if item.Class != 43:  # olMail만
                continue
            try:
                results.append({
                    "conversation_id": str(item.ConversationID),
                    "is_sent": is_sent,
                    "folder": folder.Name,
                    "date": str(item.ReceivedTime),
                    "from": str(item.SenderEmailAddress),
                    "to": str(item.To),
                    "subject": str(item.Subject),
                    "body": str(item.Body)[:3000],
                })
            except:
                pass
    except:
        pass

    for subfolder in folder.Folders:
        extract_folder(subfolder, results)

def print_folders(folder, depth=0):
    print("  " * depth + f"[{folder.Name}] ({folder.Items.Count}건)")
    for sub in folder.Folders:
        print_folders(sub, depth + 1)

def main():
    print("Outlook 연결 중...")
    try:
        outlook = win32com.client.GetActiveObject("Outlook.Application")
        print("실행 중인 Outlook 연결 완료")
    except:
        outlook = win32com.client.Dispatch("Outlook.Application")
        print("Outlook 새로 실행 완료")
    ns = outlook.GetNamespace("MAPI")
    print("폴더 목록 확인 중...")

    root = None
    for i in range(1, ns.Folders.Count + 1):
        try:
            folder = ns.Folders.Item(i)
            print(f"  폴더 {i}: {folder.Name}")
            if folder.Name not in ("jswon25@gccorp.com",):
                root = folder
                print(f"  → PST 루트 폴더 발견: {folder.Name}")
                break
        except Exception as e:
            print(f"  폴더 {i} 접근 실패: {e}")

    if root is None:
        print("PST 폴더를 찾지 못했습니다.")
        return

    print("\n=== PST 폴더 구조 ===")
    print_folders(root)
    print("=====================\n")

    results = []
    extract_folder(root, results)

    with open(OUTPUT, "w", encoding="utf-8") as f:
        json.dump(results, f, ensure_ascii=False, indent=2)

    sent = sum(1 for r in results if r["is_sent"])
    print(f"완료: 총 {len(results)}건 (수신 {len(results)-sent}, 발신 {sent})")
    print(f"저장: {OUTPUT}")

if __name__ == "__main__":
    main()
