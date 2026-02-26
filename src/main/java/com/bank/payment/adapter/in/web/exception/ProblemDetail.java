package com.bank.payment.adapter.in.web.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * RFC 7807 Problem Detail response.
 * Represents a problem detail as per RFC 7807 (application/problem+json).
 */
@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@SuppressFBWarnings(value = "EI_EXPOSE_REP2", 
                    justification = "Lombok Builder is used for convenience. Custom getters/setters provide defensive copies.")
public class ProblemDetail {

    /**
     * A URI reference that identifies the problem type.
     */
    @JsonProperty("type")
    private String type;

    /**
     * A short, human-readable summary of the problem type.
     */
    @JsonProperty("title")
    private String title;

    /**
     * The HTTP status code.
     */
    @JsonProperty("status")
    private Integer status;

    /**
     * A human-readable explanation specific to this occurrence of the problem.
     */
    @JsonProperty("detail")
    private String detail;

    /**
     * A URI reference that identifies the specific occurrence of the problem.
     */
    @JsonProperty("instance")
    private String instance;

    /**
     * Timestamp when the error occurred.
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    /**
     * Additional properties specific to the problem.
     */
    @JsonProperty("properties")
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private Map<String, Object> properties;

    /**
     * Get properties with defensive copy to prevent external modification.
     *
     * @return a copy of the properties map
     */
    public Map<String, Object> getProperties() {
        return properties == null ? null : new HashMap<>(properties);
    }

    /**
     * Set properties with defensive copy to prevent external modification.
     *
     * @param properties the properties to set
     */
    public void setProperties(Map<String, Object> properties) {
        this.properties = properties == null ? null : new HashMap<>(properties);
    }
}
