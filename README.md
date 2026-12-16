# STR Mission Applications

## Run reports

Build from the repository root in PowerShell.

```powershell
docker build -t str-mission-app .
```

Start the [local dashboard](http://127.0.0.1:8080/) with the following command.

```powershell
docker run --rm -p 127.0.0.1:8080:8080 str-mission-app
```

To print the combined report and save UTF-8 files, run the CLI in a separate terminal.

```powershell
New-Item -ItemType Directory -Force -Path ./reports | Out-Null
docker run --rm -v "${PWD}/reports:/app/reports" str-mission-app --mode=cli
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

## Database Verification

At startup, the application loads `src/main/resources/data/mission-items.csv` into an in-memory H2 database. Stopping the container discards the database.

The Docker container must be running with the H2 console enabled. The console is disabled by default. Enable it only for local verification and keep the port bound to localhost.

Stop any dashboard using port 8080 first. From the repository root, build and start the application.

```sh
docker build -t str-mission-app .
docker run --rm -d --name str-dashboard -p 127.0.0.1:8080:8080 -e SPRING_H2_CONSOLE_ENABLED=true -e SPRING_H2_CONSOLE_SETTINGS_WEBALLOWOTHERS=true str-mission-app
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
