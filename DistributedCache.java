import java.util.ArrayList;
import java.util.List;

public class DistributedCache<K, V> {
    private final int nodeNum;
    private final Database db;
    private final DistributionStrategy strat;
    private final List<CacheNode<K, V>> nodes;

    public DistributedCache(int nodeNum, Database db, int cap) {
        this(nodeNum, db, new ModuloStrategy(), cap);
    }

    public DistributedCache(int nodeNum, Database db, DistributionStrategy strat, int cap) {
        this.nodeNum = nodeNum;
        this.db = db;
        this.strat = strat;
        this.nodes = new ArrayList<>();
        for (int i = 0; i < nodeNum; i++) {
            nodes.add(new CacheNode<>(String.valueOf(i), cap));
        }
    }

    public V get(K key) {
        int idx = strat.getTargetNode(key.toString(), nodeNum);
        CacheNode<K, V> node = nodes.get(idx);
        V val = node.get(key);
        if (val != null) {
            System.out.println("[DistCache] Hit " + key + " on Node " + idx);
            return val;
        }
        System.out.println("[DistCache] Miss " + key + ". fetching from db...");
        String dbVal = db.fetch(key.toString());
        if (dbVal != null) {
            node.put(key, (V) dbVal);
        }
        return (V) dbVal;
    }

    public void put(K key, V value) {
        int idx = strat.getTargetNode(key.toString(), nodeNum);
        CacheNode<K, V> node = nodes.get(idx);
        db.persist(key.toString(), value.toString());
        node.put(key, value);
        System.out.println("[DistCache] Saved " + key + " to Node " + idx);
    }

    public void printStatus() {
        System.out.println("\n--- Cache Status ---");
        for (CacheNode<K, V> node : nodes) {
            System.out.println("Node " + node.getId() + " (" + node.size() + "/" + node.getCap() + "): [" + String.join(", ", node.getKeys()) + "]");
        }
        System.out.println("--------------------\n");
    }
}
