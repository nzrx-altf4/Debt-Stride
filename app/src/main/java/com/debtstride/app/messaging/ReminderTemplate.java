package com.debtstride.app.messaging;

import androidx.annotation.StringRes;

import com.debtstride.app.R;

public enum ReminderTemplate {

    UPCOMING(R.string.reminder_label_upcoming, R.string.reminder_upcoming),
    DUE_TODAY(R.string.reminder_label_due_today, R.string.reminder_due_today),
    OVERDUE_GENTLE(R.string.reminder_label_overdue_gentle, R.string.reminder_overdue_gentle),
    OVERDUE_FIRM(R.string.reminder_label_overdue_firm, R.string.reminder_overdue_firm);

    @StringRes public final int labelRes;
    @StringRes public final int bodyRes;

    ReminderTemplate(@StringRes int labelRes, @StringRes int bodyRes) {
        this.labelRes = labelRes;
        this.bodyRes = bodyRes;
    }
}
