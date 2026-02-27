# ─── Amazon Clone – Microservices Infrastructure Makefile ───────────────────
# Infrastructure Automation (docker-compose managed services)
# Usage: make <target>

COMPOSE = docker-compose
MVN     = ./mvnw

.PHONY: help up down restart logs status build clean \
        infra-up infra-down infra-logs \
        zipkin prometheus grafana kafka-ui

# ── Default target ──────────────────────────────────────────────────────────
help:
	@echo ""
	@echo "  Amazon Clone – Microservices Makefile"
	@echo "  ─────────────────────────────────────"
	@echo "  Infrastructure (Docker):"
	@echo "    make infra-up        Start all infrastructure (MongoDB, Redis, Kafka, Zipkin, Prometheus, Grafana)"
	@echo "    make infra-down      Stop all infrastructure"
	@echo "    make infra-logs      Tail infrastructure logs"
	@echo "    make status          Show running containers"
	@echo ""
	@echo "  Observability UIs:"
	@echo "    make zipkin          Open Zipkin (http://localhost:9411)"
	@echo "    make prometheus      Open Prometheus (http://localhost:9091)"
	@echo "    make grafana         Open Grafana (http://localhost:3001, admin/admin)"
	@echo "    make kafka-ui        Open Kafka UI (http://localhost:9090)"
	@echo "    make eureka          Open Eureka (http://localhost:8761)"
	@echo ""
	@echo "  Build:"
	@echo "    make build           Build all Maven modules (skip tests)"
	@echo "    make build-service S=auth-service   Build specific service"
	@echo ""
	@echo "  Cleanup:"
	@echo "    make clean           Remove Maven build artifacts"

# ── Infrastructure ───────────────────────────────────────────────────────────
infra-up:
	@echo ">>> Starting infrastructure services..."
	$(COMPOSE) up -d mongodb-auth mongodb-products mongodb-orders mongodb-vendor \
	              mongodb-notifications redis zookeeper kafka kafka-ui \
	              zipkin prometheus grafana
	@echo ">>> Infrastructure is up."
	@echo "    Kafka:      localhost:9092"
	@echo "    Redis:      localhost:6379"
	@echo "    Zipkin:     http://localhost:9411"
	@echo "    Prometheus: http://localhost:9091"
	@echo "    Grafana:    http://localhost:3001 (admin/admin)"
	@echo "    Kafka UI:   http://localhost:9090"

infra-down:
	@echo ">>> Stopping infrastructure..."
	$(COMPOSE) down

infra-logs:
	$(COMPOSE) logs -f --tail=100

status:
	$(COMPOSE) ps

# ── Observability shortcuts ──────────────────────────────────────────────────
zipkin:
	open http://localhost:9411 || xdg-open http://localhost:9411

prometheus:
	open http://localhost:9091 || xdg-open http://localhost:9091

grafana:
	open http://localhost:3001 || xdg-open http://localhost:3001

kafka-ui:
	open http://localhost:9090 || xdg-open http://localhost:9090

eureka:
	open http://localhost:8761 || xdg-open http://localhost:8761

# ── Build ────────────────────────────────────────────────────────────────────
build:
	@echo ">>> Building all modules (skipping tests)..."
	mvn clean package -DskipTests

build-service:
	@echo ">>> Building $(S)..."
	mvn clean package -DskipTests -pl $(S) -am

# ── Cleanup ──────────────────────────────────────────────────────────────────
clean:
	mvn clean

# ── Swagger UI shortcuts ─────────────────────────────────────────────────────
swagger-auth:
	open http://localhost:8081/swagger-ui.html || xdg-open http://localhost:8081/swagger-ui.html

swagger-product:
	open http://localhost:8082/swagger-ui.html || xdg-open http://localhost:8082/swagger-ui.html

swagger-order:
	open http://localhost:8083/swagger-ui.html || xdg-open http://localhost:8083/swagger-ui.html

swagger-vendor:
	open http://localhost:8084/swagger-ui.html || xdg-open http://localhost:8084/swagger-ui.html

swagger-admin:
	open http://localhost:8085/swagger-ui.html || xdg-open http://localhost:8085/swagger-ui.html

swagger-notification:
	open http://localhost:8086/swagger-ui.html || xdg-open http://localhost:8086/swagger-ui.html
