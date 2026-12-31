# Technical documentation

## Architecture

```mermaid
flowchart LR
    Browser["Angular app"] -->|"JSON and JWT"| Security["Spring Security"]
    Security --> Controller["Controllers"]
    Controller --> Service["Services"]
    Service --> Repository["Repositories"]
    Repository --> MySQL[("MySQL 8")]
    Service -.-> SMTP["Email server"]
    Service -.-> AI["OpenAI, Gemini or Ollama (optional)"]
```

- **Controllers** handle HTTP and check the role with `@PreAuthorize`.
- **Services** contain the business rules and transactions.
- **Repositories** read and write entities with Spring Data JPA.
- **DTOs** are the only objects that leave the API. Entities never do.

## Database

![ER diagram](er-diagram.png)

The source of the diagram is `er-diagram.mmd`. Every table also has `created_at` and `updated_at`.

## Permissions

| Action | Employee | Manager | HR administrator |
|---|:-:|:-:|:-:|
| Dashboard, notifications, AI assistant | Yes | Yes | Yes |
| View published holidays, current events, active announcements | Yes | Yes | Yes |
| View drafts, finished events, scheduled and expired announcements | No | No | Yes |
| Create, edit and delete content and daily thoughts | No | No | Yes |
| Manage employees and roles | No | No | Yes |
| Private calendar notes | Own | Own | Own |
| Submit a resignation | Yes | Yes | Yes |
| View resignations | Own | Own and team | All |
| Approve or reject | No | First review, own team | Second review, never their own |

## Resignation workflow

![Resignation workflow](business-workflow.png)

```mermaid
stateDiagram-v2
    [*] --> PENDING_MANAGER: employee submits
    [*] --> PENDING_HR: no manager, or an HR administrator
    PENDING_MANAGER --> PENDING_HR: manager approves
    PENDING_MANAGER --> REJECTED: manager rejects
    PENDING_HR --> APPROVED: HR approves
    PENDING_HR --> REJECTED: HR rejects
```

- Managers and HR administrators can resign too. Another HR administrator reviews the request of an HR administrator, so there must be at least two.
- Each decision is stored in `approval_history` with approver, date, decision and comments. A rejection needs a comment.
- Everyone can have one open or approved request. After a rejection, a new one is possible.
- When the last working day of an approved request has passed, the account is deactivated within about a minute. Nothing is deleted. HR gets a notification, which also asks for a new manager when the person had a team. Waiting requests of that team move to HR.
- HR can activate the account again on the Employees page. `offboardings` remembers that access ended once, so the account then stays active.
- The only active HR administrator keeps access until there is a second one.
- The HR dashboard counts a request as pending only when that HR administrator can decide it. Requests that still wait for a manager are visible in the summary and under "All requests".
- If HR removes the manager of an employee, a waiting request moves to HR.
- A manager who still has active team members cannot be deactivated or given another role.
- A notice period shorter than 30 days shows a warning but is allowed, because the date is a proposal.

## API

Swagger UI at `/swagger-ui.html` lists every field.

| Method and path | Who | Purpose |
|---|---|---|
| `POST /api/auth/login` | Everyone | Sign in and receive a token |
| `POST /api/auth/forgot-password` | Everyone | Ask HR to reset a password |
| `GET /api/auth/me`, `PUT /api/auth/password` | Signed in | Own profile, change password |
| `GET, POST /api/users`, `PUT /api/users/{id}` | HR | Employees |
| `GET /api/roles`, `GET /api/departments` | HR | Lists for the employee form |
| `GET /api/holidays`, `/api/events`, `/api/announcements` | Signed in | Read content |
| `POST`, `PUT /{id}`, `DELETE /{id}` on the same paths | HR | Manage content |
| `GET, POST /api/thoughts`, `PUT, DELETE /api/thoughts/{id}` | HR | Daily thoughts |
| `POST /api/resignation` | Signed in | Submit your own request |
| `GET /api/resignation` | Signed in | Own, team or all requests. `?own=true` gives only your own |
| `GET, POST /api/calendar-notes`, `PUT, DELETE /api/calendar-notes/{id}` | Signed in | Own private notes |
| `PUT /api/resignation/approve`, `PUT /api/resignation/reject` | Manager, HR | Decide |
| `POST /api/ai/chat`, `GET /api/ai/chat` | Signed in | Ask, own history |
| `GET /api/dashboard`, `GET /api/dashboard/hr` | Signed in, HR | Dashboard data |
| `GET /api/notifications`, `PUT /{id}/read`, `PUT /read-all` | Signed in | Own notifications |

Errors always look like this. `fieldErrors` names the form fields to correct.

```json
{
  "timestamp": "2026-01-15T10:30:00",
  "status": 400,
  "message": "The end must be after the start",
  "fieldErrors": { "endAt": "The end must be after the start" }
}
```

## Calendar notes

- Notes belong to one user. Every query includes the user ID, so other users, managers and HR get "not found".
- The reminder appears in the notification bell one hour before a note with a time, or at 8:00 on the day. It is never sent by email.
- Notes are stored as normal text, so a database administrator could read them.

## Past dates

New thoughts, holidays, events and announcements cannot start in the past. Older holidays, events and announcements can still be corrected while their dates stay the same. Past thoughts can only be deleted.

## AI assistant

The assistant only uses `hr-policies.json` and the published holidays. It cannot read employee records or change requests. Requests such as "approve my resignation" and unknown questions get a fixed, safe answer.

| `AI_PROVIDER` | Behaviour |
|---|---|
| `local` (default) | Finds the matching policy by keyword. No key and no external service. |
| `openai`, `gemini`, `ollama` | Sends the question and the approved text to that service. Set `AI_MODEL`, and `AI_API_KEY` where needed. If the service fails, the local answer is used. |

With Docker and Ollama on the same computer, set `AI_BASE_URL=http://host.docker.internal:11434/v1`. An external provider receives the text that employees type, so check that your company allows it.

## Notifications

New events, announcements that start, resignation decisions, ended access and password reset requests create an in-app notification. The bell refreshes every minute. When `MAIL_ENABLED` is `true`, the same text is sent by email after the database commit. Set the `SMTP_*` variables to use a real mail server.

## Employees who need attention

The Employees page shows these people first, with a highlight:

- **Password reset requested:** stays until HR sets a new password, or until the person signs in or changes the password. It does not depend on the notification.
- **Last working day less than a week away:** from an approved resignation.

## Security

- BCrypt hashes for passwords. Tokens are signed, expire after 8 hours, and stop working when the password changes or the account is deactivated.
- The role is checked on the server for every request. Angular guards only improve navigation.
- JPA uses parameterised queries. Angular escapes all text, and Nginx sends a strict content security policy.
- Secrets come from environment variables. `.env` is ignored by Git.
- The token is kept in `sessionStorage`, so closing the tab signs the user out.

**Before real use:** remove the sample accounts, serve the site over HTTPS, set `CORS_ALLOWED_ORIGINS` to its address, limit repeated sign-in attempts, and hide Swagger with `springdoc.swagger-ui.enabled=false` and `springdoc.api-docs.enabled=false`.
