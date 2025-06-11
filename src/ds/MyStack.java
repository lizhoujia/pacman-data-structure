package ds;

public class MyStack {
    private static class Node {
        int[] value;
        Node next;
        Node(int[] is) { this.value = is; }
    }
    private Node top;
    /**
     * 入栈，将元素压入栈顶
     * @param is 入栈的元素
     */
    public void push(int[] is) {
        // TODO: 待实现
    }
    /**
     * 出栈，移除并返回栈顶元素
     * @return 栈顶元素，若栈为空返回null
     */
    public int[] pop() {
        // TODO: 待实现
        return null;
    }
    /**
     * 判断栈是否为空
     * @return 若栈为空返回true，否则返回false
     */
    public boolean isEmpty() { 
        // TODO: 待实现
        return false;
    }
} 