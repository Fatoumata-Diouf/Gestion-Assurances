package GestionAssurances.sn.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
@Slf4j

public class RedisConfig {

    private final CacheManager cacheManager;

    // Exécution tous les jours à minuit (Dakar)
    @Scheduled(cron = "0 0 0 * * ?", zone = "Africa/Dakar")
    public void clearCache() {
        log.info("Nettoyage automatique du cache à minuit...");

        cacheManager.getCacheNames().forEach(name -> {
            var cache = cacheManager.getCache(name);
            if (cache != null) {
                cache.clear();
                log.info("Cache '{}' vidé", name);
            }
        });

        log.info("Nettoyage du cache terminé !");
    }
}