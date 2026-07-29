package ke.co.training.reconciler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * NOTE: there is deliberately NO @EnableBatchProcessing here.
 * Spring Boot auto-configures Spring Batch. Adding that annotation
 * actually DISABLES the auto-configuration - a confusing failure.
 */
@SpringBootApplication
@EnableScheduling
public class ReconcilerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReconcilerApplication.class, args);
    }
}
