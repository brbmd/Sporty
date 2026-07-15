package com.sporty.bet_settlement.controller;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sporty.bet_settlement.messaging.EventOutcomeProducer;
import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import com.sporty.bet_settlement.model.entity.Event;
import com.sporty.bet_settlement.model.enums.EventStatus;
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
    private EventOutcomeProducer eventOutcomeProducer;

    @Test
    @DisplayName("should return 202 and publish the outcome when the event is valid")
    void should_ReturnAcceptedAndPublish_When_OutcomeIsValid() throws Exception {
        given(eventRepository.findById(3L)).willReturn(Optional.of(event(3L, EventStatus.FINISHED)));

        mockMvc.perform(patch("/v1/events/3/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OUTCOME))
                .andExpect(status().isAccepted());

        verify(eventOutcomeProducer).publish(new EventOutcomeMessage(3L, "Test event", 5L));
    }

    @Test
    @DisplayName("should return 400 when eventWinnerId is missing")
    void should_ReturnBadRequest_When_EventWinnerIdIsMissing() throws Exception {
        given(eventRepository.findById(3L)).willReturn(Optional.of(event(3L, EventStatus.FINISHED)));

        mockMvc.perform(patch("/v1/events/3/outcomes")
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

        mockMvc.perform(patch("/v1/events/99/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OUTCOME))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should return 409 when event status does not allow outcomes")
    void should_ReturnConflict_When_EventStatusIsNotAllowed() throws Exception {
        given(eventRepository.findById(2L)).willReturn(Optional.of(event(2L, EventStatus.SCHEDULED)));

        mockMvc.perform(patch("/v1/events/2/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OUTCOME))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("should return 409 when event is already settled")
    void should_ReturnConflict_When_EventIsAlreadySettled() throws Exception {
        given(eventRepository.findById(3L)).willReturn(Optional.of(event(3L, EventStatus.SETTLED)));

        mockMvc.perform(patch("/v1/events/3/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OUTCOME))
                .andExpect(status().isConflict());
    }

    private Event event(Long id, EventStatus status) {
        return Event.builder().id(id).name("Test event").status(status).build();
    }
}
