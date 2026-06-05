from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    redis_url: str = "redis://localhost:6379/1"
    model_name: str = "paraphrase-multilingual-MiniLM-L12-v2"
    top_n: int = 5
    min_confidence: float = 0.3
    hs_data_path: str = "data/hs_codes.csv"

    class Config:
        env_prefix = "HS_"
        env_file = ".env"


settings = Settings()
