package KDTree;

import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.Way;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class KDTreeTest {

    List<Way> ways;

    @BeforeEach
    public void createTree() {
        ways = new ArrayList<>();

    }

    @Test
    public void nearest() {

        Way expected = new Way(548451);
        expected.addNodes(new ArrayList<>(List.of(new Point2D.Float(15,3), new Point2D.Float(11,7))));
        ways.add(expected);
        for (int i = 1; i <= 4; i++) {
            ways.add(new Way(i));
        }
        ways.get(1).addNodes(List.of(
                new Point2D.Float(14, 3),
                new Point2D.Float(10, 6)
        ));

        ways.get(2).addNodes(List.of(
                new Point2D.Float(6, 1),
                new Point2D.Float(2, 4)
        ));

        ways.get(3).addNodes(List.of(
                new Point2D.Float(3, 7),
                new Point2D.Float(6, 10)
        ));

        ways.get(4).addNodes(List.of(
                new Point2D.Float(7, 13),
                new Point2D.Float(11, 11)
        ));

        KDTree<Way> kdtree = new KDNode<>(ways);

        Point2D.Float queryPoint = new Point2D.Float(32,8);

        Way actual = kdtree.nearest(queryPoint);

        Assertions.assertEquals(expected, actual);
    }

    @Test
    public void getsAllItems() {
        for (int i = 0; i < 1000; i++) {
            ways.add(new Way(0));
            ways.get(i).addNodes(new ArrayList<>(List.of(new Point2D.Float((float)Math.random(), (float)Math.random()))));
        }
        int expected = ways.size();
        KDTree<Way> kdtree = new KDNode<>(ways);
        int actual = kdtree.getItems().size();
        Assertions.assertEquals(expected, actual);

    }

}
