package org.acme.dto;

import java.util.ArrayList;
import java.util.List;

public class ResponseDTO<T> {
    public T data;
    public List<Link> links = new ArrayList<>();

    public ResponseDTO(T data) {
        this.data = data;
    }

    public void addLink(String rel, String href) {
        this.links.add(new Link(rel, href));
    }
}