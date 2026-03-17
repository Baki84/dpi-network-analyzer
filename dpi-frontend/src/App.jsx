import { useState } from "react";
import Navbar from "./components/Navbar";
import Dashboard from "./pages/Dashboard";
import Packets from "./pages/Packets";
import Alerts from "./pages/Alerts";
import GeoMap from "./pages/GeoMap";

function App() {
  const [activePage, setActivePage] = useState("dashboard");

  return (
    <div>
      <Navbar activePage={activePage} setActivePage={setActivePage} />
      <div>
        {activePage === "dashboard" && <Dashboard />}
        {activePage === "packets"   && <Packets />}
        {activePage === "alerts"    && <Alerts />}
        {activePage === "geomap"    && <GeoMap />}
      </div>
    </div>
  );
}

export default App;