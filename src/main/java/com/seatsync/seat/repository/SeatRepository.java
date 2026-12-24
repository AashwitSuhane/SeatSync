package com.seatsync.seat.repository;

import com.seatsync.seat.entity.Seat;
import com.seatsync.seat.entity.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByBusId(Long busId);

    List<Seat> findByBusIdAndStatus(Long busId, SeatStatus status);

    boolean existsByBusIdAndSeatNumber(Long busId, String seatNumber);

    boolean existsByBusIdAndSeatNumberAndIdNot(Long busId, String seatNumber, Long id);

    long countByBusId(Long busId);
}