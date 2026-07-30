"""
GreenPulse - MODIS NDVI Export Script (Python + Google Earth Engine)
====================================================================
Requires: pip install earthengine-api pandas

1. Sign up for GEE: https://earthengine.google.com/signup/
2. Authenticate: earthengine authenticate
3. Run: python export_ndvi_python.py
4. Copy the output CSV to: backend/src/main/resources/data/ndvi_records.csv
"""

import ee
import pandas as pd
import time

ee.Initialize()

# Tamil Nadu districts with centroid coordinates
districts = [
    ("Ariyalur", 11.1380, 79.0770),
    ("Chengalpattu", 12.6900, 79.9800),
    ("Chennai", 13.0827, 80.2707),
    ("Coimbatore", 11.0168, 76.9558),
    ("Cuddalore", 11.7440, 79.7700),
    ("Dharmapuri", 12.1270, 78.1600),
    ("Dindigul", 10.3620, 77.9700),
    ("Erode", 11.3410, 77.7170),
    ("Kallakurichi", 11.7500, 78.9600),
    ("Kanchipuram", 12.8300, 79.7100),
    ("Kanyakumari", 8.0880, 77.5380),
    ("Karur", 10.9570, 78.0770),
    ("Krishnagiri", 12.5200, 78.2100),
    ("Madurai", 9.9252, 78.1198),
    ("Mayiladuthurai", 11.1000, 79.6500),
    ("Nagapattinam", 10.7650, 79.8400),
    ("Namakkal", 11.2200, 78.1600),
    ("Nilgiris", 11.4100, 76.7000),
    ("Perambalur", 11.2300, 78.8800),
    ("Pudukkottai", 10.3800, 78.8200),
    ("Ramanathapuram", 9.3700, 78.8400),
    ("Ranipet", 12.9300, 79.3400),
    ("Salem", 11.6500, 78.1600),
    ("Sivaganga", 9.8500, 78.4800),
    ("Tenkasi", 8.9600, 77.3100),
    ("Thanjavur", 10.7860, 79.1370),
    ("Theni", 10.0100, 77.4800),
    ("Tiruchirappalli", 10.7905, 78.7047),
    ("Tirunelveli", 8.7139, 77.7567),
    ("Tirupathur", 12.5000, 78.5700),
    ("Tiruppur", 11.1100, 77.3400),
    ("Tiruvallur", 13.1400, 79.9100),
    ("Tiruvannamalai", 12.2200, 79.0700),
    ("Tiruvarur", 10.7700, 79.6500),
    ("Thoothukudi", 8.8100, 78.1400),
    ("Vellore", 12.9200, 79.1300),
    ("Villupuram", 11.9400, 79.4900),
    ("Virudhunagar", 9.5800, 77.9600),
]

# Load MODIS MOD13Q1
modis = (ee.ImageCollection("MODIS/061/MOD13Q1")
    .filterDate("2025-01-01", "2026-12-31")
    .select("NDVI"))

rows = []

for name, lat, lon in districts:
    point = ee.Geometry.Point(lon, lat)
    
    for year in [2025, 2026]:
        for month in range(1, 13):
            start = ee.Date.fromYMD(year, month, 1)
            end = start.advance(1, "month")
            
            monthly = modis.filterDate(start, end).mean()
            ndvi = monthly.reduceRegion(
                reducer=ee.Reducer.mean(),
                geometry=point,
                scale=250
            ).get("NDVI").getInfo()
            
            if ndvi is not None:
                rows.append({"district_name": name, "year": year, 
                            "month": month, "ndvi": round(ndvi, 4)})
            print(f"{name} {year}-{month:02d}: {ndvi}")
            time.sleep(0.1)  # avoid rate limiting

df = pd.DataFrame(rows)

# Save directly to the path the backend expects
output_path = "../backend/src/main/resources/data/ndvi_records.csv"
df.to_csv(output_path, index=False)
print(f"\nExported {len(rows)} records to {output_path}")
print("Restart the backend app to load the data.")
