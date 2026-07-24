from fastapi import FastAPI
from pydantic import BaseModel
from datetime import datetime

app = FastAPI(title="Smart Helmet Backend")


class CrashAlert(BaseModel):
    riderId: str
    latitude: float
    longitude: float
    alcoholDetected: bool
    timestamp: datetime


@app.post("/api/crash-alert")
async def receive_crash_alert(alert: CrashAlert):
    # For now just log to console; here you could add DB/email/SMS logic
    print("Received crash alert:", alert.dict())
    return {"status": "ok", "message": "Crash alert received", "data": alert}


@app.get("/")
async def root():
    return {"status": "ok", "message": "Smart Helmet backend is running"}

