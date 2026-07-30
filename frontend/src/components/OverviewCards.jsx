import React from 'react';
import './OverviewCards.css';

export default function OverviewCards({ districts, alerts }) {
  const avgNdvi = districts.length > 0
    ? (districts.reduce((s, d) => s + (d.latestNdvi || 0), 0) / districts.length).toFixed(2)
    : 'N/A';

  const improving = districts.filter(d => d.trendStatus === 'IMPROVING').length;
  const declining = districts.filter(d => d.trendStatus === 'DECLINING').length;
  const alerted = alerts ? alerts.length : districts.filter(d => d.alertStatus && d.alertStatus !== 'NONE').length;

  const cards = [
    { label: 'TN Avg NDVI', value: avgNdvi, color: 'var(--accent-cyan)' },
    { label: 'Improving', value: improving, color: 'var(--accent-green)' },
    { label: 'Declining', value: declining, color: 'var(--accent-red)' },
    { label: 'Alerts', value: alerted, color: 'var(--accent-yellow)' }
  ];

  return (
    <div className="overview-cards">
      {cards.map(card => (
        <div key={card.label} className="overview-card">
          <span className="card-value" style={{ color: card.color }}>{card.value}</span>
          <span className="card-label">{card.label}</span>
        </div>
      ))}
    </div>
  );
}
