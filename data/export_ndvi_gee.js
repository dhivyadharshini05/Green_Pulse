// ============================================================
// GreenPulse - MODIS MOD13Q1 NDVI Export Script
// Run this in Google Earth Engine Code Editor (code.earthengine.google.com)
// Exports monthly mean NDVI for all 38 Tamil Nadu districts (2025-2026)
// ============================================================

// --- 1. Define Tamil Nadu districts with their bounding coordinates ---
// Using centroid points for zonal statistics
var districts = ee.FeatureCollection([
  ee.Feature(ee.Geometry.Point(79.0770, 11.1380), {name: 'Ariyalur'}),
  ee.Feature(ee.Geometry.Point(79.9800, 12.6900), {name: 'Chengalpattu'}),
  ee.Feature(ee.Geometry.Point(80.2707, 13.0827), {name: 'Chennai'}),
  ee.Feature(ee.Geometry.Point(76.9558, 11.0168), {name: 'Coimbatore'}),
  ee.Feature(ee.Geometry.Point(79.7700, 11.7440), {name: 'Cuddalore'}),
  ee.Feature(ee.Geometry.Point(78.1600, 12.1270), {name: 'Dharmapuri'}),
  ee.Feature(ee.Geometry.Point(77.9700, 10.3620), {name: 'Dindigul'}),
  ee.Feature(ee.Geometry.Point(77.7170, 11.3410), {name: 'Erode'}),
  ee.Feature(ee.Geometry.Point(78.9600, 11.7500), {name: 'Kallakurichi'}),
  ee.Feature(ee.Geometry.Point(79.7100, 12.8300), {name: 'Kanchipuram'}),
  ee.Feature(ee.Geometry.Point(77.5380, 8.0880),  {name: 'Kanyakumari'}),
  ee.Feature(ee.Geometry.Point(78.0770, 10.9570), {name: 'Karur'}),
  ee.Feature(ee.Geometry.Point(78.2100, 12.5200), {name: 'Krishnagiri'}),
  ee.Feature(ee.Geometry.Point(78.1198, 9.9252),  {name: 'Madurai'}),
  ee.Feature(ee.Geometry.Point(79.6500, 11.1000), {name: 'Mayiladuthurai'}),
  ee.Feature(ee.Geometry.Point(79.8400, 10.7650), {name: 'Nagapattinam'}),
  ee.Feature(ee.Geometry.Point(78.1600, 11.2200), {name: 'Namakkal'}),
  ee.Feature(ee.Geometry.Point(76.7000, 11.4100), {name: 'Nilgiris'}),
  ee.Feature(ee.Geometry.Point(78.8800, 11.2300), {name: 'Perambalur'}),
  ee.Feature(ee.Geometry.Point(78.8200, 10.3800), {name: 'Pudukkottai'}),
  ee.Feature(ee.Geometry.Point(78.8400, 9.3700),  {name: 'Ramanathapuram'}),
  ee.Feature(ee.Geometry.Point(79.3400, 12.9300), {name: 'Ranipet'}),
  ee.Feature(ee.Geometry.Point(78.1600, 11.6500), {name: 'Salem'}),
  ee.Feature(ee.Geometry.Point(78.4800, 9.8500),  {name: 'Sivaganga'}),
  ee.Feature(ee.Geometry.Point(77.3100, 8.9600),  {name: 'Tenkasi'}),
  ee.Feature(ee.Geometry.Point(79.1370, 10.7860), {name: 'Thanjavur'}),
  ee.Feature(ee.Geometry.Point(77.4800, 10.0100), {name: 'Theni'}),
  ee.Feature(ee.Geometry.Point(78.7047, 10.7905), {name: 'Tiruchirappalli'}),
  ee.Feature(ee.Geometry.Point(77.7567, 8.7139),  {name: 'Tirunelveli'}),
  ee.Feature(ee.Geometry.Point(78.5700, 12.5000), {name: 'Tirupathur'}),
  ee.Feature(ee.Geometry.Point(77.3400, 11.1100), {name: 'Tiruppur'}),
  ee.Feature(ee.Geometry.Point(79.9100, 13.1400), {name: 'Tiruvallur'}),
  ee.Feature(ee.Geometry.Point(79.0700, 12.2200), {name: 'Tiruvannamalai'}),
  ee.Feature(ee.Geometry.Point(79.6500, 10.7700), {name: 'Tiruvarur'}),
  ee.Feature(ee.Geometry.Point(78.1400, 8.8100),  {name: 'Thoothukudi'}),
  ee.Feature(ee.Geometry.Point(79.1300, 12.9200), {name: 'Vellore'}),
  ee.Feature(ee.Geometry.Point(79.4900, 11.9400), {name: 'Villupuram'}),
  ee.Feature(ee.Geometry.Point(77.9600, 9.5800),  {name: 'Virudhunagar'})
]);

// --- 2. Load Tamil Nadu boundary for spatial filtering ---
var tn = ee.FeatureCollection('FAO/GAUL/2015/level1')
  .filter(ee.Filter.eq('ADM1_NAME', 'Tamil Nadu'));

// --- 3. Load MODIS MOD13Q1 NDVI data ---
var modis = ee.ImageCollection('MODIS/061/MOD13Q1')
  .filterBounds(tn)
  .filterDate('2025-01-01', '2026-12-31')
  .select('NDVI');

// --- 4. Function to get monthly mean NDVI ---
function getMonthlyNDVI(year, month) {
  var start = ee.Date.fromYMD(year, month, 1);
  var end = start.advance(1, 'month');
  var monthly = modis.filterDate(start, end).mean();
  return monthly.set('year', year).set('month', month);
}

// --- 5. Generate monthly composites ---
var months = ee.List.sequence(1, 12);
var years = ee.List([2025, 2026]);

var monthlyImages = years.map(function(y) {
  return months.map(function(m) {
    return getMonthlyNDVI(y, m);
  });
}).flatten();

var monthlyCol = ee.ImageCollection.fromImages(monthlyImages);

// --- 6. Extract NDVI values for each district ---
var extractValues = monthlyCol.map(function(img) {
  var year = img.get('year');
  var month = img.get('month');
  var stats = img.reduceRegions({
    collection: districts,
    reducer: ee.Reducer.mean(),
    scale: 250
  });
  return stats.map(function(f) {
    return f.set('year', year).set('month', month);
  });
});

var flatResults = extractValues.flatten();

// --- 7. Export to Google Drive as CSV ---
Export.table.toDrive({
  collection: flatResults,
  description: 'Tamil_Nadu_NDVI_2025_2026',
  folder: 'GreenPulse',
  fileNamePrefix: 'tamil_nadu_ndvi',
  fileFormat: 'CSV',
  selectors: ['name', 'year', 'month', 'mean']
});

// --- 8. Also print preview ---
print('Preview (first 20 rows):', flatResults.limit(20));

// ============================================================
// After export:
// 1. Download CSV from Google Drive
// 2. Place it at: backend/src/main/resources/data/ndvi_records.csv
// 3. The backend CSV loader will import it automatically
// ============================================================
