package ru.goodtrip.service;

import java.util.List;
import java.util.UUID;
import ru.goodtrip.dto.MapPayload;
import ru.goodtrip.dto.TripConsultRequest;
import ru.goodtrip.dto.TripConsultResponse;
import ru.goodtrip.dto.TripDetailsResponse;
import ru.goodtrip.dto.TripSummaryResponse;

public interface TripService {

    TripConsultResponse consult(String ownerId, TripConsultRequest request);

    List<TripSummaryResponse> getTripsByOwner(String ownerId);

    TripDetailsResponse getTrip(String ownerId, UUID tripId);

    MapPayload getTripMap(String ownerId, UUID tripId);
}
