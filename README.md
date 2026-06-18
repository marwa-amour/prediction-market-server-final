# Prediction Market Server

This server supports a virtual prediction market website. The system is used for learning and does not use real money.

Users receive virtual points. They can use those points to buy and sell units of possible outcomes in prediction markets.

## Production Links

```text
Website:
https://prediction-market-client-final-gh20.onrender.com

Backend API:
https://prediction-market-server-final-0ysv.onrender.com

Client GitHub:
https://github.com/marwa-amour/prediction-market-client-final

Server GitHub:
https://github.com/marwa-amour/prediction-market-server-final
```

## Demo Users

The server creates two demo users when the database is empty:

```text
Admin user
username: admin
password: 1234
role: ADMIN
```

```text
Regular user
username: user
password: 1234
role: USER
```

The admin user manages markets. The regular user trades in markets.

## Main Website Flow

1. A visitor can open the markets page and see open prediction markets.
2. To buy or sell outcome units, the visitor signs in.
3. A regular user can buy outcomes, sell owned units, and view a portfolio.
4. The admin user can create markets with custom outcomes.
5. The admin user can resolve a market by choosing the winning outcome.
6. When a market is resolved, users who owned the winning outcome receive a virtual payout.
7. The server creates AI draft suggestions for the admin.
8. AI draft suggestions become public markets only after admin approval.

## Main Features

- User registration and login
- Cookie token session
- Demo users and demo markets
- Open market listing
- Market details
- Custom outcomes for each market
- Buy outcome units
- Sell owned outcome units
- Wallet balance updates
- Position tracking
- Trade history
- Wallet movement history
- Price history
- Small live refresh stream with SSE
- Admin market creation
- Admin market resolution
- Daily AI-style market suggestions for admin approval
- AI suggestion approval and rejection
- Virtual payout after resolution
- Reputation score update after a correct prediction

## Important Concepts

### Market

A market is a question about a future event.

Example:

```text
Will Team A win the final?
```

### Outcome

An outcome is one possible answer to the market question.

Example:

```text
YES
NO
DRAW
```

### Position

A position is what the user currently owns.

Example:

```text
The user owns 50 units of YES in market 3.
```

### Trade

A trade is one buy or sell action.

Example:

```text
BUY 20 units of YES
SELL 10 units of NO
```

### Wallet Movement

A wallet movement records why the user's balance changed.

Examples:

```text
BUY
SELL
PAYOUT
```

## Main Tables

```text
users
markets
outcomes
positions
trades
wallet_movements
price_history
```

The main relationships are:

```text
market -> outcomes
user -> positions
user -> trades
user -> wallet movements
position -> market + outcome
trade -> market + outcome + user
price history -> market + outcome
```

## AI Suggestions

The server creates daily draft market suggestions for the admin.

The suggestions are created for several categories:

```text
Technology
Studies
Sports
Economy
Life
```

AI suggestions are saved with this status:

```text
AI_DRAFT
```

Regular users do not see these draft markets.

The admin can:

```text
approve suggestion -> status becomes OPEN
reject suggestion -> status becomes AI_REJECTED
```

The automatic daily generation runs in the server with Spring scheduling.

## Local Run

Run the server:

```bash
./mvnw spring-boot:run
```

Run tests:

```bash
./mvnw test
```

Package the server:

```bash
./mvnw -DskipTests package
```

Default backend URL:

```text
http://localhost:8086
```

## Database

The server uses MySQL through Hibernate.

Default local database settings:

```text
DB_SCHEMA=prediction_market
DB_HOST=localhost
DB_PORT=3306
DB_USERNAME=root
DB_PASSWORD=your-local-mysql-password
```

In production, these values should be configured as environment variables on the hosting platform.

## Production Setup

The server is ready to run in production from the packaged jar file or from the included `Dockerfile`.

GitHub stores only the code. The real data should be stored in an external MySQL database service.

Required production environment variables:

