package com.badlogic.gdx;

public class Node {
    protected String value;
    protected int layer;
    public Node(double value) {
        this.value = Integer.toString((int)value);
        if (this.value.length()> 1) System.out.println("ALERT: "+this.value);
    }
    public Node(String value) {
        this.value = value;
        layer = 0;
        if (value.equals("0")) System.out.println(this);
    }
    public Node(String value, int layer) {
        this.value = value;
        this.layer = layer;
    }
    public String getValue() {
        return value;
    }
    public int getLayer() {
        return layer;
    }
    @ Override public String toString() {
        return value;
    }
    public int type() {
        return 0;
    }
}
