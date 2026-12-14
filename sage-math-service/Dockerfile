FROM sagemath/sagemath:10.6

WORKDIR /app

COPY requirements.txt ./
RUN sage -pip install --no-cache-dir -r requirements.txt

COPY app/ app/
COPY tests/ tests/

EXPOSE 8000

# PORT is set by hosts such as Render; 8000 otherwise. docker-compose adds --reload for local work.
ENTRYPOINT ["sh", "-c", "exec sage -python -m uvicorn app.main:app --host 0.0.0.0 --port ${PORT:-8000}"]
