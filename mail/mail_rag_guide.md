# 메일 RAG 파이프라인 구축 가이드

## 전체 구조
```
[회사 아웃룩] → .eml 파일 내보내기
      ↓
[Step 1] 메일 파싱 (parse_emails.py)
      ↓
[Step 2] 임베딩 + 벡터 DB 저장 (index_emails.py)
      ↓
[Step 3] 검색 + Claude API 대응 (search_and_reply.py)
```

---

## 환경 준비

### 1. Python 설치 확인
```bash
python --version  # 3.10 이상 권장
```

### 2. 패키지 설치
```bash
pip install qdrant-client openai anthropic mailparser python-dotenv tqdm
```

### 3. 폴더 구조 만들기
```
mail-rag/
├── .env                  # API 키 저장
├── emails/               # .eml 파일 여기에
├── parse_emails.py
├── index_emails.py
└── search_and_reply.py
```

### 4. .env 파일 작성
```
ANTHROPIC_API_KEY=sk-ant-xxxxxxxx
OPENAI_API_KEY=sk-xxxxxxxx        # 임베딩용
```

---

## Step 1: 메일 파싱 (parse_emails.py)

```python
import os
import json
import mailparser
from pathlib import Path

EMAIL_DIR = "./emails"
OUTPUT_FILE = "./parsed_emails.json"

def parse_all_emails():
    results = []
    eml_files = list(Path(EMAIL_DIR).glob("**/*.eml"))
    print(f"총 {len(eml_files)}개 메일 파싱 시작...")

    for i, eml_path in enumerate(eml_files):
        try:
            mail = mailparser.parse_from_file(str(eml_path))
            results.append({
                "id": str(eml_path),
                "date": str(mail.date),
                "from": mail.from_,
                "to": mail.to,
                "subject": mail.subject,
                "body": mail.body[:3000],  # 너무 길면 앞 3000자만
            })
            if (i + 1) % 100 == 0:
                print(f"  {i + 1}/{len(eml_files)} 완료")
        except Exception as e:
            print(f"  오류: {eml_path} - {e}")

    with open(OUTPUT_FILE, "w", encoding="utf-8") as f:
        json.dump(results, f, ensure_ascii=False, indent=2)

    print(f"파싱 완료 → {OUTPUT_FILE}")

if __name__ == "__main__":
    parse_all_emails()
```

**실행:**
```bash
python parse_emails.py
```

---

## Step 2: 임베딩 + Qdrant 저장 (index_emails.py)

```python
import json
import os
from openai import OpenAI
from qdrant_client import QdrantClient
from qdrant_client.models import Distance, VectorParams, PointStruct
from dotenv import load_dotenv
from tqdm import tqdm

load_dotenv()

openai_client = OpenAI(api_key=os.getenv("OPENAI_API_KEY"))
qdrant = QdrantClient(path="./qdrant_db")  # 로컬 저장

COLLECTION_NAME = "emails"
VECTOR_SIZE = 1536  # text-embedding-3-small 차원

def get_embedding(text: str) -> list[float]:
    response = openai_client.embeddings.create(
        model="text-embedding-3-small",
        input=text[:8000]  # 토큰 제한
    )
    return response.data[0].embedding

def index_emails():
    # 컬렉션 생성 (이미 있으면 스킵)
    existing = [c.name for c in qdrant.get_collections().collections]
    if COLLECTION_NAME not in existing:
        qdrant.create_collection(
            collection_name=COLLECTION_NAME,
            vectors_config=VectorParams(size=VECTOR_SIZE, distance=Distance.COSINE)
        )

    with open("./parsed_emails.json", encoding="utf-8") as f:
        emails = json.load(f)

    print(f"총 {len(emails)}개 임베딩 시작...")
    batch_size = 50
    points = []

    for i, email in enumerate(tqdm(emails)):
        # 임베딩할 텍스트: 제목 + 본문
        text = f"제목: {email['subject']}\n발신: {email['from']}\n내용: {email['body']}"

        embedding = get_embedding(text)
        points.append(PointStruct(
            id=i,
            vector=embedding,
            payload=email
        ))

        # 배치 업로드
        if len(points) >= batch_size:
            qdrant.upsert(collection_name=COLLECTION_NAME, points=points)
            points = []

    # 남은 것 업로드
    if points:
        qdrant.upsert(collection_name=COLLECTION_NAME, points=points)

    print(f"인덱싱 완료! 총 {len(emails)}개 저장됨")

if __name__ == "__main__":
    index_emails()
```

