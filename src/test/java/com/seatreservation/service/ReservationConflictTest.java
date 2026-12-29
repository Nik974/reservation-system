package com.seatreservation.service;

import com.seatreservation.dto.CreateReservationDto;
import com.seatreservation.dto.ReservationDto;
import com.seatreservation.entity.HallEntity;
import com.seatreservation.exception.ReservationConflictException;
import com.seatreservation.repository.HallRepository;
import com.seatreservation.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
class ReservationConflictTest {

    private static final LocalDateTime BEGIN = LocalDateTime.of(2030, 1, 15, 10, 0);
    private static final LocalDateTime END = BEGIN.plusHours(1);

    @Autowired
    private ReservationService service;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private HallRepository hallRepository;

    private Long hallAId;
    private Long hallBId;

    @BeforeEach
    void setUp() {
        reservationRepository.deleteAll();
        hallRepository.deleteAll();

        HallEntity hallA = HallEntity.builder().hallName("hall A").build();
        HallEntity hallB = HallEntity.builder().hallName("hall B").build();
        hallAId = hallRepository.save(hallA).getHallId();
        hallBId = hallRepository.save(hallB).getHallId();
    }

    @Test
    void detectsOverlapInSameHall() {
        service.createReservation(new CreateReservationDto("testname", hallAId, BEGIN, END));
        CreateReservationDto overlapping = new CreateReservationDto(
                "testname", hallAId, BEGIN.plusMinutes(30), END.plusMinutes(30));

        assertThrows(ReservationConflictException.class, () -> service.createReservation(overlapping));
    }

    @Test
    void allowsSameTimeInAnotherHall() {
        service.createReservation(new CreateReservationDto("testname", hallAId, BEGIN, END));
        CreateReservationDto anotherHall = new CreateReservationDto("testname", hallBId, BEGIN, END);

        assertDoesNotThrow(() -> service.createReservation(anotherHall));
    }

    @Test
    void allowsAdjacentReservation() {
        service.createReservation(new CreateReservationDto("testname", hallAId, BEGIN, END));
        CreateReservationDto adjacent = new CreateReservationDto("testname", hallAId, END, END.plusHours(1));

        assertDoesNotThrow(() -> service.createReservation(adjacent));
    }

    @Test
    void allowsBookingAgainAfterCancellation() {
        ReservationDto first = service.createReservation(
                new CreateReservationDto("testname", hallAId, BEGIN, END));
        service.cancelReservation(first.id());
        CreateReservationDto rebooking = new CreateReservationDto("testname", hallAId, BEGIN, END);

        assertDoesNotThrow(() -> service.createReservation(rebooking));
    }
}