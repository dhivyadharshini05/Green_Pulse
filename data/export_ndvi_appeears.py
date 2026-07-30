"""
GreenPulse - MODIS NDVI Export Script (NASA AppEEARS API)
==========================================================
Requires: pip install requests pandas
Requires: Free NASA Earthdata account (signup at https://urs.earthdata.nasa.gov/)

Usage:
    python export_ndvi_appeears.py
    (prompts for Earthdata username/password or reads from env vars)

This is the most robust approach because AppEEARS handles all tile
mosaicking, QA filtering, and temporal compositing server-side.
"""

import os
import json
import time
import requests
import pandas as pd
from getpass import getpass

API_BASE = "https://appeears.earthdatacloud.nasa.gov/api"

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

def authenticate():
    username = os.environ.get("EARTHDATA_USER") or input("Earthdata username: ")
    password = os.environ.get("EARTHDATA_PASS") or getpass("Earthdata password: ")
    resp = requests.post(f"{API_BASE}/login", auth=(username, password))
    resp.raise_for_status()
    token = resp.json()["token"]
    print("Authenticated successfully.")
    return {"Authorization": f"Bearer {token}"}

def submit_task(headers):
    points = []
    for i, (name, lat, lon) in enumerate(districts):
        points.append({"id": f"d{i:02d}", "longitude": lon, "latitude": lat, "category": name})

    task = {
        "task_name": "GreenPulse_Tamil_Nadu_NDVI",
        "task_type": "point",
        "params": {
            "dates": [
                {"startDate": "01-01-2025", "endDate": "12-31-2026"}
            ],
            "layers": [
                {"product": "MOD13Q1.061", "layer": "_250m_16_days_NDVI"}
            ],
            "coordinates": points
        }
    }
    resp = requests.post(f"{API_BASE}/task", json=task, headers=headers)
    if not resp.ok:
        print(f"Task submission failed: {resp.status_code}")
        print(resp.text[:2000])
    resp.raise_for_status()
    task_id = resp.json()["task_id"]
    print(f"Task submitted: {task_id}")
    return task_id

def poll_task(task_id, headers):
    print("Waiting for AppEEARS to process (1-5 min)...")
    while True:
        resp = requests.get(f"{API_BASE}/task/{task_id}", headers=headers)
        resp.raise_for_status()
        status = resp.json()["status"]
        if status == "done":
            print("Task complete.")
            return
        elif status == "error":
            raise RuntimeError(f"Task failed: {resp.json()}")
        print(f"  Status: {status}...")
        time.sleep(30)

def download_results(task_id, headers):
    resp = requests.get(f"{API_BASE}/bundle/{task_id}", headers=headers)
    resp.raise_for_status()
    files = resp.json().get("files", [])
    csv_file = None
    for f in files:
        if f["file_name"].endswith(".csv"):
            csv_file = f
            break
    if not csv_file:
        raise RuntimeError("No CSV output found")

    file_id = csv_file["file_id"]
    resp = requests.get(f"{API_BASE}/bundle/{task_id}/{file_id}", headers=headers, stream=True)
    resp.raise_for_status()

    output_path = "../backend/src/main/resources/data/ndvi_records.csv"
    with open(output_path, "wb") as f:
        for chunk in resp.iter_content(chunk_size=8192):
            f.write(chunk)
    print(f"Downloaded to {output_path}")
    return output_path

def reshape_csv(path):
    df = pd.read_csv(path)
    print(f"CSV columns: {list(df.columns)}")

    ndvi_col = [c for c in df.columns if "NDVI" in c or "ndvi" in c]
    if not ndvi_col:
        print("No NDVI column found in CSV")
        return

    ndvi_col = ndvi_col[0]
    df = df[df["Date"].notna()]
    df["year"] = pd.to_datetime(df["Date"]).dt.year
    df["month"] = pd.to_datetime(df["Date"]).dt.month

    id_col = "Category" if "Category" in df.columns else "category"
    df.rename(columns={id_col: "district_name", ndvi_col: "ndvi"}, inplace=True)

    output = df.groupby(["district_name", "year", "month"], as_index=False)["ndvi"].mean()
    output["ndvi"] = output["ndvi"].round(4)
    output.sort_values(["district_name", "year", "month"], inplace=True)
    output.to_csv(path, index=False)
    print(f"Reshaped CSV: {len(output)} records for {output['district_name'].nunique()} districts, months per district: ~{len(output)//output['district_name'].nunique()}")

def main():
    print("=" * 60)
    print("GreenPulse - NDVI Export via NASA AppEEARS")
    print("=" * 60)
    print("Requires a free NASA Earthdata account.")
    print("Sign up at: https://urs.earthdata.nasa.gov/users/new")
    print()

    headers = authenticate()
    task_id = submit_task(headers)
    poll_task(task_id, headers)
    path = download_results(task_id, headers)
    reshape_csv(path)
    print("\nDone! Restart the backend to load the data.")

if __name__ == "__main__":
    main()
