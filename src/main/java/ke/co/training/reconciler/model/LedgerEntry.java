package ke.co.training.reconciler.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** STEP 5 - what we WRITE. Different type from what we read; the
 *  processor is where the conversion happens. */
public record LedgerEntry(
        String reference,
        String msisdn,
        BigDecimal amount,
        String status,
        LocalDateTime postedAt
) {}
