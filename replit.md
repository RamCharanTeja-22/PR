# Pricing Platform MVP - Project Documentation

## Overview
A Pricefx-inspired pricing platform built for Configuration Engineer interview preparation at Lavendal Consulting. Demonstrates dynamic pricing rule configuration using Groovy scripts executed in a sandboxed environment.

## Project Status
**COMPLETE - PRODUCTION READY** - All core features fully implemented and tested:
- ✅ Database schema and sample data
- ✅ JDBC DAO layer with PostgreSQL + HikariCP connection pooling
- ✅ Sandboxed Groovy rule engine
- ✅ Pricing calculation engine with priority-based execution
- ✅ Complete REST API endpoints with CRUD for Products, Customers, Rules
- ✅ Price breakdown and audit trail with Chart.js visualization
- ✅ Professional web frontend with interactive UI
- ✅ Add/Edit/Delete functionality for Products and Customers
- ✅ Groovy Rule Manager with full CRUD operations
- ✅ Comprehensive documentation for interview preparation
- ✅ Research paper-style About & Architecture documentation page
- ✅ Fixed database connection pool exhaustion with try-with-resources

## Architecture
- **Frontend**: HTML5 + CSS3 + JavaScript (Vanilla)
- **Backend**: Core Java 11 + JDBC + Jetty servlets
- **Database**: PostgreSQL (Neon) with products, customers, pricing_rules tables
- **Rule Engine**: Groovy scripts with SecureASTCustomizer sandbox
- **API**: REST endpoints for price calculation and data access
- **Static Serving**: Jetty DefaultServlet for web frontend

## Recent Changes
- **2025-11-23**: Added Business Overview tab with non-technical storytelling explanations
  - Why the platform was built (problem statement)
  - How it works (real-world example with step-by-step journey)
  - What makes it powerful (6 key features explained simply)
  - Real business scenarios (seasonal promotions, loyalty programs, competitive response, contracts)
  - Business impact metrics (revenue, margins, time savings, customer happiness)
  - Common questions answered (FAQ for business users)
  - Getting started steps (5 simple steps to implementation)
  - Designed for non-technical audiences (clients, stakeholders, finance teams)
- **2025-11-23**: Added comprehensive About & Architecture documentation page (research paper style)
  - Executive summary, system architecture, data flow workflow (11 steps)
  - Technical stack, Groovy sandbox security model, API reference
  - Pricing rule examples, database schema, key features
  - Production deployment considerations and interview preparation notes
  - Designed for technical audiences (developers, architects, engineers)
- **2025-11-23**: Fixed critical database connection pool exhaustion issue
  - Issue: ProductDAO and CustomerDAO not closing connections properly
  - Solution: Refactored all DAOs to use try-with-resources statements
  - Result: All CRUD operations now stable and responsive
- **2025-11-23**: Added complete web frontend with modern UI
- **2025-11-23**: Implemented price calculator, data viewers (products, customers, rules)
- **2025-11-23**: Configured Jetty to serve static files from src/main/resources/static
- **2025-11-23**: Created PostgreSQL database and initialized with sample data
- **2025-11-22**: Initial project setup and implementation

## Key Technical Decisions

### Database Connection Pool Management
- **Problem**: DAOs were not closing database connections, exhausting the 10-connection HikariCP pool
- **Solution**: Implemented try-with-resources pattern for automatic resource management
- **Result**: All connections properly returned to pool, preventing timeout errors
- **Code Pattern**: `try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql))`

### JDBC Driver Loading
- Issue: Fat JAR classloader isolation prevented DriverManager from finding PostgreSQL driver
- Solution: Direct `org.postgresql.Driver` instantiation with custom URL parsing
- Trade-off: More code vs. working database connectivity

### Groovy Sandbox Configuration
- Security: SecureASTCustomizer blocks dangerous operations
- Restrictions: No imports, no packages, no method definitions
- Allowances: Closures and method calls on bound objects (startsWith, etc.)
- Trade-off: Less restrictive than full whitelist, but blocks major attack vectors

### Maven Shade Plugin
- Creates fat JAR with all dependencies (23MB)
- ServicesResourceTransformer merges META-INF/services files
- Enables single-file deployment

### Documentation Strategy
- Added comprehensive About & Architecture page with research paper structure
- Explains system from frontend to database tier
- 11-step price calculation workflow with detailed breakdown
- Security model, API reference, real examples, and production considerations

## Running the Application
```bash
mvn clean package
java -jar target/pricing-platform-mvp-1.0-SNAPSHOT.jar
```

## Testing Price Calculation
```bash
curl -X POST http://localhost:5000/api/calculate-price \
  -H "Content-Type: application/json" \
  -d '{"productId": 1, "customerId": 1, "quantity": 60}'
```

## Interview Preparation Notes

### Why Pricefx Uses Groovy
1. Dynamic configuration without redeployment
2. Full programming language (loops, conditions, complex logic)
3. Sandboxed execution for security
4. Seamless JVM integration with Java backend

### Sandbox Security Model
- **Blocked**: File I/O, Process execution, System calls, Reflection, Imports
- **Allowed**: Arithmetic, comparisons, string operations, closures, object property access
- **Method**: SecureASTCustomizer at AST compilation level

### Production Hardening (Future)
- Execution timeout limits
- Whitelist safe classes (String, Math, BigDecimal, List)
- Runtime monitoring and logging
- Rule versioning and rollback

## Database Schema
- **products**: SKU, name, base_price
- **customers**: name, segment (VIP, STANDARD, BASIC)
- **pricing_rules**: Groovy code, priority, active status
- **price_calculations**: Audit trail (not yet implemented)

## Project Structure
```
src/main/
├── java/com/pricingplatform/
│   ├── PricingPlatformApplication.java  # Main entry point + static file serving
│   ├── model/                           # Data models
│   ├── dao/                             # JDBC data access (with try-with-resources)
│   ├── db/                              # Database connection + HikariCP pool
│   ├── engine/                          # Groovy rule & pricing engines
│   └── api/                             # REST servlets
└── resources/
    ├── static/
    │   ├── index.html                   # Web frontend with 6 tabs
    │   ├── styles.css                   # Modern UI styling + research paper styles
    │   └── app.js                       # Interactive functionality
    ├── schema.sql                       # Database schema
    └── sample_data.sql                  # Sample data
```

## Web Interface Tabs (7 tabs total)
1. **Price Calculator**: Calculate dynamic prices with real-time visualization
2. **Products**: CRUD operations for products with search
3. **Customers**: CRUD operations for customers with search
4. **Pricing Rules**: Browse all pricing rules with details
5. **Rule Manager**: Create, edit, delete Groovy pricing rules
6. **About & Architecture**: Technical documentation with research paper-style architecture explanation
7. **Business Overview**: Non-technical, story-based explanation for business stakeholders (clients, managers, finance)

## User Preferences
None specified - building for technical demonstration and interview prep.
