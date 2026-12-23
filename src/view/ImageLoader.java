package view;
import javax.imageio.ImageIO;
import java.awt.*;
import java.io.File;
import java.io.IOException;
//ezt a fuggvenyt tobb helyen hasznalom ugyhogy ahelyett h mindenhova becopyzzam kiszedtem
// egy osztalyba es statikussa tettem h mindenhol hasznalhassam peldanyositas nelkul
public class ImageLoader {
   public static Image loadImage(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            throw new IllegalStateException("Nem sikerult betolteni: " + path, e);
        }
    }
}
