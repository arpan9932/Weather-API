package com.example.weatherapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Service
public class WeatherService {

    private final WebClient webClient;
    private final RedisTemplate<String, String> redisTemplate;

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.url}")
    private String baseUrl;

    public WeatherService(RedisTemplate<String, String> redisTemplate) {
        this.webClient = WebClient.builder().build();
        this.redisTemplate = redisTemplate;
    }

    public String getWeather(String city) {
        // 1️⃣ Try Redis cache
        String cachedWeather = redisTemplate.opsForValue().get(city);
        if (cachedWeather != null) {
            System.out.println("✅ Cache hit for: " + city);
            return cachedWeather;
        }

        System.out.println("🌐 Fetching from WeatherAPI.com for: " + city);

        // 2️⃣ Build full URL for WeatherAPI
        String url = baseUrl + "?key=" + apiKey + "&q=" + city + "&aqi=no";

        // 3️⃣ Make external API call
        String response = webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 4️⃣ Cache response for 12 hours
        redisTemplate.opsForValue().set(city, response, Duration.ofHours(12));

        return response;
    }
}
