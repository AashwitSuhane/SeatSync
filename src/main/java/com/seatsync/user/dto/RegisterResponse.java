
package com.seatsync.user.dto;

public class RegisterResponse {

    private String message;
    private Long id;
    private String name;
    private String email;

    public RegisterResponse() {
    }

    public RegisterResponse(String message, Long id, String name, String email) {
        this.message = message;
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public String getMessage() {
        return message;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}

