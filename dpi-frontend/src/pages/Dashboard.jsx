import { useState, useEffect, useRef } from "react";
import axios from "axios";
import {
  LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer,
  PieChart, Pie, Cell, Legend
} from "recharts";

const BASE_URL = "http://localhost:8080";

const PROTOCOL_COLORS = {
  TCP: "#00f5d4",
  UDP: "#fee440",
  ARP: "#f15bb5",
  DNS: "#9b5de5",
  ICMP: "#00bbf9",
  Other: "#8d99ae",
};

function Dashboard() {
  const [rate, setRate] = useState(0);
  const [protocols, setProtocols] = useState({});
  const [topTalkers, setTopTalkers] = useState([]);
  const [history, setHistory] = useState([]);
  const wsRef = useRef(null);

  useEffect(() => {
    const fetchProtocols = () => {
      axios.get(`${BASE_URL}/dashboard/protocol-breakdown`)
        .then(res => setProtocols(res.data))
        .catch(err => console.error(err));
    };
    fetchProtocols();
    const interval = setInterval(fetchProtocols, 5000);
    return () => clearInterval(interval);
  }, []);

  useEffect(() => {
    const fetchTalkers = () => {
      axios.get(`${BASE_URL}/dashboard/top-talkers`)
        .then(res => setTopTalkers(res.data))
        .catch(err => console.error(err));
    };
    fetchTalkers();
    const interval = setInterval(fetchTalkers, 5000);
    return () => clearInterval(interval);
  }, []);

  useEffect(() => {
    const connect = () => {
      const ws = new WebSocket(`ws://localhost:8080/ws/stats`);
      wsRef.current = ws;
      ws.onmessage = (e) => {
        const data = JSON.parse(e.data);
        setRate(data.currentRate);
        setHistory(data.history);
      };
      ws.onclose = () => setTimeout(connect, 3000);
    };
    connect();
    return () => wsRef.current?.close();
  }, []);

  // Convert history array to chart data format
  // Recharts needs: [{ t: 0, pps: 5 }, { t: 1, pps: 12 }, ...]
  const chartData = history.map((v, i) => ({ t: i, pps: v }));

  // Convert protocols object to pie chart format
  // Recharts needs: [{ name: "TCP", value: 2093 }, ...]
  const pieData = Object.entries(protocols).map(([name, value]) => ({
    name,
    value
  }));

  const topTalkerIp = topTalkers[0]?.ip || "No data";
  const totalProtocols = Object.keys(protocols).length;

  return (
    <div style={{ padding: "24px 32px" }}>
      <h2 style={{ color: "#00f5d4", marginBottom: 24, letterSpacing: 2 }}>
        📊 DASHBOARD
      </h2>

      {/* Stat Cards */}
      <div style={{ display: "flex", gap: 16, marginBottom: 24 }}>
        <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: "20px 28px", flex: 1 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 8 }}>PACKETS / SEC</div>
          <div style={{ color: "#00f5d4", fontSize: 36, fontWeight: 700 }}>{rate}</div>
        </div>
        <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: "20px 28px", flex: 1 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 8 }}>TOP TALKER</div>
          <div style={{ color: "#fee440", fontSize: 16, fontWeight: 700 }}>{topTalkerIp}</div>
        </div>
        <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: "20px 28px", flex: 1 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 8 }}>PROTOCOLS</div>
          <div style={{ color: "#9b5de5", fontSize: 36, fontWeight: 700 }}>{totalProtocols}</div>
        </div>
      </div>

      {/* Charts Row */}
      <div style={{ display: "grid", gridTemplateColumns: "2fr 1fr", gap: 16, marginBottom: 24 }}>

        {/* Live Traffic Line Chart */}
        <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: 20 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 16 }}>
            LIVE TRAFFIC (pkt/s)
          </div>
          <ResponsiveContainer width="100%" height={200}>
            <LineChart data={chartData}>
              <XAxis dataKey="t" hide />
              <YAxis width={30} tick={{ fill: "#4b5563", fontSize: 10 }} />
              <Tooltip
                contentStyle={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 8 }}
                labelStyle={{ color: "#4b5563" }}
                itemStyle={{ color: "#00f5d4" }}
              />
              <Line
                type="monotone"
                dataKey="pps"
                stroke="#00f5d4"
                strokeWidth={2}
                dot={false}
                isAnimationActive={false}
              />
            </LineChart>
          </ResponsiveContainer>
        </div>

        {/* Protocol Pie Chart */}
        <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: 20 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 8 }}>
            PROTOCOL BREAKDOWN
          </div>
          <ResponsiveContainer width="100%" height={200}>
            <PieChart>
              <Pie
                data={pieData}
                dataKey="value"
                nameKey="name"
                cx="50%"
                cy="50%"
                outerRadius={70}
                innerRadius={35}
              >
                {pieData.map((entry) => (
                  <Cell
                    key={entry.name}
                    fill={PROTOCOL_COLORS[entry.name] || "#8d99ae"}
                  />
                ))}
              </Pie>
              <Tooltip
                contentStyle={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 8 }}
                itemStyle={{ color: "#c9d1d9" }}
              />
              <Legend
                formatter={(value) => (
                  <span style={{ color: "#c9d1d9", fontSize: 11 }}>{value}</span>
                )}
              />
            </PieChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Top Talkers */}
      <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: 20 }}>
        <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 16 }}>
          TOP TALKERS
        </div>
        {topTalkers.map((talker, i) => (
          <div key={talker.ip} style={{ marginBottom: 12 }}>
            <div style={{ display: "flex", justifyContent: "space-between", marginBottom: 4 }}>
              <span style={{ color: "#c9d1d9", fontSize: 12, fontFamily: "monospace" }}>
                {talker.ip}
              </span>
              <span style={{ color: "#00f5d4", fontSize: 12 }}>{talker.count}</span>
            </div>
            {/* Progress bar */}
            <div style={{ height: 3, background: "#1f2937", borderRadius: 2 }}>
              <div style={{
                height: "100%",
                borderRadius: 2,
                width: `${(talker.count / topTalkers[0].count) * 100}%`,
                background: i === 0 ? "#00f5d4" : i === 1 ? "#fee440" : "#9b5de5",
                transition: "width 0.5s ease"
              }} />
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export default Dashboard;