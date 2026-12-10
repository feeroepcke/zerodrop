FROM python:3.12-slim

WORKDIR /app

ENV PYTHONUNBUFFERED=1

COPY requirements-docker.txt .

RUN --mount=type=cache,target=/root/.cache/pip \
    pip install \
    --index-url https://pypi.org/simple \
    --extra-index-url https://pypi.tuna.tsinghua.edu.cn/simple \
    --timeout 60 \
    --retries 3 \
    --prefer-binary \
    -r requirements-docker.txt

COPY main.py .
COPY data ./data

CMD ["python", "main.py"]
