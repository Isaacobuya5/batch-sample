package ke.co.training.reconciler.config;

import ke.co.training.reconciler.listener.ReconcileSkipListener;
import ke.co.training.reconciler.model.LedgerEntry;
import ke.co.training.reconciler.model.PaymentRecord;
import ke.co.training.reconciler.processor.PaymentProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileParseException;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * STEPS 6, 8, 9, 10 - the real job.
 */
@Configuration
public class ReconcileJobConfig {

    // =================================================================
    // STEP 6 - the ItemReader
    // =================================================================

    /**
     * @StepScope is MANDATORY here. It is what allows
     * #{jobParameters['inputFile']} to resolve. Without it the bean is
     * built at application startup, long before any job has parameters.
     *
     * .name() is NOT cosmetic - it is the key this reader's position is
     * saved under in the ExecutionContext, which is how a restart
     * resumes at row 40,001 instead of row 1.
     */
    @Bean
    @StepScope
    public FlatFileItemReader<PaymentRecord> paymentReader(
            @Value("#{jobParameters['inputFile']}") String inputFile) {

        return new FlatFileItemReaderBuilder<PaymentRecord>()
                .name("paymentReader")
                .resource(new ClassPathResource(inputFile))
                .linesToSkip(1)                       // header row
                .delimited()
                .names("reference", "msisdn", "amount", "paidAt")
                .targetType(PaymentRecord.class)
                .build();
    }

    // =================================================================
    // STEP 8 - the ItemWriter
    // =================================================================

    /**
     * The writer takes a whole Chunk, not one item. One JDBC batch and
     * one commit for the entire chunk - that is where the speed is.
     *
     * NOTE: .beanMapped() would be shorter, but it expects JavaBean
     * getters (getReference()). Records expose reference(), so it will
     * not bind. Hence the explicit parameter source provider.
     */
    @Bean
    public JdbcBatchItemWriter<LedgerEntry> ledgerWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<LedgerEntry>()
                .dataSource(dataSource)
                .sql("""
                     INSERT INTO ledger_entry
                       (reference, msisdn, amount, status, posted_at)
                     VALUES
                       (:reference, :msisdn, :amount, :status, :postedAt)
                     """)
                .itemSqlParameterSourceProvider(entry -> new MapSqlParameterSource()
                        .addValue("reference", entry.reference())
                        .addValue("msisdn",    entry.msisdn())
                        .addValue("amount",    entry.amount())
                        .addValue("status",    entry.status())
                        .addValue("postedAt",  entry.postedAt()))
                .build();
    }

    // =================================================================
    // STEPS 9 + 10 - assemble the chunk step, then harden it
    // =================================================================

    /**
     * chunk(500) is the COMMIT INTERVAL. That one number is at once:
     *   - the fixed-cost amortiser  (fewer round trips)
     *   - the transaction boundary  (item 499 fails -> all 500 roll back)
     *   - the restart granularity   (a crash loses at most one chunk)
     *   - the memory ceiling        (the chunk is held in RAM)
     */
    @Bean
    public Step reconcileStep(JobRepository jobRepository,
                              PlatformTransactionManager txManager,
                              FlatFileItemReader<PaymentRecord> paymentReader,
                              PaymentProcessor paymentProcessor,
                              JdbcBatchItemWriter<LedgerEntry> ledgerWriter,
                              ReconcileSkipListener skipListener) {

        return new StepBuilder("reconcileStep", jobRepository)
                .<PaymentRecord, LedgerEntry>chunk(500, txManager)
                .reader(paymentReader)
                .processor(paymentProcessor)
                .writer(ledgerWriter)
                .faultTolerant()
                    .skip(IllegalArgumentException.class)      // bad data
                    .skip(FlatFileParseException.class)        // malformed line
                    .skipLimit(50)                             // then fail the step
                    .retry(TransientDataAccessException.class) // flaky database
                    .retryLimit(3)
                .listener(skipListener)
                .build();
    }

    @Bean
    public Job reconcileJob(JobRepository jobRepository, Step reconcileStep) {
        // NO incrementer here - restart needs identical parameters,
        // and runDate is the real business identity.
        return new JobBuilder("reconcileJob", jobRepository)
                .start(reconcileStep)
                .build();
    }
}
