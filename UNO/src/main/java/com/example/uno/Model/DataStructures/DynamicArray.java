package com.example.uno.Model.DataStructures;

public class DynamicArray<T> {
    private T[] array;
    private int size;
    private int capacity;

    public DynamicArray(){
        this.capacity = 10;
        this.size = 0;
        this.array = (T[]) new Object[capacity];
    }

    public void resize() {
        capacity *= 2;
        T[] newArray = (T[]) new Object[capacity];
        for (int i = 0; i < size; i++) {
            newArray[i] = array[i];
        }
        array = newArray;
    }

    public void add(T data){
        if (size == capacity) resize();
        else{
            array[size++] = data;
        }
    }

    public T get(int index){
        return array[index];
    }

    public void set(int index, T item){
        array[index] = item;
    }

    public void swap(int i, int j){
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }

    public int size(){
        return this.size;
    }
}
