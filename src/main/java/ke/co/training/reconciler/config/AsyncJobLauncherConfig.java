package ke.co.training.reconciler.config;

import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

/**
 * STEP 12 - jobLauncher.run() BLOCKS until the job finishes by default.
 * Triggering a two-hour reconciliation from an HTTP endpoint would hold
 * that request open for two hours.
 *
 * NOTE: SimpleJobLauncher was deprecated in Batch 5 in favour of
 * TaskExecutorJobLauncher. Older tutorials all use the old name.
 */
@Configuration
public class AsyncJobLauncherConfig {

    @Bean
    public JobLauncher asyncJobLauncher(JobRepository jobRepository) throws Exception {
        TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
        launcher.setJobRepository(jobRepository);
        launcher.setTaskExecutor(new SimpleAsyncTaskExecutor("batch-"));
        launcher.afterPropertiesSet();
        return launcher;
    }
}
