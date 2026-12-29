package com.seatreservation.controller;

import com.seatreservation.dto.CreateReservationDto;
import com.seatreservation.dto.ReservationDto;
import com.seatreservation.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationDto> createReservation(@Valid @RequestBody CreateReservationDto dto){
        return ResponseEntity.status(201).body(reservationService.createReservation(dto));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ReservationDto> cancelReservation(@PathVariable Long id){
        return ResponseEntity.status(200).body(reservationService.cancelReservation(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationDto> getReservation(@PathVariable Long id){
        return ResponseEntity.status(200).body(reservationService.getReservationById(id));
    }
    @GetMapping
    public List<ReservationDto> getReservations(@RequestParam(required = false) String hallName) {
        return reservationService.getReservations(hallName);
    }
}
