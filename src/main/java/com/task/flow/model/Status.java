package com.task.flow.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Status {
    PENDIENTE("pendiente"),
    EN_PROGRESO("en progreso"),
    TERMINADO("terminado");

    private final String value;
}
