package org.acme.dto;

public class Link {
    public String rel;  // Relação (ex: "self", "update", "delete")
    public String href; // A URL (ex: "/api/jogos/1")

    public Link(String rel, String href) {
        this.rel = rel;
        this.href = href;
    }
}