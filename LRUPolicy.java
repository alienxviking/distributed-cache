import java.util.HashMap;
import java.util.Map;

public class LRUPolicy<K> implements EvictionPolicy<K> {
    private final Map<K, Node<K>> map;
    private final Node<K> head;
    private final Node<K> tail;

    public LRUPolicy() {
        this.map = new HashMap<>();
        this.head = new Node<>(null);
        this.tail = new Node<>(null);
        this.head.next = this.tail;
        this.tail.prev = this.head;
    }

    private static class Node<K> {
        K key;
        Node<K> prev;
        Node<K> next;

        Node(K key) {
            this.key = key;
        }
    }

    private void linkToHead(Node<K> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    private void unlinkNode(Node<K> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    @Override
    public void keyAccessed(K key) {
        if (map.containsKey(key)) {
            Node<K> node = map.get(key);
            unlinkNode(node);
            linkToHead(node);
        }
    }

    @Override
    public void keyAdded(K key) {
        Node<K> node = new Node<>(key);
        map.put(key, node);
        linkToHead(node);
    }

    @Override
    public K evictKey() {
        if (map.isEmpty()) return null;
        Node<K> lruNode = tail.prev;
        K key = lruNode.key;
        unlinkNode(lruNode);
        map.remove(key);
        return key;
    }
}
