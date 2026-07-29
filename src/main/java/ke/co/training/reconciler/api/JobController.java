package ke.co.training.reconciler.api;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * STEP 12 - launching on demand.
 *
 * STEP 4 in action: runDate is the job's IDENTITY. Post the same date
 * twice and you get JobInstanceAlreadyCompleteException - the framework
 * refusing to reconcile 28 July a second time.
 */
@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobLauncher asyncJobLauncher;
    private final Job reconcileJob;
    private final JobExplorer jobExplorer;

    public JobController(JobLauncher asyncJobLauncher,
                         Job reconcileJob,
                         JobExplorer jobExplorer) {
        this.asyncJobLauncher = asyncJobLauncher;
        this.reconcileJob = reconcileJob;
        this.jobExplorer = jobExplorer;
    }

    @PostMapping("/reconcile")
    public ResponseEntity<Map<String, Object>> launch(
            @RequestParam(defaultValue = "2026-07-28") String date,
            @RequestParam(defaultValue = "payments.csv") String inputFile) throws Exception {

        JobParameters params = new JobParametersBuilder()
                .addLocalDate("runDate", LocalDate.parse(date))
                .addString("inputFile", inputFile)
                .addString("triggeredBy", "api", false)  // false = NOT part of identity
                .toJobParameters();

        JobExecution execution = asyncJobLauncher.run(reconcileJob, params);

        return ResponseEntity.accepted().body(Map.of(
                "executionId", execution.getId(),
                "status", execution.getStatus().toString(),
                "note", "Accepted. Poll /api/jobs/executions/{id} for the outcome."));
    }

    @GetMapping("/executions/{id}")
    public Map<String, Object> status(@PathVariable Long id) {
        JobExecution execution = jobExplorer.getJobExecution(id);
        if (execution == null) {
            return Map.of("error", "no such execution");
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("status", execution.getStatus().toString());
        out.put("startTime", String.valueOf(execution.getStartTime()));
        out.put("endTime", String.valueOf(execution.getEndTime()));

        execution.getStepExecutions().forEach(step -> out.put(step.getStepName(), Map.of(
                "read", step.getReadCount(),
                "written", step.getWriteCount(),
                "filtered", step.getFilterCount(),
                "processSkips", step.getProcessSkipCount(),
                "readSkips", step.getReadSkipCount())));

        return out;
    }
}
