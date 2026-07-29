package ke.co.training.reconciler.model;

import java.math.BigDecimal;

/** STEP 5 - what we READ (one row of the provider's CSV). */
public record PaymentRecord(
        String reference,
        String msisdn,
        BigDecimal amount,
        String paidAt
) {}
