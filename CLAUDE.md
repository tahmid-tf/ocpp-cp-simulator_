# SteVe with the real charger `Z1`

SteVe (OCPP server: Spring Boot, Java 25, jOOQ, Flyway, Thymeleaf, jQuery) running on this Windows PC with a physical
EV charger, plus two pages of our own: **Dashboard** and **EV Configuration**. `README.md` describes SteVe itself.

## "Run the background process"

When the user says this (or "start SteVe", "run it"), do all of the following without asking:

1. **Already running?** `netstat -ano | grep ':8080 .*LISTEN'`. If it is, do not start a second one. Go to step 5.
2. **Database up?** `netstat -ano | grep ':3306 .*LISTEN'`. If not, ask the user to start MySQL in Laragon.
3. **`target/steve.war` missing?** Build it first (see below).
4. **Start** from the repository root in Git Bash, with `run_in_background: true` (not `&` or `nohup`):

   ```bash
   exec "$HOME/.jdks/temurin-25/jdk-25.0.5.1+2/bin/java.exe" -jar target/steve.war --server.host=0.0.0.0 "--spring.datasource.url=jdbc:mysql://localhost:3306/stevedb?forceConnectionTimeZoneToSession=true"
   ```

   Both options are needed. Without the first, the charger cannot reach SteVe. Without the second, startup fails with
   "MySQL and Java are not using the same time zone".
5. **Check** the new lines of `~/logs/steve.log` (times are UTC). Startup takes about 20 seconds, the charger
   reconnects by itself within about another 30:
   - `Started SteveApplication` (failure: `Application run failed`)
   - `The boot of the chargebox 'Z1' ... is acknowledged`

   If SteVe was already running, check instead that `netstat -ano | grep 192.168.1.17` shows `ESTABLISHED`.
6. **Tell the user** whether SteVe is running and `Z1` is connected.

Addresses: http://localhost:8080/steve/manager/dashboard on this PC, http://192.168.1.9:8080/steve/manager/dashboard on
other devices in the same network. If this PC gets another IP address, the URL in the charger has to be changed too.

## Build and test

```bash
export JAVA_HOME="$(cygpath -w "$HOME/.jdks/temurin-25/jdk-25.0.5.1+2")"
./mvnw -B -ntp package -Pprod,mysql
./mvnw -B -ntp test -Pprod,mysql -DskipTests=false '-Dtest=ChargePasswordServiceTest,WebSocketLoggerTest,CardLogServiceTest,DashboardServiceTest,TariffServiceTest,EvConfigServiceTest,SoapRequestValidationTest,ChargePointServiceConnectorStatusTest,ChargePointServiceClientTest'
```

- Stop SteVe before `package`, because Windows locks the running war. `test` works while it runs.
- Before stopping SteVe, check that no car is charging:
  `select count(*) from transaction where stop_timestamp is null`
- The build needs the database: it runs the Flyway migrations and generates the jOOQ classes from `stevedb`.
- The full test suite needs a separate test database, which is not set up here.
- Our own migrations use versions 8.x, which `pom.xml` reserves for extensions.

## The charger

- `Z1`: Panyuan AC_DOUBLE, firmware V03.02.1.29, 2 connectors, OCPP 1.6J, at 192.168.1.17.
- URL set in the charger: `ws://192.168.1.9:8080/steve/websocket/CentralSystemService`, **without** a `/` at the end. It
  adds `/Z1` itself. Its Charging Mode must be Network Mode.
- It reports a rated current of 16 A, so the page allows limits of 6 to 16 A only.
- Tested on it: changing the reading interval, sending the card list, sessions started by card, one remote start (2026-12-31).
  No session has recorded any energy so far (0 A). **Not tested yet**: the other commands in the next point. The user was told to have the installation
  and earthing confirmed by an electrician before the first charge.
- Ask before sending restart, unlock, availability, QR code, current limit, reservation or start/stop commands to it.

### Cards: three separate things

