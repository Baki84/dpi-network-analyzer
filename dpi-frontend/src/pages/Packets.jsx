// src/pages/Packets.jsx

import { useState } from "react";
import axios from "axios";

const BASE_URL = "http://localhost:8080";

const PROTOCOL_COLORS = {
  TCP:   { bg: "rgba(0,245,212,0.12)",  text: "#00f5d4" },
  UDP:   { bg: "rgba(254,228,64,0.12)", text: "#fee440" },
  ARP:   { bg: "rgba(241,91,181,0.12)", text: "#f15bb5" },
  DNS:   { bg: "rgba(155,93,229,0.12)", text: "#9b5de5" },
  ICMP:  { bg: "rgba(0,187,249,0.12)",  text: "#00bbf9" },
  Other: { bg: "rgba(141,153,174,0.12)",text: "#8d99ae" },
};

function ProtocolBadge({ protocol }) {
  const colors = PROTOCOL_COLORS[protocol] || PROTOCOL_COLORS.Other;
  return (
    <span style={{
      background: colors.bg, color: colors.text,
      padding: "2px 10px", borderRadius: 4,
      fontSize: 11, fontWeight: 700, letterSpacing: 1,
    }}>
      {protocol || "?"}
    </span>
  );
}

function Packets() {
  const [filters, setFilters] = useState({
    protocol: "", srcIp: "", dstIp: "", srcPort: "", dstPort: "",
  });
  const [packets, setPackets] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);

  const handleChange = (field) => (e) => {
    setFilters(prev => ({ ...prev, [field]: e.target.value }));
  };

  const buildParams = () => {
    const params = {};
    if (filters.protocol) params.protocol = filters.protocol;
    if (filters.srcIp)    params.srcIp    = filters.srcIp;
    if (filters.dstIp)    params.dstIp    = filters.dstIp;
    if (filters.srcPort)  params.srcPort  = filters.srcPort;
    if (filters.dstPort)  params.dstPort  = filters.dstPort;
    return params;
  };

  const handleSearch = async () => {
    setLoading(true);
    setSearched(true);
    try {
      const res = await axios.get(`${BASE_URL}/packets/filter`, { params: buildParams() });
      setPackets(res.data);
    } catch (e) { console.error("Filter failed", e); }
    setLoading(false);
  };

  const handleClear = () => {
    setFilters({ protocol: "", srcIp: "", dstIp: "", srcPort: "", dstPort: "" });
    setPackets([]);
    setSearched(false);
  };

  const handleExport = () => {
    const params = new URLSearchParams(buildParams()).toString();
    window.open(`${BASE_URL}/packets/export/csv${params ? "?" + params : ""}`, "_blank");
  };

  const formatPort = (port) => (port === -1 || port === 0) ? "—" : port;

  const inputStyle = {
    background: "#0a0e17", border: "1px solid #1f2937",
    borderRadius: 6, color: "#c9d1d9",
    padding: "8px 12px", fontSize: 12,
    fontFamily: "monospace", outline: "none",
  };

  return (
    <div style={{ padding: "24px 32px" }}>
      <h2 style={{ color: "#00f5d4", marginBottom: 24, letterSpacing: 2 }}>
        📦 PACKETS
      </h2>

      {/* Filter Card */}
      <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: 20, marginBottom: 16 }}>
        <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 16 }}>FILTER PACKETS</div>
        <div style={{ display: "flex", gap: 10, flexWrap: "wrap", alignItems: "center" }}>
          <select value={filters.protocol} onChange={handleChange("protocol")} style={inputStyle}>
            <option value="">All Protocols</option>
            <option value="TCP">TCP</option>
            <option value="UDP">UDP</option>
            <option value="ARP">ARP</option>
            <option value="DNS">DNS</option>
            <option value="ICMP">ICMP</option>
            <option value="Other">Other</option>
          </select>
          <input placeholder="Source IP (e.g. 192.168)" value={filters.srcIp} onChange={handleChange("srcIp")} style={{ ...inputStyle, width: 200 }} />
          <input placeholder="Dest IP" value={filters.dstIp} onChange={handleChange("dstIp")} style={{ ...inputStyle, width: 160 }} />
          <input placeholder="Src Port" type="number" value={filters.srcPort} onChange={handleChange("srcPort")} style={{ ...inputStyle, width: 100 }} />
          <input placeholder="Dst Port" type="number" value={filters.dstPort} onChange={handleChange("dstPort")} style={{ ...inputStyle, width: 100 }} />
          <button onClick={handleSearch} style={{ background: "#00f5d4", color: "#080c14", border: "none", padding: "8px 20px", borderRadius: 6, fontWeight: 700, fontSize: 13, cursor: "pointer" }}>
            Search
          </button>
          <button onClick={handleClear} style={{ background: "transparent", color: "#4b5563", border: "1px solid #1f2937", padding: "8px 20px", borderRadius: 6, fontWeight: 700, fontSize: 13, cursor: "pointer" }}>
            Clear
          </button>
          <button onClick={handleExport} style={{ background: "transparent", color: "#06d6a0", border: "1px solid #06d6a0", padding: "8px 20px", borderRadius: 6, fontWeight: 700, fontSize: 13, cursor: "pointer", marginLeft: "auto" }}>
            ⬇ Export CSV
          </button>
        </div>
      </div>

      {/* Results Table */}
      <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: 20 }}>
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 16 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3 }}>RESULTS</div>
          <div style={{ color: "#4b5563", fontSize: 11 }}>
            {loading ? "Loading..." : searched ? `${packets.length} packets found` : "Use filters above to search"}
          </div>
        </div>

        <div style={{ overflowX: "auto", maxHeight: 500, overflowY: "auto" }}>
          <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 12 }}>
            <thead>
              <tr>
                {["Protocol", "Source IP", "Dest IP", "Src Port", "Dst Port", "Size", "Captured At"].map(h => (
                  <th key={h} style={{ textAlign: "left", padding: "8px 12px", fontSize: 10, letterSpacing: 2, color: "#4b5563", borderBottom: "1px solid #1f2937", background: "#0a0e17", position: "sticky", top: 0 }}>
                    {h}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {packets.slice(0, 200).map((p) => (
                <tr key={p.id}
                  onMouseEnter={e => e.currentTarget.style.background = "rgba(0,245,212,0.03)"}
                  onMouseLeave={e => e.currentTarget.style.background = "transparent"}
                >
                  <td style={{ padding: "10px 12px" }}><ProtocolBadge protocol={p.protocol} /></td>
                  <td style={{ padding: "10px 12px", color: "#c9d1d9", fontFamily: "monospace" }}>{p.sourceIp}</td>
                  <td style={{ padding: "10px 12px", color: "#c9d1d9", fontFamily: "monospace" }}>{p.destinationIp}</td>
                  <td style={{ padding: "10px 12px", color: "#4b5563", fontFamily: "monospace" }}>{formatPort(p.sourcePort)}</td>
                  <td style={{ padding: "10px 12px", color: "#4b5563", fontFamily: "monospace" }}>{formatPort(p.destinationPort)}</td>
                  <td style={{ padding: "10px 12px", color: "#fee440", fontFamily: "monospace" }}>{p.packetSize}B</td>
                  <td style={{ padding: "10px 12px", color: "#4b5563", fontFamily: "monospace", fontSize: 11 }}>
                    {p.capturedAt ? new Date(p.capturedAt).toLocaleTimeString() : "—"}
                  </td>
                </tr>
              ))}
              {searched && packets.length === 0 && !loading && (
                <tr>
                  <td colSpan={7} style={{ textAlign: "center", padding: 40, color: "#4b5563", fontFamily: "monospace" }}>
                    No packets found. Try different filters.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

export default Packets;