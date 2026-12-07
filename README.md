# Somaliland Weather Intelligence (SWI)

A runnable open-source-first Web GIS starter application for Somaliland weather monitoring.

## Included
- React + TypeScript + Vite frontend
- MapLibre interactive map with click-to-query
- FastAPI backend
- Open-Meteo forecast adapter (no API key; free API terms apply)
- Weather variables: precipitation, temperature, wind, humidity, cloud cover
- Forecast date selector, map layer selector, location query, charts and data provenance
- Docker Compose deployment
- PDF-ready printable bulletin view (browser print to PDF)

## Important data and licensing note
The default live-data adapter calls the public Open-Meteo API. Its free API has usage and non-commercial restrictions; review https://open-meteo.com/en/terms before public/commercial deployment. The application is open-source, but that does not make every external dataset or API unrestricted.

The default map uses OpenStreetMap raster tiles with attribution. Follow the tile usage policy and do not bulk-download or prefetch tiles: https://operations.osmfoundation.org/policies/tiles/.
For production, self-host a legally sourced basemap (for example OSM-derived PMTiles) and add ECMWF/NOAA/CHIRPS/ERA5 ingestion adapters under `backend/app/providers/`.

No administrative boundaries are bundled because authoritative Somaliland district boundaries must be sourced and verified before publication. The map is a geographic exploration/forecast query map, not an official boundary map.

## Run locally with Docker
```bash
docker compose up --build
```
Open http://localhost:8080

API docs: http://localhost:8000/docs
Health: http://localhost:8000/api/v1/health

## Run without Docker
Backend:
```bash
cd backend
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Frontend:
```bash
cd frontend
npm install
npm run dev
```
Set `VITE_API_BASE=http://localhost:8000` in `frontend/.env` if needed.

## Configuration
Backend environment:
- `OPEN_METEO_BASE_URL` default `https://api.open-meteo.com/v1/forecast`
- `CORS_ORIGINS` default `http://localhost:5173,http://localhost:8080`

Frontend environment:
- `VITE_API_BASE` default `http://localhost:8000`
- `VITE_TILE_URL` default OSM standard raster tile URL

## Production roadmap
1. Replace demo API adapter with ECMWF Open Data and NOAA GFS adapters.
2. Add validated admin boundaries with source/license metadata.
3. Add CHIRPS and ERA5 historical raster ingestion.
4. Add COG storage + TiTiler for gridded raster layers.
5. Add verified weather station observations and forecast verification.
6. Add authenticated admin publishing and scheduled bulletin generation.
