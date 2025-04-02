package com.mapofdenmark;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.Node;
import com.mapofdenmark.Model.Parsing.OSMReader;
import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.View.View;
import javafx.application.Application;
import javafx.stage.Stage;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.EnumMap;

public class Main extends Application {


    public static void main(String[] args) throws Exception {

        String filePath = "./src/main/resources/bornholm.osm";
        OSMReader reader = new OSMReader();
        reader.loadOSM(filePath);
        EnumMap<ElementTypes, KDTree<Way>> MapkdTree = reader.getContent().getEnumMap();
        Bound bound = new Bound();

        for (Way way : MapkdTree.get(ElementTypes.HIGHWAY_PRIMARY).getItems()) {
            for (Point2D.Float floatNode : way.getNodes()) {
                Node node = (Node) floatNode;
                System.out.println("Node ID: " + node.getId() + " Link counter: " + node.getLinkCounter());
            }
        }




//        launch(args);
//        bound.setMaxLat(-55.1872420F);
//        bound.setMinLon(-(0.56F)*14.9183120F);
//        bound.setMaxLon(-(0.56F)*14.7837930F);
//        bound.setMinLat(-55.2198220F);

//        for (Address a : reader.getContent().getAddresses()) {
//            System.out.println(a.toString());
//        }
//
//
//        for (ElementTypes type : ElementTypes.values()) {
//            KDTree<Way> kDtree = null;
//            try {
//            kDtree = MapkdTree.get(type);
//            } catch(NullPointerException e) {
//                System.out.println("No KDTree items for : " + type.name());
//            }
//
//
//
//            try {
//                kDtree.rangeSearch(bound, true);
//            } catch(NullPointerException e) {
//
//            }
//
//
//
//        }
//
//        System.out.println("Map bound: " + reader.getContent().getBound().toString());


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
}