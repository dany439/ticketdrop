# ADR 001: Package by feature, then by layer

Status: Accepted
Date: 2026-12-15

## Context
Moving the application to one feature per package (package for event, organization, venue...).
The problem:
There is a single service class for every use case, this means that updating a single feature will require checking every use case in that file.
The service also imports Spring Data repositories and the API DTOs directly, so business code depends on the database and HTTP layers.
Also, implementing true DDD architecture means domain doesn't depend on anything.

## Decision
Split the app by feature, and each feature into layers (domain, application, infrastructure and api).
Dependencies only point inward: api -> application -> domain <- infrastructure. Domain imports nothing from the other layers.
Only JPA annotations (jakarta.persistence) are allowed in domain; Spring Data interfaces and Spring beans are not.

## Alternatives considered
- Layering by layer then feature (domain/event, domain/order...): rejected, one feature's code ends up scattered across the tree.
- Separate persistence model (domain Event + EventJpaEntity + mappers): purer, but doubles the classes per aggregate. Rejected for this project's size.

## Consequences
- An ArchUnit test enforces the dependency rule.
- A schema change touches domain classes, since they carry the JPA mapping.
