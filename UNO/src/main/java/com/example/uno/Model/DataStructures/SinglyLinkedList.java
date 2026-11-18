package com.example.uno.Model.DataStructures;

import com.example.uno.Model.Card;

import java.util.Comparator;

public class SinglyLinkedList<T> implements Comparator<T> {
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
        sort(this);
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

    public void sort(Comparator<T> comparator) {
        if (head == null || head.getNext() == null) {
            return;
        }
        head = mergeSort(head, comparator);
        tail = head;
        while (tail.getNext() != null) {
            tail = tail.getNext();
        }
    }

    @Override
    public int compare(T o1, T o2) {
        Card c1 = (Card) o1;
        Card c2 = (Card) o2;

        int colorComparison = c1.getColor().compareTo(c2.getColor());
        if (colorComparison != 0) {
            return colorComparison;
        }

        int typeComparison = c1.getType().compareTo(c2.getType());
        if (typeComparison != 0) {
            return typeComparison;
        }

        return Integer.compare(c1.getNumber(), c2.getNumber());
    }

    @Override
    public boolean equals(Object obj) {
        return true;
    }

    public Node<T> getHead(){
        return this.head;
    }

    public int getSize(){
        return this.size;
    }

    public boolean isEmpty(){
        if(this.size == 0) return true;
        return false;
    }

    private Node<T> merge(Node<T> left, Node<T> right, Comparator<T> comparator) {
        Node<T> dummy = new Node<>(null);
        Node<T> current = dummy;

        while (left != null && right != null) {
            if (comparator.compare(left.getData(), right.getData()) <= 0) {
                current.setNext(left);;
                left = left.getNext();
            }
            else {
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
        return dummy.getNext();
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
