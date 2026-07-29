# reconciler

Spring Batch teaching project. A payment reconciliation job, built up
across the 12 steps of the tutorial PDF.

## Run

    ./mvnw spring-boot:run

    curl -X POST "localhost:8080/api/jobs/reconcile?date=2026-07-28"
    curl localhost:8080/api/jobs/executions/1

H2 console: http://localhost:8080/h2-console
(JDBC URL: jdbc:h2:mem:reconciler, user: sa, no password)

## Expected result

6 rows read, 4 written, 1 filtered (negative amount),
1 skipped (bad msisdn).

## Step -> file map

| Step | File |
|------|------|
| 1 Create project            | pom.xml |
| 2 Configure database        | application.yml, schema.sql |
| 3 First job (tasklet)       | config/HelloJobConfig.java |
| 4 Parameters and identity   | api/JobController.java |
| 5 Domain and input          | model/*.java, payments.csv |
| 6 ItemReader                | config/ReconcileJobConfig.java |
| 7 ItemProcessor             | processor/PaymentProcessor.java |
| 8 ItemWriter                | config/ReconcileJobConfig.java |
| 9 Assemble the chunk step   | config/ReconcileJobConfig.java |
| 10 Skip and retry           | config/ReconcileJobConfig.java, listener/ |
| 11 Restart                  | (behaviour - kill it mid-run and relaunch) |
| 12 Launch                   | api/, config/AsyncJobLauncherConfig.java |
