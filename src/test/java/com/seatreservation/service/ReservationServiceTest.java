package com.seatreservation.service;

import com.seatreservation.dto.CreateReservationDto;
import com.seatreservation.dto.ReservationDto;
import com.seatreservation.entity.HallEntity;
import com.seatreservation.entity.ReservationEntity;
import com.seatreservation.entity.Status;
import com.seatreservation.exception.HallNotFoundException;
import com.seatreservation.exception.InvalidTimeRangeException;
import com.seatreservation.exception.ReservationConflictException;
import com.seatreservation.exception.ReservationNotFoundException;
import com.seatreservation.repository.HallRepository;
import com.seatreservation.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final LocalDateTime BEGIN = LocalDateTime.of(2030, 1, 12, 11, 0);
    private static final LocalDateTime END = BEGIN.plusHours(1);

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private HallRepository hallRepository;

    @InjectMocks
    private ReservationService service;

    private HallEntity hall;

    @BeforeEach
    void setUp() {
        hall = new HallEntity();
        hall.setHallId(1L);
        hall.setHallName("hall A");
    }

    @Test
    void createsActiveReservation() {
        CreateReservationDto dto = new CreateReservationDto("test", 1L, BEGIN, END);
        when(hallRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(hall));
        when(reservationRepository.existsTimeConflict(1L, Status.ACTIVE, BEGIN, END)).thenReturn(false);
        when(reservationRepository.save(any(ReservationEntity.class))).thenAnswer(invocation -> {
            ReservationEntity saved = invocation.getArgument(0);
            saved.setReservationId(10L);
            return saved;
        });

        ReservationDto result = service.createReservation(dto);

        assertEquals(10L, result.id());
        assertEquals(1L, result.hallId());
        assertEquals("hall A", result.hallName());
        assertEquals("test", result.staffFullName());
        assertEquals(BEGIN, result.beginDateTime());
        assertEquals(END, result.endDateTime());
        assertEquals(Status.ACTIVE, result.status());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -30})
    void rejectsInvalidTimeRange(long minutes) {
        CreateReservationDto dto = new CreateReservationDto("test", 1L, BEGIN, BEGIN.plusMinutes(minutes));
        when(hallRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(hall));

        assertThrows(InvalidTimeRangeException.class, () -> service.createReservation(dto));

        verifyNoInteractions(reservationRepository);
    }

    @Test
    void rejectsConflictingReservation() {
        CreateReservationDto dto = new CreateReservationDto("test", 1L, BEGIN, END);
        when(hallRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(hall));
        when(reservationRepository.existsTimeConflict(1L, Status.ACTIVE, BEGIN, END)).thenReturn(true);

        assertThrows(ReservationConflictException.class, () -> service.createReservation(dto));

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void throwsWhenHallDoesNotExist() {
        CreateReservationDto dto = new CreateReservationDto("test", 1L, BEGIN, END);
        when(hallRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        assertThrows(HallNotFoundException.class, () -> service.createReservation(dto));

        verifyNoInteractions(reservationRepository);
    }

    @Test
    void returnsReservationById() {
        when(reservationRepository.findById(10L)).thenReturn(Optional.of(activeReservation()));

        ReservationDto result = service.getReservationById(10L);

        assertEquals(10L, result.id());
    }

    @Test
    void throwsWhenGettingNonExistentReservation() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ReservationNotFoundException.class, () -> service.getReservationById(99L));
    }

    @Test
    void cancelsReservation() {
        ReservationEntity entity = activeReservation();
        when(reservationRepository.findById(10L)).thenReturn(Optional.of(entity));

        ReservationDto result = service.cancelReservation(10L);

        assertEquals(Status.CANCELLED, result.status());
        assertEquals(Status.CANCELLED, entity.getStatus());
    }

    @Test
    void throwsWhenCancellingNonExistentReservation() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ReservationNotFoundException.class, () -> service.cancelReservation(99L));
    }

    @Test
    void listsAllWhenHallNameIsNull() {
        when(reservationRepository.findAll()).thenReturn(List.of(activeReservation()));

        List<ReservationDto> result = service.getReservations(null);

        assertEquals(1, result.size());
    }

    @Test
    void listsAllWhenHallNameIsBlank() {
        when(reservationRepository.findAll()).thenReturn(List.of(activeReservation()));

        List<ReservationDto> result = service.getReservations("  ");

        assertEquals(1, result.size());
    }

    @Test
    void filtersByTrimmedHallName() {
        when(reservationRepository.findAllByHall_HallNameIgnoreCase("hall A"))
                .thenReturn(List.of(activeReservation()));

        List<ReservationDto> result = service.getReservations(" hall A ");

        assertEquals(1, result.size());
    }

    private ReservationEntity activeReservation() {
        return ReservationEntity.builder()
                .reservationId(10L)
                .hall(hall)
                .staffFullName("test")
                .beginDateTime(BEGIN)
                .endDateTime(END)
                .status(Status.ACTIVE)
                .build();
    }
}