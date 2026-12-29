package com.seatreservation.repository;

import com.seatreservation.entity.HallEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HallRepository extends JpaRepository<HallEntity,Long> {

    boolean existsByHallNameIgnoreCase(String hallName);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from HallEntity h where h.hallId = :id")
    Optional<HallEntity> findByIdForUpdate(@Param("id") Long id);
}
