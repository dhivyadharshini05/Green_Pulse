import React from 'react';
import './RankingsPanel.css';

function ndviColor(ndvi) {
  if (ndvi == null) return '#6b7280';
  if (ndvi >= 0.70) return '#22c55e';
  if (ndvi >= 0.50) return '#eab308';
  return '#ef4444';
}

function RankingTable({ title, data, color, unit }) {
  if (!data || data.length === 0) return null;

  return (
    <div className="ranking-table">
      <h4 className="ranking-title" style={{ color }}>{title}</h4>
      <div className="ranking-rows">
        {data.map((item, i) => {
          const boxColor = ndviColor(item.ndvi ?? (unit === '%' ? null : item.value));
          return (
            <div key={item.districtId} className="ranking-row">
              <span className="ranking-rank">{i + 1}</span>
              <span className="ranking-box" style={{ backgroundColor: boxColor }} />
              <span className="ranking-name">{item.districtName}</span>
              <span className="ranking-value" style={{ color }}>
                {unit === '%' ? `${item.value > 0 ? '+' : ''}${item.value}%` : item.value.toFixed(2)}
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export default function RankingsPanel({ rankings }) {
  return (
    <div className="rankings-panel">
      <h3 className="panel-title">District Rankings</h3>
      <div className="rankings-grid">
        <RankingTable title="Highest NDVI" data={rankings.highestNdvi} color="var(--accent-green)" />
        <RankingTable title="Lowest NDVI" data={rankings.lowestNdvi} color="var(--accent-red)" />
        <RankingTable title="Improving" data={rankings.topImproving} color="var(--accent-green)" unit="%" />
        <RankingTable title="Declining" data={rankings.topDeclining} color="var(--accent-red)" unit="%" />
      </div>
    </div>
  );
}
