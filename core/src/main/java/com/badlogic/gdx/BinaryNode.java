package com.badlogic.gdx;

public class BinaryNode extends Node {
    private Node leftChild;
    private Node rightChild;
    public BinaryNode(String value, Node left, Node right) {
        super(value);
        leftChild = left;
        rightChild = right;
        if (this.value.length()> 1) System.out.println("FUNCTION: "+this.value);
        if (value.equals("0")) System.out.println(this);
    }
    public Node getRight() {
        return rightChild;
    }
    public Node getLeft() {
        return leftChild;
    }
    @ Override public String toString(){
        return leftChild+value+rightChild;
    }
    @ Override public int type() {
        return 2;
    }
}
