package com.agri.recolte.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Appel REST a culture-service ; son adresse est trouvee dans Eureka. */
@FeignClient(name = "culture-service")
public interface CultureClient {

    @GetMapping("/api/cultures/{id}")
    CultureDTO getCulture(@PathVariable Long id);
}
