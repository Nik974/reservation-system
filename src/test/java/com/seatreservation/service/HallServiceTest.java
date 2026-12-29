package com.seatreservation.service;

import com.seatreservation.dto.CreateHallDto;
import com.seatreservation.dto.HallDto;
import com.seatreservation.entity.HallEntity;
import com.seatreservation.exception.HallAlreadyExistsException;
import com.seatreservation.repository.HallRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HallServiceTest {
    @Mock
    private HallRepository hallRepository;

    @InjectMocks
    private HallService service;

    @Test
    void createsNewHall() {
        CreateHallDto dto = new CreateHallDto("Hall A");
        when(hallRepository.existsByHallNameIgnoreCase("Hall A")).thenReturn(false);
        when(hallRepository.save(any(HallEntity.class))).thenAnswer(invocation -> {
            HallEntity saved = invocation.getArgument(0);
            saved.setHallId(1L);
            return saved;
        });

        HallDto result = service.createNewHall(dto);

        assertEquals(1L, result.id());
        assertEquals("Hall A", result.hallName());
    }

    @Test
    void throwsWhenHallAlreadyExists() {
        CreateHallDto dto = new CreateHallDto("Hall A");
        when(hallRepository.existsByHallNameIgnoreCase("Hall A")).thenReturn(true);

        assertThrows(HallAlreadyExistsException.class, () -> service.createNewHall(dto));

        verify(hallRepository, never()).save(any());
    }

    @Test
    void mapsEntityToDto() {
        HallEntity entity = HallEntity.builder()
                .hallId(5L)
                .hallName("VIP Hall")
                .build();

        HallDto result = service.toDto(entity);

        assertEquals(5L, result.id());
        assertEquals("VIP Hall", result.hallName());
    }
}