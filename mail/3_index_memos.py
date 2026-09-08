import json
from sentence_transformers import SentenceTransformer
from qdrant_client import QdrantClient
from qdrant_client.models import Distance, VectorParams, PointStruct

MODEL_NAME = "paraphrase-multilingual-mpnet-base-v2"
COLLECTION = "emails"
VECTOR_SIZE = 768
MEMO_ID_OFFSET = 10_000_000  # 메일 ID와 충돌 방지

model = SentenceTransformer(MODEL_NAME)
qdrant = QdrantClient(path="./qdrant_db")

def main():
    if COLLECTION not in [c.name for c in qdrant.get_collections().collections]:
        qdrant.create_collection(
            COLLECTION,
            vectors_config=VectorParams(size=VECTOR_SIZE, distance=Distance.COSINE)
        )

    with open("memos.json", encoding="utf-8") as f:
        memos = json.load(f)

    points = []
    for i, memo in enumerate(memos):
        text = f"[메모] 제목: {memo['title']}\n내용: {memo['content']}"
        vector = model.encode(text).tolist()
        points.append(PointStruct(
            id=MEMO_ID_OFFSET + i,
            vector=vector,
            payload={
                "source": "memo",
                "date": memo["date"],
                "title": memo["title"],
                "content": memo["content"],
            }
        ))

    qdrant.upsert(COLLECTION, points=points)
    print(f"메모 {len(points)}건 인덱싱 완료")

if __name__ == "__main__":
    main()