```text
PORT=8086
DB_SCHEMA=defaultdb
DB_HOST=your-mysql-host
DB_PORT=3306
DB_USERNAME=your-mysql-user
DB_PASSWORD=your-mysql-password
DB_SSL_MODE=REQUIRED
CORS_ALLOWED_ORIGIN_PATTERNS=https://prediction-market-client-final-gh20.onrender.com
COOKIE_SAME_SITE=None
COOKIE_SECURE=true
```

Important notes:

- `CORS_ALLOWED_ORIGIN_PATTERNS` must be the real frontend URL.
- `COOKIE_SAME_SITE=None` and `COOKIE_SECURE=true` are needed when the frontend and backend are on different HTTPS domains.
- `DB_SSL_MODE=REQUIRED` is needed for Aiven MySQL and other cloud databases that require SSL.
- Hibernate uses `hbm2ddl.auto=update`, so tables are created or updated automatically from the mappings.

Example for Aiven MySQL:

```text
DB_SCHEMA=defaultdb
DB_HOST=mysql-xxxxx-your-project.g.aivencloud.com
DB_PORT=21763
DB_USERNAME=avnadmin
DB_PASSWORD=copy-from-aiven-password-field
DB_SSL_MODE=REQUIRED
```

Useful production checks:

```text
GET https://prediction-market-server-final-0ysv.onrender.com/get-open-markets
GET https://prediction-market-server-final-0ysv.onrender.com/me
GET https://prediction-market-server-final-0ysv.onrender.com/get-ai-market-suggestions
```

## תקציר בעברית

שרת Spring Boot עבור מערכת שוק תחזיות. המערכת משתמשת בנקודות וירטואליות בלבד, ולא בכסף אמיתי.

השרת אחראי על:

- התחברות והרשמה של משתמשים.
- ניהול session באמצעות cookie.
- יצירת משתמשים לדוגמה כאשר בסיס הנתונים ריק.
- החזרת רשימת שווקים פתוחים.
- קנייה ומכירה של יחידות תשובה.
- עדכון יתרת המשתמש.
- שמירת פוזיציות והיסטוריית עסקאות.
- שמירת היסטוריית מחירים.
- ניהול שווקים על ידי admin.
- סגירת שוק ובחירת תשובה זוכה.
- יצירת הצעות AI לאישור מנהל.
- תשלום וירטואלי למשתמשים שבחרו בתשובה הזוכה.

### קישורים

```text
אתר:
https://prediction-market-client-final-gh20.onrender.com

שרת:
https://prediction-market-server-final-0ysv.onrender.com

GitHub צד לקוח:
https://github.com/marwa-amour/prediction-market-client-final

GitHub צד שרת:
https://github.com/marwa-amour/prediction-market-server-final
```

### משתמשים לבדיקה

```text
מנהל:
username: admin
password: 1234
role: ADMIN
```

```text
משתמש רגיל:
username: user
password: 1234
role: USER
```

### טבלאות מרכזיות

```text
users
markets
outcomes
positions
trades
wallet_movements
price_history
```

הקשרים העיקריים:

```text
market -> outcomes
user -> positions
user -> trades
user -> wallet movements
position -> market + outcome
trade -> market + outcome + user
price history -> market + outcome
```

### בסיס נתונים ו־Production

השרת מחובר ל־MySQL בענן דרך משתני סביבה ב־Render. GitHub שומר את הקוד בלבד, והנתונים עצמם נשמרים בבסיס הנתונים בענן.

משתני סביבה חשובים:

```text
PORT=8086
DB_SCHEMA=defaultdb
DB_HOST=your-mysql-host
DB_PORT=3306
DB_USERNAME=your-mysql-user
DB_PASSWORD=your-mysql-password
DB_SSL_MODE=REQUIRED
CORS_ALLOWED_ORIGIN_PATTERNS=https://prediction-market-client-final-gh20.onrender.com
COOKIE_SAME_SITE=None
COOKIE_SECURE=true
```

אין לשמור סיסמת בסיס נתונים אמיתית בתוך GitHub.

### הרצה מקומית

```bash
./mvnw spring-boot:run
```

כתובת ברירת מחדל:

```text
http://localhost:8086
```
