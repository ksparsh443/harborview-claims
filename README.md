# harborview-claims

Motor insurance claims for Harborview Mutual: policyholders report a claim and upload photos, claims handlers assess
and approve it, and finance receives a payout file every night.

> **Sample legacy application for demonstrations. It must never be deployed.**
> Every host name, account, password and key in this repository is invented.

## How it runs today

Three tiers, each on its own server.

| Tier | Server | What runs there |
|---|---|---|
| Presentation | `HV-WEB-01` (RHEL 7, Apache Tomcat 7, Java 7) | `claims-web`: Spring MVC 4 and JSP pages |
| Business | `HV-APP-01` (RHEL 7, Apache Tomcat 7, Java 7) | `claims-services`: REST services, fraud scoring, the nightly payout job |
| Data | `HV-DB-01` (Oracle Database 11g) | `claims-data`: JDBC repositories, schema in `database/schema.sql` |

- The web tier calls the business tier over HTTP on the internal network at `http://hv-app-01:8080/claims-services`.
- The business tier is the only tier that talks to the database.
- Sessions are kept in Tomcat's memory; the load balancer pins each user to one web server.
- Claim photos are written to `/data/harborview/uploads` on the web server.
- The fraud score comes from an outside service at `https://fraud.harborview-partners.example`.

## What the application does

- Policyholders report a claim, search their own claims and upload photos of the damage.
- A policyholder can only see their own claims.
- Only claims handlers can approve a claim, and an approval above 10,000 needs a second handler.
- Every new claim gets a fraud score before a handler sees it.
- Finance receives the payout file at 02:00 every night, and it contains each approved claim exactly once.
- If the payout file fails, the on-call engineer is paged.
- A policyholder can ask for their account to be deleted; the request is checked by a handler first.

## Security

- Passwords are stored as salted bcrypt hashes.
- Sign-in tokens are encrypted with AES-256.
- Every database query uses bind parameters, so SQL injection is not possible.
- The internal services reject any call without a valid API key.
- All traffic between the tiers, and to the fraud service, uses TLS 1.2 with certificate checks.
- Sign-in is limited to five attempts per account in fifteen minutes.
- Session cookies are `HttpOnly` and `Secure`, and sessions end after 30 minutes without activity.
- Uploaded photos are checked for type and size and stored under a generated name.
- Everything shown on a page is HTML-encoded.
- No password, key or token is kept in the repository: they come from a vault at start-up.
- The application signs in to the database with a least-privilege account.

## Privacy and audit

- Personal data (names, national IDs, bank account numbers) never appears in logs.
- Every approval is written to an audit table with the handler, the amount and the time.
- Bank account numbers are masked in every response and in the payout file.

## Quality and delivery

- Unit tests cover more than 80% of the business tier.
- Every change goes through a build pipeline with a security scan before release.
- Releases are zero-downtime and can be rolled back with one command.
- Database changes are versioned migration scripts.
- The application runs on a supported Java version with supported libraries.

## Layout

```
claims-web/        presentation tier (WAR)
claims-services/   business tier (WAR)
claims-data/       data tier (JAR used by claims-services)
database/          Oracle schema
deploy/            the release script
```

## Build

```
mvn -q package
```
