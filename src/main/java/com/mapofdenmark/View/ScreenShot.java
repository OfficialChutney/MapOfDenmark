package com.mapofdenmark.View;

import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Rectangle2D;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * Takes a screenshot when the stage is first shown and saves it as a center-cropped icon.
 */
public class ScreenShot {
    public static void screenShot(MapView mapView, Stage stage, String fileName) {
        stage.setOnShown(evt -> {
            File fileExists = new File("." + File.separator + "data" + File.separator + fileName + ".osm");
            if(!fileExists.exists()) {
                fileExists = new File("." + File.separator + "data" + File.separator + fileName + ".obj");
            }

            if(!fileExists.exists()) {
                fileExists = new File("." + File.separator + "data" + File.separator + fileName + ".zip");
            }

            if(fileExists.exists()) {
                mapView.setWaterColor(Color.TRANSPARENT);
                mapView.requestRedraw();
                Canvas c = mapView.getMapCanvas();
                double size = Math.min(c.getWidth(), c.getHeight());
                double x = (c.getWidth() - size) / 2;
                double y = (c.getHeight() - size) / 2;
                SnapshotParameters params = new SnapshotParameters();
                params.setFill(Color.TRANSPARENT); // Makes the background transparent
                params.setViewport(new Rectangle2D(x, y, size, size));
                WritableImage img = new WritableImage((int) size, (int) size);
                c.snapshot(params, img);
                File dir = new File("./mapIcons");
                dir.mkdirs();
                try {
                    ImageIO.write(SwingFXUtils.fromFXImage(img, null), "png",
                            new File(dir, fileName + ".png"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                mapView.setWaterColor(Color.web("#aad3df", 1));
                mapView.requestRedraw();
            }
        });
    }
}
