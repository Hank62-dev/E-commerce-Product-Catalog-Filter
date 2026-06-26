package utils;

public class MyTreeNode<T> {
    public T value;
    public MyTreeNode<T> left;
    public MyTreeNode<T> right;
    public int height;

    public MyTreeNode(T value) {
        this.value = value;
        this.height = 1;
    }
}
