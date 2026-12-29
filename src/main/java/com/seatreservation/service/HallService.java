package com.seatreservation.service;

import com.seatreservation.dto.CreateHallDto;
import com.seatreservation.dto.HallDto;
import com.seatreservation.entity.HallEntity;
import com.seatreservation.exception.HallAlreadyExistsException;
import com.seatreservation.repository.HallRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class HallService {

    private final HallRepository hallRepository;

    public HallDto toDto(HallEntity entity){
        return HallDto.builder()
                .id(entity.getHallId())
                .hallName(entity.getHallName())
                .build();
    }

    @Transactional
    public HallDto createNewHall(CreateHallDto dto){
        if (hallRepository.existsByHallNameIgnoreCase(dto.hallName())){
            throw new HallAlreadyExistsException("Hall with this name already exists");
        }
        HallEntity hall = HallEntity.builder()
                .hallName(dto.hallName())
                .build();
        HallEntity savedHall = hallRepository.save(hall);
        return toDto(savedHall);
    }
}