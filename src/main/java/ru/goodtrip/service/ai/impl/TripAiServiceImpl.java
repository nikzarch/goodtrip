package ru.goodtrip.service.ai.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import ru.goodtrip.config.AIProperties;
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
import ru.goodtrip.dto.ai.AIChatCompletionRequest;
import ru.goodtrip.dto.ai.AIChatMessage;
import ru.goodtrip.dto.ai.TravelPlanAiResponse;
import ru.goodtrip.llm.AIChatClient;
import ru.goodtrip.service.TripPlanner;
import ru.goodtrip.service.ai.TripAiService;
import ru.goodtrip.service.local.LocalTripPlanner;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripAiServiceImpl implements TripAiService {

    private final AIChatClient aiChatClient;
    private final AIProperties aiProperties;
    private final ObjectMapper objectMapper;
    private final LocalTripPlanner localTripPlanner;

    @Override
    public TripPlanner.PlannableTrip plan(TripConsultRequest request) {
        if (!StringUtils.hasText(aiProperties.apiKey())) {
            log.error("No api key found");
            return localTripPlanner.plan(request);
        }

        try {
            var apiRequest = new AIChatCompletionRequest(
                    aiProperties.model(),
                    List.of(
                            AIChatMessage.system(buildSystemPrompt()),
                            AIChatMessage.user(buildUserPrompt(request))),
                    aiProperties.temperature(),
                    aiProperties.maxTokens());

            var response = aiChatClient.complete(apiRequest);
            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                log.error("response is null");
                return localTripPlanner.plan(request);
            }

            var content = response.choices().get(0).message().content();
            var json = extractJson(content);
            var ai = objectMapper.readValue(json, TravelPlanAiResponse.class);

            if (ai == null || ai.needsClarification() || ai.title() == null || ai.destination() == null || ai.itinerary() == null
                    || ai.hotelRecommendations() == null || ai.documentChecklist() == null || ai.packingTips() == null || ai.map() == null
                    || ai.map().waypoints() == null || ai.map().segments() == null || ai.map().viewport() == null) {
                var questions = ai != null && ai.clarifyingQuestions() != null ? ai.clarifyingQuestions() : List.<String>of();
                return new TripPlanner.PlannableTrip(true, questions, null, null, aiProperties.model());
            }

            return new TripPlanner.PlannableTrip(false, List.of(), toPlan(ai), toMap(ai), aiProperties.model());
        } catch (Exception ex) {
            log.error("",ex);
            return localTripPlanner.plan(request);
        }
    }

    private String buildSystemPrompt() {
        return "You are GoodTrip, a travel consultation assistant. " +
                "Return only strict JSON with the following fields: " +
                "needsClarification:boolean, clarifyingQuestions:string[], title:string, destination:string, summary:string, routeSummary:string, " +
                "itinerary:[{day:int,title:string,morning:string,afternoon:string,evening:string,notes:string,places:string[]}], " +
                "hotelRecommendations:[{area:string,why:string,priceLevel:string,bookingTips:string,note:string}], " +
                "documentChecklist:[{name:string,required:boolean,description:string}], packingTips:string[], " +
                "map:{waypoints:[{id:string,label:string,kind:string,lat:number|null,lng:number|null,dayIndex:int|null,order:int|null,tooltip:string,icon:string}], " +
                "segments:[{id:string,fromWaypointId:string,toWaypointId:string,kind:string,coordinates:[{lat:number,lng:number}],colorHint:string}], " +
                "viewport:{centerLat:number|null,centerLng:number|null,zoom:number|null,northLat:number|null,southLat:number|null,eastLng:number|null,westLng:number|null}, " +
                "styleHints:object}. " +
                "If the request lacks enough information, set needsClarification=true and provide up to 3 concise questions. " +
                "Never invent precise coordinates if you are not confident; use null. " +
                "Answer in Russian unless the user's language clearly differs.";
    }

    private String buildUserPrompt(TripConsultRequest request) throws Exception {
        return objectMapper.writeValueAsString(request);
    }

    private String extractJson(String content) {
        if (content == null) {
            return "{}";
        }
        var trimmed = content.trim();
        var firstBrace = trimmed.indexOf('{');
        var lastBrace = trimmed.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            return trimmed.substring(firstBrace, lastBrace + 1);
        }
        return trimmed;
    }

    private TripPlan toPlan(TravelPlanAiResponse ai) {
        return new TripPlan(
                ai.title(),
                ai.destination(),
                ai.summary(),
                ai.routeSummary(),
                ai.itinerary().stream()
                        .map(day -> new ItineraryDay(day.day(), day.title(), day.morning(), day.afternoon(), day.evening(), day.notes(), day.places()))
                        .toList(),
                ai.hotelRecommendations().stream()
                        .map(h -> new HotelRecommendation(h.area(), h.why(), h.priceLevel(), h.bookingTips(), h.note()))
                        .toList(),
                ai.documentChecklist().stream()
                        .map(d -> new DocumentItem(d.name(), d.required(), d.description()))
                        .toList(),
                ai.packingTips());
    }

    private MapPayload toMap(TravelPlanAiResponse ai) {
        var map = ai.map();
        return new MapPayload(
                map.waypoints().stream()
                        .map(w -> new MapWaypoint(w.id(), w.label(), w.kind(), w.lat(), w.lng(), w.dayIndex(), w.order(), w.tooltip(), w.icon()))
                        .toList(),
                map.segments().stream()
                        .map(s -> new MapRouteSegment(
                                s.id(),
                                s.fromWaypointId(),
                                s.toWaypointId(),
                                s.kind(),
                                s.coordinates().stream().map(c -> new MapPoint(c.lat(), c.lng())).toList(),
                                s.colorHint()))
                        .toList(),
                new MapViewport(
                        map.viewport().centerLat(),
                        map.viewport().centerLng(),
                        map.viewport().zoom(),
                        map.viewport().northLat(),
                        map.viewport().southLat(),
                        map.viewport().eastLng(),
                        map.viewport().westLng()),
                map.styleHints());
    }
}
