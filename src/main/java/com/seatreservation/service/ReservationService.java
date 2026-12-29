package com.seatreservation.service;

import com.seatreservation.exception.HallNotFoundException;
import com.seatreservation.exception.InvalidTimeRangeException;
import com.seatreservation.exception.ReservationConflictException;
import com.seatreservation.dto.CreateReservationDto;
import com.seatreservation.dto.ReservationDto;
import com.seatreservation.entity.HallEntity;
import com.seatreservation.entity.ReservationEntity;
import com.seatreservation.entity.Status;
import com.seatreservation.exception.ReservationNotFoundException;
import com.seatreservation.repository.HallRepository;
import com.seatreservation.repository.ReservationRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final HallRepository hallRepository;

    public ReservationDto toDto(ReservationEntity entity) {
        return ReservationDto.builder()
                .id(entity.getReservationId())
                .hallId(entity.getHall().getHallId())
                .hallName(entity.getHall().getHallName())
                .staffFullName(entity.getStaffFullName())
                .beginDateTime(entity.getBeginDateTime())
                .endDateTime(entity.getEndDateTime())
                .status(entity.getStatus())
                .build();
    }

    public List<ReservationDto> getReservations(String hallName) {
        List<ReservationEntity> entities = (hallName == null || hallName.isBlank())
                ? reservationRepository.findAll()
                : reservationRepository.findAllByHall_HallNameIgnoreCase(hallName.trim());
        return entities.stream().map(this::toDto).toList();
    }

    public ReservationDto getReservationById(Long reservationId) {
        ReservationEntity reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("There is no reservation with such id"));

        return toDto(reservation);
    }

    @Transactional
    public ReservationDto createReservation(CreateReservationDto dto) {

        HallEntity hall = hallRepository.findByIdForUpdate(dto.hallId())
                .orElseThrow(() -> new HallNotFoundException("Hall with this name doesn't exist"));

        if (dto.beginDateTime().isAfter(dto.endDateTime())) {
            throw new InvalidTimeRangeException("Beginning of reservation cannot be after reservation ending");
        }
        if (dto.beginDateTime().equals(dto.endDateTime())) {
            throw new InvalidTimeRangeException("Beginning of reservation cannot be equal to ending of reservation");
        }
        if (reservationRepository.existsTimeConflict(dto.hallId(), Status.ACTIVE, dto.beginDateTime(), dto.endDateTime())) {
            throw new ReservationConflictException("Hall is already booked in this time");
        }

        ReservationEntity reservation = ReservationEntity.builder()
                .hall(hall)
                .staffFullName(dto.staffFullName())
                .beginDateTime(dto.beginDateTime())
                .endDateTime(dto.endDateTime()).status(Status.ACTIVE)
                .build();
        ReservationEntity savedReservation = reservationRepository.save(reservation);

        return toDto(savedReservation);
    }

    @Transactional
    public ReservationDto cancelReservation(Long id) {

        ReservationEntity reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found: " + id));

        reservation.setStatus(Status.CANCELLED);
        return toDto(reservation);
    }
}