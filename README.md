# 🏗️ Hacom Microservices

Proyecto de microservicios para procesamiento de pedidos con Spring Boot, gRPC, Akka, MongoDB y SMPP.

## 🚀 Servicios

| Servicio | Puerto | Descripción |
|----------|--------|-------------|
| **Order Service** | 9898 | Procesamiento de pedidos con gRPC y Akka |
| **SMS Service** | 9899 | Envío de SMS via SMPP |
| **MongoDB** | 27017 | Base de datos |
| **Prometheus** | 9090 | Métricas |


## Inicio Rápido

### **1. Levantar infraestructura**
```bash
docker-compose up -d
```

### **2. Compilar servicios**
```bash
# Compilar Order Service
./gradlew :hacom-order-service:build

# Compilar SMS Service
./gradlew :hacom-sms-service:build
```

### **3. Ejecutar servicios**
```bash
# Order Service
./gradlew :hacom-order-service:bootRun

# SMS Service  
./gradlew :hacom-sms-service:bootRun
```

## Endpoints

### **Order Service (9898)**
- `GET /api/orders/{orderId}/status` - Estado del pedido
- `GET /api/orders/count` - Total por rango de fecha
- `GET /actuator/prometheus` - Métricas

### **SMS Service (9899)**
- `POST /api/sms/send` - Enviar SMS
- `GET /api/sms/test` - Probar SMS

## Crear Órdenes (gRPC)

### **1. Instalar grpcurl**
```bash
sudo apt update && sudo apt install -y grpcurl
```

### **2. Crear una Orden**
```bash
# Crear orden con grpcurl
grpcurl -plaintext -d '{
  "order_id": "ORD-001",
  "client_id": "CLIENT-123",
  "client_phone": "+1234567890",
  "items": [
    {
      "item_id": "ITEM-001",
      "item_name": "Producto 1",
      "quantity": 2,
      "price": 25.50
    },
    {
      "item_id": "ITEM-002",
      "item_name": "Producto 2", 
      "quantity": 1,
      "price": 15.75
    }
  ]
}' localhost:9091 com.hacom.order.OrderService/CreateOrder
```

### **3. Verificar Orden Creada**
```bash
# Consultar estado de la orden
curl http://localhost:9898/api/orders/ORD-001/status

# Ver total de órdenes
curl "http://localhost:9898/api/orders/count?startDate=2025-01-01T00:00:00Z&endDate=2025-12-31T23:59:59Z"
```

## 🧪 Pruebas

### **Postman Collection**
Importa la colección `Hacom-Microservices.postman_collection.json` en Postman para probar todos los endpoints.

### **Variables de Entorno en Postman:**
- `orderServiceUrl`: `http://localhost:9898`
- `smsServiceUrl`: `http://localhost:9899`
- `prometheusUrl`: `http://localhost:9090`
- `mongoExpressUrl`: `http://localhost:8081`
