package ru.goodtrip.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.goodtrip.dto.MapPayload;
import ru.goodtrip.dto.TripConsultRequest;
import ru.goodtrip.dto.TripConsultResponse;
import ru.goodtrip.dto.TripDetailsResponse;
import ru.goodtrip.dto.TripSummaryResponse;
import ru.goodtrip.service.TripService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Trips", description = "Trip consultation and saved itineraries")
@SecurityRequirement(name = "bearerAuth")
public class TripController {

    private final TripService tripService;

    @PostMapping("/trips/consult")
    @Operation(summary = "Create a trip consultation", description = "Generates a route, hotel advice and document checklist, then stores the result.")
    public TripConsultResponse consult(JwtAuthenticationToken authentication, @Valid @RequestBody TripConsultRequest request) {
        return tripService.consult(authentication.getName(), request);
    }

    @GetMapping("/me/trips")
    @Operation(summary = "List saved trips for the current user")
    public List<TripSummaryResponse> getTrips(JwtAuthenticationToken authentication) {
        return tripService.getTripsByOwner(authentication.getName());
    }

    @GetMapping("/me/trips/{tripId}")
    @Operation(summary = "Get full trip details")
    public TripDetailsResponse getTrip(JwtAuthenticationToken authentication, @PathVariable UUID tripId) {
        return tripService.getTrip(authentication.getName(), tripId);
    }

    @GetMapping("/me/trips/{tripId}/map")
    @Operation(summary = "Get map payload only")
    public MapPayload getTripMap(JwtAuthenticationToken authentication, @PathVariable UUID tripId) {
        return tripService.getTripMap(authentication.getName(), tripId);
    }
}
