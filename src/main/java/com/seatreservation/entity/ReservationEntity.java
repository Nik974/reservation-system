package com.seatreservation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "reservations")
@Builder
public class ReservationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id", nullable = false)
    private Long reservationId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    private HallEntity hall;

    @NotBlank
    @Column(name = "reservation_staff_full_name", nullable = false, length = 200)
    private String staffFullName;

    @NotNull
    @Column(name = "reservation_begin_datetime", nullable = false)
    private LocalDateTime beginDateTime;

    @NotNull
    @Column(name = "reservation_end_datetime", nullable = false)
    private LocalDateTime endDateTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "reservation_status", nullable = false)
    @Builder.Default
    private Status status=Status.ACTIVE;
}
