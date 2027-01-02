package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class StudyTimePolicyTest {
    private static final Instant BASE = Instant.parse("2027-01-02T00:00:00Z");

    @Test
    void countsServerIntervalAtOrBelowHeartbeatTimeout() {
        assertEquals(10, StudyTimePolicy.secondsToAdd(BASE, BASE.plusSeconds(10)));
        assertEquals(30, StudyTimePolicy.secondsToAdd(BASE, BASE.plusSeconds(30)));
    }

    @Test
    void dropsIntervalsAfterTimeoutInsteadOfCountingAnIdleTab() {
        assertEquals(0, StudyTimePolicy.secondsToAdd(BASE, BASE.plusSeconds(31)));
    }

    @Test
    void dropsMissingOrBackwardsTimestamps() {
        assertEquals(0, StudyTimePolicy.secondsToAdd(null, BASE.plusSeconds(5)));
        assertEquals(0, StudyTimePolicy.secondsToAdd(BASE, null));
        assertEquals(0, StudyTimePolicy.secondsToAdd(BASE, BASE.minusSeconds(1)));
    }
}
