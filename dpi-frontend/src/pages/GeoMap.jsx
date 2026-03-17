// src/pages/GeoMap.jsx

import { useState, useEffect } from "react";
import axios from "axios";
import { MapContainer, TileLayer, CircleMarker, Popup } from "react-leaflet";
import "leaflet/dist/leaflet.css";

const BASE_URL = "http://localhost:8080";

function GeoMap() {
  const [markers, setMarkers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [progress, setProgress] = useState(0);

  useEffect(() => {
    const fetchGeoData = async () => {
      setLoading(true);
      setMarkers([]);
      setProgress(0);
      try {
        const { data: ips } = await axios.get(`${BASE_URL}/dashboard/geo-ips`);
        const results = [];
        for (let i = 0; i < ips.length; i++) {
          const ip = ips[i];
          try {
            const res = await axios.get(`http://ip-api.com/json/${ip}?fields=status,lat,lon,city,country,isp`);
            if (res.data.status === "success") {
              results.push({ ip, lat: res.data.lat, lon: res.data.lon, city: res.data.city, country: res.data.country, isp: res.data.isp });
              setMarkers([...results]);
            }
          } catch (_) {}
          setProgress(Math.round(((i + 1) / ips.length) * 100));
          await new Promise(r => setTimeout(r, 150));
        }
      } catch (e) { console.error("Geo fetch failed", e); }
      setLoading(false);
    };
    fetchGeoData();
  }, []);

  const getFlag = (country) => {
    const flags = { "India": "🇮🇳", "United States": "🇺🇸", "Germany": "🇩🇪", "United Kingdom": "🇬🇧", "Singapore": "🇸🇬", "Japan": "🇯🇵", "Australia": "🇦🇺" };
    return flags[country] || "🌐";
  };

  return (
    <div style={{ padding: "24px 32px" }}>
      <h2 style={{ color: "#00f5d4", marginBottom: 8, letterSpacing: 2 }}>
        🌍 GEO-IP MAP
      </h2>
      <p style={{ color: "#4b5563", fontSize: 12, marginBottom: 24 }}>
        Geographic locations of network traffic source IPs
      </p>

      {/* Stats row */}
      <div style={{ display: "flex", gap: 16, marginBottom: 24 }}>
        <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: "16px 24px", flex: 1 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 6 }}>LOCATIONS FOUND</div>
          <div style={{ color: "#00f5d4", fontSize: 32, fontWeight: 700 }}>{markers.length}</div>
        </div>
        <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: "16px 24px", flex: 2 }}>
          <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 8 }}>
            {loading ? `RESOLVING IPs... ${progress}%` : "RESOLVED ✓"}
          </div>
          <div style={{ height: 4, background: "#1f2937", borderRadius: 2 }}>
            <div style={{ height: "100%", width: `${progress}%`, background: "#00f5d4", borderRadius: 2, transition: "width 0.3s ease" }} />
          </div>
        </div>
      </div>

      {/* Map */}
      <div style={{ border: "1px solid #1f2937", borderRadius: 12, overflow: "hidden", height: 450, marginBottom: 16 }}>
        <MapContainer center={[20, 0]} zoom={2} style={{ height: "100%", width: "100%" }}>
          <TileLayer
            url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png"
            attribution='&copy; <a href="https://carto.com/">CARTO</a>'
          />
          {markers.map((m) => (
            <CircleMarker
              key={m.ip}
              center={[m.lat, m.lon]}
              radius={8}
              pathOptions={{ color: "#00f5d4", fillColor: "#00f5d4", fillOpacity: 0.7, weight: 1 }}
            >
              <Popup>
                <div style={{ fontFamily: "monospace", fontSize: 12 }}>
                  <strong>{m.ip}</strong><br />
                  📍 {m.city}, {m.country}<br />
                  🌐 {m.isp}
                </div>
              </Popup>
            </CircleMarker>
          ))}
        </MapContainer>
      </div>

      {/* IP Grid */}
      <div style={{ background: "#0d1117", border: "1px solid #1f2937", borderRadius: 12, padding: 20 }}>
        <div style={{ color: "#4b5563", fontSize: 11, letterSpacing: 3, marginBottom: 16 }}>RESOLVED LOCATIONS</div>
        <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(280px, 1fr))", gap: 10 }}>
          {markers.map(m => (
            <div key={m.ip} style={{ background: "#080c14", border: "1px solid #1f2937", borderRadius: 8, padding: "10px 14px", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
              <div>
                <div style={{ color: "#00f5d4", fontSize: 12, fontFamily: "monospace" }}>{m.ip}</div>
                <div style={{ color: "#4b5563", fontSize: 11 }}>{m.city}, {m.country}</div>
              </div>
              <div style={{ fontSize: 18 }}>{getFlag(m.country)}</div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export default GeoMap;