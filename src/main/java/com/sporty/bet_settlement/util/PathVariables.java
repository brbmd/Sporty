package com.sporty.bet_settlement.util;

import java.util.Map;

import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerMapping;

/** Shared access to URI template variables for custom argument resolvers. */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public final class PathVariables {

    /**
     * Extracts a numeric path variable from the request.
     *
     * @param webRequest   the current request
     * @param pathVariable name of the path variable to extract
     * @return the value of the path variable as a {@link Long}
     * @throws IllegalStateException   if the request mapping has no such path variable
     * @throws ResponseStatusException with {@code 400 Bad Request} if the value is not numeric
     */
    public static Long requiredLongVariable(NativeWebRequest webRequest, String pathVariable) {
        @SuppressWarnings("unchecked")
        Map<String, String> uriVariables = (Map<String, String>) webRequest.getAttribute(
                HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
        String rawValue = uriVariables == null ? null : uriVariables.get(pathVariable);
        if (rawValue == null) {
            throw new IllegalStateException(
                    "Path variable '%s' is not present on the request mapping".formatted(pathVariable));
        }
        try {
            return Long.valueOf(rawValue);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Path variable '%s' must be a numeric id".formatted(pathVariable), e);
        }
    }
}
