// src/pages/Alerts.jsx

import { useState, useEffect, useRef } from "react";
import axios from "axios";

const BASE_URL = "http://localhost:8080";

function Alerts() {
  const [alerts, setAlerts] = useState([]);
  const wsRef = useRef(null);

  // Load existing alerts from DB on page load
  useEffect(() => {
    axios.get(`${BASE_URL}/alerts`)
      .then(res => setAlerts(res.data.reverse()))
      .catch(err => console.error(err));
  }, []);

  // Connect WebSocket for live alerts
  useEffect(() => {
    const connect = () => {
      const ws = new WebSocket("ws://localhost:8080/ws/alerts");
      wsRef.current = ws;
      ws.onmessage = (e) => {
        const alert = JSON.parse(e.data);
        setAlerts(prev => [alert, ...prev]);
      };
      ws.onclose = () => setTimeout(connect, 3000);
    };
    connect();
    return () => wsRef.current?.close();
  }, []);

  const getSeverityColor = (message) => {
    if (message?.includes("Large encrypted")) return "#ef4444";
    if (message?.includes("tunneling"))       return "#f97316";
    if (message?.includes("Unknown"))         return "#fee440";
    return "#f15bb5";
  };

  return (
    <div style={{ padding: "24px 32px" }}>
      <h2 style={{ color: "#00f5d4", marginBottom: 8, letterSpacing: 2 }}>
        🚨 THREAT ALERTS
      </h2>
      <p style={{ color: "#4b5563", fontSize: 12, marginBottom: 24 }}>
        Live WebSocket feed — new alerts appear instantly
      </p>

      {/* Stats row */}
      <div style={{ display: "flex", gap: 16, marginBottom: 24 }}>
        <div style={{ background: "#0d1117", border: "1px solid #ef444433", borderRadius: 12, padding: "16px 24px", flex: 1 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 6 }}>TOTAL ALERTS</div>
          <div style={{ color: "#ef4444", fontSize: 32, fontWeight: 700 }}>{alerts.length}</div>
        </div>
        <div style={{ background: "#0d1117", border: "1px solid #fee44033", borderRadius: 12, padding: "16px 24px", flex: 1 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 6 }}>LATEST THREAT</div>
          <div style={{ color: "#fee440", fontSize: 13, fontWeight: 700 }}>
            {alerts[0]?.threatMessage?.substring(0, 40) || "None detected"}...
          </div>
        </div>
        <div style={{ background: "#0d1117", border: "1px solid #00f5d433", borderRadius: 12, padding: "16px 24px", flex: 1 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 6 }}>STATUS</div>
          <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
            <div style={{ width: 8, height: 8, borderRadius: "50%", background: "#00f5d4", animation: "pulse 1.5s infinite" }} />
            <span style={{ color: "#00f5d4", fontSize: 14, fontWeight: 700 }}>MONITORING</span>
          </div>
        </div>
      </div>

      {/* Alerts list */}
      <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: 20 }}>
        <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 16 }}>ALERT FEED</div>
        <div style={{ display: "flex", flexDirection: "column", gap: 10, maxHeight: 550, overflowY: "auto" }}>
          {alerts.length === 0 && (
            <div style={{ textAlign: "center", padding: 40, color: "#4b5563", fontFamily: "monospace" }}>
              No alerts yet. Monitoring network traffic...
            </div>
          )}
          {alerts.map((alert, i) => (
            <div key={alert.id || i} style={{
              background: "#080c14",
              border: `1px solid ${getSeverityColor(alert.threatMessage)}33`,
              borderLeft: `3px solid ${getSeverityColor(alert.threatMessage)}`,
              borderRadius: 8, padding: "14px 16px",
              display: "flex", justifyContent: "space-between",
              alignItems: "flex-start", gap: 16,
            }}>
              <div style={{ flex: 1 }}>
                <div style={{ color: getSeverityColor(alert.threatMessage), fontSize: 13, fontWeight: 700, marginBottom: 6 }}>
                  ⚠ {alert.threatMessage}
                </div>
                <div style={{ display: "flex", gap: 16, fontSize: 11, fontFamily: "monospace" }}>
                  <span style={{ color: "#4b5563" }}>FROM: <span style={{ color: "#c9d1d9" }}>{alert.sourceIp}</span></span>
                  <span style={{ color: "#4b5563" }}>TO: <span style={{ color: "#c9d1d9" }}>{alert.destinationIp}</span></span>
                </div>
              </div>
              <div style={{ color: "#4b5563", fontSize: 11, fontFamily: "monospace", whiteSpace: "nowrap" }}>
                {alert.detectedAt ? new Date(alert.detectedAt).toLocaleTimeString() : "—"}
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export default Alerts;