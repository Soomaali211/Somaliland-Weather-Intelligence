import os
from datetime import datetime, timezone
from typing import Optional
import httpx
from fastapi import FastAPI, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware

app = FastAPI(
    title="SWI Weather API",
    version="0.1.0",
    description="Somaliland Weather Intelligence API. Forecast values are model estimates, not observations."
)
origins = os.getenv("CORS_ORIGINS", "http://localhost:5173,http://localhost:8080").split(",")
app.add_middleware(
    CORSMiddleware,
    allow_origins=[o.strip() for o in origins],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

BASE = os.getenv("OPEN_METEO_BASE_URL", "https://api.open-meteo.com/v1/forecast")
HOURLY = [
    "temperature_2m", "relative_humidity_2m", "precipitation",
    "wind_speed_10m", "wind_direction_10m", "cloud_cover"
]
DAILY = [
    "temperature_2m_max", "temperature_2m_min", "precipitation_sum",
    "wind_speed_10m_max", "precipitation_probability_max"
]

@app.get("/api/v1/health")
async def health():
    return {"status": "ok", "service": "SWI Weather API", "utc": datetime.now(timezone.utc).isoformat()}

@app.get("/api/v1/weather/forecast")
async def forecast(
    latitude: float = Query(..., ge=-90, le=90),
    longitude: float = Query(..., ge=-180, le=180),
    days: int = Query(7, ge=1, le=16),
    timezone_name: str = Query("auto", alias="timezone")
):
    # Somaliland-focused guardrail; allow a small surrounding margin for coastal locations.
    if not (7.5 <= latitude <= 12.5 and 42.0 <= longitude <= 50.5):
        raise HTTPException(400, "Location is outside the configured Somaliland monitoring area.")
    params = {
        "latitude": latitude,
        "longitude": longitude,
        "forecast_days": days,
        "hourly": ",".join(HOURLY),
        "daily": ",".join(DAILY),
        "timezone": timezone_name,
        "wind_speed_unit": "kmh",
        "precipitation_unit": "mm",
        "temperature_unit": "celsius",
    }
    try:
        async with httpx.AsyncClient(timeout=25) as client:
            response = await client.get(BASE, params=params)
            response.raise_for_status()
            data = response.json()
    except httpx.HTTPError as exc:
        raise HTTPException(502, f"Weather provider unavailable: {type(exc).__name__}")
    return {
        "source": "Open-Meteo",
        "source_url": "https://open-meteo.com/",
        "retrieved_at_utc": datetime.now(timezone.utc).isoformat(),
        "model_note": "Provider-selected forecast model; this response does not expose a guaranteed single-model attribution.",
        "data_type": "forecast",
        "coordinates": {"latitude": latitude, "longitude": longitude},
        "units": data.get("hourly_units", {}),
        "hourly": data.get("hourly", {}),
        "daily": data.get("daily", {}),
    }

@app.get("/api/v1/regions")
async def regions():
    # Not an official boundary dataset. This endpoint intentionally returns no fabricated polygons.
    return {
        "status": "not_configured",
        "message": "Verified administrative boundary data has not yet been installed.",
        "required_fields": ["region_id", "region_name", "district_id", "district_name", "geometry", "source", "license"]
    }
