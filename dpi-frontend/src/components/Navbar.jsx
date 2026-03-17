// src/components/Navbar.jsx

function Navbar({ activePage, setActivePage }) {

  const tabs = [
    { id: "dashboard", label: "📊 Dashboard" },
    { id: "packets",   label: "📦 Packets"   },
    { id: "alerts",    label: "🚨 Alerts"    },
    { id: "geomap",    label: "🌍 Geo Map"   },
  ];

  return (
    <nav style={{
      background: "#0d1117",
      borderBottom: "1px solid #1f2937",
      padding: "0 32px",
      display: "flex",
      alignItems: "center",
      justifyContent: "space-between",
      height: "60px",
      position: "sticky",
      top: 0,
      zIndex: 100,
    }}>

      {/* Logo */}
      <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
        <span style={{ fontSize: 22 }}>🛡️</span>
        <span style={{
          color: "#00f5d4",
          fontWeight: 700,
          fontSize: 18,
          letterSpacing: 2,
        }}>
          DPI ANALYZER
        </span>
      </div>

      {/* Tabs */}
      <div style={{ display: "flex", gap: 4 }}>
        {tabs.map(tab => (
          <button
            key={tab.id}
            onClick={() => setActivePage(tab.id)}
            style={{
              background: "none",
              border: "none",
              borderBottom: activePage === tab.id
                ? "2px solid #00f5d4"
                : "2px solid transparent",
              color: activePage === tab.id ? "#00f5d4" : "#4b5563",
              padding: "10px 20px",
              cursor: "pointer",
              fontSize: 13,
              fontWeight: 600,
              letterSpacing: 1,
              transition: "all 0.2s",
            }}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {/* Live indicator */}
      <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
        <div style={{
          width: 8, height: 8,
          borderRadius: "50%",
          background: "#00f5d4",
          animation: "pulse 1.5s infinite",
        }} />
        <span style={{ color: "#00f5d4", fontSize: 12, letterSpacing: 2 }}>
          LIVE
        </span>
      </div>
    </nav>
  );
}

export default Navbar;