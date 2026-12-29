package com.seatreservation.controller;

import com.seatreservation.dto.CreateHallDto;
import com.seatreservation.dto.HallDto;
import com.seatreservation.service.HallService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/halls")
public class HallController {

    private final HallService hallService;

    @PostMapping
    public ResponseEntity<HallDto> createHall(@Valid @RequestBody CreateHallDto dto){
        return ResponseEntity.status(201).body(hallService.createNewHall(dto));
    }
}
