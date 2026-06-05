import time

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from .models import ClassificationRequest, ClassificationResponse
from .classifier import classifier

app = FastAPI(title="HS Code Classification Service", version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.on_event("startup")
async def startup_event():
    classifier.initialize()


@app.get("/health")
async def health():
    return {"status": "healthy", "model_loaded": classifier._initialized}


@app.post("/api/classify", response_model=ClassificationResponse)
async def classify(request: ClassificationRequest):
    start = time.time()

    candidates = classifier.classify(
        description=request.description,
        description_en=request.description_en,
        category_hint=request.category_hint,
    )

    processing_time_ms = int((time.time() - start) * 1000)

    return ClassificationResponse(
        candidates=candidates,
        model_version=classifier.model_version,
        processing_time_ms=processing_time_ms,
    )
