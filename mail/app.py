import streamlit as st
from sentence_transformers import SentenceTransformer
from qdrant_client import QdrantClient
import anthropic
import os
from dotenv import load_dotenv

load_dotenv()

@st.cache_resource
def load_resources():
    model = SentenceTransformer("paraphrase-multilingual-mpnet-base-v2")
    qdrant = QdrantClient(path="./qdrant_db")
    client = anthropic.Anthropic(api_key=os.getenv("ANTHROPIC_API_KEY"))
    return model, qdrant, client

model, qdrant, claude = load_resources()

st.title("AI 메일 도우미")
st.caption("자연어로 질문하면 관련 메일을 찾아 답변합니다.")

query = st.text_input("질문 입력", placeholder="A사 납품 지연 건 어떻게 처리했어?")
top_k = st.slider("참고 메일 수", 3, 10, 5)

if query:
    with st.spinner("관련 메일 검색 중..."):
        vec = model.encode(query).tolist()
        hits = qdrant.query_points("emails", query=vec, limit=top_k).points

    context = ""
    mail_hits = [h for h in hits if h.payload.get("source") != "memo"]
    memo_hits = [h for h in hits if h.payload.get("source") == "memo"]

    if memo_hits:
        st.subheader(f"관련 메모 {len(memo_hits)}건")
        for hit in memo_hits:
            p = hit.payload
            with st.expander(f"📝 {p['date']} | {p['title']}"):
                st.write(p["content"])
            context += f"\n[메모] {p['date']} | 제목: {p['title']}\n{p['content']}\n---"

    if mail_hits:
        st.subheader(f"관련 메일 {len(mail_hits)}건")
        for hit in mail_hits:
            p = hit.payload
            tag = "📤 발신" if p.get("is_sent") else "📥 수신"
            with st.expander(f"{tag} | {p['date'][:10]} | {p['subject']}"):
                st.write(f"**From:** {p['from']}  **To:** {p['to']}")
                st.write(p["body"][:500])
            context += f"\n[{'발신' if p.get('is_sent') else '수신'}] {p['date'][:10]} | 제목: {p['subject']}\n{p['body'][:800]}\n---"

    st.subheader("AI 분석")
    with st.spinner("Claude 분석 중..."):
        response = claude.messages.create(
            model="claude-sonnet-4-6",
            max_tokens=1000,
            messages=[{
                "role": "user",
                "content": f"""다음은 퇴사자의 메일 기록과 운영 메모입니다. 질문에 답해주세요.

[참고 자료]
{context}

[질문]
{query}

메일과 메모 내용을 근거로 구체적으로 답변해주세요."""
            }]
        )
    st.write(response.content[0].text)
