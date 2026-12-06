package edu.univ.erp.model;

//This is a custom datatype for component, it is used when we need to display the components for a given course that the intructor has set
public class Component {
    public final long componentId;
    public final String name;
    public final double weight;

    public Component(long componentId, String name, double weight) {
        this.componentId = componentId;
        this.name = name;
        this.weight = weight;
    }

    @Override
    public String toString() {
        return name + " (" + weight + "%)";
    }
}

