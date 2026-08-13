package com.pokemonservice.pokemon_service.service.impl;

import com.pokemonservice.pokemon_service.dto.request.ReqCreatePokemonDto;
import com.pokemonservice.pokemon_service.dto.response.ResImageUrl;
import com.pokemonservice.pokemon_service.dto.response.ResPokemonDto;
import com.pokemonservice.pokemon_service.entity.PokemonEntity;
import com.pokemonservice.pokemon_service.exception.BadRequestException;
import com.pokemonservice.pokemon_service.exception.NotFoundException;
import com.pokemonservice.pokemon_service.repository.PokemonRepository;
import com.pokemonservice.pokemon_service.rest.PokemonClient;
import com.pokemonservice.pokemon_service.service.PokemonService;
import com.pokemonservice.pokemon_service.util.MinioUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.multipart.MultipartFile;

import java.security.Key;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PokemonServiceImpl implements PokemonService {
    private final PokemonClient pokemonClient;
    private final PokemonRepository pokemonRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final MinioUtil minioUtil;

    public PokemonServiceImpl(PokemonClient pokemonClient, PokemonRepository pokemonRepository, RedisTemplate<String, Object> redisTemplate, MinioUtil minioUtil) {
        this.pokemonClient = pokemonClient;
        this.pokemonRepository = pokemonRepository;
        this.redisTemplate = redisTemplate;
        this.minioUtil = minioUtil;
    }
    @Override
    public List<ResPokemonDto> getAllPokemon() {
        List<PokemonEntity> pokemonList = pokemonRepository.findAll();

        List<ResPokemonDto> pokemonDto = pokemonList.stream()
                .map(pokemon -> {
                    ResPokemonDto dto = new ResPokemonDto();
                    dto.setName(pokemon.getName());
                    dto.setRarity(pokemon.getRarity());
                    return dto;
                })
                .collect(Collectors.toList());
        return pokemonDto;
    }

    @Override
    public ResPokemonDto createPokemon(ReqCreatePokemonDto reqCreatePokemonDto) {
        PokemonEntity pokemon = new PokemonEntity();
        pokemon.setName(reqCreatePokemonDto.getName());
        pokemon.setRarity(reqCreatePokemonDto.getRarity());
        PokemonEntity savedpokemon = pokemonRepository.save(pokemon);
        ResPokemonDto response = new ResPokemonDto();
        response.setName(savedpokemon.getName());
        response.setRarity(savedpokemon.getRarity());
        return response;
    }

//    @Override
//    @Cacheable(value = "pokemon", key = "#id")
//    public ResPokemonDto getDetailPokemon(String id) {
//        log.info("ini query db");
//        Optional<PokemonEntity> pokemonOpt = pokemonRepository.findById(id);
//        if (pokemonOpt.isEmpty()){
//            throw new NotFoundException("Id Pokemon tidak ditemukan");
//        }
//        PokemonEntity pokemon = pokemonOpt.get();
//        ResPokemonDto response = new ResPokemonDto();
//        response.setName(pokemon.getName());
//        response.setRarity(pokemon.getRarity());
//        return response;
//    }

    //tanpa cacheable
    @Override
    public ResPokemonDto getDetailPokemon(String id) {
        String key = "pokemon:" + id;
        Object cached = redisTemplate.opsForValue().get(key);
        if(cached != null){
            log.info("get pokemon from redis");
            return (ResPokemonDto) cached;
        }
        log.info("ini query db");
        Optional<PokemonEntity> pokemonOpt = pokemonRepository.findById(id);
        if (pokemonOpt.isEmpty()){
            throw new NotFoundException("Id Pokemon tidak ditemukan");
        }
        PokemonEntity pokemon = pokemonOpt.get();
        ResPokemonDto result = new ResPokemonDto();
        result.setName(pokemon.getName());
        result.setRarity(pokemon.getRarity());

        redisTemplate.opsForValue().set(key,result, 2, TimeUnit.MINUTES);
        return result;
    }

    @Override
    public void createPokemonByThirdParty() {
        try {
            JsonNode responsePokemon = pokemonClient.searchCards(null);
            JsonNode dataList = responsePokemon.get("data");

            if (dataList == null || !dataList.isArray()) {
                throw new NotFoundException("Data pokemon not found");
            }
            List<PokemonEntity> allPokemon = new ArrayList<>();

            dataList.forEach(pokemonNode ->
                    allPokemon.add(maptoEntity(pokemonNode))
            );
            pokemonRepository.saveAll(allPokemon);

        } catch (NotFoundException e) {
            throw e;

        } catch (Exception e) {
            throw new RuntimeException("Failed to create pokemon from third party", e);
        }
    }

    @Override
    public ResImageUrl getImageUrl(String idPokemon, String size) {
        if (!size.equals("small") && !size.equals("large")) {
            throw new BadRequestException("Size harus 'small' atau 'large'");
        }
        PokemonEntity pokemon = pokemonRepository.findById(idPokemon)
                .orElseThrow(() -> new NotFoundException("Id Pokemon tidak ditemukan"));

        JsonNode rawData = pokemon.getRawData();
        if (rawData == null) {
            throw new NotFoundException("Data gambar tidak tersedia untuk pokemon ini");
        }
        JsonNode imageUrl = rawData.path("images").path(size);
        if (imageUrl.asText(null) == null) {
            throw new NotFoundException("URL image tidak ditemukan");
        }

        return new ResImageUrl(idPokemon, imageUrl.asText());
    }

    @Override
    public void uploadPokemonImage(MultipartFile file, String PokemonId) {
        try {
            minioUtil.uploadMultipart(file, PokemonId);
        }catch (Exception e){
            throw new BadRequestException("Failed to upload image: "+ e.getMessage());
        }
    }

    @Override
    public void downloadPokemonImage(String PokemonId, HttpServletResponse response) {
        try {
            minioUtil.downloadFile(PokemonId, response);
        }catch (Exception e){
            throw new BadRequestException("Failed to download image: "+ e.getMessage());
        }
    }

    private PokemonEntity maptoEntity(JsonNode node){
        PokemonEntity pokemonEntity = new PokemonEntity();
        pokemonEntity.setId(node.get("id").asText());
        pokemonEntity.setName(node.get("name").asText("-"));
        pokemonEntity.setRarity(node.path("rarity").asText("-"));
        pokemonEntity.setRawData(node);
        return pokemonEntity;

    }
}
