package tn.ms.candidats;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Instrumentation de démonstration.
 *
 * Ajoute l'en-tête X-Instance-Id à chaque réponse et trace la requête dans la
 * console du conteneur. Cela permet de prouver, capture d'écran à l'appui,
 * quelle instance de ms-candidats a traité l'appel (répartition de charge).
 */
@Component
public class InstanceLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(InstanceLoggingFilter.class);

    private final String instanceId;

    public InstanceLoggingFilter(@Value("${INSTANCE_ID:${HOSTNAME:local}}") String instanceId) {
        this.instanceId = instanceId;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        response.setHeader("X-Instance-Id", instanceId);
        log.info("[{}] {} {}", instanceId, request.getMethod(), request.getRequestURI());
        filterChain.doFilter(request, response);
    }
}
