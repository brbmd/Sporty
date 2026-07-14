package com.sporty.bet_settlement.config;

import com.sporty.bet_settlement.repository.EventMarketRepository;
import com.sporty.bet_settlement.repository.EventRepository;
import com.sporty.bet_settlement.validation.ExistingEventArgumentResolver;
import com.sporty.bet_settlement.validation.ExistingEventMarketArgumentResolver;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registers custom Spring MVC argument resolvers. */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final EventRepository eventRepository;
    private final EventMarketRepository eventMarketRepository;

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new ExistingEventArgumentResolver(eventRepository));
        resolvers.add(new ExistingEventMarketArgumentResolver(eventMarketRepository));
    }
}
