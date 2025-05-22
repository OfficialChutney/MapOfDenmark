package Parsing;

import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Parsing.NodeStorage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Unit tests for {@link NodeStorage}.
 */
public class NodeStorageTest {

    @Test
    public void testAddAndGetUniqueBuckets() {
        NodeStorage storage = new NodeStorage(2);
        Node n1 = new Node(1, 0, 0);
        Node n2 = new Node(2, 0,0);

        storage.addNode(n1);
        storage.addNode(n2);

        assertSame(n1, storage.get(1), "Should retrieve the node with ID 1");
        assertSame(n2, storage.get(2), "Should retrieve the node with ID 2");
    }

    @Test
    public void testAddAndGetCollisionBuckets() {
        // capacity exponent 1 => table size = 2
        NodeStorage storage = new NodeStorage(1);
        // Choose IDs that collide: hashCode(1) & 1 == hashCode(3) & 1
        Node first = new Node(1, 0, 0);
        Node second = new Node(3, 0,0);

        storage.addNode(first);
        storage.addNode(second);

        assertSame(second, storage.get(3), "Should retrieve the node with ID 3 at head");
        assertSame(first, storage.get(1), "Should retrieve the node with ID 1 further down the chain");

        Node third = new Node(1, 0, 0);
        storage.addNode(third);
        assertSame(third, storage.get(1), "Latest node with ID 1 should be at head");
    }

    @Test
    public void testGetMissingReturnsNull() {
        NodeStorage storage = new NodeStorage(3);
        assertNull(storage.get(999L), "Requesting a non-existent ID should return null");
    }

    @Test
    public void testPurgeReferencesEmpty() {
        NodeStorage storage = new NodeStorage(2);
        storage.addNode(new Node(10, 0, 0));
        storage.addNode(new Node(20, 0,0));

        List<Address> addresses = storage.purgeReferences();
        assertNotNull(addresses, "Purge should return a non-null list");
        assertTrue(addresses.isEmpty(), "No Address objects were attached, so list should be empty");

        assertThrows(NullPointerException.class, () -> storage.get(10));
    }
}