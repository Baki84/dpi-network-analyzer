# DPI Network Analyzer

A full-stack **Deep Packet Inspection Network Analyzer** that provides real-time network traffic analysis, threat detection, and comprehensive packet-level insights with a modern web-based dashboard.

## 🚀 Features

- **Real-time Packet Capture** — Live capture and analysis of network packets using pcap4j
- **Network Traffic Analysis** — Detailed breakdown of traffic patterns, protocols, and data flows
- **Threat Detection Alerts** — Intelligent anomaly detection and security alerts
- **WebSocket Live Updates** — Real-time dashboard updates without page refresh
- **CSV Export** — Export captured packets and analysis results for further investigation
- **Interactive Dashboard** — Visualize network statistics, traffic flows, and security metrics
- **Packet Filtering** — Search and filter packets by protocol, IP, port, and more

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| **Backend** | Spring Boot |
| **Frontend** | React |
| **Database** | MYSQL |
| **Packet Capture** | pcap4j |
| **Real-time Communication** | WebSocket |

## 📁 Project Structure

```
dpi-network-analyzer/
├── dpi-frontend/          # React frontend application
│   ├── src/
│   ├── public/
│   └── package.json
└── dpi-project/
    └── dpi-backend/       # Spring Boot backend application
        ├── src/
        ├── pom.xml
        └── application.properties
```

## 📋 Prerequisites

Before you begin, ensure you have the following installed:

- **Java 11+** (for Spring Boot backend)
- **Maven 3.6+** (for building the backend)
- **Node.js 14+** (for React frontend)
- **npm** or **yarn** (package manager)
- **MYSQSQL 8+** (database)

## ⚙️ Installation & Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd dpi-network-analyzer
```

### 2. Database Setup

Create a PostgreSQL database for the application:

```bash
createdb dpi_analyzer
```

Update the database credentials in `dpi-project/dpi-backend/src/main/resources/application.properties`:

```properties
#spring.application.name=dpi-backend

spring.datasource.url=jdbc:mysql://localhost:3306/dpi_db
spring.datasource.username=root
spring.datasource.password=root

spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.devtools.restart.enabled=false

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=edxdev@gmail.com
spring.mail.password=
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true```

### 3. Backend Setup & Run

```bash
cd dpi-project/dpi-backend
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 4. Frontend Setup & Run

```bash
cd dpi-frontend
npm install
npm start
```

The frontend will open on `http://localhost:5173`

## 🔧 Configuration

### Backend Configuration

Key properties in `application.properties`:

```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/api

# Database
spring.datasource.url=jdbc:Mysql://localhost:5432/dpi_analyzer
spring.jpa.hibernate.ddl-auto=update

# WebSocket
spring.websocket.path=/ws

# Packet Capture
packet.capture.interface=eth0
packet.capture.filter=tcp or udp
packet.buffer.size=65536
```

### Frontend Configuration

Environment variables in `.env`:

```
REACT_APP_API_URL=http://localhost:8080/api
REACT_APP_WS_URL=ws://localhost:8080/api/ws
```

## 📖 Usage

### Starting the Analyzer

1. Ensure both backend and frontend are running
2. Open the dashboard at `http://localhost:5173`
3. Grant necessary permissions for packet capture (may require administrator privileges)
4. Select the network interface to monitor
5. Click **Start Capture** to begin analyzing traffic

### Dashboard Overview

- **Live Traffic** — Real-time packet stream with protocol distribution
- **Alerts** — Security warnings and anomaly detections
- **Statistics** — Bandwidth usage, packet count, protocol breakdown
- **Export** — Download packet data in CSV format

### Filtering & Search

Use the filter panel to:
- Search by source/destination IP
- Filter by port numbers
- View specific protocols (TCP, UDP, HTTP, DNS, etc.)
- Set time ranges

## 🐛 Troubleshooting

### Port Already in Use

If ports 8080 or 3000 are already in use:

**Backend:**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

**Frontend:**
```bash
PORT=5173 npm start
```

### Permission Denied (Packet Capture)

Packet capture requires elevated privileges:

```bash
sudo java -jar target/dpi-backend.jar
```

Or grant capabilities:
```bash
sudo setcap cap_net_raw,cap_net_admin=eip /usr/bin/java
```

### Database Connection Error

Verify PostgreSQL is running and credentials are correct:

```bash
psql -U postgres -d dpi_analyzer
```

## 📊 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/packets` | Retrieve captured packets |
| POST | `/api/packets/filter` | Filter packets |
| GET | `/api/stats` | Get network statistics |
| POST | `/api/export/csv` | Export packets to CSV |
| WS | `/api/ws` | WebSocket for live updates |
| GET | `/api/alerts` | Retrieve security alerts |

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request


## 🆘 Support

For issues, questions, or suggestions:
- Open an issue on GitHub
- Check existing documentation
- Review the troubleshooting section above

## 🔐 Security Note

This tool captures network traffic. Use responsibly and ensure you have permission to monitor the network you're analyzing. Do not use for unauthorized network surveillance.

---

**Last Updated:** March 2026  
**Maintained by:** [SHASHANK SHAH]
