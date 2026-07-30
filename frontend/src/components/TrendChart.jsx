import React from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import { MONTH_NAMES } from '../utils/constants';
import './TrendChart.css';

export default function TrendChart({ history, districtName }) {
  if (!history || history.length === 0) {
    return <div className="trend-chart-card"><p className="no-data">No historical data available</p></div>;
  }

  const data = history.map(r => ({
    label: `${MONTH_NAMES[r.month - 1]} ${r.year}`,
    ndvi: r.ndvi
  }));

  const lastThree = history.slice(-3);
  const avgChange = lastThree.length >= 3
    ? ((lastThree[2].ndvi - lastThree[1].ndvi) + (lastThree[1].ndvi - lastThree[0].ndvi)) / 2
    : 0;
  const trend = avgChange > 0.01 ? 'IMPROVING' : avgChange < -0.01 ? 'DECLINING' : 'STABLE';
  const trendColor = trend === 'IMPROVING' ? 'var(--accent-green)' : trend === 'DECLINING' ? 'var(--accent-red)' : 'var(--accent-blue)';

  return (
    <div className="trend-chart-card">
      <div className="chart-header">
        <h3 className="chart-title">Historical NDVI Trend</h3>
        <span className="trend-badge" style={{ backgroundColor: trendColor }}>
          {trend}
        </span>
      </div>
      <ResponsiveContainer width="100%" height={280}>
        <LineChart data={data} margin={{ top: 5, right: 20, left: 0, bottom: 5 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="var(--border-color)" />
          <XAxis
            dataKey="label"
            tick={{ fill: 'var(--text-muted)', fontSize: 11 }}
            interval="preserveStartEnd"
          />
          <YAxis
            domain={[0, 1]}
            tick={{ fill: 'var(--text-muted)', fontSize: 11 }}
            tickFormatter={v => v.toFixed(1)}
          />
          <Tooltip
            contentStyle={{
              background: 'var(--bg-card)',
              border: '1px solid var(--border-color)',
              borderRadius: '6px',
              color: 'var(--text-primary)',
              fontSize: '13px'
            }}
            formatter={(value) => [value.toFixed(3), 'NDVI']}
          />
          <Line
            type="monotone"
            dataKey="ndvi"
            stroke="var(--accent-green)"
            strokeWidth={2}
            dot={{ r: 3, fill: 'var(--accent-green)' }}
            activeDot={{ r: 5, fill: 'var(--accent-green)' }}
          />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}
