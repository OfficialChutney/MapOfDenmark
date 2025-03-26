package com.mapofdenmark;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.OSMReader;
import com.mapofdenmark.Model.Parsing.Relation;
import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.View.View;
import javafx.application.Application;
import javafx.stage.Stage;
import com.mapofdenmark.Model.ADT.IntHashMap;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

public class Main extends Application {

    public static EnumMap<ElementTypes, KDTree<Way>> map;


    public static void main(String[] args) throws Exception {

//        String filePath = "./src/main/resources/bornholm.osm";
//        OSMReader reader = new OSMReader();
//        reader.loadOSM(filePath);

//        Point2D.Float point = new Point2D.Float(2, 4);
//        Point2D.Float linePoint1 = new Point2D.Float(0,0);
//        Point2D.Float linePoint2 = new Point2D.Float(4,6);
//        System.out.println(DistanceUtil.pointToLineDist(point, linePoint1, linePoint2));
        List<Way> ways = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            ways.add(new Way(i));
        }

        ways.get(0).addNodes(new Point2D.Float[]{new Point2D.Float(14,3), new Point2D.Float(10,6)});
        ways.get(1).addNodes(new Point2D.Float[]{new Point2D.Float(6,1), new Point2D.Float(2,4)});
        ways.get(2).addNodes(new Point2D.Float[]{new Point2D.Float(3,7), new Point2D.Float(6,10)});
        ways.get(3).addNodes(new Point2D.Float[]{new Point2D.Float(7,13), new Point2D.Float(11,11)});

        KDTree<Way> KDtree = new KDNode<>(ways);

        System.out.println(KDtree.nearest(new Point2D.Float(4,7)).toString());




//        launch(args);

        //IntHashMap<String> test = new IntHashMap<>(16);
        //test.put(17263, "hello");
    }
    @Override
    public void start(Stage stage) throws Exception {
        Model model = new Model();




        View view = new View(stage, model);
        new Controller(view);

    }


    public static void setMap(EnumMap<ElementTypes, KDTree<Way>> map) {
        Main.map = map;
    }
}