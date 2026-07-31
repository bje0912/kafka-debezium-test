# kafka-debezium-test

Java 21, Spring Boot 3, Gradle 기반에서 MySQL CDC -> Debezium Kafka Connect -> Kafka topic -> Spring Boot consumer 흐름을 로컬에서 바로 확인할 수 있는 토이 프로젝트입니다.

## 1. 프로젝트 목적

이 프로젝트는 아래 흐름을 한 번에 검증하는 것을 목표로 합니다.

1. Spring Boot API가 MySQL `testdb.customers` 데이터를 변경한다.
2. MySQL binlog를 Debezium MySQL connector가 읽는다.
3. Debezium이 Kafka topic `mysql-server.testdb.customers`에 CDC 이벤트를 발행한다.
4. Spring Boot consumer가 Kafka CDC 이벤트를 소비한다.
5. `GET /api/cdc-events`로 최근 수신 이벤트를 확인한다.
6. Kafka UI에서 같은 이벤트를 시각적으로 확인한다.

## 2. 사용 기술 및 고정 버전

- Java 21
- Spring Boot 3.5.16
- Gradle Wrapper
- MySQL 8.4
- Apache Kafka 3.9.1
- Debezium Connect 3.2.2.Final
- Kafka UI v0.7.2
- Spring Kafka
- Spring Data JPA
- Swagger UI (`springdoc-openapi`)

## 3. 사전 준비

- Docker Desktop 또는 Docker Engine 실행
- Java 21 설치
- 프로젝트 루트에서 명령 실행

참고:

- `docker/mysql/init` 아래 SQL은 MySQL 데이터 볼륨이 비어 있을 때만 자동 실행됩니다.

## 4. 전체 실행 순서

### 4-1. 인프라 실행

```
docker compose up -d
docker compose ps
```

정상 상태라면 `mysql`, `kafka`, `kafka-connect`, `kafka-ui`가 모두 `Up (healthy)`로 보여야 합니다.

### 4-2. Debezium connector 등록

최초 등록:

```
curl -X POST http://localhost:8083/connectors \
  -H "Content-Type: application/json" \
  --data-binary @docker/debezium/mysql-connector.json
```

등록 상태 확인:

```
http://localhost:8083/connectors
http://localhost:8083/connectors/mysql-connector/status
```

정상 상태라면 `connector.state = RUNNING`, `tasks[0].state = RUNNING` 이어야 합니다.

### 4-3. Spring Boot 애플리케이션 실행

실행 후 확인 URL:

- Swagger UI: <http://localhost:8081/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8081/v3/api-docs>
- CDC 조회 API: <http://localhost:8081/api/cdc-events>

### 4-4. CDC 흐름 확인

1. `POST /api/customers` 호출
2. `PUT /api/customers/{id}` 호출
3. `DELETE /api/customers/{id}` 호출
4. `GET /api/cdc-events`에서 `c`, `u`, `d` 이벤트 확인
5. Kafka UI에서 `mysql-server.testdb.customers` topic 메시지 확인

## 5. 서비스별 포트와 역할

| 서비스 | 포트 | 역할 |
| --- | --- | --- |
| Spring Boot | `8081` | REST API, MySQL write, Kafka CDC consumer |
| Kafka UI | `8080` | topic, message, connector 상태 확인 |
| Kafka Connect | `8083` | Debezium MySQL connector 등록 및 상태 확인 |
| Kafka | `9092` | 로컬 외부 접속용 Kafka broker |
| MySQL | `3306` | CDC source DB |

컨테이너 내부 통신용 주요 주소:

- Kafka 내부 bootstrap server: `kafka:29092`
- Kafka Connect 내부 주소: `http://kafka-connect:8083`
- MySQL 내부 주소: `mysql:3306`

## 6. 주요 리소스 정리

### 6-1. Source DB

- 데이터베이스: `testdb`
- 대상 테이블: `customers`

초기화 SQL:

- `docker/mysql/init/01-create-debezium-user.sql`
- `docker/mysql/init/02-create-testdb.sql`
- `docker/mysql/init/03-create-customers-table.sql`

