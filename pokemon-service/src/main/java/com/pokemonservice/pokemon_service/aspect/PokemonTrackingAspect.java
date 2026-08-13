package com.pokemonservice.pokemon_service.aspect;

import com.pokemonservice.pokemon_service.dto.message.ProductViewMessage;
import com.pokemonservice.pokemon_service.dto.response.ResPokemonDto;
import com.pokemonservice.pokemon_service.producer.KafkaProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class PokemonTrackingAspect {
    private final KafkaProducer<ProductViewMessage> kafkaProducer;

    @AfterReturning(
            pointcut = "execution(* com.pokemonservice.pokemon_service.service.impl.PokemonServiceImpl.getDetailPokemon(..))",
            returning = "result"
    )
    public void trackPokemon(JoinPoint joinpoint, Object result){
        if(result instanceof ResPokemonDto pokemonDto){
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            ProductViewMessage message = new ProductViewMessage(
                    pokemonDto.getName(),
                    LocalDateTime.now().format(formatter)
            );
            kafkaProducer.senMessage("POKEMON_VIEW", message);
        }
    }
}
