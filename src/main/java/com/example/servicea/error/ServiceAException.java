package com.example.servicea.error;

/**
 * Domain exception bound to a {@link ServiceAError}. Mapped to an HTTP response by
 * {@link ServiceAExceptionMapper}.
 */
public class ServiceAException extends RuntimeException {

    private final ServiceAError error;

    public ServiceAException(ServiceAError error, Object... messageArgs) {
        this(error, null, messageArgs);
    }

    public ServiceAException(ServiceAError error, Throwable cause, Object... messageArgs) {
        super(error.formatMessage(messageArgs), cause);
        this.error = error;
    }

    public ServiceAError error() {
        return error;
    }

    public int httpStatus() {
        return error.status().getStatusCode();
    }
}
