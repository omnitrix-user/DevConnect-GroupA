package com.devconnect.DevConnect.dto.developer;


/**
 * Bounded summary of a developer, used when another resource (e.g. a Project)
 * refers to a developer. Avoids nesting the whole Developer entity graph.
 */
public class DeveloperSummaryDTO {

    private Long id;

    private String name;

    private String email;

    public DeveloperSummaryDTO() {}

    public DeveloperSummaryDTO(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

}
