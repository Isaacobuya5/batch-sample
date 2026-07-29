package ke.co.training.reconciler.listener;

import ke.co.training.reconciler.model.LedgerEntry;
import ke.co.training.reconciler.model.PaymentRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;

/**
 * STEP 10 - a skip with no listener is SILENT DATA LOSS.
 *
 * In production these go to a rejects table that somebody reviews,
 * not just a log line.
 */
@Component
public class ReconcileSkipListener implements SkipListener<PaymentRecord, LedgerEntry> {

    private static final Logger log = LoggerFactory.getLogger(ReconcileSkipListener.class);

    @Override
    public void onSkipInRead(Throwable t) {
        log.warn("SKIPPED (unreadable line): {}", t.getMessage());
    }

    @Override
    public void onSkipInProcess(PaymentRecord item, Throwable t) {
        log.warn("SKIPPED ref={} reason={}", item.reference(), t.getMessage());
    }

    @Override
    public void onSkipInWrite(LedgerEntry item, Throwable t) {
        log.warn("SKIPPED on write ref={} reason={}", item.reference(), t.getMessage());
    }
}
