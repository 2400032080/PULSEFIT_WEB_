# PulseFit Frontend (JavaScript)

A responsive dark dashboard inspired by the supplied fitness membership dashboard design, adapted for the existing PulseFit Spring Boot API gateway. The project is JavaScript/JSX only; it does not contain Figma export metadata or TypeScript source files.

## Included

- JWT login using `POST /auth/login` (expects the backend to return the JWT as plain text, matching the existing frontend).
- Token sent as `Authorization: Bearer <token>` to protected endpoints.
- Live dashboard totals from `/members`, `/subscriptions`, and `/attendance`.
- Members: list, search, create, edit, delete.
- Subscriptions: list, search, create, edit, delete.
- Attendance: list, search, mark attendance, edit, delete.
- Membership-plan overview, reports based on live record counts, and session/API settings.
- Responsive sidebar and mobile layout, forms, loading states, error notices, confirmation before delete, and a green/dark visual theme.
- No mock member/subscription/attendance records are inserted into the backend.

## Requirements

- Node.js 20.19+ (Node.js 22 or 24 is also suitable).
- Your PulseFit backend services and API Gateway running on `http://localhost:8080`.

## Run locally

1. Extract this ZIP into a new folder. Keep your existing frontend backup unchanged until this version is tested.
2. Open a terminal in the extracted `pulsefit-frontend` folder.
3. Install packages:

   ```bash
   npm install
   ```

4. Copy `.env.example` to `.env` if you need to customize the backend URL. The default is `http://localhost:8080`:

   ```env
   VITE_API_BASE_URL=http://localhost:8080
   ```

5. Start the frontend:

   ```bash
   npm run dev
   ```

6. Open the local URL Vite prints (normally `http://localhost:5173`). Sign in with an account already created in your PulseFit Auth service.

## Build check

```bash
npm run build
```

## API assumptions

The frontend uses these existing API routes through the gateway:

| Feature | Endpoint | Methods used |
|---|---|---|
| Login | `/auth/login` | POST |
| Members | `/members`, `/members/{id}` | GET, POST, PUT, DELETE |
| Subscriptions | `/subscriptions`, `/subscriptions/{id}` | GET, POST, PUT, DELETE |
| Attendance | `/attendance`, `/attendance/{id}` | GET, POST, PUT, DELETE |

Expected member fields: `id`, `name`, `email`, `phone`.

Expected subscription fields: `id`, `memberId`, `plan`, `status`, `startDate`, `endDate`.

Expected attendance fields: `id`, `memberId`, `date`, `status`.

The app keeps the API paths and request fields used by the previously supplied PulseFit frontend. If a backend service uses a different route, CORS policy, field name, or response shape, update the corresponding code in `src/App.jsx` or `src/lib/api.js` to match it.

## Important security notes

- The frontend only stores the login token in browser local storage. Log out on shared computers.
- This project does not contain backend secrets, database credentials, or JWT signing keys.
- Frontend navigation is not a security boundary. Continue enforcing role permissions in Spring Boot services and at the gateway.
- If login or API requests fail with a browser CORS error, configure CORS in the backend/API Gateway to allow the frontend origin (normally `http://localhost:5173`). Do not disable browser security.
- The UI is prepared to call the endpoints above, but it must be tested against your currently running backend; this package cannot verify services running on your laptop.
