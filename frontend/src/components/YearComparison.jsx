import React from 'react';
import './Comparison.css';

export default function YearComparison({ data }) {
  if (!data || data.previousYearNdvi == null) {
    return (
      <div className="comparison-card">
        <h4 className="comparison-title">Year-over-Year</h4>
        <p className="no-data">Insufficient data</p>
      </div>
    );
  }

  const isDecline = data.percentageChange < 0;
  const changeColor = isDecline ? 'var(--accent-red)' : 'var(--accent-green)';

  return (
    <div className="comparison-card">
      <h4 className="comparison-title">Year-over-Year</h4>
      <p className="comp-month-name">{data.monthName} Comparison</p>
      <div className="comparison-values">
        <div className="comp-item">
          <span className="comp-label">{data.previousYearLabel}</span>
          <span className="comp-value">{data.previousYearNdvi.toFixed(2)}</span>
        </div>
        <span className="comp-arrow" style={{ color: changeColor }}>&#8595;</span>
        <div className="comp-item">
          <span className="comp-label">{data.currentYearLabel}</span>
          <span className="comp-value">{data.currentYearNdvi.toFixed(2)}</span>
        </div>
      </div>
      <div className="comp-change" style={{ color: changeColor }}>
        {data.percentageChange > 0 ? '+' : ''}{data.percentageChange.toFixed(2)}%
      </div>
      <div className="comp-note">
        Eliminates seasonal bias
      </div>
    </div>
  );
}
