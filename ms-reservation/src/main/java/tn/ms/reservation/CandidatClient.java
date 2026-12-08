package tn.ms.reservation;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// "ms-candidats" = spring.application.name du service, résolu via Eureka
@FeignClient(name = "ms-candidats")
public interface CandidatClient {

    @GetMapping("/api/candidats/{id}")
    CandidatDto getCandidat(@PathVariable("id") Long id);
}
