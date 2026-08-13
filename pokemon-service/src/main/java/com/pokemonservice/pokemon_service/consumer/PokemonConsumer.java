package com.pokemonservice.pokemon_service.consumer;

import com.pokemonservice.pokemon_service.dto.message.ProductViewMessage;
import com.pokemonservice.pokemon_service.service.SseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PokemonConsumer {
    private final RedisTemplate<String, String> redisStringTemplate;
    private final SseService sseService;

    @KafkaListener(
            id = "POKEMON_VIEW",
            topics = "POKEMON_VIEW",
            containerFactory = "productViewMessageConcurrentKafkaListenerContainerFactory"
    )
    public void processProductView(ProductViewMessage message){
        String trendingKey = "pokemon:trending:global";

        redisStringTemplate.opsForZSet().incrementScore(trendingKey, message.getPokemonName(), 1);
        sseService.sendEvent("pokemon-event", "pokemon-trending", message);
    }

}
