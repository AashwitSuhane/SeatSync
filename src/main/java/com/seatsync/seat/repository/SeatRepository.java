package com.seatsync.seat.repository;

import com.seatsync.seat.entity.Seat;
import com.seatsync.seat.entity.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByBusId(Long busId);

    List<Seat> findByBusIdAndStatus(Long busId, SeatStatus status);

    boolean existsByBusIdAndSeatNumber(Long busId, String seatNumber);

    boolean existsByBusIdAndSeatNumberAndIdNot(Long busId, String seatNumber, Long id);

    long countByBusId(Long busId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id = :seatId")
    Optional<Seat> findByIdForUpdate(@Param("seatId") Long seatId);

}