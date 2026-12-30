package ds;

public class MyQueue {
    private static class Node {
        Object value;
        Node next;
        Node(Object value) { this.value = value; }
    }
    private Node head, tail;
    /**
     * 入队，将元素加入队尾
     * @param value 入队的元素
     */
    public void offer(Object value) {
        Node node = new Node(value);
        if (tail == null) {
            // 空队列：新节点既是队首也是队尾
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
    }
    /**
     * 出队，移除并返回队首元素
     * @return 队首元素，若队列为空返回null
     */
    public Object poll() {
        if (head == null) {
            return null;
        }
        Object value = head.value;
        head = head.next;
        if (head == null) {
            // 取走的是最后一个元素，tail也要清空，否则下次入队会接到旧节点后面
            tail = null;
        }
        return value;
    }
    /**
     * 判断队列是否为空
     * @return 若队列为空返回true，否则返回false
     */
    public boolean isEmpty() { 
        return head == null;
    }
}
