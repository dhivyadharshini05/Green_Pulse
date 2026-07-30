# GreenPulse — Real NDVI Data Sourcing

The project currently uses a **seasonal cosine model** as fallback. To use real MODIS MOD13Q1 satellite data:

## Recommended: NASA AppEEARS API (Best Coverage)

Requires a free NASA Earthdata account ([sign up here](https://urs.earthdata.nasa.gov/users/new)).
Uses the same MOD13Q1 product, guaranteed global coverage for all 38 districts.

```bash
pip install requests pandas
python data/export_ndvi_appeears.py
```

At the prompts, enter your Earthdata username and password, or set env vars:
```bash
set EARTHDATA_USER=your_username
set EARTHDATA_PASS=your_password
python data/export_ndvi_appeears.py
```

The script submits a single point-extraction task to NASA servers, waits for
processing (1–5 min), then downloads and reshapes the CSV to
`backend/src/main/resources/data/ndvi_records.csv`. Restart the backend to load.

## Alternative: Google Earth Engine Code Editor

1. Sign up at https://signup.earthengine.google.com/
2. Open https://code.earthengine.google.com/
3. Copy-paste `data/export_ndvi_gee.js` and run it
4. Download the CSV from Google Drive → place at `backend/src/main/resources/data/ndvi_records.csv`
5. Restart the backend

## Alternative: Python + GEE API

```bash
pip install earthengine-api pandas
earthengine authenticate
python data/export_ndvi_python.py
```

## Fallback

Until real data is loaded, the backend uses a seasonal cosine model
calibrated to realistic NDVI ranges per district (e.g., Nilgiris ~0.78,
Ramanathapuram ~0.31). This gives realistic trends and alerts for demo.
