import React, { useEffect, useRef, useState } from 'react';
import L from 'leaflet';
const tnGeoJSON = '/tamil-nadu-districts.geojson';

function getColor(ndvi) {
  if (ndvi == null) return '#2a3a5c';
  if (ndvi >= 0.70) return '#22c55e';
  if (ndvi >= 0.50) return '#eab308';
  return '#ef4444';
}

function getStyle(district) {
  return {
    fillColor: getColor(district.latestNdvi),
    weight: 1,
    opacity: 1,
    color: '#1a2744',
    fillOpacity: 0.85
  };
}

export default function Heatmap({ districts, onDistrictSelect }) {
  const mapRef = useRef(null);
  const mapInstance = useRef(null);
  const geoLayerRef = useRef(null);
  const [highlightedDistrict, setHighlightedDistrict] = useState(null);

  useEffect(() => {
    if (mapInstance.current) return;

    const map = L.map(mapRef.current, {
      center: [10.8, 78.7],
      zoom: 7,
      zoomControl: false,
      attributionControl: false
    });

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 18,
      attribution: ' GreenPulse | OpenStreetMap'
    }).addTo(map);

    L.control.attribution({ position: 'bottomleft' }).addTo(map);

    mapInstance.current = map;

    return () => {
      map.remove();
      mapInstance.current = null;
    };
  }, []);

  useEffect(() => {
    const map = mapInstance.current;
    if (!map) return;

    if (geoLayerRef.current) {
      map.removeLayer(geoLayerRef.current);
    }

    fetch(tnGeoJSON)
      .then(r => r.json())
      .then(geojsonData => {
        const districtMap = {};
        districts.forEach(d => {
          districtMap[d.districtName.toLowerCase()] = d;
        });

        const layer = L.geoJSON(geojsonData, {
          style: feature => {
            const name = feature.properties.name.toLowerCase();
            const district = districtMap[name];
            return getStyle(district || {});
          },
          onEachFeature: (feature, layer) => {
            const name = feature.properties.name;
            const district = districtMap[name.toLowerCase()];

            layer.on('mouseover', () => {
              layer.setStyle({
                fillOpacity: 1,
                weight: 2,
                color: '#ffffff'
              });
              layer.bindTooltip(
                `<strong>${name}</strong><br/>NDVI: ${district?.latestNdvi ?? 'N/A'}`,
                { direction: 'top', offset: [0, -10] }
              ).openTooltip();
            });

            layer.on('mouseout', () => {
              geoLayerRef.current?.resetStyle(layer);
            });

            layer.on('click', () => {
              if (district) {
                onDistrictSelect(district);
              }
            });
          }
        }).addTo(map);

        geoLayerRef.current = layer;
        map.fitBounds(layer.getBounds().pad(0.1));
      })
      .catch(console.error);
  }, [districts, onDistrictSelect]);

  return <div ref={mapRef} style={{ width: '100%', height: '100%' }} />;
}