**실행:**
```bash
python index_emails.py
```
⚠️ 수만 건이면 시간 걸림. 중간에 끊겨도 괜찮게 나중에 체크포인트 추가 가능.

---

## Step 3: 검색 + Claude 대응 (search_and_reply.py)

```python
import os
from openai import OpenAI
from qdrant_client import QdrantClient
from anthropic import Anthropic
from dotenv import load_dotenv

load_dotenv()

openai_client = OpenAI(api_key=os.getenv("OPENAI_API_KEY"))
qdrant = QdrantClient(path="./qdrant_db")
anthropic_client = Anthropic(api_key=os.getenv("ANTHROPIC_API_KEY"))

COLLECTION_NAME = "emails"

def get_embedding(text: str) -> list[float]:
    response = openai_client.embeddings.create(
        model="text-embedding-3-small",
        input=text
    )
    return response.data[0].embedding

def search_emails(query: str, top_k: int = 5) -> list[dict]:
    embedding = get_embedding(query)
    results = qdrant.search(
        collection_name=COLLECTION_NAME,
        query_vector=embedding,
        limit=top_k
    )
    return [r.payload for r in results]

def generate_response(query: str, related_emails: list[dict]) -> str:
    # 관련 메일 컨텍스트 구성
    context = ""
    for i, email in enumerate(related_emails, 1):
        context += f"""
--- 관련 메일 {i} ---
날짜: {email.get('date', '')}
발신: {email.get('from', '')}
제목: {email.get('subject', '')}
내용: {email.get('body', '')[:1000]}
"""

    prompt = f"""당신은 운영 업무 담당자입니다. 아래 과거 메일 히스토리를 참고하여 문의에 대응해주세요.

[과거 관련 메일]
{context}

[현재 문의]
{query}

위 메일 히스토리를 참고하여 적절한 대응 방안을 제시해주세요.
"""

    response = anthropic_client.messages.create(
        model="claude-sonnet-4-20250514",
        max_tokens=1000,
        messages=[{"role": "user", "content": prompt}]
    )
    return response.content[0].text

def main():
    print("=== 메일 RAG 대응 시스템 ===")
    print("종료하려면 'quit' 입력\n")

    while True:
        query = input("문의 내용 입력: ").strip()
        if query.lower() == "quit":
            break
        if not query:
            continue

        print("\n관련 메일 검색 중...")
        related = search_emails(query, top_k=5)
        print(f"관련 메일 {len(related)}개 발견\n")

        print("Claude 대응 생성 중...")
        response = generate_response(query, related)
        print(f"\n[대응 방안]\n{response}\n")
        print("-" * 50)

if __name__ == "__main__":
    main()
```

**실행:**
```bash
python search_and_reply.py
```

---

## 아웃룩에서 .eml 파일 내보내는 법

1. 아웃룩 열기
2. 내보낼 메일 폴더 선택
3. `파일 → 열기 및 내보내기 → 가져오기/내보내기`
4. **"파일로 내보내기"** 선택
5. **.eml 형식** 또는 폴더 드래그앤드롭으로 저장

> 💡 대량 내보내기는 폴더를 선택해서 드래그앤드롭으로 바탕화면에 떨구는 게 제일 빠름

---

## 실행 순서 요약

```bash
# 1. 패키지 설치
pip install qdrant-client openai anthropic mailparser python-dotenv tqdm

# 2. .env 파일에 API 키 입력

# 3. emails/ 폴더에 .eml 파일 넣기

# 4. 순서대로 실행
python parse_emails.py      # 파싱
python index_emails.py      # 인덱싱 (시간 걸림)
python search_and_reply.py  # 대응 시스템 실행
```

---

## 나중에 추가할 수 있는 것들

- [ ] 날짜 필터링 (최근 1년치만 검색)
- [ ] 발신자 필터링
- [ ] 웹 UI (Streamlit으로 간단하게)
- [ ] 인덱싱 체크포인트 (중간에 끊겨도 이어서)
- [ ] 답장 자동 초안 생성
