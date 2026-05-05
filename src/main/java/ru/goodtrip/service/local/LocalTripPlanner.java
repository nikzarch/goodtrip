package ru.goodtrip.service.local;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.goodtrip.dto.DocumentItem;
import ru.goodtrip.dto.HotelRecommendation;
import ru.goodtrip.dto.ItineraryDay;
import ru.goodtrip.dto.MapPayload;
import ru.goodtrip.dto.MapPoint;
import ru.goodtrip.dto.MapRouteSegment;
import ru.goodtrip.dto.MapViewport;
import ru.goodtrip.dto.MapWaypoint;
import ru.goodtrip.dto.TripConsultRequest;
import ru.goodtrip.dto.TripPlan;
import ru.goodtrip.service.TripPlanner;

@Service
@RequiredArgsConstructor
public class LocalTripPlanner implements TripPlanner {

    @Override
    public TripPlanner.PlannableTrip plan(TripConsultRequest request) {
        if (request.destination() == null || request.destination().isBlank()) {
            return new TripPlanner.PlannableTrip(
                    true,
                    List.of(
                            "Какую страну или город нужно спланировать?",
                            "На какие даты ориентироваться?",
                            "Есть ли ограничение по бюджету или визе?"),
                    null,
                    null,
                    "local-fallback");
        }

        var destination = request.destination().trim();
        var language = request.language() == null ? "ru" : request.language().toLowerCase(Locale.ROOT);
        var title = "Маршрут по " + destination;
        var summary = "Базовый план поездки в " + destination + " с акцентом на удобный маршрут, отель и документы.";
        var routeSummary = "Сначала заселение, затем компактные дневные блоки без лишних переездов.";

        var itinerary = List.of(
                new ItineraryDay(1, "Приезд и заселение", "Аэропорт/вокзал → отель", "Прогулка по центру", "Ужин рядом с отелем", "Не перегружай первый день", List.of(destination + " center", "hotel")),
                new ItineraryDay(2, "Главные достопримечательности", "Классический маршрут", "Музеи / район 2", "Вечерняя прогулка", "Лучше объединять точки по районам", List.of("sights", "museum", "night walk")),
                new ItineraryDay(3, "Свободный день / резерв", "Выбор по погоде", "Шопинг или природа", "Сбор вещей", "Оставь буфер под переносы", List.of("reserve", "shopping", "park")));

        var hotels = List.of(
                new HotelRecommendation("центр", "экономит время на перемещениях", "mid", "смотри район с хорошим метро", "подходит для первой поездки"),
                new HotelRecommendation("рядом с основными узлами транспорта", "удобно для ежедневных выездов", "mid", "проверяй отмену брони", "лучший баланс цены и логистики"));

        var documents = List.of(
                new DocumentItem("Паспорт", true, "Проверь срок действия и наличие свободных страниц."),
                new DocumentItem("Медицинская страховка", true, "Желательно покрытие на весь маршрут."),
                new DocumentItem("Бронь отеля", true, "Сохрани подтверждение в PDF и офлайн."),
                new DocumentItem("Обратные билеты", false, "Полезно иметь распечатку и электронную версию."));

        var waypoints = List.of(
                new MapWaypoint("arrival", destination + " arrival", "arrival", null, null, 1, 1, "Точка прибытия", "plane"),
                new MapWaypoint("hotel", "Recommended hotel area", "hotel", null, null, 1, 2, "Лучший район для отеля", "bed"),
                new MapWaypoint("day2", "Main sights zone", "poi", null, null, 2, 3, "Группа достопримечательностей", "camera"));

        var segments = List.of(
                new MapRouteSegment("s1", "arrival", "hotel", "transfer", List.of(new MapPoint(0.0, 0.0)), "primary"),
                new MapRouteSegment("s2", "hotel", "day2", "day-trip", List.of(new MapPoint(0.0, 0.0)), "secondary"));

        var viewport = new MapViewport(null, null, 11.0, null, null, null, null);
        var styleHints = Map.of(
                "theme", "clean",
                "primaryColor", "#2563eb",
                "accentColor", "#f97316",
                "language", language);

        var plan = new TripPlan(title, destination, summary, routeSummary, itinerary, hotels, documents,
                List.of("Сравни 3 отеля по району, отмене и завтраку", "Скачай офлайн-карты", "Оставь 1 свободный вечер"));
        var map = new MapPayload(waypoints, segments, viewport, styleHints);
        return new TripPlanner.PlannableTrip(false, List.of(), plan, map, "local-fallback");
    }
}