| | Used in | Filled by |
|---|---|---|
| Cards in SteVe (OCPP tags) | Network Mode | EV Configuration → Cards |
| The charger's local list | Network Mode | "Send cards to charger", after **every** change |
| "My Cards" on the charger and in the PYN Charger app | Standalone Mode only | By hand. SteVe cannot change it, so it showing 0 is normal |

- `LocalPreAuthorize` and `LocalAuthListEnabled` are on, so `Z1` may accept a card of its local list without asking SteVe.
  A blocked or deleted card can therefore still work until the list is sent again.
- Without a car, or on its "Unlock Card" screen, the charger tells SteVe nothing about a card. It only prints the card
  number on its debug cable (CP210x, COM5, 115200 baud), which SteVe does not use: the user wants everything over OCPP,
  because remote sites have no cable. Such cards do not appear in the live card log.
- Deleting an OCPP tag also deletes all its charging sessions (database cascade). EV Configuration refuses this, but
  SteVe's own OCPP Tags page does not. Block the card instead.

## What we added

Settings are in `application.yml` under `steve.dashboard` (time zone Asia/Dhaka, currency BDT).

- **Dashboard** (`/manager/dashboard`): `DashboardController`, `DashboardService`, `DashboardRepository`,
  `dashboard.html`, `dashboard.js`, `dashboard.css`. Refreshes every 10 seconds.
  - It also shows everything of SteVe's former page Home ("System overview"), as the user asked. `/manager` and `/manager/home`
    forward to it. The pages below `/manager/home/` (connector status, JSON connections) still exist.
- **Sessions** (`/manager/sessions`): `SessionsController`, `DashboardService.getSessions`, `sessions.html`, `sessions.js`. Search,
  filters, sorting and pages are done by the database (`SessionQuery`), the browser gets at most 100 rows. The cost cannot be
  sorted, because it is calculated from `ev_tariff` in Java. `session-row.js` makes the rows here and on the Dashboard.
- **Live card log** on the Dashboard, every 2 seconds, last 20 entries, in memory only. After a restart it is
  filled again from the sessions in the database (cards that were only checked are lost):
  - `CardLogService` collects the entries.
  - `CentralSystemService16_Service` publishes `OcppCardAccepted` for valid cards the charger sends over OCPP.
  - Cards that SteVe refuses do not appear. Showing them was offered, not built.
- **Refused cards**: if SteVe refuses a StartTransaction (card blocked, expired, unknown or in use), it ends that session at once
  with the reason `DeAuthorized` (`endRefusedTransaction` in `CentralSystemService16_Service`). `Z1` starts cards of its local
  list without asking and sends no stop after a refusal, so such sessions stayed open and locked the card.
