package com.badlogic.gdx;

public class UnaryNode extends Node {
    private Node child;
    public UnaryNode(String value, Node child) {
        super(value);
        this.child = child;
        //if (this.value.length()> 1) System.out.println("normal: "+this.value);
    }
    public Node getChild() {
        return child;
    }
    @Override public int type() {
        return 1;
    }
    @Override public String toString() {
        return value+"("+child+")";
    }
}
