# Module 0: Prove it

## 1. What happens to the database data after `docker compose down`, and after `docker compose down -v`?

`docker compose down` keeps the volume, so the data from the database is kept.
`docker compose down -v` takes the volume down with it, that is all data from the database is deleted.

## 2. Why run `./mvnw` instead of `mvn`?

Because Maven doesn't need to be installed locally, and because the version used by `./mvnw` might be different from the system version that `mvn` uses. With the wrapper we all get the same version of Maven: cloning the repo keeps the same Maven as the original creator, and the same for the team.

## 3. When is rebasing a bad idea?

Never rebase a branch someone else is using.
