package com.badlogic.gdx;

public class XYpoint {
    public double x;
    public double y;
    public XYpoint(double x, double y) {
        this.x = x;
        this.y = y;
    }
    @Override public String toString() {
        return "("+x+","+y+")";
    }
}
