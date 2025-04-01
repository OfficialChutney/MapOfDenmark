package com.mapofdenmark;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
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
import jdk.swing.interop.SwingInterOpUtils;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

public class Main extends Application {

    public static EnumMap<ElementTypes, KDTree<Way>> map;

    public static void main(String[] args) throws Exception {

        String filePath = "./src/main/resources/bornholm.osm";
        OSMReader reader = new OSMReader();
        reader.loadOSM(filePath);
        EnumMap<ElementTypes, KDTree<Way>> MapkdTree = reader.getContent().getEnumMap();
        Bound bound = new Bound();
        bound.setMaxLat(-55.1872420F);
        bound.setMinLon(-(0.56F)*14.9183120F);
        bound.setMaxLon(-(0.56F)*14.7837930F);
        bound.setMinLat(-55.2198220F);

        for (ElementTypes type : ElementTypes.values()) {
            KDTree<Way> kDtree = null;
            try {

            kDtree = MapkdTree.get(type);

            } catch(NullPointerException e) {
                System.out.println("No KDTree items for : " + type.name());
            }



            try {
                kDtree.rangeSearch(bound, false);
            } catch(NullPointerException e) {

            }



        }

        System.out.println("Map bound: " + reader.getContent().getBound().toString());


//        Point2D.Float point = new Point2D.Float(2, 4);
//        Point2D.Float linePoint1 = new Point2D.Float(0,0);
//        Point2D.Float linePoint2 = new Point2D.Float(4,6);
//        System.out.println(DistanceUtil.pointToLineDist(point, linePoint1, linePoint2));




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