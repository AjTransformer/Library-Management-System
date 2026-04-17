package org.example.policy;

import org.example.domain.Patron;
import org.example.domain.PatronType;

import java.util.EnumMap;
import java.util.Map;

public class LendingPolicyFactory {
    private final Map<PatronType, LendingPolicyStrategy> policyByType = new EnumMap<>(PatronType.class);

    public LendingPolicyFactory() {
        policyByType.put(PatronType.STANDARD, new StandardLendingPolicy());
        policyByType.put(PatronType.PREMIUM, new PremiumLendingPolicy());
    }

    public LendingPolicyStrategy getPolicy(Patron patron) {
        return policyByType.getOrDefault(patron.getType(), new StandardLendingPolicy());
    }
}

