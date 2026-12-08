package tn.ms.candidats;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint de diagnostic utilisé pendant la démonstration Docker.
 * Permet de vérifier la répartition de charge entre les instances.
 */
@RestController
@RequestMapping("/api/candidats")
public class InstanceInfoController {

    private final String instanceId;
    private final String port;

    public InstanceInfoController(@Value("${INSTANCE_ID:${HOSTNAME:local}}") String instanceId,
                                  @Value("${server.port}") String port) {
        this.instanceId = instanceId;
        this.port = port;
    }

    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of(
                "instance", instanceId,
                "port", port
        );
    }
}
