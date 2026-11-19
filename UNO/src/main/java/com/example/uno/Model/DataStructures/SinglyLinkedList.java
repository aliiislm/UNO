package com.example.uno.Model.DataStructures;

import java.util.Comparator;

public class SinglyLinkedList<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public SinglyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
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
        if (size == 0 || index < 0 || index >= size) {
            return null;
        }
        if (index == 0) {
            return removeFirst();
        }
        if (index == size - 1) {
            return removeLast();
        }
        Node<T> current = head;
        for (int i = 0; i < index - 1; i++) {
            current = current.getNext();
        }
        Node<T> target = current.getNext();
        current.setNext(target.getNext());
        target.setNext(null);
        this.size--;
        return target.getData();
    }

    public T get(int index) {
        if (index < 0 || index >= this.size) {
            return null;
        }
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        return current.getData();
    }

    private T removeLast() {
        if (size == 0) return null;
        T data = tail.getData();
        if (size == 1) {
            head = null;
            tail = null;
        } else {
            Node<T> current = head;
            while (current.getNext() != tail) {
                current = current.getNext();
            }
            current.setNext(null);
            tail = current;
        }
        this.size--;
        return data;
    }

    private T removeFirst() {
        if (size == 0) {
            return null;
        }
        Node<T> temp = head;
        T data = temp.getData();
        head = head.getNext();
        if (head == null) {
            tail = null;
        }
        temp.setNext(null);
        this.size--;
        return data;
    }

    public void sort(Comparator<T> comparator) {
        if (comparator == null || head == null || head.getNext() == null) {
            return;
        }
        head = mergeSort(head, comparator);
        Node<T> runner = head;
        while (runner.getNext() != null) {
            runner = runner.getNext();
        }
        tail = runner;
    }

    public Node<T> getHead() {
        return this.head;
    }

    public int getSize() {
        return this.size;
    }

    public boolean isEmpty() {
        return this.size == 0;
    }

    private Node<T> merge(Node<T> left, Node<T> right, Comparator<T> comparator) {
        Node<T> dummy = new Node<>(null);
        Node<T> current = dummy;

        while (left != null && right != null) {
            if (comparator.compare(left.getData(), right.getData()) <= 0) {
                current.setNext(left);
                left = left.getNext();
            } else {
                current.setNext(right);
                right = right.getNext();
            }
            current = current.getNext();
        }
        if (left != null) {
            current.setNext(left);
        }
        if (right != null) {
            current.setNext(right);
        }
        Node<T> result = dummy.getNext();
        dummy.setNext(null);
        return result;
    }

    private Node<T> mergeSort(Node<T> head, Comparator<T> comparator) {
        if (head == null || head.getNext() == null) {
            return head;
        }
        Node<T> slow = head;
        Node<T> fast = head.getNext();

        while (fast != null && fast.getNext() != null) {
            slow = slow.getNext();
            fast = fast.getNext().getNext();
        }

        Node<T> right = slow.getNext();
        slow.setNext(null);

        Node<T> leftSorted = mergeSort(head, comparator);
        Node<T> rightSorted = mergeSort(right, comparator);

        return merge(leftSorted, rightSorted, comparator);
    }
}