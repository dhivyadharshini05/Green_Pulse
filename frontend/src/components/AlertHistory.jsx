import React from 'react';
import './AlertHistory.css';

const severityConfig = {
  LOW: { color: 'var(--accent-yellow)', bg: 'rgba(234,179,8,0.1)' },
  MEDIUM: { color: '#f97316', bg: 'rgba(249,115,22,0.1)' },
  HIGH: { color: 'var(--accent-red)', bg: 'rgba(239,68,68,0.1)' }
};

export default function AlertHistory({ alerts }) {
  if (!alerts || alerts.length === 0) {
    return (
      <div className="alert-history-card">
        <h4 className="ah-title">Alert History</h4>
        <p className="no-data">No alerts recorded</p>
      </div>
    );
  }

  return (
    <div className="alert-history-card">
      <h4 className="ah-title">Alert History</h4>
      <div className="ah-list">
        {alerts.map(alert => {
          const config = severityConfig[alert.severity] || severityConfig.LOW;
          return (
            <div key={alert.id} className="ah-item" style={{ borderLeftColor: config.color, background: config.bg }}>
              <div className="ah-header">
                <span className="ah-severity" style={{ color: config.color }}>{alert.severity}</span>
                <span className="ah-date">
                  {new Date(alert.alertDate).toLocaleDateString()}
                </span>
              </div>
              <div className="ah-body">
                NDVI decreased from {alert.previousNdvi.toFixed(2)} to {alert.currentNdvi.toFixed(2)}
              </div>
              <div className="ah-change" style={{ color: config.color }}>
                {Math.abs(alert.percentageChange).toFixed(1)}% decline
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
