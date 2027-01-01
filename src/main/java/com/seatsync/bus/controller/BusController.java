package com.seatsync.bus.controller;

import com.seatsync.bus.dto.BusRequest;
import com.seatsync.bus.dto.BusResponse;
import com.seatsync.bus.service.BusService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RestController
@RequestMapping("/api/buses")
public class BusController {

    private final BusService busService;

    public BusController(BusService busService) {
        this.busService = busService;
    }

    @PostMapping
    public ResponseEntity<BusResponse> addBus(
            @Valid @RequestBody BusRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(busService.addBus(request));
    }

    @GetMapping
    public ResponseEntity<List<BusResponse>> getAllBuses() {

        return ResponseEntity.ok(busService.getAllBuses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BusResponse> getBusById(
            @PathVariable Long id) {

        return ResponseEntity.ok(busService.getBusById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBus(
            @PathVariable Long id) {

        busService.deleteBus(id);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<BusResponse> updateBus(
            @PathVariable Long id,
            @Valid @RequestBody BusRequest request) {

        return ResponseEntity.ok(busService.updateBus(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<BusResponse>> searchBuses(
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) String busType,
            @RequestParam(required = false) BigDecimal minFare,
            @RequestParam(required = false) BigDecimal maxFare
    ) {
        return ResponseEntity.ok(
                busService.searchBuses(
                        source,
                        destination,
                        busType,
                        minFare,
                        maxFare
                )
        );
    }
}