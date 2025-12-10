package com.example.flightbooking.service;

import com.example.flightbooking.Flight;
import com.example.flightbooking.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;

@Service
@org.springframework.context.annotation.Profile("dev")
public class FlightServiceImpl implements FlightService {

    @Autowired
    private FlightRepository flightRepository;

    @Override
    public List<Flight> searchFlights(String origin, String destination) {
        return flightRepository.findByOriginIgnoreCaseAndDestinationIgnoreCase(origin, destination);
    }

    @Override
    @PostConstruct
    public void seedData() {
        if(flightRepository.count() == 0) {
            Flight f1 = new Flight();
            f1.setOrigin("Delhi");
            f1.setDestination("Mumbai");
            f1.setPrice(4500.0);
            f1.setDepartureTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
            f1.setArrivalTime(LocalDateTime.now().plusDays(1).withHour(12).withMinute(15));
            flightRepository.save(f1);
            
            Flight f2 = new Flight();
            f2.setOrigin("Mumbai");
            f2.setDestination("Bangalore");
            f2.setPrice(3800.0);
            f2.setDepartureTime(LocalDateTime.now().plusDays(1).withHour(14).withMinute(30));
            f2.setArrivalTime(LocalDateTime.now().plusDays(1).withHour(16).withMinute(15));
            flightRepository.save(f2);
            
            Flight f3 = new Flight();
            f3.setOrigin("Bangalore");
            f3.setDestination("Goa");
            f3.setPrice(2500.0);
            f3.setDepartureTime(LocalDateTime.now().plusDays(2).withHour(9).withMinute(0));
            f3.setArrivalTime(LocalDateTime.now().plusDays(2).withHour(10).withMinute(15));
            flightRepository.save(f3);
        }
    }
}
