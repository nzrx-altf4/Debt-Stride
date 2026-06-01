package com.debtstride.app.data.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.ArrayList;
import java.util.List;

public class Debt {

    private String debtId;
    private String createdByUid;
    private String lenderUid;
    private String borrowerUid;
    private String lenderEmail;
    private String borrowerEmail;
    private List<String> participantUids = new ArrayList<>();

    private long principalMinor;
    private String currency = "PHP";
    private int annualInterestRateBps;
    private int penaltyRateBps;
    private String interestMethod = "SIMPLE";
    private String terms;

    private Timestamp dueDate;
    private Timestamp activatedAt;
    private Timestamp settledAt;
    private long amountPaidMinor;

    private String status = DebtStatus.DRAFT.name();
    private boolean lenderSignedOff;
    private boolean borrowerSignedOff;
    private Timestamp lenderSignedOffAt;
    private Timestamp borrowerSignedOffAt;

    private boolean complianceFlagged;
    private Integer complianceCapBpsAtFlag;

    @ServerTimestamp
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Debt() { }

    public String getDebtId() { return debtId; }
    public void setDebtId(String debtId) { this.debtId = debtId; }

    public String getCreatedByUid() { return createdByUid; }
    public void setCreatedByUid(String createdByUid) { this.createdByUid = createdByUid; }

    public String getLenderUid() { return lenderUid; }
    public void setLenderUid(String lenderUid) { this.lenderUid = lenderUid; }

    public String getBorrowerUid() { return borrowerUid; }
    public void setBorrowerUid(String borrowerUid) { this.borrowerUid = borrowerUid; }

    public String getLenderEmail() { return lenderEmail; }
    public void setLenderEmail(String lenderEmail) { this.lenderEmail = lenderEmail; }

    public String getBorrowerEmail() { return borrowerEmail; }
    public void setBorrowerEmail(String borrowerEmail) { this.borrowerEmail = borrowerEmail; }

    public List<String> getParticipantUids() { return participantUids; }
    public void setParticipantUids(List<String> participantUids) { this.participantUids = participantUids; }

    public long getPrincipalMinor() { return principalMinor; }
    public void setPrincipalMinor(long principalMinor) { this.principalMinor = principalMinor; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public int getAnnualInterestRateBps() { return annualInterestRateBps; }
    public void setAnnualInterestRateBps(int annualInterestRateBps) { this.annualInterestRateBps = annualInterestRateBps; }

    public int getPenaltyRateBps() { return penaltyRateBps; }
    public void setPenaltyRateBps(int penaltyRateBps) { this.penaltyRateBps = penaltyRateBps; }

    public String getInterestMethod() { return interestMethod; }
    public void setInterestMethod(String interestMethod) { this.interestMethod = interestMethod; }

    public String getTerms() { return terms; }
    public void setTerms(String terms) { this.terms = terms; }

    public Timestamp getDueDate() { return dueDate; }
    public void setDueDate(Timestamp dueDate) { this.dueDate = dueDate; }

    public Timestamp getActivatedAt() { return activatedAt; }
    public void setActivatedAt(Timestamp activatedAt) { this.activatedAt = activatedAt; }

    public Timestamp getSettledAt() { return settledAt; }
    public void setSettledAt(Timestamp settledAt) { this.settledAt = settledAt; }

    public long getAmountPaidMinor() { return amountPaidMinor; }
    public void setAmountPaidMinor(long amountPaidMinor) { this.amountPaidMinor = amountPaidMinor; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isLenderSignedOff() { return lenderSignedOff; }
    public void setLenderSignedOff(boolean lenderSignedOff) { this.lenderSignedOff = lenderSignedOff; }

    public boolean isBorrowerSignedOff() { return borrowerSignedOff; }
    public void setBorrowerSignedOff(boolean borrowerSignedOff) { this.borrowerSignedOff = borrowerSignedOff; }

    public Timestamp getLenderSignedOffAt() { return lenderSignedOffAt; }
    public void setLenderSignedOffAt(Timestamp lenderSignedOffAt) { this.lenderSignedOffAt = lenderSignedOffAt; }

    public Timestamp getBorrowerSignedOffAt() { return borrowerSignedOffAt; }
    public void setBorrowerSignedOffAt(Timestamp borrowerSignedOffAt) { this.borrowerSignedOffAt = borrowerSignedOffAt; }

    public boolean isComplianceFlagged() { return complianceFlagged; }
    public void setComplianceFlagged(boolean complianceFlagged) { this.complianceFlagged = complianceFlagged; }

    public Integer getComplianceCapBpsAtFlag() { return complianceCapBpsAtFlag; }
    public void setComplianceCapBpsAtFlag(Integer complianceCapBpsAtFlag) { this.complianceCapBpsAtFlag = complianceCapBpsAtFlag; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
