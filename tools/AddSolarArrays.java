import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.tools.URLContent;
import com.eteks.sweethome3d.j3d.ModelManager;
import java.io.*;
import java.net.URL;
import java.util.*;

/** Add native editable, grouped arrays without changing prior site objects. */
public class AddSolarArrays {
  static final File DIR=new File("output/solar-assets");
  static final Properties P=new Properties();
  static float v(String key){return Float.parseFloat(P.getProperty(key));}
  static HomePieceOfFurniture piece(String name,String zip,String obj,float w,float d,float height)throws Exception {
    HomePieceOfFurniture f=new HomePieceOfFurniture(new CatalogPieceOfFurniture(name,new URLContent(new File(DIR,"module-icon.png").toURI().toURL()),new URLContent(new URL("jar:"+new File(DIR,zip).toURI().toURL()+"!/"+obj)),w,d,height,true,false));
    f.setMovable(true);f.setBackFaceShown(false);return f;
  }
  static void load(HomePieceOfFurniture f)throws Exception {
    if(f instanceof HomeFurnitureGroup){for(HomePieceOfFurniture child:((HomeFurnitureGroup)f).getFurniture())load(child);}
    else ModelManager.getInstance().loadModel(f.getModel());
  }
  public static void main(String[] args)throws Exception {
    boolean standalone=args[0].equals("--standalone");
    File target=new File(args[1]);if(target.exists())throw new IOException("Refusing to overwrite "+target);
    Home h=standalone?new Home():new HomeFileRecorder().readHome(args[0]);
    int prior=h.getFurniture().size();
    for(HomePieceOfFurniture f:h.getFurniture()){
      if("solar_array".equals(f.getProperty("propertyDesign.role")))throw new IOException("Solar arrays already present; stopping duplicate import");
      if("registered_terrain".equals(f.getProperty("propertyDesign.role")))f.setModelCenteredAtOrigin(false);
    }
    try(InputStream in=new FileInputStream(new File(DIR,"arrays.properties"))){P.load(in);}
    Level level=new Level("SOLAR - 2 sections / 84 panels - placement approximate",0,0,0);h.addLevel(level);
    List<HomePieceOfFurniture> selected=new ArrayList<>();
    for(int section=0;section<2;section++){
      List<HomePieceOfFurniture> children=new ArrayList<>();
      for(int i=0;i<42;i++){
        HomePieceOfFurniture f=piece("Thornova 550W - row "+(int)v("panel."+i+".row")+" / column "+(int)v("panel."+i+".column"),"thornova-ts-bg72-tilted.zip","module.obj",v("module.width"),v("module.depth"),v("module.height"));
        f.setX(v("panel."+i+".x"));f.setY(v("panel."+i+".y"));f.setElevation(v("panel."+i+".elevation"));
        f.setProperty("propertyDesign.role","solar_module");f.setProperty("propertyDesign.moduleDimensionsMm","2278 x 1134 x 30");
        f.setProperty("propertyDesign.tiltDegrees","30 - PROVISIONAL");
        f.setDescription("Thornova TS-BG72(550), exact datasheet module dimensions 2278 x 1134 x 30 mm. Tilt is modeled into mesh; furniture depth/height are its tilted bounding box. 30-degree tilt unmeasured. Representative cell appearance.");children.add(f);
      }
      HomePieceOfFurniture supports=piece("Timber posts and steel rack - approximate","array-supports.zip","supports.obj",v("support.width"),v("support.depth"),v("support.height"));
      supports.setX(v("support.x"));supports.setY(v("support.y"));supports.setElevation(v("support.elevation"));
      supports.setProperty("propertyDesign.role","solar_supports");supports.setDescription("Photo-derived appearance; member sizes, spacing, footings, post heights and current grade unmeasured. Not structural design.");children.add(supports);
      HomeFurnitureGroup group=new HomeFurnitureGroup(children,"SOLAR "+(section+1)+" - 42 panels - MOVE ME");
      group.setAngle(v("array."+section+".angle"));group.setX(v("array."+section+".x"));group.setY(v("array."+section+".y"));
      group.setElevation(group.getElevation()+(standalone?0:v("array."+section+".ground_elevation_cm")));
      group.setMovable(true);group.setNameVisible(true);group.setNameStyle(new TextStyle(40));
      group.setDescription("42 installed panels per owner's confirmation; 3 portrait rows x 14 columns inferred from photos. Exact module size. Approximate initial location east of barn and north of storage. 30-degree tilt, south-facing orientation, 2-ft low-edge clearance and support dimensions are provisional. Move/rotate group for final alignment; elevation must be adjusted manually over terrain.");
      group.setProperty("propertyDesign.role","solar_array");group.setProperty("propertyDesign.section",Integer.toString(section+1));group.setProperty("propertyDesign.confirmedPanelCount","42");group.setProperty("propertyDesign.accuracy","COUNT_AND_MODULE_SIZE_CONFIRMED; LAYOUT_TILT_LOCATION_SUPPORTS_APPROXIMATE");
      h.addPieceOfFurniture(group);group.setLevel(level);selected.add(group);load(group);
      HomeFurnitureGroup clone=group.clone();clone.move(100,200);clone.setAngle(clone.getAngle()+.15f);
      if(clone.getFurniture().size()!=43 || !clone.isMovable() || Math.abs(clone.getWidth()-group.getWidth())>.01 || Math.abs(clone.getDepth()-group.getDepth())>.01)throw new IOException("Group movement failed");
    }
    h.setSelectedLevel(level);h.setSelectedItems(selected);h.getEnvironment().setAllLevelsVisible(true);
    float base=standalone?0:3480;
    Camera near=IntegrateTerrain.camera("SOLAR - two 42-panel sections",-5200,-5100,base+1600,-4990,-400,base+180);
    Camera overview=IntegrateTerrain.camera("SITE - solar and buildings",-10500,-10500,9500,-3000,-1200,3530);
    ArrayList<Camera> cameras=new ArrayList<>(h.getStoredCameras());cameras.add(near);if(!standalone)cameras.add(overview);h.setStoredCameras(cameras);
    h.getTopCamera().setCamera(standalone?near:overview);h.setCamera(h.getTopCamera());
    h.setProperty("propertyDesign.currentRevision","Added two movable sections of 42 Thornova panels; prior site objects preserved. Tilt, exact placement and supports remain provisional.");
    try(DefaultHomeOutputStream out=new DefaultHomeOutputStream(new FileOutputStream(target),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())){out.writeHome(h);}
    Home reopened=new HomeFileRecorder().readHome(target.toString());int sections=0,modules=0;
    for(HomePieceOfFurniture f:reopened.getFurniture())if("solar_array".equals(f.getProperty("propertyDesign.role"))){sections++;load(f);for(HomePieceOfFurniture child:((HomeFurnitureGroup)f).getFurniture())if("solar_module".equals(child.getProperty("propertyDesign.role")))modules++;}
    if(sections!=2||modules!=84||reopened.getFurniture().size()!=prior+2)throw new IOException("Saved section/module count mismatch");
    System.out.println("Native save/reopen/load passed: 2 movable groups, 84 modules, 2 support meshes. Prior object count "+prior+".");System.exit(0);
  }
}
