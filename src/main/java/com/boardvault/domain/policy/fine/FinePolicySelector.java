package com.boardvault.domain.policy.fine;

import com.boardvault.domain.model.value.MembershipTier;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Избира подходящата {@link FineCalculationStrategy} според членското ниво.
 */
public final class FinePolicySelector {

    private final Map<MembershipTier, FineCalculationStrategy> strategies;

    public FinePolicySelector(Map<MembershipTier, FineCalculationStrategy> strategies) {
        Objects.requireNonNull(strategies, "Strategies map cannot be null");
        EnumMap<MembershipTier, FineCalculationStrategy> copy = new EnumMap<>(MembershipTier.class);
        for (MembershipTier tier : MembershipTier.values()) {
            FineCalculationStrategy strategy = strategies.get(tier);
            if (strategy == null) {
                throw new IllegalArgumentException("Missing fine strategy for membership tier: " + tier);
            }
            copy.put(tier, strategy);
        }
        this.strategies = copy;
    }

    public static FinePolicySelector withDefaults() {
        EnumMap<MembershipTier, FineCalculationStrategy> defaults = new EnumMap<>(MembershipTier.class);
        defaults.put(MembershipTier.BASIC, new FlatFineStrategy());
        defaults.put(MembershipTier.STUDENT, new StudentGraceFineStrategy());
        defaults.put(MembershipTier.PREMIUM, new ProgressiveFineStrategy());
        return new FinePolicySelector(defaults);
    }

    public FineCalculationStrategy forTier(MembershipTier tier) {
        Objects.requireNonNull(tier, "Membership tier cannot be null");
        return strategies.get(tier);
    }
}
