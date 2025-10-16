# 🚀 Prometheus & Grafana Monitoring for Java Webapp

A complete monitoring solution for a Java servlet-based web application with Prometheus metrics collection and Grafana visualization, all containerized with Docker.

## 📋 Table of Contents

- [Overview](#-overview)
- [Architecture](#-architecture)
- [Prerequisites](#-prerequisites)
- [Quick Start](#-quick-start)
- [Project Structure](#-project-structure)
- [Configuration](#-configuration)
- [Accessing Services](#-accessing-services)
- [Monitoring Features](#-monitoring-features)
- [Testing](#-testing)
- [Troubleshooting](#-troubleshooting)

## 🎯 Overview

This project demonstrates enterprise-grade monitoring for Java web applications featuring:

- ☕ **Java Webapp** - Servlet-based app on Tomcat 9 with custom metrics
- 📊 **Prometheus** - Time-series database scraping metrics every 15s
- 📈 **Grafana** - Pre-configured dashboards with auto-provisioning
- 🐳 **Docker Compose** - One-command deployment of entire stack

## 🏗️ Architecture

```
┌─────────────────┐     Scrapes      ┌──────────────────┐
│   Java WebApp   │◄─────────────────│   Prometheus     │
│   Port: 8080    │  /metrics @ 15s  │   Port: 9090     │
│                 │                  │                  │
│  • MainServlet  │                  │  • Metrics DB    │
│  • Metrics API  │                  │  • Query Engine  │
└─────────────────┘                  └────────┬─────────┘
                                              │
                                              │ Data Source
                                              ▼
                                     ┌──────────────────┐
                                     │     Grafana      │
                                     │   Port: 3000     │
                                     │                  │
                                     │  • Dashboards    │
                                     │  • Visualization │
                                     └──────────────────┘
```

## ✅ Prerequisites

Before you begin, ensure you have:

- 🐳 Docker Engine (20.10 or higher)
- 🔧 Docker Compose (1.29 or higher)
- 💾 4GB+ RAM available
- 🔌 Ports free: `8080`, `9090`, `3000`

Check your Docker installation:
```bash
docker --version
docker-compose --version
```

## ⚡ Quick Start

### Step 1: Build the Application Image

```bash
docker build -t prometheus_grafana_monitoring_for_java_webapp:1.0 .
```

### Step 2: Start All Services

```bash
cd monitoring
docker-compose up -d
```

### Step 3: Verify Deployment

```bash
# Check all containers are running
docker-compose ps

# Test the application
curl http://localhost:8080/?name=World

# Check metrics endpoint
curl http://localhost:8080/metrics
```

That's it! 🎉 Your monitoring stack is ready.

## 📁 Project Structure

```
.
├── src/main/java/com/sap/docker/
│   ├── MainServlet.java          # Main application with metrics
│   └── MetricsServlet.java       # Prometheus metrics endpoint
├── monitoring/
│   ├── docker-compose.yml        # Stack orchestration
│   ├── prometheus/
│   │   └── prometheus.yml        # Scrape configuration
│   └── grafana/
│       └── provisioning/
│           ├── datasources/
│           │   └── datasource.yml     # Auto Prometheus connection
│           └── dashboards/
│               ├── dashboard.yml      # Dashboard provider config
│               └── java-webapp-dashboard.json  # Pre-built dashboard
├── k8s/                          # Kubernetes manifests (optional)
├── Dockerfile                    # Multi-stage build
├── pom.xml                       # Maven dependencies
└── load-test.sh                  # Traffic generator script
```

## ⚙️ Configuration

### Prometheus Scraping

The Prometheus configuration automatically scrapes:

- **Self-monitoring**: `prometheus:9090`
- **Java App**: `java-app:8080/metrics` every 15 seconds

### Grafana Auto-Provisioning

Grafana is pre-configured with:
- ✅ Prometheus datasource (automatic connection)
- ✅ Java Webapp dashboard (4 panels)
- ✅ Admin credentials: `admin` / `admin`

### Application Metrics

The Java app exposes these custom metrics:

| Metric | Type | Description |
|--------|------|-------------|
| `http_requests_total` | Counter | Total HTTP requests by method, endpoint, status |
| `http_request_duration_seconds` | Histogram | Request latency distribution |
| `http_active_requests` | Gauge | Currently processing requests |

## 🌐 Accessing Services

| Service | URL | Login |
|---------|-----|-------|
| 🌍 **Java Webapp** | http://localhost:8080 | None |
| 🔍 **Prometheus** | http://localhost:9090 | None |
| 📊 **Grafana** | http://localhost:3000 | admin / admin |

### Verification Checklist

✅ **Prometheus Targets**
- Navigate to: http://localhost:9090/targets
- Status should show: `java-webapp` target as **UP** (green)

✅ **Grafana Dashboard**
- Login: http://localhost:3000
- Go to: **Dashboards** → **Browse** → **Java Webapp Metrics**
- You should see 4 panels with live data

### Useful Prometheus Queries

Access Prometheus at http://localhost:9090/graph and try these:

```promql
# Request rate per second
rate(http_requests_total[1m])

# Average response time
rate(http_request_duration_seconds_sum[5m]) / rate(http_request_duration_seconds_count[5m])

# 95th percentile latency
histogram_quantile(0.95, rate(http_request_duration_seconds_bucket[5m]))

# Error rate (5xx responses)
rate(http_requests_total{status=~"5.."}[1m])

# Success rate percentage
sum(rate(http_requests_total{status="200"}[5m])) / sum(rate(http_requests_total[5m])) * 100
```

