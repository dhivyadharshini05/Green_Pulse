import React from 'react';
import { SEVERITY_COLORS, TREND_COLORS } from '../utils/constants';
import './EnvironmentalSummary.css';

export default function EnvironmentalSummary({ summary }) {
  if (!summary) return null;

  return (
    <div className="summary-card">
      <h4 className="summary-title">Environmental Summary</h4>
      <div className="summary-body">
        <div className="summary-row">
          <span className="summary-label">District</span>
          <span className="summary-value">{summary.districtName}</span>
        </div>
        <div className="summary-row">
          <span className="summary-label">Latest NDVI</span>
          <span className="summary-value highlight">{summary.latestNdvi?.toFixed(2)}</span>
        </div>
        <div className="summary-row">
          <span className="summary-label">Trend</span>
          <span className="summary-value" style={{ color: TREND_COLORS[summary.trend] || '#fff' }}>
            {summary.trend}
          </span>
        </div>
        <div className="summary-row">
          <span className="summary-label">Month-over-Month</span>
          <span className={`summary-value ${summary.monthOverMonthChange < 0 ? 'negative' : 'positive'}`}>
            {summary.monthOverMonthChange > 0 ? '+' : ''}{summary.monthOverMonthChange?.toFixed(1)}%
          </span>
        </div>
        <div className="summary-row">
          <span className="summary-label">Year-over-Year</span>
          <span className={`summary-value ${summary.yearOverYearChange < 0 ? 'negative' : 'positive'}`}>
            {summary.yearOverYearChange > 0 ? '+' : ''}{summary.yearOverYearChange?.toFixed(1)}%
          </span>
        </div>
        <div className="summary-row">
          <span className="summary-label">Alert Status</span>
          <span className="summary-value" style={{ color: SEVERITY_COLORS[summary.alertSeverity] || '#fff' }}>
            {summary.alertSeverity === 'NONE' ? 'No Alert' : `${summary.alertSeverity} Severity`}
          </span>
        </div>
      </div>
    </div>
  );
}
