# DilliDera (दिल्ली डेरा)

### Roommate Discovery & Shared Accommodation Platform

[![Status](https://img.shields.io/badge/Status-In%20Development-orange)]()
[![Java](https://img.shields.io/badge/Java-25-orange)]()
[![Spring%20Boot](https://img.shields.io/badge/Spring%20Boot-Backend-brightgreen)]()
[![Next.js](https://img.shields.io/badge/Next.js-App%20Router-black)]()
[![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL%2018-blue)]()
[![License](https://img.shields.io/badge/License-TBD-lightgrey)]()

DilliDera is a roommate discovery and shared accommodation platform initially focused on Delhi NCR. It aims to simplify accommodation discovery through transparent pricing, verified users, lifestyle compatibility, Metro connectivity and reliable communication.

## 1. Vision

Finding accommodation should be about more than finding an available room.

DilliDera aims to help people find accommodation and compatible roommates while addressing common problems such as:

- Hidden accommodation expenses.
- Incompatible roommate lifestyles.
- Restrictive or undisclosed landlord policies.
- Unverified property listings.
- Poor communication between potential roommates.
- Difficulty finding replacement roommates.

Our objective is to build a transparent, trustworthy and user-centric accommodation ecosystem.

## 2. Core Features

### Property Discovery & Metro Accessibility

- Property discovery based on location.
- Nearest Metro Station disclosure.
- Metro line information.
- Actual walking distance and estimated walking time.
- Maximum distance filters.
- Future hub-based discovery around colleges, offices and business districts.

### Zero Hidden Cost

Transparent expense breakdown for every listing:

- Monthly rent.
- Security deposit.
- Electricity and water.
- Maid and cook.
- Wi-Fi and gas/LPG.
- Maintenance and brokerage.
- Other charges.

Expenses will be categorized into recurring, one-time, variable and undisclosed costs.

Undisclosed expenses will never automatically be treated as zero.

### No Restriction Tags

Standardized accommodation policy disclosures:

- No Curfew / 24x7 Entry.
- Friends Allowed.
- Non-Veg Friendly.
- No Owner Interference.

Additional distinctions will cover visitor timings, overnight guests, cooking restrictions and owner visits.

### User Verification

Verification options:

- College email verification.
- Student ID verification.
- Company internship offer letter verification.

Proposed verification badges:

- Verified Student.
- Verified Working Professional / Intern.

Secure document storage, restricted access, manual review and document retention policies will be implemented.

### Vibe & Habit Matching

An explainable, weighted rule-based roommate compatibility engine.

Matching factors include:

- Budget compatibility.
- Daily routines.
- Cleanliness.
- Food preferences.
- Social habits.
- Lifestyle compatibility.

Hard constraints will be applied before compatibility scoring. Users will receive understandable score breakdowns.

### Replacement Roommate

A structured replacement workflow:

1. Create a replacement request.
2. Specify dates, rent share and details.
3. Receive candidate applications.
4. Review candidates with existing roommates.
5. Obtain landlord approval where required.
6. Complete the replacement process.

### Real-Time Chat

Native messaging using Spring WebSocket and STOMP.

Planned functionality:

- One-to-one messaging.
- Property-related conversations.
- Matching conversations.
- Message persistence.
- Delivery and read receipts.
- Typing indicators and online status.
- Image and document sharing.
- Notifications.
- Blocking and reporting.

### Lifestyle Compatibility

Reusable lifestyle profiles covering:

- Washroom routines and morning schedules.
- Calls, guests and quiet hours.
- Food and lifestyle preferences.
- Spiritual and personal boundaries.
- Sleep, study and work schedules.

## 3. Technology Stack

### Frontend

- Next.js
- React
- TypeScript
- Next.js App Router
- Hybrid SSR + SSG + CSR
- Tailwind CSS
- React Hook Form
- Zod
- TanStack Query
- Zustand

### Backend

- Java 25
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- JWT Authentication
- Maven
- Flyway
- OpenAPI / Swagger

Architecture: Modular Monolith.

### Database

- PostgreSQL 18
- PostGIS
- UUID primary keys
- TIMESTAMPTZ timestamps
- NUMERIC monetary values
- GiST geographical indexes
- JSONB where appropriate

### Real-Time Communication

- Spring WebSocket
- STOMP
- PostgreSQL message persistence

### Infrastructure

- Docker
- GitHub
- GitHub Actions
- Managed PostgreSQL
- S3-compatible object storage
- Independent frontend and backend deployment

### External Integrations

- Google Maps Platform or Mappls.
- Email/SMS authentication and notification providers.
- Object storage for property images and verification documents.

## 4. Architecture

DilliDera follows a Modular Monolith architecture.

Backend base package:

`com.dillidera`

Planned modules:

```text
auth/
user/
property/
discovery/
matching/
verification/
expense/
chat/
replacement/
lifestyle/
notification/
moderation/
common/
```

Each module will maintain appropriate separation of controllers, services, repositories, entities, DTOs, mappers and exception handling.

### Frontend Rendering Strategy

- SSR: Public property listings and shareable pages.
- SSG: Static informational pages.
- CSR: Authenticated dashboards, chat and interactive filters.
- Server Components by default.
- Client Components for browser interactions.

Dynamic Open Graph metadata will support property sharing and WhatsApp link previews without exposing private information.

## 5. Database Design

Initial conceptual entities:

| Domain | Tables |
|---|---|
| Authentication | users, user_roles, user_profiles, refresh_tokens |
| Properties | properties, listings, property_media |
| Expenses | listing_expenses |
| Rules | listing_rules |
| Geography | metro_lines, metro_stations, metro_station_lines, hubs |
| Matching | lifestyle_profiles, lifestyle_preferences, match_results |
| Verification | verification_requests |
| Messaging | conversations, conversation_participants, messages, message_attachments |
| Replacement | replacement_requests, replacement_applications, replacement_approvals |
| Moderation | user_blocks, reports, audit_logs |

Database schema will evolve through version-controlled Flyway migrations.

## 6. Development Roadmap

| Phase | Focus |
|---|---|
| 1 | Foundation, authentication and user profiles |
| 2 | Property management and listing disclosures |
| 3 | Discovery and Metro accessibility |
| 4 | Lifestyle questionnaire and compatibility engine |
| 5 | Real-time chat, notifications and verification |
| 6 | Replacement roommate and moderation |
| 7 | Testing, security, optimization and deployment |

## 7. Engineering Principles

- Maintainable, production-oriented code.
- DTO-based API communication.
- Server-side authentication and authorization.
- Centralized exception handling.
- Database migrations through Flyway.
- Unit and integration testing.
- Secure document and credential handling.
- Meaningful Git commits.
- No secrets in source control.
- Avoid premature optimization.
- Never consider an implementation complete without verification.

## 8. Repository Structure

Planned monorepo structure:

```text
DilliDera/
│
├── frontend/
│   └── Next.js application
│
├── backend/
│   └── Spring Boot application
│
├── database/
│   └── migrations/
│
├── docs/
│
├── .gitignore
├── README.md
└── LICENSE
```

## 9. Project Status

**Current status:** Initial development and environment setup.

The repository and development workspace have been initialized. Application modules and product features are planned and will be implemented incrementally.

## 10. Long-Term Vision

DilliDera starts with Delhi NCR, with the potential to expand into other Indian cities.

The long-term goal is to make shared accommodation discovery more transparent, compatible and dependable.

**Find your space. Find your people. Find your Dera.**

---

Built with purpose in India 🇮🇳