### 6-2. Debezium connector 설정

설정 파일:

- `docker/debezium/mysql-connector.json`

주요 설정 값:

- connector name: `mysql-connector`
- connector class: `io.debezium.connector.mysql.MySqlConnector`
- source db host: `mysql`
- source db port: `3306`
- source db user: `debezium`
- topic prefix: `mysql-server`
- include database: `testdb`
- include table: `testdb.customers`
- snapshot mode: `initial`
- schema history topic: `schema-history.mysql-server`

### 6-3. Kafka topic

주요 topic:

- CDC topic: `mysql-server.testdb.customers`
- schema history topic: `schema-history.mysql-server`
- Kafka Connect 내부 topic:
  - `kafka-debezium-test-connect-configs`
  - `kafka-debezium-test-connect-offsets`
  - `kafka-debezium-test-connect-status`

## 7. API 예시

### 7-1. 고객 생성

```
curl -X POST http://localhost:8081/api/customers `
  -H "Content-Type: application/json" `
  -d '{"name":"Alice","email":"alice@example.com","status":"ACTIVE"}'
```

### 7-2. 고객 수정

```
curl -X PUT http://localhost:8081/api/customers/1 `
  -H "Content-Type: application/json" `
  -d '{"name":"Alice Updated","email":"alice@example.com","status":"INACTIVE"}'
```

### 7-3. 고객 삭제

```
curl -X DELETE http://localhost:8081/api/customers/1
```

### 7-4. 최근 CDC 이벤트 조회

```
curl http://localhost:8081/api/cdc-events
```

예상 응답 형태:

```json
[
  {
    "op": "d",
    "before": {
      "id": 12,
      "name": "aaa",
      "email": "aaa@example.com",
      "status": "INACTIVE",
      "createdAt": null,
      "updatedAt": null
    },
    "after": null
  },
  {
    "op": "u",
    "before": {
      "id": 12,
      "name": "aaa",
      "email": "aaa@example.com",
      "status": "ACTIVE",
      "createdAt": null,
      "updatedAt": null
    },
    "after": {
      "id": 12,
      "name": "aaa",
      "email": "aaa@example.com",
      "status": "INACTIVE",
      "createdAt": null,
      "updatedAt": null
    }
  },
  {
    "op": "c",
    "before": null,
    "after": {
      "id": 12,
      "name": "aaa",
      "email": "aaa@example.com",
      "status": "ACTIVE",
      "createdAt": null,
      "updatedAt": null
    }
  }
]
```

`op` 값 의미:

- `c`: create
- `u`: update
- `d`: delete
- `r`: snapshot read

## 8. Kafka UI 확인 포인트

Kafka UI 접속 URL:

- <http://localhost:8080>

확인할 항목:

1. 클러스터 이름 `local`
2. topic 이름 `mysql-server.testdb.customers`
3. 메시지 payload 내부 `payload.op`, `payload.before`, `payload.after`
4. Kafka Connect 메뉴에서 `mysql-connector` 상태

Kafka UI 로컬 API로 topic 메시지 확인 예시:

```
curl "http://localhost:8080/api/clusters/local/topics/mysql-server.testdb.customers/messages?limit=10&seekType=BEGINNING"
```

## 9. 자주 쓰는 확인 명령어

### 9-1. MySQL 접속 및 binlog 확인

MySQL 접속:

```
docker exec -it kafka-debezium-test-mysql mysql -uroot -prootpass
```

binlog 설정 확인:

```sql
SHOW VARIABLES LIKE 'log_bin';
SHOW VARIABLES LIKE 'binlog_format';
SHOW MASTER STATUS;
SHOW BINARY LOGS;
```

Debezium 계정 권한 확인:

```sql
SHOW GRANTS FOR 'debezium'@'%';
```

## 10. 참고 URL

- Spring Boot Swagger UI: <http://localhost:8081/swagger-ui.html>
- Spring CDC 조회 API: <http://localhost:8081/api/cdc-events>
- Kafka UI: <http://localhost:8080>
- Kafka Connect REST API: <http://localhost:8083/connectors>