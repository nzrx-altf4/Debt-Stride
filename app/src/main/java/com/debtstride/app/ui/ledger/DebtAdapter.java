package com.debtstride.app.ui.ledger;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.debtstride.app.R;
import com.debtstride.app.data.model.Debt;
import com.debtstride.app.util.DebtMath;
import com.debtstride.app.util.MoneyUtil;

import java.util.ArrayList;
import java.util.List;

public class DebtAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<Debt> items = new ArrayList<>();
    private final String currentUid;

    public DebtAdapter(@NonNull Context context, @Nullable String currentUid) {
        this.inflater = LayoutInflater.from(context);
        this.currentUid = currentUid == null ? "" : currentUid;
    }

    public void submit(@Nullable List<Debt> debts) {
        items.clear();
        if (debts != null) {
            items.addAll(debts);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Debt getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView != null ? convertView
                : inflater.inflate(R.layout.item_debt, parent, false);
        Debt debt = items.get(position);

        TextView counterparty = row.findViewById(R.id.itemCounterparty);
        TextView amount = row.findViewById(R.id.itemAmount);
        TextView status = row.findViewById(R.id.itemStatus);

        long outstanding = DebtMath.accrualOf(debt, System.currentTimeMillis()).outstandingMinor;
        counterparty.setText(counterpartyEmailOf(debt));
        amount.setText(debt.getCurrency() + " " + MoneyUtil.fromMinor(outstanding));
        status.setText(debt.getStatus());
        return row;
    }

    private String counterpartyEmailOf(Debt debt) {
        if (currentUid.equals(debt.getLenderUid())) {
            return debt.getBorrowerEmail();
        }
        return debt.getLenderEmail();
    }
}
