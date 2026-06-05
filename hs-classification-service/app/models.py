from pydantic import BaseModel
from typing import Optional


class ClassificationRequest(BaseModel):
    description: str
    description_en: Optional[str] = None
    category_hint: Optional[str] = None


class ClassificationCandidate(BaseModel):
    hs_code: str
    hs_description: str
    confidence: float


class ClassificationResponse(BaseModel):
    candidates: list[ClassificationCandidate]
    model_version: str
    processing_time_ms: int
