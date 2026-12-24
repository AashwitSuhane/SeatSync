package com.seatsync.seat.controller;

import com.seatsync.seat.dto.SeatRequest;
import com.seatsync.seat.dto.SeatResponse;
import com.seatsync.seat.service.SeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SeatResponse createSeat(@RequestBody SeatRequest request) {
        return seatService.createSeat(request);
    }

    @GetMapping("/bus/{busId}")
    public List<SeatResponse> getSeatsByBus(@PathVariable Long busId) {
        return seatService.getSeatsByBus(busId);
    }

    @GetMapping("/bus/{busId}/available")
    public List<SeatResponse> getAvailableSeats(@PathVariable Long busId) {
        return seatService.getAvailableSeats(busId);
    }

    @GetMapping("/{id}")
    public SeatResponse getSeatById(@PathVariable Long id) {
        return seatService.getSeatById(id);
    }

    @PutMapping("/{id}")
    public SeatResponse updateSeat(
            @PathVariable Long id,
            @RequestBody SeatRequest request) {
        return seatService.updateSeat(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSeat(@PathVariable Long id) {
        seatService.deleteSeat(id);
    }
}
