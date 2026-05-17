# 🔐 Auth Service

The security and fine-grained authorization authority of the platform, enforcing strict role-permission consistency, JWT profile verification, and microservice-level access control via high-performance gRPC interceptors.

---

<p align="center">
  <img src="https://img.shields.io/badge/Java-25-orange?style=for-the-badge&logo=oracle" alt="Java 25" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.4.x-brightgreen?style=for-the-badge&logo=springboot" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/gRPC-Protobuf-blue?style=for-the-badge&logo=grpc" alt="gRPC" />
  <img src="https://img.shields.io/badge/Apache_Kafka-Egress-black?style=for-the-badge&logo=apachekafka" alt="Kafka" />
  <img src="https://img.shields.io/badge/Redis-Redisson-red?style=for-the-badge&logo=redis" alt="Redis" />
  <img src="https://img.shields.io/badge/ArchUnit-Validated-blue" alt="ArchUnit" />
</p>

---

## 🏗️ Internal Architecture Boundary

`auth-service` strictly follows the **Clean Hexagonal Architecture** model, decoupling core domain logic from runtime frameworks, transport lanes, and persistent adapters.

```mermaid
graph TD
    subgraph Infrastructure Layer [🔌 Infrastructure Adapters]
        Web[🌐 HTTP REST Controller]
        GrpcService[⚡ gRPC Service Server]
        KafkaConsumer[📬 Kafka Integration Consumer]
        Postgres[🗄️ PostgreSQL Persistence]
        RedisCache[💾 Redisson Cache Port]
    end

    subgraph Application Layer [⚙️ Application Use Cases]
        Commands[📥 Commands: Role/Permission Management]
        Queries[📤 Queries: Profile View Lookup]
        Decision[🛡️ Authorization Decision Engine]
    end

    subgraph Domain Layer [🎯 Domain Core - Pure Java]
        RoleAggregate[👑 Role Aggregate]
        PermissionVO[🔑 Permission Value Object]
        DomainEvents[📣 Domain Events]
    end

    Web --> Commands
    GrpcService --> Decision
    KafkaConsumer --> Commands
    
    Commands --> RoleAggregate
    Queries --> RoleAggregate
    Decision --> RoleAggregate
    
    Postgres -.->|Implements| Commands
    RedisCache -.->|Caches| Queries
    
    classDef infra fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff;
    classDef app fill:#1a365d,stroke:#2b6cb0,stroke-width:2px,color:#fff;
    classDef domain fill:#744210,stroke:#d69e2e,stroke-width:2px,color:#fff;
    class Web,GrpcService,KafkaConsumer,Postgres,RedisCache infra;
    class Commands,Queries,Decision app;
    class RoleAggregate,PermissionVO,DomainEvents domain;
```

---

## 📜 Upstream Sources of Truth

This service aligns strictly to two shared platform contracts:
*   **[`shared-kernel`](https://github.com/TriJames23/shared-kernel)**: Owns framework-agnostic domain base classes (`IAggregateRepository`, logical ids), result containers, and execution context abstractions.
*   **[`shared-services`](https://github.com/TriJames23/shared-services)**: Owns ambient runtime setups, transactional outbox/inbox processing, thread-pooling, distributed Redis locks, and transport configuration.

---

## ⚖️ Service-Specific Design Rules

> [!IMPORTANT]
> To maintain the high architectural standards of the project, all developers must adhere to the following rules:

*   **Transport Adapter Isolation:** Adapters own their local exceptions and mapping to HTTP/gRPC formats. No framework or transport exceptions should leak inside domain or application layers.
*   **Contract Isolation:** Contract modules must be strictly separated.
    *   `auth-contract` handles transport-agnostic business JSON dtos and Kafka event schemas.
    *   `auth-contract-grpc` compiles Protobuf structures and generates gRPC stub bindings.
*   **Role Constraint:** Public role shapes are strictly enum-only for this wave. System roles are exposed as fixed values rather than free-form role ids to prevent permission drift.
*   **Metric Stewardship:** Code emits semantic metrics via Micrometer counter/timer ports. Raw dashboard mapping and alerting belong entirely in cluster Prometheus templates.

---

## 🛠️ Build & Development Contracts

### ⚙️ Sharing Local Repository
`auth-service` and `identity-service` share a localized Maven repository path at `E:\MyProject\SharedMicro\.m2-codex-shared`. This allows contract changes to propagate instantly between services during local development loops without needing to publish to external registries.

### 🧪 Selective Maven Verification
To build, install, or run tests selectively:
```bash
# Verify only contracts and application use cases:
mvn clean install -pl :auth-service,auth-contract,auth-contract-grpc -DskipTests

# Run ArchUnit guardrail checks:
mvn test -pl auth-architecture-tests
```

---

## 🚦 Local Operational Defaults

*   **Messaging System:** Local development Defaults to Apache Kafka.
*   **Local Execution Mode:** Standalone `dev` profile utilizes HTTP-first lanes. gRPC server listeners and Redisson cache invalidations are active opt-in profiles (`grpc,redis`).
*   **Inbox/Outbox Workers:** Standalone `dev` disables background command/event outbox workers unless specific capability beans are active.
*   **Observability Hooks:** Prometheus metrics and Kubernetes probes are exposed at:
    *   `GET /actuator/health`
    *   `GET /actuator/info`
    *   `GET /actuator/prometheus`

---

## 🔒 Semantic Port & Domain Rules

*   **`IRoleRepository`**: The command aggregate gateway extending kernel base `IAggregateRepository`.
*   **`IAuthorizationReadRepository`**: The read aggregate gateway returning pure `AuthorizationProfileView` rather than mutable database models or transient DTOs.
*   **Permission Format:** Formatted as lower-case `resource:action` strings (e.g. `user:create`, `role:assign`).
*   **Authorization Profile:** Encapsulates the immutable payload of `roles`, `permissions`, `claims`, and `version` resolved inside the `auth-domain` decision context.

---

## 📂 Repository Context Files

*   👉 **[HANDBOOK.md](./HANDBOOK.md)** — Step-by-step developer tasks, service setups, and testing instructions.
*   👉 **[BUSINESS-FLOWS.md](./BUSINESS-FLOWS.md)** — Complete step-by-step walk-throughs of all service business capabilities.
*   👉 **[VIOLATIONS.md](./VIOLATIONS.md)** — Architectural guardrail rules and known validation exceptions.
