package com.pokemonservice.pokemon_service.config;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.pokemonservice.pokemon_service.dto.response.ResPokemonDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import redis.clients.jedis.JedisPoolConfig;

import java.time.Duration;

@Slf4j
@Configuration
@EnableCaching
public class RedisConfig {
    @Value("${spring.cache.host}")
    private String redisHost;
    @Value("${spring.cache.port}")
    private int redisPort;
    @Bean
    public JedisConnectionFactory connectionFactory(){
        RedisStandaloneConfiguration conf = new RedisStandaloneConfiguration(
                redisHost,redisPort
        );
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        //mengatur jumlah maksimal yang dibiarkan redis
        poolConfig.setMaxTotal(100);
        //mengatur jumlah maksimal yang
        poolConfig.setMaxIdle(80);
        poolConfig.setMaxIdle(20);
        poolConfig.setTestOnBorrow(true);
        poolConfig.setTestWhileIdle(false);

        JedisClientConfiguration jedisClientConfiguration =
                JedisClientConfiguration.builder()
                        // batas waktu untuk bikin koneksi baru
                        .connectTimeout(Duration.ofMillis(15000))
                        .readTimeout(Duration.ofMillis(15000))
                        .usePooling()
                        .poolConfig(poolConfig)
                        .build();
        return new JedisConnectionFactory(conf, jedisClientConfiguration);
    }

    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer(
            ObjectMapper objectMapper
    ){
        return builder -> {
            builder.cacheDefaults(
                    RedisCacheConfiguration.defaultCacheConfig()
                            .entryTtl(Duration.ofMinutes(2))
                            .computePrefixWith(
                                    cacheName -> "batch18:" + cacheName +":"
                            )
                            .disableCachingNullValues()
            );
            // Konfigurasi khusus cache "pokemon"
            builder.withCacheConfiguration("pokemon",
                    RedisCacheConfiguration.defaultCacheConfig()
                            .entryTtl(Duration.ofMinutes(2))
                            .computePrefixWith(
                                    cacheName ->
                                            "batch18-khusus:" + cacheName + ":"
                            )
                            .serializeValuesWith(
                                    RedisSerializationContext.SerializationPair
                                            .fromSerializer(
                                                    new Jackson2JsonRedisSerializer<>(
                                                            objectMapper,
                                                            ResPokemonDto.class
                                                    )
                                            )
                            )
            );

        };
    }
    @Bean
    public RedisTemplate<String, Object> redisTemplate(JedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new PrefixStringRedisSerializer("batch18:"));
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer()); // Value jadi JSON
        return template;
    }

    @Bean
    public RedisTemplate<String, String> redisStringTemplate(JedisConnectionFactory connectionFactory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new PrefixStringRedisSerializer("batch18:"));
        template.setValueSerializer(new StringRedisSerializer()); // Value jadi JSON
        return template;
    }
}
