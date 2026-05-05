package ru.goodtrip.service.impl;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.goodtrip.dto.MapPayload;
import ru.goodtrip.dto.TripConsultRequest;
import ru.goodtrip.dto.TripConsultResponse;
import ru.goodtrip.dto.TripDetailsResponse;
import ru.goodtrip.dto.TripSummaryResponse;
import ru.goodtrip.entity.TripEntity;
import ru.goodtrip.entity.TripStatus;
import ru.goodtrip.entity.UserEntity;
import ru.goodtrip.repository.TripRepository;
import ru.goodtrip.repository.UserRepository;
import ru.goodtrip.service.TripPlanner;
import ru.goodtrip.service.TripService;
import ru.goodtrip.service.ai.TripAiService;

@Service
@RequiredArgsConstructor
@Transactional
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final TripAiService tripAiService;

    @Override
    public TripConsultResponse consult(String ownerId, TripConsultRequest request) {
        var owner = findOwner(ownerId);
        var planned = tripAiService.plan(request);
        var status = planned.needsClarification() ? TripStatus.DRAFT : TripStatus.READY;

        var response = new TripConsultResponse(
                UUID.randomUUID(),
                owner.getId().toString(),
                status,
                planned.needsClarification(),
                planned.clarifyingQuestions(),
                planned.plan(),
                planned.map(),
                planned.modelUsed(),
                Instant.now());

        var entity = new TripEntity();
        entity.setId(response.tripId());
        entity.setOwner(owner);
        entity.setStatus(status);
        entity.setRequestSnapshot(request);
        entity.setResponseSnapshot(response);
        tripRepository.save(entity);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TripSummaryResponse> getTripsByOwner(String ownerId) {
        var owner = findOwner(ownerId);
        return tripRepository.findAllByOwner_IdOrderByCreatedAtDesc(owner.getId()).stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TripDetailsResponse getTrip(String ownerId, UUID tripId) {
        var trip = findTrip(ownerId, tripId);
        return toDetails(trip);
    }

    @Override
    @Transactional(readOnly = true)
    public MapPayload getTripMap(String ownerId, UUID tripId) {
        return findTrip(ownerId, tripId).getResponseSnapshot().map();
    }

    private UserEntity findOwner(String ownerId) {
        UUID userId = parseUuid(ownerId, "Invalid user id");
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + ownerId));
    }

    private TripEntity findTrip(String ownerId, UUID tripId) {
        UUID userId = parseUuid(ownerId, "Invalid user id");
        return tripRepository.findByIdAndOwner_Id(tripId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
    }

    private UUID parseUuid(String value, String errorMessage) {
        try {
            return UUID.fromString(value);
        } catch (Exception ex) {
            throw new IllegalArgumentException(errorMessage + ": " + value);
        }
    }

    private TripSummaryResponse toSummary(TripEntity entity) {
        var response = entity.getResponseSnapshot();
        var title = response.plan() != null ? response.plan().title() : "Trip";
        var destination = response.plan() != null ? response.plan().destination() : "";
        return new TripSummaryResponse(
                entity.getId(),
                entity.getOwner().getId().toString(),
                title,
                destination,
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    private TripDetailsResponse toDetails(TripEntity entity) {
        var response = entity.getResponseSnapshot();
        return new TripDetailsResponse(
                entity.getId(),
                entity.getOwner().getId().toString(),
                entity.getStatus(),
                entity.getRequestSnapshot(),
                response.plan(),
                response.map(),
                response.aiModel(),
                response.needsClarification(),
                response.clarifyingQuestions(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
