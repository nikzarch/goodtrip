package ru.goodtrip.service.ai;

import ru.goodtrip.dto.TripConsultRequest;
import ru.goodtrip.service.TripPlanner;

public interface TripAiService {

    TripPlanner.PlannableTrip plan(TripConsultRequest request);
}
