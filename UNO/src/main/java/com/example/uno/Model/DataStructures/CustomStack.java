package com.example.uno.Model.DataStructures;

public class CustomStack<T> {
    private Node<T> top;
    private int size;

    public CustomStack() {
        this.top = null;
        this.size = 0;
    }

    public void push(T data) {
        Node<T> node = new Node<>(data);
        node.setNext(top);
        top = node;
        this.size++;
    }

    public T pop() {
        if (top == null) return null;

        Node<T> temp = top;
        top = top.getNext();
        temp.setNext(null);
        this.size--;
        return temp.getData();
    }

    public T top() {
        if (top == null) {
            return null;
        }
        return top.getData();
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return this.size;
    }
}