import json
from sentence_transformers import SentenceTransformer
from qdrant_client import QdrantClient
from qdrant_client.models import Distance, VectorParams, PointStruct
from tqdm import tqdm

MODEL_NAME = "paraphrase-multilingual-mpnet-base-v2"
COLLECTION = "emails"
VECTOR_SIZE = 768
CHECKPOINT_FILE = "indexed_count.txt"

model = SentenceTransformer(MODEL_NAME)
qdrant = QdrantClient(path="./qdrant_db")

def get_checkpoint():
    try:
        return int(open(CHECKPOINT_FILE).read())
    except:
        return 0

def save_checkpoint(n):
    open(CHECKPOINT_FILE, "w").write(str(n))

def main():
    if COLLECTION not in [c.name for c in qdrant.get_collections().collections]:
        qdrant.create_collection(
            COLLECTION,
            vectors_config=VectorParams(size=VECTOR_SIZE, distance=Distance.COSINE)
        )

    with open("parsed_emails.json", encoding="utf-8") as f:
        emails = json.load(f)

    start = get_checkpoint()
    print(f"총 {len(emails)}건 중 {start}번부터 시작")

    batch = []
    for i in tqdm(range(start, len(emails))):
        e = emails[i]
        text = f"{'[발신]' if e['is_sent'] else '[수신]'} 제목: {e['subject']}\n내용: {e['body']}"
        batch.append((i, text, e))

        if len(batch) >= 64:
            vectors = model.encode([b[1] for b in batch], batch_size=64).tolist()
            points = [PointStruct(id=b[0], vector=v, payload=b[2]) for b, v in zip(batch, vectors)]
            qdrant.upsert(COLLECTION, points=points)
            save_checkpoint(i + 1)
            batch = []

    if batch:
        vectors = model.encode([b[1] for b in batch]).tolist()
        points = [PointStruct(id=b[0], vector=v, payload=b[2]) for b, v in zip(batch, vectors)]
        qdrant.upsert(COLLECTION, points=points)
        save_checkpoint(len(emails))

    print(f"인덱싱 완료! 총 {len(emails)}건 저장됨")

if __name__ == "__main__":
    main()
