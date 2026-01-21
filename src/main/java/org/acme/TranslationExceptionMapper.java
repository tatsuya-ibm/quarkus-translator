package org.acme;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class TranslationExceptionMapper implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(TranslationExceptionMapper.class);

    @Override
    public Response toResponse(Exception exception) {
        LOG.error("Unhandled exception occurred", exception);

        // Determine appropriate status code and message
        Response.Status status;
        String message;

        if (exception instanceof IllegalArgumentException) {
            status = Response.Status.BAD_REQUEST;
            message = exception.getMessage();
        } else if (exception instanceof IllegalStateException) {
            status = Response.Status.INTERNAL_SERVER_ERROR;
            message = exception.getMessage();
        } else {
            status = Response.Status.INTERNAL_SERVER_ERROR;
            message = "An unexpected error occurred: " + exception.getMessage();
        }

        return Response.status(status)
                .entity(message)
                .type("text/plain")
                .build();
    }
}

// Made with Bob
