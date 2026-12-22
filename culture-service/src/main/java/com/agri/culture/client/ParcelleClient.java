package com.agri.culture.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Appel REST a exploitation-service ; son adresse est trouvee dans Eureka. */
@FeignClient(name = "exploitation-service")
public interface ParcelleClient {

    @GetMapping("/api/parcelles/{id}")
    ParcelleDTO getParcelle(@PathVariable Long id);
}
