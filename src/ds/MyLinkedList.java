package ds;

import java.util.Objects;

public class MyLinkedList {
    private Node head;
    private int size = 0;

    /**
     * 在链表尾部添加一个节点
     * @param value 节点存储的值
     */
    public void add(Object value) {
        Node node = new Node(value);
        size++;
        if (head == null) {
            head = node;
            return;
        }
        Node cur = head;
        while (cur.next != null) {
            cur = cur.next;
        }
        cur.next = node;
    }

    /**
     * 删除链表中第一个等于value的节点
     * @param value 要删除的值
     * @return 是否删除成功
     */
    public boolean remove(Object value) {
        Node prev = null;
        Node cur = head;
        while (cur != null) {
            if (Objects.equals(cur.value, value)) {
                if (prev == null) {
                    // 删除的是头节点，没有前驱，直接移动head
                    head = cur.next;
                } else {
                    prev.next = cur.next;
                }
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    /**
     * 获取链表头节点
     * @return 头节点Node
     */
    public Node getHead() { 
        return head;
    }

    /**
     * 获取链表节点个数（用于统计剩余豆子数）
     * @return 节点个数
     */
    public int size() {
        return size;
    }

    public static class Node {
        public Object value;
        public Node next;
        public Node(Object value) { this.value = value; }
    }
}
