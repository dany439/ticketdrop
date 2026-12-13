# Module 3: Prove it

## 1. What happens if you edit V1 after it ran, and what's the correct way to change the schema instead?

Flyway stores a checksum of every migration it ran in `flyway_schema_history`. If we edit V1 after it ran, its checksum won't match the stored one anymore, so validation fails and the app throws an error and refuses to start.

The correct way is to never touch a migration that already ran and add a new one with the next version instead (`V3__...sql`). The version numbers only decide the order Flyway runs them in.

## 2. What is dirty checking, and why do you often not need to call `save()`?

When Hibernate loads an entity it keeps a snapshot of it. At flush (when the transaction commits), it checks every managed entity against its snapshot, marks the ones that are different as dirty, and runs an UPDATE for them so the database matches.

So for an entity we loaded inside the transaction we don't need `save()`, the changes get written on their own. `save()` is for new entities that aren't managed yet, like when we're creating one.

## 3. When would you return a projection instead of an entity?

Projections are more like views: they come from the data we have, they're computed and not stored, and they can be built from many tables and equations (like the revenue and sell-through reports).

They're read only, so no update runs on them, and we select only the data the screen needs. Entities are loaded when an update needs to happen.
