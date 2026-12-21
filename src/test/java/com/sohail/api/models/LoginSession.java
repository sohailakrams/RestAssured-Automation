package com.sohail.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Typed POJO representing a login session resource for {@code /login} API requests and responses.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginSession {

    private String id;
    private String name;
    private String email;

    public LoginSession() {
    }

    public LoginSession(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public LoginSession(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "LoginSession{id='" + id + "', name='" + name + "', email='" + email + "'}";
    }
}
