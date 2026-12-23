---
name: orbel-sessions
description: Sign clients in and protect routes in an Orbel Kotlin API (Bearer sessions, cookie and CSRF, rate limit). Use when adding a login, a logout or a private route.
---

# Sessions

A session holds a `@Serializable` class. `bootstrap/Routes.kt` makes the sessions once, and gives them to the domains that need them:

```kotlin
val sessions = app.sessions<Account>()
app.version(1, authRoutes(app, sessions), orderRoutes(app, sessions))
```

The controller of the domain `auth` signs a client in, and gives the token once:

```kotlin
suspend fun signIn(credentials: Credentials): SignedIn {
    val user = service.signIn(credentials)
    return SignedIn(sessions.start("${user.id.value}", Account(user.id)).token)
}

suspend fun signOut(session: Session<Account>): Unit = sessions.end(session)
```

- Check the credentials against a stored hash, never a password in clear: `SecretKeyFactory` with `PBKDF2WithHmacSHA256` and a salt
  for each user, compared by `MessageDigest.isEqual`, in `withContext(Dispatchers.Default)`. A wrong email and a wrong password
  answer the same `401`, with the same message.
- `requireSession(sessions)` on a route or a group answers `401` without `Authorization: Bearer <token>`. A handler that takes a
  `Session<Account>` reads `session.values`.
- The first argument of `start` names the account for ever: `sessions.endAll("${user.id.value}")` ends all of its sessions when the
  password changes, and `sessions.rotate(session)` gives a new token when its rights change.
- Only the SHA-256 of a token is stored, for `SESSION_LIFETIME` seconds, in the cache of the machine. Several machines share
  `app.sessions<Account>(DatabaseSessions(app.database))`, whose table is a migration.
- For a browser, set `SESSION_COOKIE=true`, answer `Reply(value, "Set-Cookie" to sessions.cookie(session))`, and return
  `session.csrfToken`: the browser sends it in `X-CSRF-Token` on every `POST`, `PUT`, `PATCH` and `DELETE`. Remove the cookie with
  `sessions.expiredCookie()`.
- Rate limit of the sign-in, and browsers of other origins: skill `orbel-middleware`.
