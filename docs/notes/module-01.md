# Module 1: Prove it

## 1. Why `POST /events/{id}/publish` instead of a PATCH that sets `status=PUBLISHED`?

We don't want the client to manipulate the event directly, for example setting the status to whatever it wants. With an action endpoint the client can only ask to publish, and the rules for publishing are checked before the status changes.

## 2. Which status for "publish an event with no tiers": 400, 404 or 409? Why?

409 Conflict. 400 is for bad input: the request itself is wrong. 409 is when the request is fine but the current state doesn't allow it, like publishing a DRAFT event that has no tiers yet.

## 3. What does Spring do at startup to give your controller its service?

Component scan looks for the annotations (`@Service`, `@Repository`, `@RestController`) in the application's package and below. It sees that the controller needs a service, finds the service implementation, and links the controller to it through the constructor (constructor injection). It only creates one instance (singleton) that is used by every class that needs it.
