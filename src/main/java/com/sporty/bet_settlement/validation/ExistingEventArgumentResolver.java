package com.sporty.bet_settlement.validation;

import com.sporty.bet_settlement.exception.EventNotFoundException;
import com.sporty.bet_settlement.exception.EventStatusNotAllowedException;
import com.sporty.bet_settlement.model.entity.Event;
import com.sporty.bet_settlement.model.enums.EventStatus;
import com.sporty.bet_settlement.repository.EventRepository;
import com.sporty.bet_settlement.util.PathVariables;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Resolves {@link ExistingEvent}-annotated {@link Event} controller parameters.
 *
 * <p>Reads the event id from the configured path variable, loads the {@link Event} and validates
 * its status against the annotation's allowed statuses before handing the entity to the
 * controller method.
 */
@RequiredArgsConstructor
public class ExistingEventArgumentResolver implements HandlerMethodArgumentResolver {

    private final EventRepository eventRepository;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(ExistingEvent.class)
                && Event.class.equals(parameter.getParameterType());
    }

    @Override
    public Event resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        ExistingEvent annotation = parameter.getParameterAnnotation(ExistingEvent.class);
        Long eventId = PathVariables.requiredLongVariable(webRequest, annotation.pathVariable());

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        EventStatus[] allowed = annotation.allowedStatuses();
        if (allowed.length > 0 && !Arrays.asList(allowed).contains(event.getStatus())) {
            throw new EventStatusNotAllowedException(eventId, event.getStatus(), allowed);
        }
        return event;
    }
}
