package com.seatsync.bus.service;

import com.seatsync.bus.dto.BusRequest;
import com.seatsync.bus.dto.BusResponse;
import com.seatsync.bus.entity.Bus;
import com.seatsync.bus.repository.BusRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

import java.util.List;

@Service
public class BusService {

    private final BusRepository busRepository;

    public BusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    public BusResponse addBus(BusRequest request) {

        if (busRepository.existsByBusNumber(request.busNumber())) {
            throw new IllegalArgumentException("Bus number already exists");
        }

        Bus bus = new Bus();

        bus.setBusNumber(request.busNumber());
        bus.setOperatorName(request.operatorName());
        bus.setBusType(request.busType());
        bus.setSource(request.source());
        bus.setDestination(request.destination());
        bus.setTotalSeats(request.totalSeats());
        bus.setFare(request.fare());

        return convertToResponse(busRepository.save(bus));
    }

    public List<BusResponse> getAllBuses() {

        return busRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public BusResponse getBusById(Long id) {

        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Bus not found"));

        return convertToResponse(bus);
    }

    public void deleteBus(Long id) {

        if (!busRepository.existsById(id)) {
            throw new IllegalArgumentException("Bus not found");
        }

        busRepository.deleteById(id);
    }

    private BusResponse convertToResponse(Bus bus) {

        return new BusResponse(
                bus.getId(),
                bus.getBusNumber(),
                bus.getOperatorName(),
                bus.getBusType(),
                bus.getSource(),
                bus.getDestination(),
                bus.getTotalSeats(),
                bus.getFare()
        );
    }

    public BusResponse updateBus(Long id, BusRequest request) {

        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Bus not found"));

        if (busRepository.existsByBusNumberAndIdNot(
                request.busNumber(), id)) {
            throw new IllegalArgumentException("Bus number already exists");
        }

        bus.setBusNumber(request.busNumber());
        bus.setOperatorName(request.operatorName());
        bus.setBusType(request.busType());
        bus.setSource(request.source());
        bus.setDestination(request.destination());
        bus.setTotalSeats(request.totalSeats());
        bus.setFare(request.fare());

        return convertToResponse(busRepository.save(bus));
    }


    public List<BusResponse> searchBuses(
            String source,
            String destination,
            String busType,
            BigDecimal minFare,
            BigDecimal maxFare
    ) {
        return busRepository.searchBuses(
                        source == null ? "" : source.trim(),
                        destination == null ? "" : destination.trim(),
                        busType == null ? "" : busType.trim(),
                        minFare,
                        maxFare
                ).stream()
                .map(this::convertToResponse)
                .toList();
    }
}