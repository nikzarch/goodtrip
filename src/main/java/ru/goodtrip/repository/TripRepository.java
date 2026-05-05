package ru.goodtrip.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.goodtrip.entity.TripEntity;

public interface TripRepository extends JpaRepository<TripEntity, UUID> {

    List<TripEntity> findAllByOwner_IdOrderByCreatedAtDesc(UUID ownerId);

    Optional<TripEntity> findByIdAndOwner_Id(UUID tripId, UUID ownerId);
}
