package KDTree;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.KDTree.QuickSelect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.geom.Point2D;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class QuickSortTest {

    private TestItem[] list;
    private Point2D.Float pivot;

    static class TestItem implements KDItem {

        final Point2D.Float firstNode;

        TestItem(Point2D.Float firstNode) {
            this.firstNode = firstNode;
        }

        @Override
        public Point2D.Float getFirstNode() {
            return firstNode;
        }

        @Override
        public List<Node> getNodes() {
            return List.of();
        }

        @Override
        public float[] coords() {
            return new float[0];
        }

        @Override
        public Point2D.Float getLastNode() {
            return null;
        }

        @Override
        public int numOfNodes() {
            return 0;
        }

        @Override
        public long getID() {
            return 0;
        }

        @Override
        public Bound getBound() {
            return null;
        }

        @Override
        public String getType() {
            return "";
        }

        @Override
        public void purgeToCoords(boolean purgeHighways) {

        }

        @Override
        public String getName() {
            return "";
        }
    }


    @BeforeEach
    public void setup() {
        int N = 100;

        list = new TestItem[N];

        for (int i = 0; i < N; i++) {
            list[i] = new TestItem(new Point2D.Float(i + 2, i + 1));
            if (i == ((N / 2) + 1)) {
                pivot = list[i].getFirstNode();
            }
        }

        QuickSelect.shuffle(list);

    }

    @Test
    public void shuffleTest() {
        TestItem[] arr = new TestItem[5];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = new TestItem(new Point2D.Float(i, i));
        }

        // We use a known seed
        QuickSelect.shuffle(arr, new Random(12345L));

        System.out.println(Arrays.toString(arr));


        // Expected ordering for seed=12345:
        int[] expectedOrder = {4, 1, 0, 3, 2};
        for (int i = 0; i < arr.length; i++) {
            assertEquals(expectedOrder[i], (int) arr[i].getFirstNode().x);
        }
    }

    @Test
    public void sortsElementsUnderPivotX() {

        int pivotIndex = (list.length / 2) + 1;

        QuickSelect.select(list, pivotIndex, 0);

        for (int i = 0; i < list.length; i++) {
            if (i < pivotIndex) {
                assertTrue(list[i].getFirstNode().x < pivot.x);
            } else if (i > pivotIndex) {
                assertTrue(list[i].getFirstNode().x > pivot.x);
            }
        }

    }

    @Test
    public void sortsElementsUnderPivotY() {

        int pivotIndex = (list.length / 2) + 1;

        QuickSelect.select(list, pivotIndex, 1);

        for (int i = 0; i < list.length; i++) {
            if (i < pivotIndex) {
                assertTrue(list[i].getFirstNode().y < pivot.y);
            } else if (i > pivotIndex) {
                assertTrue(list[i].getFirstNode().y > pivot.y);
            }
        }
    }

    @Test
    public void sameArrayReturnedOutOfBounds() {
        TestItem[] listCopy = Arrays.copyOf(list, list.length);

        QuickSelect.select(list, list.length, 0);

        assertArrayEquals(listCopy, list);

        QuickSelect.select(list, -1, 0);

        assertArrayEquals(listCopy, list);

    }
}
