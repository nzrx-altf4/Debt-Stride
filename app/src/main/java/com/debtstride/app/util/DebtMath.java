package com.debtstride.app.util;

import androidx.annotation.NonNull;

import com.debtstride.app.data.model.Debt;
import com.debtstride.app.data.model.DebtStatus;

public final class DebtMath {

    private DebtMath() { }

    public static InterestCalculator.Accrual accrualOf(@NonNull Debt debt, long nowMillis) {
        String status = debt.getStatus();

        if (DebtStatus.SETTLED.name().equals(status)) {
            return InterestCalculator.compute(
                    debt.getPrincipalMinor(), debt.getAnnualInterestRateBps(), debt.getPenaltyRateBps(),
                    0L, 0L, nowMillis, debt.getAmountPaidMinor(), true);
        }

        boolean active = DebtStatus.ACTIVE.name().equals(status) && debt.getActivatedAt() != null;
        if (!active) {
            long outstanding = debt.getPrincipalMinor() - debt.getAmountPaidMinor();
            return new InterestCalculator.Accrual(0L, 0L, outstanding);
        }

        long activatedAt = debt.getActivatedAt().toDate().getTime();
        long dueDate = debt.getDueDate() != null ? debt.getDueDate().toDate().getTime() : nowMillis;
        return InterestCalculator.compute(
                debt.getPrincipalMinor(), debt.getAnnualInterestRateBps(), debt.getPenaltyRateBps(),
                activatedAt, dueDate, nowMillis, debt.getAmountPaidMinor(), false);
    }
}
