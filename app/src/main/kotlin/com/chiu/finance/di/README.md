# di

Hilt wiring for the app.

- `DatabaseModule` — provides the Room database and DAOs as singletons.
- `RepositoryModule` — binds repository interfaces to their Room implementations.

DI modules live here, not in feature packages, so wiring stays in one place.
