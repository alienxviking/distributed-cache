import java.util.HashMap;
import java.util.Map;

public class CacheNode<K, V> {
    private final String id;
    private final int cap;
    private final Map<K, V> store;
    private final EvictionPolicy<K> policy;

    public CacheNode(String id, int cap) {
        this.id = id;
        this.cap = cap;
        this.store = new HashMap<>();
        this.policy = new LRUPolicy<>();
    }

    public V get(K key) {
        if (store.containsKey(key)) {
            System.out.println("[Node " + id + "] hit: " + key);
            policy.keyAccessed(key);
            return store.get(key);
        }
        System.out.println("[Node " + id + "] miss: " + key);
        return null;
    }

    public void put(K key, V value) {
        if (store.containsKey(key)) {
            store.put(key, value);
            policy.keyAccessed(key);
            return;
        }
        if (store.size() >= cap) {
            K vict = policy.evictKey();
            if (vict != null) {
                System.out.println("[Node " + id + "] evicted: " + vict);
                store.remove(vict);
            }
        }
        store.put(key, value);
        policy.keyAdded(key);
        System.out.println("[Node " + id + "] stored: " + key);
    }

    public int size() { return store.size(); }
    public String getId() { return id; }
    public int getCap() { return cap; }
    public String[] getKeys() { return store.keySet().stream().map(Object::toString).toArray(String[]::new); }
}
