package com.flowergift.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Recipient {
    private int id;
    private String name;
    private List<String> favoriteColors;
    private double budget;
    private String notes;

    public Recipient() {
        this.favoriteColors = new ArrayList<>();
    }

    public Recipient(int id, String name, List<String> favoriteColors, double budget, String notes) {
        this.id = id;
        this.name = name;
        this.favoriteColors = favoriteColors == null ? new ArrayList<>() : favoriteColors;
        this.budget = budget;
        this.notes = notes;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<String> getFavoriteColors() { return favoriteColors; }
    public void setFavoriteColors(List<String> favoriteColors) { this.favoriteColors = favoriteColors; }
    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Recipient)) return false;
        Recipient that = (Recipient) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id + " " + name + " " + budget;
    }
}

