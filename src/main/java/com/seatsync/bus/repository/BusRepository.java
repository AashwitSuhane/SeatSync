
package com.seatsync.bus.repository;

import com.seatsync.bus.entity.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BusRepository extends JpaRepository<Bus, Long> {

    Optional<Bus> findByBusNumber(String busNumber);

    boolean existsByBusNumber(String busNumber);

    boolean existsByBusNumberAndIdNot(String busNumber, Long id);

    @Query("""
        SELECT b FROM Bus b
        WHERE (:source = '' OR LOWER(b.source) = LOWER(:source))
        AND (:destination = '' OR LOWER(b.destination) = LOWER(:destination))
        AND (:busType = '' OR LOWER(b.busType) = LOWER(:busType))
        AND (:minFare IS NULL OR b.fare >= :minFare)
        AND (:maxFare IS NULL OR b.fare <= :maxFare)
        """)
    List<Bus> searchBuses(
            @Param("source") String source,
            @Param("destination") String destination,
            @Param("busType") String busType,
            @Param("minFare") BigDecimal minFare,
            @Param("maxFare") BigDecimal maxFare
    );
}
