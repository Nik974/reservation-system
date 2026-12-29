package com.seatreservation.repository;

import com.seatreservation.entity.ReservationEntity;
import com.seatreservation.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity,Long> {

    List<ReservationEntity> findAllByHall_HallNameIgnoreCase(String hallName);

    @Query("""
        select count(r) > 0
        from ReservationEntity r
        where r.hall.hallId = :hallId
          and r.status = :status
          and r.beginDateTime < :newEnd
          and r.endDateTime > :newBegin
        """)
    boolean existsTimeConflict(@Param("hallId") Long hallId, @Param("status") Status status,
                              @Param("newBegin") LocalDateTime newBegin,
                              @Param("newEnd") LocalDateTime newEnd);
}