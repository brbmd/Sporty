package com.sporty.bet_settlement.validation;

import com.sporty.bet_settlement.exception.EventMarketNotFoundException;
import com.sporty.bet_settlement.exception.EventMarketStatusNotAllowedException;
import com.sporty.bet_settlement.model.entity.EventMarket;
import com.sporty.bet_settlement.model.enums.EventMarketStatus;
import com.sporty.bet_settlement.repository.EventMarketRepository;
import com.sporty.bet_settlement.util.PathVariables;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Resolves {@link ExistingEventMarket}-annotated {@link EventMarket} controller parameters.
 *
 * <p>Reads the market id from the configured path variable, loads the {@link EventMarket},
 * verifies it belongs to the event identified by the event path variable and validates its status
 * against the annotation's allowed statuses before handing the entity to the controller method.
 */
@RequiredArgsConstructor
public class ExistingEventMarketArgumentResolver implements HandlerMethodArgumentResolver {

    private final EventMarketRepository eventMarketRepository;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(ExistingEventMarket.class)
                && EventMarket.class.equals(parameter.getParameterType());
    }

    @Override
    public EventMarket resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        ExistingEventMarket annotation = parameter.getParameterAnnotation(ExistingEventMarket.class);
        Long eventMarketId = PathVariables.requiredLongVariable(webRequest, annotation.pathVariable());
        Long eventId = PathVariables.requiredLongVariable(webRequest, annotation.eventPathVariable());

        EventMarket eventMarket = eventMarketRepository.findById(eventMarketId)
                .orElseThrow(() -> new EventMarketNotFoundException(eventMarketId));

        if (!eventId.equals(eventMarket.getEvent().getId())) {
            throw new EventMarketNotFoundException(eventMarketId, eventId);
        }

        EventMarketStatus[] allowed = annotation.allowedStatuses();
        if (allowed.length > 0 && !Arrays.asList(allowed).contains(eventMarket.getStatus())) {
            throw new EventMarketStatusNotAllowedException(eventMarketId, eventMarket.getStatus(), allowed);
        }
        return eventMarket;
    }
}
