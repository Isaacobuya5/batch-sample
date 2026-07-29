package ke.co.training.reconciler.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * STEP 3 - the smallest job that runs.
 *
 * A Tasklet is a step with a single execute() method. No reading or
 * writing - just do a thing and finish. Use it for work that is not
 * item-oriented: deleting temp files, calling a stored procedure,
 * sending a completion email.
 *
 * STEP 4 - note the .incrementer(). Without it, running this twice
 * throws JobInstanceAlreadyCompleteException, because Job + parameters
 * identifies a JobInstance and Batch refuses to run one twice.
 */
@Configuration
public class HelloJobConfig {

    @Bean
    public Step helloStep(JobRepository jobRepository,
                          PlatformTransactionManager txManager) {
        return new StepBuilder("helloStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println(">>> Hello from a batch step");
                    return RepeatStatus.FINISHED;
                }, txManager)
                .build();
    }

    @Bean
    public Job helloJob(JobRepository jobRepository, Step helloStep) {
        return new JobBuilder("helloJob", jobRepository)
                .incrementer(new RunIdIncrementer())   // repeatable on demand
                .start(helloStep)
                .build();
    }
}
