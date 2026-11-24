package com.example.servicea.client.serviceb;

import java.time.temporal.ChronoUnit;

import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import com.example.servicea.error.ServiceAError;
import com.example.servicea.error.ServiceAException;

import io.smallrye.faulttolerance.api.ExponentialBackoff;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class ServiceBService {

    private static final Logger LOG = Logger.getLogger(ServiceBService.class);

    private final ServiceBClient client;

    @Inject
    public ServiceBService(@RestClient ServiceBClient client) {
        this.client = client;
    }

    /**
     * Calls Service B with at most 3 attempts total (1 initial + 2 retries).
     * <p>
     * Each attempt has a 1s timeout. After a failed attempt, wait before the next:
     * 200ms, then 400ms ({@code @Retry} base delay with {@code @ExponentialBackoff} factor 2,
     * capped at 2000ms). If all attempts fail, {@link #unavailable(Throwable)} throws
     * {@link ServiceAException} for {@link ServiceAError#SERVICE_B_UNAVAILABLE}.
     */
    @Timeout(value = 1000, unit = ChronoUnit.MILLIS)
    @Retry(maxRetries = 2, delay = 200)
    @ExponentialBackoff(factor = 2, maxDelay = 2000)
    @Fallback(fallbackMethod = "unavailable")
    public ServiceBInfoResponse fetchInfo() {
        return client.getInfo();
    }

    ServiceBInfoResponse unavailable(Throwable failure) {
        LOG.errorf(failure, "Service B call failed after retries; raising %s", ServiceAError.SERVICE_B_UNAVAILABLE.name());
        throw new ServiceAException(ServiceAError.SERVICE_B_UNAVAILABLE, failure);
    }
}