- **Offline detection**: `ws-ping-interval` in `application.yml` is 45 seconds, as the user asked (SteVe's default: 15 minutes). If the network of
  the charger is cut, nothing closes the connection. Only a failed ping ends it, on Windows about 20 seconds later (Linux waits
  much longer by default). So a cut shows after 20 to 65 seconds.
  `live.js` keeps both pages current without a reload: they ask `/manager/dashboard/live` every 2 to 3 seconds.
- **EV Configuration** (`/manager/evConfig`): `EvConfigController`, `EvConfigService`, `evConfig.html`, `evConfig.js`.
  Only settings in the `EvSetting` whitelist can be changed. `AuthorizationKey` must never be shown or logged.
- **Charging with a password** (`/steve/charge`): `ChargeController`, `ChargePasswordService`, `charge.html`, `charge.js`. For
  phones in the same network, open **without a sign-in**; every start needs the password. The browser
  that started a session gets a token and can stop it without the password. Others, or after a SteVe restart, need the password.
  A stop is confirmed by holding the button for 2 seconds (`HOLD_MS`). It is turned on, changed and
  turned off in EV Configuration → Password, and stored as a hash in `ev_charge_password`. No row means off.
  - The sessions belong to the card `PASSWORD`, which allows several at once (`-1`). Blocking that card stops new sessions.
  - While charging, it shows a card with the readings (`ChargePageData.Session`), only for sessions of `PASSWORD`.
  - The page must never show card IDs or sessions of other cards. The password can only stop sessions of `PASSWORD`.
  - `Z1` rejects a stop while it is still starting (seen 11 s after a start, before its status was `Charging`).
  - 5 wrong passwords lock an address for 5 minutes, 30 lock everyone. Only in memory, so a restart unlocks.
  - `chargePageFilterChain` in `SecurityConfiguration` opens only `/charge` and `/static`.
  - The charger's own Password Mode is something else: it replaces Network Mode, so it cannot be used together with SteVe.
- **Prices**: `TariffService`, table `ev_tariff`. A session keeps the price that applied when it started, so a price that
  has started cannot be changed or deleted.
- **Browser cache**: `BeanConfiguration` adds a content hash to the names of CSS and JS files. All files in the war have
  the same date, so browsers would otherwise keep old versions.
- **Sign-in**: lasts 12 hours without activity and survives restarts (`server.servlet.session` in `application.yml`). The
  sign-ins are stored in `~/.steve/sessions`. Deleting those files while SteVe is stopped signs everyone out.
- **Account** (`/manager/account`): `AccountController`, `WebUserService.changeSignIn`. Changes the name and password of the
  sign-in (table `web_user`). `SignInStampFilter` then ends all other sign-ins. `auth.user` and `auth.password` only apply
  when there is no admin in the table.
- **Log**: `WebSocketLogger` hides the `data` of `DataTransfer` messages, because it can contain the WiFi password. The debug
  cable and Docklight still show it.
- **Look of all pages**: `theme.css` is loaded after SteVe's own `style.css` and only overrides it, so later SteVe updates
  merge easily. `dashboard.css` adds the parts of our two pages. Class names like `info` and `warning` also exist in
  `style.css`. No fonts, icons or scripts from the internet, so that it works offline.
- **Bare address**: `RootRedirectConfiguration` forwards `http://host:8080/` to the dashboard. Everything else stays below `/steve`.
- **Name**: the pages show "EV OCPP" with `static/images/ev-ocpp.svg`, as the user asked. SteVe's license notices and About page stay.
- **Menu**: in `00-layout.html`, with `menu.js`. A sidebar on the left from 1101 px on, below that a bar with a menu button. On
  EV Configuration the sidebar also shows the sections of the page (`navSections`): a new section needs a link there and in `.jump`.

Things to keep: confirmations use a `<dialog>` in the page, because Claude's built-in browser suppresses
`window.confirm()` and answers "Cancel". Text from the charger is inserted as text, never as HTML.

## Not done yet

- The default admin password has not been changed. Anyone in the network who knows it can control the charger.
- Changing the network settings (WiFi, LAN, 4G) and "My Cards" from SteVe. What we know (2026-12-30, this firmware only):
  - The PYN Charger app sends them through Panyuan's own server ("MGMT" connection) as `DataTransfer` with `vendorId` `1`,
    no `messageId`, and as `data` the text of a JSON list: `[{"dataId":408,"dataValue":"2"}]`.
  - `401` server URL, `406` WiFi name, `407` WiFi password, `408` network mode (`2` WiFi, `0` probably LAN). `400` is
    possibly the charging mode (`1` Standalone?). `800` to `803` are unknown. Never send those five.
  - In Standalone Mode `Z1` connects only to Panyuan's server, not to SteVe. It must be in Network Mode for SteVe.
  - SteVe sent `406` alone: `Z1` answered `Accepted`, but its screen kept the old name. Not checked after a restart. The user
    stopped the test there, and the real name was sent back. So `Accepted` does not prove that a value is saved.
  - Do not build a form on this until saving is proven. A wrong value can cut the charger off.
- Automatic sending of the card list after every change was offered, not built.
- Our work is on the local branch `ev-dashboard`, not pushed. `origin` is the public SteVe repository, and this file and
  `application.yml` contain details of the local setup, so do not push there. Commit only when the user asks.

Backups from before these changes (database dump and old war) are in `~/steve-backups`.
