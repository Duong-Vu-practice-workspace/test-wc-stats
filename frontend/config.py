import os
from dotenv import load_dotenv

# Load .env from project root (only when not in Docker)
if not os.getenv("BACKEND_URL"):
    env_path = os.path.join(os.path.dirname(__file__), "..", "..", ".env")
    if os.path.exists(env_path):
        load_dotenv(env_path)

BACKEND_URL = os.getenv("BACKEND_URL", "http://localhost:8080/api")
DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://neondb_owner:npg_O5hacGlT2wej@ep-cool-wind-ai3rhnb8-pooler.c-4.us-east-1.aws.neon.tech/neondb?sslmode=require")
