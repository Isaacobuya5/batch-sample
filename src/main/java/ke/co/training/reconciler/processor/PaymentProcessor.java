package ke.co.training.reconciler.processor;

import ke.co.training.reconciler.model.LedgerEntry;
import ke.co.training.reconciler.model.PaymentRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * STEP 7 - validate, transform, filter.
 *
 * Two generics: what comes IN, what goes OUT. The processor is where
 * the type changes. It is also optional - a step can go straight from
 * reader to writer.
 */
@Component
public class PaymentProcessor implements ItemProcessor<PaymentRecord, LedgerEntry> {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessor.class);

    @Override
    public LedgerEntry process(PaymentRecord item) {

        // Returning null FILTERS the item out. Not an error - it is
        // counted as FILTER_COUNT, separately from skips.
        if (item.amount() == null || item.amount().compareTo(BigDecimal.ZERO) <= 0) {
            log.info("FILTERED ref={} amount={}", item.reference(), item.amount());
            return null;
        }

        // Throwing marks the item FAILED. What happens next is decided
        // by the skip/retry rules on the step (STEP 10).
        if (item.msisdn() == null || !item.msisdn().matches("\\d{9,15}")) {
            throw new IllegalArgumentException("Invalid msisdn: " + item.msisdn());
        }

        return new LedgerEntry(
                item.reference(),
                item.msisdn(),
                item.amount(),
                "MATCHED",
                LocalDateTime.now());
    }
}
