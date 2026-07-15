package com.sporty.bet_settlement.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sporty.bet_settlement.messaging.EventOutcomeProducer;
import com.sporty.bet_settlement.model.entity.Event;
import com.sporty.bet_settlement.model.entity.EventMarket;
import com.sporty.bet_settlement.model.enums.EventMarketStatus;
import com.sporty.bet_settlement.model.enums.EventStatus;
import com.sporty.bet_settlement.repository.EventMarketRepository;
import com.sporty.bet_settlement.repository.EventRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EventController.class)
@DisplayName("EventController")
class EventControllerTest {

    private static final String VALID_OUTCOME = """
            {
              "eventWinnerId": 5
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventRepository eventRepository;

    @MockitoBean
    private EventMarketRepository eventMarketRepository;

    @MockitoBean
    private EventOutcomeProducer eventOutcomeProducer;

    @Test
    @DisplayName("should return 202 when event and market are valid")
    void should_ReturnAccepted_When_OutcomeIsValid() throws Exception {
        Event event = event(3L, EventStatus.FINISHED);
        given(eventRepository.findById(3L)).willReturn(Optional.of(event));
        given(eventMarketRepository.findById(4L))
                .willReturn(Optional.of(market(4L, event, EventMarketStatus.CLOSED)));

        mockMvc.perform(patch("/v1/events/3/event-markets/4/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OUTCOME))
                .andExpect(status().isAccepted());

        verify(eventOutcomeProducer).publish(any());
    }

    @Test
    @DisplayName("should return 400 when eventWinnerId is missing")
    void should_ReturnBadRequest_When_EventWinnerIdIsMissing() throws Exception {
        Event event = event(3L, EventStatus.FINISHED);
        given(eventRepository.findById(3L)).willReturn(Optional.of(event));
        given(eventMarketRepository.findById(4L))
                .willReturn(Optional.of(market(4L, event, EventMarketStatus.CLOSED)));

        mockMvc.perform(patch("/v1/events/3/event-markets/4/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventWinnerId": null
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("should return 404 when event does not exist")
    void should_ReturnNotFound_When_EventDoesNotExist() throws Exception {
        given(eventRepository.findById(99L)).willReturn(Optional.empty());

        mockMvc.perform(patch("/v1/events/99/event-markets/4/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OUTCOME))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should return 409 when event status does not allow outcomes")
    void should_ReturnConflict_When_EventStatusIsNotAllowed() throws Exception {
        given(eventRepository.findById(2L)).willReturn(Optional.of(event(2L, EventStatus.SCHEDULED)));

        mockMvc.perform(patch("/v1/events/2/event-markets/3/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OUTCOME))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("should return 404 when market does not exist")
    void should_ReturnNotFound_When_MarketDoesNotExist() throws Exception {
        given(eventRepository.findById(3L)).willReturn(Optional.of(event(3L, EventStatus.FINISHED)));
        given(eventMarketRepository.findById(99L)).willReturn(Optional.empty());

        mockMvc.perform(patch("/v1/events/3/event-markets/99/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OUTCOME))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should return 404 when market belongs to another event")
    void should_ReturnNotFound_When_MarketBelongsToAnotherEvent() throws Exception {
        given(eventRepository.findById(3L)).willReturn(Optional.of(event(3L, EventStatus.FINISHED)));
        given(eventMarketRepository.findById(1L))
                .willReturn(Optional.of(market(1L, event(1L, EventStatus.LIVE), EventMarketStatus.OPEN)));

        mockMvc.perform(patch("/v1/events/3/event-markets/1/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OUTCOME))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should return 409 when market is already settled")
    void should_ReturnConflict_When_MarketStatusIsNotAllowed() throws Exception {
        Event event = event(3L, EventStatus.FINISHED);
        given(eventRepository.findById(3L)).willReturn(Optional.of(event));
        given(eventMarketRepository.findById(4L))
                .willReturn(Optional.of(market(4L, event, EventMarketStatus.SETTLED)));

        mockMvc.perform(patch("/v1/events/3/event-markets/4/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OUTCOME))
                .andExpect(status().isConflict());
    }

    private Event event(Long id, EventStatus status) {
        return Event.builder().id(id).name("Test event").status(status).build();
    }

    private EventMarket market(Long id, Event event, EventMarketStatus status) {
        return EventMarket.builder().id(id).event(event).name("Match Winner").status(status).build();
    }
}
