package com.boardvault.domain.model.value;

/**
 * Тип на текущото състояние на физическо копие (съвпада с CHECK в game_copies.state_type).
 */
public enum CopyStateType {
    AVAILABLE,
    LOANED,
    RESERVED,
    UNDER_REPAIR
}
