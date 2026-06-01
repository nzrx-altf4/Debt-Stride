package com.debtstride.app.ui.debt;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.debtstride.app.data.model.Debt;
import com.debtstride.app.data.model.DebtStatus;
import com.debtstride.app.data.model.Role;
import com.debtstride.app.data.model.User;
import com.debtstride.app.data.repository.AuthRepository;
import com.debtstride.app.data.repository.DebtRepository;
import com.debtstride.app.data.repository.UserRepository;
import com.debtstride.app.util.Resource;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

public class CreateDebtViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();
    private final UserRepository userRepository = new UserRepository();
    private final DebtRepository debtRepository = new DebtRepository();

    private final MutableLiveData<Resource<String>> createState = new MutableLiveData<>();

    public LiveData<Resource<String>> getCreateState() {
        return createState;
    }

    public void createDebt(@NonNull String counterpartyEmail, long principalMinor,
                           int interestBps, int penaltyBps, @NonNull Timestamp dueDate,
                           String terms, @NonNull String currency) {
        FirebaseUser me = authRepository.getCurrentUser();
        if (me == null) {
            createState.setValue(Resource.error("Not signed in"));
            return;
        }
        createState.setValue(Resource.loading());

        userRepository.getUser(me.getUid()).addOnSuccessListener(mySnap -> {
            User myProfile = mySnap.toObject(User.class);
            if (myProfile == null) {
                createState.setValue(Resource.error("Your profile is missing"));
                return;
            }
            userRepository.findByEmail(counterpartyEmail).addOnSuccessListener(query -> {
                if (query.isEmpty()) {
                    createState.setValue(Resource.error("No Debt Stride account with that email"));
                    return;
                }
                User other = query.getDocuments().get(0).toObject(User.class);
                if (other == null || other.getUid() == null) {
                    createState.setValue(Resource.error("Could not read the counterparty"));
                    return;
                }
                if (other.getUid().equals(myProfile.getUid())) {
                    createState.setValue(Resource.error("You cannot create a debt with yourself"));
                    return;
                }
                Debt debt = buildDebt(myProfile, other, principalMinor, interestBps,
                        penaltyBps, dueDate, terms, currency);
                debtRepository.createDebt(debt)
                        .addOnSuccessListener(v -> createState.setValue(Resource.success(debt.getDebtId())))
                        .addOnFailureListener(e -> createState.setValue(Resource.error(e.getMessage())));
            }).addOnFailureListener(e -> createState.setValue(Resource.error(e.getMessage())));
        }).addOnFailureListener(e -> createState.setValue(Resource.error(e.getMessage())));
    }

    private Debt buildDebt(User me, User other, long principalMinor, int interestBps,
                           int penaltyBps, Timestamp dueDate, String terms, String currency) {
        boolean iAmLender = Role.LENDER.name().equals(me.getRole());

        String lenderUid = iAmLender ? me.getUid() : other.getUid();
        String borrowerUid = iAmLender ? other.getUid() : me.getUid();
        String lenderEmail = iAmLender ? me.getEmail() : other.getEmail();
        String borrowerEmail = iAmLender ? other.getEmail() : me.getEmail();

        Debt debt = new Debt();
        debt.setCreatedByUid(me.getUid());
        debt.setLenderUid(lenderUid);
        debt.setBorrowerUid(borrowerUid);
        debt.setLenderEmail(lenderEmail);
        debt.setBorrowerEmail(borrowerEmail);

        List<String> participants = new ArrayList<>();
        participants.add(lenderUid);
        participants.add(borrowerUid);
        debt.setParticipantUids(participants);

        debt.setPrincipalMinor(principalMinor);
        debt.setCurrency(currency);
        debt.setAnnualInterestRateBps(interestBps);
        debt.setPenaltyRateBps(penaltyBps);
        debt.setInterestMethod("SIMPLE");
        debt.setDueDate(dueDate);
        debt.setTerms(terms);

        debt.setStatus(DebtStatus.PENDING_CONFIRMATION.name());
        if (iAmLender) {
            debt.setLenderSignedOff(true);
            debt.setLenderSignedOffAt(Timestamp.now());
        } else {
            debt.setBorrowerSignedOff(true);
            debt.setBorrowerSignedOffAt(Timestamp.now());
        }
        return debt;
    }
}
