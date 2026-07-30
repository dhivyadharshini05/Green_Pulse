import React from 'react';
import './AlertsPanel.css';

const severityConfig = {
  LOW: { color: 'var(--accent-yellow)', label: 'Low' },
  MEDIUM: { color: '#f97316', label: 'Medium' },
  HIGH: { color: 'var(--accent-red)', label: 'High' }
};

export default function AlertsPanel({ alerts, onDistrictSelect }) {
  if (!alerts || alerts.length === 0) return null;

  return (
    <div className="alerts-panel">
      <h3 className="panel-title">Recent Alerts</h3>
      <div className="alerts-list">
        {alerts.map(alert => {
          const config = severityConfig[alert.severity] || severityConfig.LOW;
          return (
            <div
              key={alert.id}
              className="alert-item"
              onClick={() => onDistrictSelect && onDistrictSelect({ id: alert.districtId, districtName: alert.districtName })}
            >
              <div className="alert-indicator" style={{ backgroundColor: config.color }} />
              <div className="alert-content">
                <div className="alert-header">
                  <span className="alert-district">{alert.districtName}</span>
                  <span className="alert-severity" style={{ color: config.color }}>{config.label} Decline</span>
                </div>
                <div className="alert-detail">
                  NDVI decreased by {Math.abs(alert.percentageChange).toFixed(1)}%
                </div>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
