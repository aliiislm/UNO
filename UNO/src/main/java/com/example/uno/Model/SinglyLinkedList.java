package com.example.uno.Model;

public class SinglyLinkedList<T> {
    private Node head;
    private Node tail;
    private int size;

    public SinglyLinkedList() {
        this.head = null;
        this.tail = null;
        size = 0;
    }

    public void addLast(T data) {
        Node<T> newNode = new Node<>(data);
        if (size == 0) {
            head = newNode;
            tail = newNode;
        } else {
            tail.setNext(newNode);
            tail = newNode;
        }
        this.size++;
    }

    public T removeAt(int index) {
        if (size == 0) {
            return null;
        } else {
            if (index == 0) {
                return removeFirst();
            } else if (index == size - 1) {
                return removeLast();
            } else {
                int size = this.size;
                Node<T> current = head;
                for (int i = 0; i < size; i++) {
                    if (i == index - 1) {
                        Node<T> temp = current.getNext();
                        current.setNext(current.getNext().getNext());
                        temp.setNext(null);
                        this.size--;
                        return temp.getData();
                    }
                    current = current.getNext();
                }
            }
        }
        return null;
    }

    public T get(int index) {
        Node<T> current = head;
        for (int i = 0; i < this.size; i++) {
            if(i == index){
                return current.getData();
            }
            current = current.getNext();
        }
        return null;
    }

    private T removeLast() {
        if (size == 0) return null;

        Node<T> current = head;
        while (current != tail) {
            if (current.getNext() == tail) {
                Node<T> temp = current.getNext();
                tail = current;
                tail.setNext(null);
                this.size--;
                return temp.getData();
            }
            current = current.getNext();
        }
        return null;
    }

    private T removeFirst() {
        if (size == 0) return null;

        Node<T> temp = head;
        head = head.getNext();
        temp.setNext(null);
        this.size--;
        return temp.getData();
    }
}
