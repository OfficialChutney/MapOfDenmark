package KDTree;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.KDTree.QuickSelect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.geom.Point2D;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
            list[i] = new TestItem(new Point2D.Float(i+2,i+1));
            if(i == ((N / 2) + 1)) {
                pivot = list[i].getFirstNode();
            }
        }

        QuickSelect.shuffle(list);

    }


    @Test
    public void probabilisticShuffleTest() {
        final int N = 5;
        final int TRIALS = 10000;
        TestItem[] arr = new TestItem[N];
        int[][] counts = new int[N][N];

        for (int t = 0; t < TRIALS; t++) {
            for (int i = 0; i < N; i++) {
                arr[i] = new TestItem(new Point2D.Float(i,i));
            }

            QuickSelect.shuffle(arr);

            for (int pos = 0; pos < N; pos++) {
                int id = (int) arr[pos].getFirstNode().x;
                counts[id][pos]++;
            }
        }

        double expected = (double) TRIALS / N;
        double tolerance = expected * 0.05;

        for (int id = 0; id < N; id++) {
            for (int pos = 0; pos < N; pos++) {
                double diff = Math.abs(counts[id][pos] - expected);

                assertTrue(diff <= tolerance);
            }
        }
    }

    @Test
    public void sortsElementsUnderPivotX() {

        int pivotIndex = (list.length / 2) + 1;

        QuickSelect.sort(list, pivotIndex, 0);

        for (int i = 0; i < list.length; i++) {
            if(i < pivotIndex) {
                assertTrue(list[i].getFirstNode().x < pivot.x);
            } else if(i > pivotIndex) {
                assertTrue(list[i].getFirstNode().x > pivot.x);
            }
        }

    }

    @Test
    public void sortsElementsUnderPivotY() {

        int pivotIndex = (list.length / 2) + 1;

        QuickSelect.sort(list, pivotIndex, 1);

        for (int i = 0; i < list.length; i++) {
            if(i < pivotIndex) {
                assertTrue(list[i].getFirstNode().y < pivot.y);
            } else if(i > pivotIndex) {
                assertTrue(list[i].getFirstNode().y > pivot.y);
            }
        }
    }

    @Test
    public void exceptionThrownPivotOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> {
            QuickSelect.sort(list, list.length, 0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            QuickSelect.sort(list, -1, 0);
        });
    }
}
