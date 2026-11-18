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

    public void addLast(Node<T> n) {
        if (size == 0) {
            head = n;
            tail = n;
        } else if (size == 1) {
            head.setNext(n);
            n.setPrevious(head);
            n.setNext(head);
            head.setPrevious(n);
            tail = n;
        } else {
            head.setPrevious(n);
            n.setNext(head);
            tail.setNext(n);
            n.setPrevious(tail);
            tail = n;
        }
        size++;
    }

    public T removeAt(int index) {
        if (index == 0) {
            return removeFirst();
        } else if (index == this.size - 1) {
            return removeLast();
        } else {
            Node<T> current = head;
            for (int i = 0; i < this.size; i++) {
                if (i == index){
                    Node<T> temp = current;
                    current.getPrevious().setNext(current.getNext());
                    current.getNext().setPrevious(current.getPrevious());
                    current.setPrevious(null);
                    current.setNext(null);
                    this.size--;
                    return temp.getData();
                }
            }
        }
        return null;
    }

    private T removeFirst() {
        Node<T> temp = head;
        head.getPrevious().setNext(head.getNext());
        head.getNext().setPrevious(head.getPrevious());
        head = head.getNext();
        temp.setPrevious(null);
        temp.setNext(null);
        this.size--;
        return temp.getData();
    }

    private T removeLast() {
        Node<T> temp = tail;
        tail.getPrevious().setNext(tail.getNext());
        tail.getNext().setPrevious(tail.getPrevious());
        tail = tail.getPrevious();
        temp.setPrevious(null);
        temp.setNext(null);
        this.size--;
        return temp.getData();
    }
}
