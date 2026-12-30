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
   - `Listening on COM5 for the live card log` (failure: `Cannot open COM5`, usually because Docklight is open)

   If SteVe was already running, check instead that `netstat -ano | grep 192.168.1.17` shows `ESTABLISHED`.
6. **Tell the user** whether SteVe, `Z1` and the debug cable are connected.

Addresses: http://localhost:8080/steve/manager/dashboard on this PC, http://192.168.1.9:8080/steve/manager/dashboard on
other devices in the same network. If this PC gets another IP address, the URL in the charger has to be changed too.

## Build and test

```bash
export JAVA_HOME="$(cygpath -w "$HOME/.jdks/temurin-25/jdk-25.0.5.1+2")"
./mvnw -B -ntp package -Pprod,mysql
./mvnw -B -ntp test -Pprod,mysql -DskipTests=false '-Dtest=CardReaderServiceTest,CardLogServiceTest,DashboardServiceTest,TariffServiceTest,EvConfigServiceTest,SoapRequestValidationTest,ChargePointServiceConnectorStatusTest,ChargePointServiceClientTest'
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
- Tested on it: changing the reading interval, sending the card list, reading cards on the debug cable. **Not tested yet**:
  a real charge (no car connected so far) and all commands in the next point. The user was told to have the installation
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
  number on the debug cable (CP210x, COM5, 115200 baud).
- Deleting an OCPP tag also deletes all its charging sessions (database cascade). EV Configuration refuses this, but
  SteVe's own OCPP Tags page does not. Block the card instead.

## What we added

Settings are in `application.yml` under `steve.dashboard` (time zone Asia/Dhaka, currency BDT, card reader port).

- **Dashboard** (`/manager/dashboard`): `DashboardController`, `DashboardService`, `DashboardRepository`,
  `dashboard.html`, `dashboard.js`, `dashboard.css`. Refreshes every 10 seconds.
- **Live card log** on the Dashboard, every 2 seconds, last 20 entries, in memory only (empty after a restart):
  - `CardLogService` collects the entries.
  - `CentralSystemService16_Service` publishes `OcppCardAccepted` for valid cards the charger sends over OCPP.
  - `CardReaderService` publishes `CardRead` for every card printed on the debug cable. It only listens and must never
    write to the port.
- **EV Configuration** (`/manager/evConfig`): `EvConfigController`, `EvConfigService`, `evConfig.html`, `evConfig.js`.
  Only settings in the `EvSetting` whitelist can be changed. `AuthorizationKey` must never be shown or logged.
- **Prices**: `TariffService`, table `ev_tariff`. A session keeps the price that applied when it started, so a price that
  has started cannot be changed or deleted.
- **Browser cache**: `BeanConfiguration` adds a content hash to the names of CSS and JS files. All files in the war have
  the same date, so browsers would otherwise keep old versions.
- **Sign-in**: lasts 12 hours without activity and survives restarts (`server.servlet.session` in `application.yml`). The
  sign-ins are stored in `~/.steve/sessions`. Deleting those files while SteVe is stopped signs everyone out.
- **Log**: `WebSocketLogger` hides the `data` of `DataTransfer` messages, because it can contain the WiFi password. The debug
  cable and Docklight still show it.
- **Menu**: `style.css` lets the menu wrap on narrow screens (affects all pages).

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
