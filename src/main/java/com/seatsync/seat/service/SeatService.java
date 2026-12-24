
package com.seatsync.seat.service;

import com.seatsync.bus.entity.Bus;
import com.seatsync.bus.repository.BusRepository;
import com.seatsync.seat.dto.SeatRequest;
import com.seatsync.seat.dto.SeatResponse;
import com.seatsync.seat.entity.Seat;
import com.seatsync.seat.entity.SeatStatus;
import com.seatsync.seat.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SeatService {

    private final SeatRepository seatRepository;
    private final BusRepository busRepository;

    public SeatService(SeatRepository seatRepository, BusRepository busRepository) {
        this.seatRepository = seatRepository;
        this.busRepository = busRepository;
    }

    @Transactional
    public SeatResponse createSeat(SeatRequest request) {
        Bus bus = busRepository.findById(request.busId())
                .orElseThrow(() -> new IllegalArgumentException("Bus not found"));

        if (seatRepository.existsByBusIdAndSeatNumber(
                request.busId(), request.seatNumber())) {
            throw new IllegalArgumentException("Seat number already exists for this bus");
        }

        if (seatRepository.countByBusId(request.busId()) >= bus.getTotalSeats()) {
            throw new IllegalArgumentException("Bus seat capacity reached");
        }

        Seat seat = new Seat();
        seat.setBus(bus);
        seat.setSeatNumber(request.seatNumber());
        seat.setSeatType(request.seatType());
        seat.setStatus(SeatStatus.AVAILABLE);

        return mapToResponse(seatRepository.save(seat));
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByBus(Long busId) {
        if (!busRepository.existsById(busId)) {
            throw new IllegalArgumentException("Bus not found");
        }

        return seatRepository.findByBusId(busId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> getAvailableSeats(Long busId) {
        if (!busRepository.existsById(busId)) {
            throw new IllegalArgumentException("Bus not found");
        }

        return seatRepository.findByBusIdAndStatus(busId, SeatStatus.AVAILABLE)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SeatResponse getSeatById(Long id) {
        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Seat not found"));

        return mapToResponse(seat);
    }

    @Transactional
    public SeatResponse updateSeat(Long id, SeatRequest request) {
        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Seat not found"));

        Bus bus = busRepository.findById(request.busId())
                .orElseThrow(() -> new IllegalArgumentException("Bus not found"));

        if (seatRepository.existsByBusIdAndSeatNumberAndIdNot(
                request.busId(), request.seatNumber(), id)) {
            throw new IllegalArgumentException("Seat number already exists for this bus");
        }

        if (!seat.getBus().getId().equals(request.busId())
                && seatRepository.countByBusId(request.busId()) >= bus.getTotalSeats()) {
            throw new IllegalArgumentException("Bus seat capacity reached");
        }

        seat.setBus(bus);
        seat.setSeatNumber(request.seatNumber());
        seat.setSeatType(request.seatType());

        return mapToResponse(seatRepository.save(seat));
    }

    @Transactional
    public void deleteSeat(Long id) {
        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Seat not found"));

        seatRepository.delete(seat);
    }

    private SeatResponse mapToResponse(Seat seat) {
        return new SeatResponse(
                seat.getId(),
                seat.getBus().getId(),
                seat.getSeatNumber(),
                seat.getSeatType(),
                seat.getStatus()
        );
    }
}

