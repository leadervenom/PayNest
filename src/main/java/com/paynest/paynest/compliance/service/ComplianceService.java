package com.paynest.paynest.compliance.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import com.paynest.paynest.compliance.model.BnmReport;
import com.paynest.paynest.compliance.model.DiscrepancyCase;
import com.paynest.paynest.compliance.model.ReconciliationRun;
import com.paynest.paynest.compliance.model.UnclaimedFund;

public interface ComplianceService {
    List<ReconciliationRun> runs();
    ReconciliationRun run(long id);
    ReconciliationRun runToday(Long actorId);
    List<DiscrepancyCase> cases();
    DiscrepancyCase findCase(long id);
    DiscrepancyCase createCase(long runId, String payoutNo, String description, Long actorId);
    DiscrepancyCase updateCase(long id, String description, String resolution, Long actorId);
    List<UnclaimedFund> unclaimed();
    void remind(long id, Long actorId);
    BnmReport report(YearMonth month);
    LocalDate today();
}
