package com.pokemonservice.pokemon_service.service.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SchedulerTest {
    @Scheduled(cron = "${scheduler.test.cron}")
    public void testscheduler(){
        System.out.println("testScheduler");
    }
}
