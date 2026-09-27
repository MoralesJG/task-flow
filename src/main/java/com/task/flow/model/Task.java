    package com.task.flow.model;
    
    import jakarta.validation.Valid;
    import jakarta.validation.constraints.NotBlank;
    import jakarta.validation.constraints.NotNull;
    import lombok.AllArgsConstructor;
    import lombok.Data;
    import lombok.NoArgsConstructor;
    import java.time.LocalDate;
    import java.time.LocalDateTime;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public class Task {
        private Long id;
        @NotBlank(message = "El título no puede ser vacío")
        private String title;
        @NotBlank(message = "La descripción no puede ser vacía")
        private String description;
        private Status status;
        @NotNull(message = "Se tiene que seleccionar la prioridad")
        private Priority priority;
        private LocalDateTime createdAt;
        private LocalDate completedAt;
        @NotNull(message = "Hay que agregar una fecha de finalización correcta")
        private LocalDate dueAt;
        @Valid
        private User user;
    }
    
