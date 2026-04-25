# Bug Report: quarkus-oidc + quarkus-resteasy-problem incompatibility

This project is a minimal reproducer for a bug that occurs when using `quarkus-oidc` and `quarkiverse/quarkus-resteasy-problem` together.

## Bug Description

When `quarkus.oidc.authentication.java-script-auto-redirect=false` is set and a resource is annotated with `@Authenticated`, an unauthenticated request with the `X-Requested-With: JavaScript` header causes a `NullPointerException` instead of returning a proper [RFC-7807 Problem Details](https://datatracker.ietf.org/doc/html/rfc7807) response via `quarkus-resteasy-problem`.

### Expected behavior

An unauthenticated request to a `@Authenticated` endpoint returns HTTP 499 as a Problem Details JSON response (handled by `quarkus-resteasy-problem`).

### Actual behavior

A `NullPointerException` is thrown internally, and the error is **not** returned as a Problem Details response.

## Conditions required to reproduce

All three of the following conditions must be met simultaneously:

| Condition | Location |
|---|---|
| `quarkus-oidc` and `quarkus-resteasy-problem` are both on the classpath | [pom.xml](pom.xml) |
| `quarkus.oidc.authentication.java-script-auto-redirect=false` is set | [application.properties](src/main/resources/application.properties) line 21 |
| The resource uses `@Authenticated` annotation (not `quarkus.http.auth.permission.*`) | [GreetingResource.java](src/main/java/com/example/GreetingResource.java) line 9 |

> **Note:** If `quarkus.http.auth.permission.authenticated.paths=/*` is used instead of `@Authenticated`, the NPE does not occur. However, the error is then also not returned as a Problem Details response — meaning `quarkus-resteasy-problem` is bypassed entirely.

## Versions

- Quarkus: `3.33.1`
- `quarkus-resteasy-problem`: `3.32.1`
- Java: 21

## How to reproduce

### Prerequisites

- Java 21

### Run the test

```shell
./mvnw test
```

The test in [GreetingResourceTest.java](src/test/java/com/example/GreetingResourceTest.java) sends a request with `X-Requested-With: JavaScript` and asserts HTTP 499. With the bug present, this fails due to the NPE.

## Key files

- [pom.xml](pom.xml) — declares `quarkus-oidc` and `quarkus-resteasy-problem` dependencies
- [application.properties](src/main/resources/application.properties) — sets `quarkus.oidc.authentication.java-script-auto-redirect=false` (line 21)
- [GreetingResource.java](src/main/java/com/example/GreetingResource.java) — uses `@Authenticated`
- [GreetingResourceTest.java](src/test/java/com/example/GreetingResourceTest.java) — reproduces the issue in a test

## stack trace
- [see](./STACKTRACE.md)
