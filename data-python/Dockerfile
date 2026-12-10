FROM python:3.12-slim

WORKDIR /app

COPY requirements-docker.txt .
RUN pip install --no-cache-dir -r requirements-docker.txt

COPY main.py .
COPY data ./data

# Lê DATABASE_URL e CSV_PATH do ambiente (definidos no docker-compose.yml)
CMD ["python", "main.py"]
