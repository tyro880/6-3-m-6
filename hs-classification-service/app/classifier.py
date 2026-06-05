import time
import hashlib
import json
import numpy as np
from typing import Optional

from sentence_transformers import SentenceTransformer
from sklearn.metrics.pairwise import cosine_similarity

from .config import settings
from .hs_data_loader import hs_data_loader
from .models import ClassificationCandidate


class HsClassifier:
    def __init__(self):
        self.model: Optional[SentenceTransformer] = None
        self.hs_embeddings: Optional[np.ndarray] = None
        self.hs_data = None
        self._initialized = False

    def initialize(self):
        if self._initialized:
            return

        self.model = SentenceTransformer(settings.model_name)
        self.hs_data = hs_data_loader.load()

        descriptions = []
        for _, row in self.hs_data.iterrows():
            text = row.get("description_cn", "")
            en_text = row.get("description_en", "")
            if en_text:
                text = f"{text} {en_text}"
            descriptions.append(text)

        self.hs_embeddings = self.model.encode(descriptions, show_progress_bar=False)
        self._initialized = True

    def classify(
        self,
        description: str,
        description_en: Optional[str] = None,
        category_hint: Optional[str] = None,
    ) -> list[ClassificationCandidate]:
        self.initialize()

        query = description
        if description_en:
            query = f"{description} {description_en}"
        if category_hint:
            query = f"{query} {category_hint}"

        query_embedding = self.model.encode([query], show_progress_bar=False)
        similarities = cosine_similarity(query_embedding, self.hs_embeddings)[0]

        top_indices = np.argsort(similarities)[::-1][: settings.top_n]

        candidates = []
        for idx in top_indices:
            confidence = float(similarities[idx])
            if confidence < settings.min_confidence:
                continue

            row = self.hs_data.iloc[idx]
            hs_desc = row.get("description_cn", "")
            en_desc = row.get("description_en", "")
            if en_desc:
                hs_desc = f"{hs_desc} ({en_desc})"

            candidates.append(
                ClassificationCandidate(
                    hs_code=row["hs_code"],
                    hs_description=hs_desc,
                    confidence=round(confidence, 4),
                )
            )

        return candidates

    @property
    def model_version(self) -> str:
        return f"{settings.model_name}:v1"


classifier = HsClassifier()
