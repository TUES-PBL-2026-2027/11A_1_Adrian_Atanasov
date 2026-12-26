package com.boardvault.domain.policy.state;

import com.boardvault.domain.exception.InvalidCopyStateException;
import com.boardvault.domain.model.entity.GameCopy;
import com.boardvault.domain.model.value.CopyStateType;
import com.boardvault.domain.model.value.InventoryCode;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CopyStateTest {

    private static final Instant NOW = Instant.parse("2026-12-26T12:00:00Z");
    private static final Instant UNTIL = NOW.plus(Duration.ofHours(24));
    private static final UUID MEMBER_A = UUID.randomUUID();
    private static final UUID MEMBER_B = UUID.randomUUID();

    @Test
    void shouldTransitionAvailableCopyThroughBorrowAndCleanReturn() {
        GameCopy copy = GameCopy.createAvailable(UUID.randomUUID(), UUID.randomUUID(), new InventoryCode("BV-0001"));

        copy.borrowBy(MEMBER_A, NOW);
        assertThat(copy.stateType()).isEqualTo(CopyStateType.LOANED);

        copy.returnClean();
        assertThat(copy.stateType()).isEqualTo(CopyStateType.AVAILABLE);
        assertThat(copy.reservedForMemberId()).isEmpty();
        assertThat(copy.repairReason()).isEmpty();
    }

    @Test
    void shouldSendDamagedLoanedCopyToRepairAndRestoreAfterRepair() {
        GameCopy copy = GameCopy.createAvailable(UUID.randomUUID(), UUID.randomUUID(), new InventoryCode("BV-0002"));
        copy.borrowBy(MEMBER_A, NOW);

        copy.returnDamaged("Missing 2 dice");
        assertThat(copy.stateType()).isEqualTo(CopyStateType.UNDER_REPAIR);
        assertThat(copy.repairReason()).contains("Missing 2 dice");

        assertThatThrownBy(() -> copy.borrowBy(MEMBER_B, NOW))
                .isInstanceOf(InvalidCopyStateException.class);

        copy.finishRepair();
        assertThat(copy.stateType()).isEqualTo(CopyStateType.AVAILABLE);
        assertThat(copy.repairReason()).isEmpty();
    }

    @Test
    void shouldAllowBorrowOfReservedCopyOnlyByReservedMemberBeforeExpiry() {
        GameCopy copy = GameCopy.createAvailable(UUID.randomUUID(), UUID.randomUUID(), new InventoryCode("BV-0003"));
        copy.reserveFor(MEMBER_A, UNTIL);

        assertThat(copy.stateType()).isEqualTo(CopyStateType.RESERVED);
        assertThat(copy.reservedForMemberId()).contains(MEMBER_A);
        assertThat(copy.reservedUntil()).contains(UNTIL);

        assertThatThrownBy(() -> copy.borrowBy(MEMBER_B, NOW))
                .isInstanceOf(InvalidCopyStateException.class)
                .hasMessageContaining("another member");

        assertThatThrownBy(() -> copy.borrowBy(MEMBER_A, UNTIL.plusSeconds(1)))
                .isInstanceOf(InvalidCopyStateException.class)
                .hasMessageContaining("expired");

        copy.borrowBy(MEMBER_A, UNTIL);
        assertThat(copy.stateType()).isEqualTo(CopyStateType.LOANED);
        assertThat(copy.reservedForMemberId()).isEmpty();
    }

    @Test
    void shouldExpireReservationOnlyAfterDeadline() {
        GameCopy copy = GameCopy.createAvailable(UUID.randomUUID(), UUID.randomUUID(), new InventoryCode("BV-0004"));
        copy.reserveFor(MEMBER_A, UNTIL);

        assertThatThrownBy(() -> copy.expireReservation(UNTIL))
                .isInstanceOf(InvalidCopyStateException.class);

        copy.expireReservation(UNTIL.plusSeconds(1));
        assertThat(copy.stateType()).isEqualTo(CopyStateType.AVAILABLE);
    }

    @Test
    void shouldRejectInvalidTransitionsFromLoanedAndAvailableStates() {
        GameCopy available = GameCopy.createAvailable(UUID.randomUUID(), UUID.randomUUID(), new InventoryCode("BV-0005"));
        assertThatThrownBy(available::returnClean).isInstanceOf(InvalidCopyStateException.class);
        assertThatThrownBy(available::finishRepair).isInstanceOf(InvalidCopyStateException.class);

        available.borrowBy(MEMBER_A, NOW);
        assertThatThrownBy(() -> available.borrowBy(MEMBER_B, NOW)).isInstanceOf(InvalidCopyStateException.class);
        assertThatThrownBy(() -> available.sendToRepair("Broken box")).isInstanceOf(InvalidCopyStateException.class);
        assertThatThrownBy(() -> available.reserveFor(MEMBER_B, UNTIL)).isInstanceOf(InvalidCopyStateException.class);
    }

    @Test
    void shouldReconstituteCopyFromValidColumnsAndRejectInconsistentState() {
        UUID copyId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        InventoryCode code = new InventoryCode("BV-0006");

        GameCopy reserved = GameCopy.reconstitute(copyId, gameId, code, CopyStateType.RESERVED, MEMBER_A, UNTIL, null);
        assertThat(reserved.state()).isInstanceOf(ReservedState.class);
        assertThat(reserved.reservedForMemberId()).contains(MEMBER_A);

        GameCopy repaired = GameCopy.reconstitute(copyId, gameId, code, CopyStateType.UNDER_REPAIR, null, null, "Bent card");
        assertThat(repaired.state()).isInstanceOf(UnderRepairState.class);
        assertThat(repaired.repairReason()).contains("Bent card");

        assertThatThrownBy(() -> GameCopy.reconstitute(copyId, gameId, code, CopyStateType.AVAILABLE, MEMBER_A, UNTIL, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> GameCopy.reconstitute(copyId, gameId, code, CopyStateType.UNDER_REPAIR, null, null, "   "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> GameCopy.reconstitute(copyId, gameId, code, CopyStateType.RESERVED, MEMBER_A, null, null))
                .isInstanceOf(NullPointerException.class);
    }
}
