package com.suitime.kitchen.entity;

import java.util.ArrayList;
import java.util.List;

public class Kitchen {

    private Long id;
    private Long ownerUserId;
    private String name;
    private Integer status;
    private List<KitchenMember> members = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOwnerUserId() {
        return ownerUserId;
    }

    public void setOwnerUserId(Long ownerUserId) {
        this.ownerUserId = ownerUserId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<KitchenMember> getMembers() {
        return members;
    }

    public void setMembers(List<KitchenMember> members) {
        this.members = members == null ? new ArrayList<>() : members;
    }
}
