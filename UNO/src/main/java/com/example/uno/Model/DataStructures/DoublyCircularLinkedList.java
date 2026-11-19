package com.example.uno.Model.DataStructures;

public class DoublyCircularLinkedList<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public DoublyCircularLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    public void addLast(T data) {
        addLast(new Node<>(data));
    }

    public void addLast(Node<T> n) {
        if (n == null) {
            return;
        }
        if (size == 0) {
            head = n;
            tail = n;
            n.setNext(n);
            n.setPrevious(n);
        } else {
            n.setPrevious(tail);
            n.setNext(head);
            tail.setNext(n);
            head.setPrevious(n);
            tail = n;
        }
        size++;
    }

    public T removeAt(int index) {
        if (index < 0 || index >= this.size) {
            return null;
        }
        if (index == 0) {
            return removeFirst();
        }
        if (index == this.size - 1) {
            return removeLast();
        }
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        T data = current.getData();
        current.getPrevious().setNext(current.getNext());
        current.getNext().setPrevious(current.getPrevious());
        current.setPrevious(null);
        current.setNext(null);
        this.size--;
        return data;
    }

    private T removeFirst() {
        if (this.size == 0) {
            return null;
        }
        Node<T> temp = head;
        T data = temp.getData();
        if (this.size == 1) {
            head = null;
            tail = null;
        } else {
            head = head.getNext();
            head.setPrevious(tail);
            tail.setNext(head);
        }
        temp.setPrevious(null);
        temp.setNext(null);
        this.size--;
        return data;
    }

    private T removeLast() {
        if (this.size == 0) return null;
        Node<T> temp = tail;
        T data = temp.getData();
        if (this.size == 1) {
            head = null;
            tail = null;
        } else {
            tail = tail.getPrevious();
            tail.setNext(head);
            head.setPrevious(tail);
        }
        temp.setPrevious(null);
        temp.setNext(null);
        this.size--;
        return data;
    }

    public Node<T> getHead() {
        return head;
    }

    public int size() {
        return this.size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}