# STR Mission Applications

This read-only prototype shows mission tasks, flights and currency requirements on a dashboard and exports the same five reports as plain text. The synthetic data has due dates from December 18 through December 30, 2026. The tracked text reports show December 23 as an initial example.

## Quick Start

Start Docker with Docker Compose and Linux containers enabled. With port 8080 available, run this command from the cloned repository root.

```sh
docker compose up --build
```

Open [http://127.0.0.1:8080/](http://127.0.0.1:8080/). The application loads the sample data into its in-memory H2 database automatically. Compose defaults to **December 23, 2026**.

At startup, the `reports` service runs the CLI once and replaces the six text files in `./reports/` with the December 23 reports. Exit code 0 means the export succeeded. The dashboard keeps running. URL date overrides affect only the dashboard. To export another date, use the [standalone CLI](#text-reports).

- [December 23, 2026](http://127.0.0.1:8080/?date=2026-12-23)
- [December 30, 2026](http://127.0.0.1:8080/?date=2026-12-30)

Press Ctrl+C to stop Compose before using the individual Docker commands below. Running the image directly without a date uses the container's system date.

## Run reports

Docker builds Java and Maven dependencies inside the image. The examples use PowerShell from the repository root and require port 8080 for the dashboard.

1. Build from the repository root in PowerShell.

```powershell
docker build -t str-mission-app:dynamic .
```

2. Start the [local dashboard](http://127.0.0.1:8080/) with the following command.

```powershell
docker run --rm -p 127.0.0.1:8080:8080 str-mission-app:dynamic
```

Press Ctrl+C in that terminal before starting another dashboard on the same port.

### Demo dates

3. Use one of these startup commands to set the reporting date for the session.

**December 23, 2026** (Monday December 21 through Friday December 25)

```powershell
docker run --rm -p 127.0.0.1:8080:8080 str-mission-app:dynamic --date=2026-12-23
```

**December 30, 2026** (Monday December 28 through Friday January 1, 2027)

```powershell
docker run --rm -p 127.0.0.1:8080:8080 str-mission-app:dynamic --date=2026-12-30
```

Open any of these links while the dashboard runs.

- [Default reporting date](http://127.0.0.1:8080/)
- [December 23, 2026](http://127.0.0.1:8080/?date=2026-12-23)
- [December 30, 2026](http://127.0.0.1:8080/?date=2026-12-30)

Use a valid calendar date in `YYYY-MM-DD` format. Each request uses the first valid date from the URL, then the startup argument, then the container's system date. Invalid or empty dates are ignored. Removing the query restores the startup default. Overrides leave the CSV and stored statuses unchanged.

### Text reports

Use the `str-mission-app:dynamic` image built in step 1 above. Without a valid date the CLI uses the container's system date.

To print the combined report and save UTF-8 files, run the CLI in a separate terminal.

```powershell
New-Item -ItemType Directory -Force -Path ./reports | Out-Null
docker run --rm -v "${PWD}/reports:/app/reports" str-mission-app:dynamic --mode=cli
```

To replace the six files for a specific date, choose one command. Neither command changes the running dashboard.

```powershell
# December 30, 2026
docker run --rm -v "${PWD}/reports:/app/reports" str-mission-app:dynamic --mode=cli --date=2026-12-30

# Restore the December 23, 2026 demo reports
docker run --rm -v "${PWD}/reports:/app/reports" str-mission-app:dynamic --mode=cli --date=2026-12-23
```

The volume mount saves files from `/app/reports/` in Docker to `./reports/` in the repository.
For the local Windows checkout, the full path is `C:\Projects\STR-Mission-Applications\repository\reports\`.

Open the reports directory in File Explorer from the repository root in PowerShell.

```powershell
Invoke-Item -LiteralPath ./reports/
```

Each CLI run replaces these six files.

- `monday-brief.txt`
- `flight-info.txt`
- `daily-agenda.txt`
- `currency.txt`
- `friday-status.txt`
- `combined-report.txt`

The Daily Agenda groups overdue, current and upcoming work through Friday, including overdue items from earlier weeks. Flight Info and Currency cover today through Friday. Monday Brief lists unfinished work due this week. Friday Status lists completed and overdue work due this week.

Run locally only. There is no authentication, scheduling or persistent database. The CLI writes files sequentially. If a write fails, correct the error and rerun to refresh the entire set.

## Database Verification

At startup, the application loads `src/main/resources/data/mission-items.csv` into an in-memory H2 database. Stopping the container discards the database.

The Docker container must be running with the H2 console enabled. The console is disabled by default. Enable it only for local verification and keep the port bound to localhost.

Stop any dashboard using port 8080 first. From the repository root, build and start the application.

```sh
docker build -t str-mission-app:dynamic .
docker run --rm -d --name str-dashboard -p 127.0.0.1:8080:8080 -e SPRING_H2_CONSOLE_ENABLED=true -e SPRING_H2_CONSOLE_SETTINGS_WEBALLOWOTHERS=true str-mission-app:dynamic
```

Open the [H2 console](http://127.0.0.1:8080/h2-console/) and enter these settings.

| Setting | Value |
| --- | --- |
| Database type | H2 Embedded |
| Driver class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:mem:mission` |
| Username | `sa` |
| Password | Leave blank |

Select **Connect**, enter the query below and select **Run**.

```sql
SELECT * FROM mission_items ORDER BY id;
```

Expect all 29 approved demo records. The categories total 15 TASK, 7 FLIGHT and 7 CURRENCY. The status column contains 10 COMPLETE and 19 SQL NULL values.

When finished, run `docker stop str-dashboard`.
