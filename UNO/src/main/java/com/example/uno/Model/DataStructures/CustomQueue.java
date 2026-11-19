package com.example.uno.Model.DataStructures;

public class CustomQueue<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public CustomQueue() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    public void enqueue(T data) {
        Node<T> node = new Node<>(data);
        if (size == 0) {
            head = node;
            tail = node;
        } else {
            tail.setNext(node);
            tail = node;
        }
        this.size++;
    }

    public T dequeue() {
        if (head == null) return null;
        Node<T> temp = head;
        head = head.getNext();
        if (head == null) {
            tail = null;
        }
        temp.setNext(null);
        this.size--;
        return temp.getData();
    }

    public T peek() {
        if (head == null) return null;
        return this.head.getData();
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return this.size;
    }
}