package com.example.flightbooking.service;

import com.example.flightbooking.Flight;
import java.util.List;

public interface FlightService {
    List<Flight> searchFlights(String origin, String destination);
    void seedData();
}
