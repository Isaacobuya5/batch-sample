package ke.co.training.reconciler.api;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * STEP 12 - the other trigger. Same job, different entry point.
 * The job itself knows nothing about how it was started.
 */
@Component
public class ReconcileScheduler {

    private final JobLauncher asyncJobLauncher;
    private final Job reconcileJob;

    public ReconcileScheduler(JobLauncher asyncJobLauncher, Job reconcileJob) {
        this.asyncJobLauncher = asyncJobLauncher;
        this.reconcileJob = reconcileJob;
    }

    @Scheduled(cron = "0 0 2 * * *")   // 02:00 every day
    public void runNightly() throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLocalDate("runDate", LocalDate.now().minusDays(1))
                .addString("inputFile", "payments.csv")
                .toJobParameters();

        asyncJobLauncher.run(reconcileJob, params);
    }
}
