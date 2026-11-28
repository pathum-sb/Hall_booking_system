# Graph Report - Hallbookingsystem  (2026-11-28)

## Corpus Check
- 12 files · ~6,585 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 72 nodes · 71 edges · 16 communities (14 shown, 2 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Lab & Lecture Hall Reservation System — Finalized Project Architecture
- 11. Functional & Mockup-Aligned Screen Specifications
- MainActivity.kt
- HallReservationApp.kt
- 23. Implementation Priorities and Critical Corrections
- 5. Database Architecture
- gradlew
- ExampleInstrumentedTest
- ExampleUnitTest
- 7. Repository Layer
- 8. ViewModel & UI State Architecture

## God Nodes (most connected - your core abstractions)
1. `Lab & Lecture Hall Reservation System — Finalized Project Architecture` - 24 edges
2. `11. Functional & Mockup-Aligned Screen Specifications` - 9 edges
3. `HallReservationApp` - 4 edges
4. `AppContainer` - 4 edges
5. `5. Database Architecture` - 4 edges
6. `23. Implementation Priorities and Critical Corrections` - 4 edges
7. `MainActivity` - 3 edges
8. `HallReservationTheme()` - 3 edges
9. `7. Repository Layer` - 3 edges
10. `8. ViewModel & UI State Architecture` - 3 edges

## Surprising Connections (you probably didn't know these)
- None detected - all connections are within the same source files.

## Import Cycles
- None detected.

## Communities (16 total, 2 thin omitted)

### Community 0 - "Lab & Lecture Hall Reservation System — Finalized Project Architecture"
Cohesion: 0.10
Nodes (19): 10. Navigation Architecture, 12. Authentication & Session Management, 13. Input Validation (`ValidationUtils.kt`), 14. UI Design System, 15. Seed Data (`SeedData.kt`), 16. Testing Strategy, 17. Coding Standards, 18. Scope Limitations (Out of Scope) (+11 more)

### Community 1 - "11. Functional & Mockup-Aligned Screen Specifications"
Cohesion: 0.22
Nodes (9): 11.1 Welcome Screen, 11.2 Login Screen, 11.3 Registration Screen, 11.4 Dashboard Screen, 11.5 Reservation Details Screen, 11.6 All Schedules Screen, 11.7 Calendar Screen, 11.8 Settings Screen (+1 more)

### Community 2 - "MainActivity.kt"
Cohesion: 0.39
Nodes (5): HallReservationAppRoot(), MainActivity, HallReservationTheme(), Bundle, ComponentActivity

### Community 3 - "HallReservationApp.kt"
Cohesion: 0.60
Nodes (4): AppContainer, HallReservationApp, Application, Context

### Community 4 - "23. Implementation Priorities and Critical Corrections"
Cohesion: 0.50
Nodes (4): 23. Implementation Priorities and Critical Corrections, Architecture Flexibility, Database & Security Corrections, Priority Tiers

### Community 5 - "5. Database Architecture"
Cohesion: 0.50
Nodes (4): 5.1 Users Table, 5.2 Schedules Table, 5.3 Database & Security Rules, 5. Database Architecture

### Community 6 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 9 - "7. Repository Layer"
Cohesion: 0.67
Nodes (3): 7.1 `AuthRepository`, 7.2 `ScheduleRepository`, 7. Repository Layer

### Community 10 - "8. ViewModel & UI State Architecture"
Cohesion: 0.67
Nodes (3): 8.1 `AuthViewModel` & `AuthUiState`, 8.2 `ScheduleViewModel` & `ScheduleUiState`, 8. ViewModel & UI State Architecture

## Knowledge Gaps
- **36 isolated node(s):** `1. Project Overview`, `2. Technology Stack`, `3. Architectural Pattern`, `4. Project Directory Structure`, `5.1 Users Table` (+31 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **2 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Lab & Lecture Hall Reservation System — Finalized Project Architecture` connect `Lab & Lecture Hall Reservation System — Finalized Project Architecture` to `11. Functional & Mockup-Aligned Screen Specifications`, `23. Implementation Priorities and Critical Corrections`, `5. Database Architecture`, `7. Repository Layer`, `8. ViewModel & UI State Architecture`?**
  _High betweenness centrality (0.325) - this node is a cross-community bridge._
- **Why does `11. Functional & Mockup-Aligned Screen Specifications` connect `11. Functional & Mockup-Aligned Screen Specifications` to `Lab & Lecture Hall Reservation System — Finalized Project Architecture`?**
  _High betweenness centrality (0.121) - this node is a cross-community bridge._
- **Why does `5. Database Architecture` connect `5. Database Architecture` to `Lab & Lecture Hall Reservation System — Finalized Project Architecture`?**
  _High betweenness centrality (0.048) - this node is a cross-community bridge._
- **What connects `1. Project Overview`, `2. Technology Stack`, `3. Architectural Pattern` to the rest of the system?**
  _36 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Lab & Lecture Hall Reservation System — Finalized Project Architecture` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._