import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.tools.URLContent;
import com.eteks.sweethome3d.j3d.ModelManager;
import com.eteks.sweethome3d.swing.HomeComponent3D;
import javax.imageio.ImageIO;
import java.io.*;
import java.net.URL;

/** Independent asset check; never reads or writes the owner's property model. */
public class CheckSolarModule {
  public static void main(String[] args)throws Exception {
    File dir=new File("output/solar-assets");
    URLContent model=new URLContent(new URL("jar:"+new File(dir,"thornova-ts-bg72-flat.zip").toURI().toURL()+"!/module.obj"));
    javax.vecmath.Vector3f size=ModelManager.getInstance().getSize(ModelManager.getInstance().loadModel(model));
    if(Math.abs(size.x-113.4)>.001 || Math.abs(size.y-3)>.001 || Math.abs(size.z-227.8)>.001)
      throw new IOException("Module dimensions do not match manufacturer: "+size);
    Home h=new Home();
    HomePieceOfFurniture panel=new HomePieceOfFurniture(new CatalogPieceOfFurniture("Thornova TS-BG72(550) - 2278 x 1134 x 30 mm",new URLContent(new File(dir,"module-icon.png").toURI().toURL()),model,113.4f,227.8f,3f,true,false));
    panel.setElevation(30);panel.setBackFaceShown(false);h.addPieceOfFurniture(panel);
    Camera view=IntegrateTerrain.camera("Module geometry check",210,280,360,0,0,30);
    h.getTopCamera().setCamera(view);h.setCamera(h.getTopCamera());
    HomeComponent3D component=new HomeComponent3D(h);component.startOffscreenImagesCreation();
    component.getOffScreenImage(300,300);Thread.sleep(1500);
    ImageIO.write(component.getOffScreenImage(900,900),"png",new File(dir,"module-native-check.png"));
    component.endOffscreenImagesCreation();
    System.out.println("Native OBJ load passed. Bounds (width, height, depth cm): "+size);
    System.exit(0);
  }
}
