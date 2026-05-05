package ru.goodtrip.service;

import java.util.List;
import ru.goodtrip.dto.MapPayload;
import ru.goodtrip.dto.TripConsultRequest;
import ru.goodtrip.dto.TripPlan;

public interface TripPlanner {

    PlannableTrip plan(TripConsultRequest request);

    record PlannableTrip(
            boolean needsClarification,
            List<String> clarifyingQuestions,
            TripPlan plan,
            MapPayload map,
            String modelUsed) {
    }
}
