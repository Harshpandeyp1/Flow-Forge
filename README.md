# FlowForge

**FlowForge** is a distributed, DAG-based workflow orchestration engine and task scheduler built with Java and Spring Boot. Unlike standard CRUD applications, FlowForge solves real-world distributed systems and algorithmic challenges—validating dependency graphs, maximizing parallel execution across asynchronous workers, guaranteeing reliability via the Transactional Outbox pattern, and leveraging AI to generate and explain complex workflows.

---

## Core Capabilities

- **DAG Validation & Cycle Detection:** Parses user-defined workflows as Directed Acyclic Graphs (DAGs) and validates structural integrity before execution.
- **Dependency-Aware Parallel Scheduling:** Dynamically resolves task readiness using indegree tracking and dispatches independent tasks concurrently.
- **Distributed Worker Coordination:** Decouples orchestration from execution using message queues (RabbitMQ) and configurable worker thread pools.
- **Fault Tolerance & Self-Healing:** Implements exponential backoff retries, Dead-Letter Queues (DLQ), worker heartbeats, idempotency keys, and the Transactional Outbox pattern.
- **Real-Time Observability:** Streams live task state transitions and execution progress to clients via WebSockets / Server-Sent Events (SSE) with end-to-end correlation IDs.
- **AI Workflow Assistant:** Generates valid workflow DAGs from natural language prompts and provides plain-English explanations of execution bottlenecks and failure paths.

---

## Architecture & System Design

FlowForge is structured as a **Modular Monolith** designed for horizontal worker scalability and strict fault isolation.

### High-Level Execution Flow

1. **Ingestion & Validation:** A workflow definition is submitted via REST API (secured with JWT & Spring Security). The graph engine verifies there are no cyclic dependencies and computes the Critical Path.
2. **Reliable Event Publishing:** State mutations and initial ready-task events are written atomically to the database using the **Transactional Outbox** pattern, preventing dual-write inconsistencies between the database and RabbitMQ.
3. **Asynchronous Dispatch:** Background relay workers publish outbox events to RabbitMQ exchanges.
4. **Concurrent Execution:** Distributed workers consume tasks, verify idempotency via Redis to prevent duplicate side effects, execute workloads on bounded thread pools, and emit heartbeats.
5. **Dynamic Resolution & Live Streaming:** Upon task completion, the engine decrements downstream indegrees, enqueues newly unblocked tasks, caches state in Redis, and pushes real-time updates via WebSocket/SSE.

### System Design Matrix

| Concept | Implementation in FlowForge |
| :--- | :--- |
| **Architecture** | Modular Monolith (Java + Spring Boot) |
| **Asynchronous Messaging** | RabbitMQ (Task dispatch, routing, Dead-Letter Queues) |
| **Caching & Coordination** | Redis (Execution state caching, idempotency deduplication, worker heartbeats) |
| **Data Consistency** | Transactional Outbox Pattern + Database Indexing |
| **Fault Tolerance** | Exponential backoff retries, DLQ isolation, stale-worker recovery |
| **Real-Time Streaming** | WebSockets / SSE for live DAG node state updates |
| **Security** | Stateless JWT Authentication + Spring Security RBAC |
| **Observability** | Structured logging, correlation IDs (`traceId`), execution metrics |
| **DevOps & CI/CD** | Docker, Docker Compose, GitHub Actions |

---

## Algorithmic Foundation (DSA in Production)

FlowForge applies core Data Structures and Algorithms directly to scheduling and concurrency optimization:

| Data Structure / Algorithm | Role in FlowForge |
| :--- | :--- |
| **Directed Acyclic Graph (DAG)** | Models tasks as vertices and execution dependencies as directed edges. |
| **Depth-First Search (DFS)** | Detects cycles (`3-color` state tracking: unvisited, visiting, visited) during workflow validation. |
| **Kahn’s Algorithm (BFS + Indegree)** | Tracks unfinished dependencies (`indegree == 0`) to identify and dispatch all parallelizable tasks simultaneously. |
| **Critical Path Method (CPM)** | Computes the longest weighted dependency chain to estimate minimum theoretical workflow completion time. |
| **PriorityQueue (Min/Max Heap)** | Orders ready tasks based on priority, SLA deadlines, or critical path weight. |
| **HashMap & HashSet** | Provides $O(1)$ adjacency list lookups, state transitions, and visited/completed node tracking. |

### Concurrency Example

Given a diamond dependency graph:

```text
    ┌──► Task B ──┐
Task A            ├──► Task D
    └──► Task C ──┘
