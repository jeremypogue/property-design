import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import java.io.*;
import java.util.*;

/** Preserve the supplied site model and integrate a separately selectable blueprint comparison. */
public class BuildPropertyWorkspace {
  static Home h;
  static Level basement;
  static void floor(String name,float... xy) {
    float[][] p=new float[xy.length/2][2];
    for(int i=0;i<p.length;i++){p[i][0]=xy[2*i];p[i][1]=xy[2*i+1];}
    Room r=new Room(p);r.setName(name);r.setNameStyle(new TextStyle(24));r.setAreaVisible(false);
    r.setFloorColor(0xD6D0C4);r.setCeilingVisible(false);
    r.setProperty("propertyDesign.source","Floor outline traced from existing model walls. No surveyed measurements.");
    r.setProperty("propertyDesign.status","Provisional floor surface; final room use, partitions, stair opening and finish pending.");
    h.addRoom(r);r.setLevel(basement);
  }
  static Camera camera(String name,float x,float y,float z,float tx,float ty,float tz) {
    float dx=tx-x,dy=ty-y;
    Camera c=new Camera(x,y,z,(float)Math.atan2(-dx,dy),(float)Math.atan2(z-tz,Math.hypot(dx,dy)),(float)Math.toRadians(51));
    c.setName(name);return c;
  }
  public static void main(String[] a) throws Exception {
    h=new HomeFileRecorder().readHome(a[0]);
    Home draft=new HomeFileRecorder().readHome(a[1]);
    Level main=null;
    for(Level l:h.getLevels()){
      l.setProperty("propertyDesign.source","Original manual model; existing geometry retained");
      if(l.getName().equals("basement")) basement=l;
      if(l.getName().equals("main floor")) main=l;
    }
    if(basement==null||main==null)throw new IOException("Expected original levels missing");
    h.setName("Pogue property - combined working model");
    h.setProperty("propertyDesign.status","INCOMPLETE_COMBINED_WORKING_MODEL");
    h.setProperty("propertyDesign.confirmed","Jeremy confirmed basement, pool, pavilion and outdoor kitchen are very close to current layout on September 28, 2026. Main-floor layout matches blueprint; exterior framing 2x6; ceiling types in project notes.");
    h.setProperty("propertyDesign.scope","Entire property. Original objects retained. Blueprint main-floor geometry is a hidden comparison level, not a second story. Three missing basement floor surfaces added from existing model wall layout.");
    h.setProperty("propertyDesign.dimensions","Original model measurements are approximate. CHECK level is plan-derived. No field survey or property boundary has been supplied.");
    h.setProperty("propertyDesign.pending","Site address/survey and other buildings; finished wall layers; basement room identities and dimensions; ceiling profiles; roof construction; window elevations; outdoor sizes and levels.");
    for(Wall w:h.getWalls())w.setProperty("propertyDesign.source","Original manual model, approximate dimensions. Not corrected by blueprint comparison layer.");
    for(HomePieceOfFurniture f:h.getFurniture())f.setProperty("propertyDesign.source","Original manual model; retained geometry and placement");
    for(Room r:h.getRooms())r.setProperty("propertyDesign.source","Original manual model; retained floor geometry");
    // Native source has only the theater floor within most of the basement footprint.
    floor("Basement room A - use pending",196.0373f,196.642f,884.3773f,196.642f,884.3773f,694.4819f,196.0373f,694.4819f);
    floor("Basement room B - use pending",196.0373f,702.102f,873.395f,702.102f,873.395f,1108.502f,196.0373f,1108.502f);
    floor("Basement - room divisions to confirm",891.9973f,706.102f,1438.0972f,706.102f,1438.0972f,341.422f,2004.5171f,341.422f,2004.5171f,706.102f,2207.4805f,706.102f,2209.49f,1405.0354f,2210.2571f,1551.7319f,2197.4241f,2078.537f,1219.5242f,2078.537f,1232.3572f,1547.9219f,886.9173f,1547.9219f,886.9173f,1260f,1008.8373f,1260f,1008.8373f,853.51f,891.9973f,853.51f);
    Room theater=h.getRooms().get(36);theater.setName("Basement theater - existing layout");theater.setNameStyle(new TextStyle(24));theater.setAreaVisible(false);
    // Model-derived labels do not turn its dimensions into verified dimensions.
    h.getRooms().get(0).setName("Pool - approximate model outline");h.getRooms().get(0).setNameStyle(new TextStyle(24));h.getRooms().get(0).setAreaVisible(false);
    float dx=188.4173f,dy=189.02195f;
    Level check=new Level("CHECK - Blueprint main floor",main.getElevation(),0,274.32f);
    check.setProperty("propertyDesign.status","Hidden alternative at main-floor elevation, not an additional physical story. Enable for isolated comparison only.");
    check.setProperty("propertyDesign.alignment","Translated +188.4173 cm X, +189.02195 cm Y to the existing outer wall minimum. Rotation and scaling unchanged. Registration is provisional.");
    h.addLevel(check);
    BackgroundImage bg=draft.getSelectedLevel().getBackgroundImage();
    if(bg!=null)check.setBackgroundImage(new BackgroundImage(bg.getImage(),bg.getScaleDistance(),bg.getScaleDistanceXStart(),bg.getScaleDistanceYStart(),bg.getScaleDistanceXEnd(),bg.getScaleDistanceYEnd(),bg.getXOrigin()-dx,bg.getYOrigin()-dy,false));
    ArrayList<Selectable> items=new ArrayList<Selectable>();
    items.addAll(draft.getWalls());items.addAll(draft.getRooms());items.addAll(draft.getFurniture());items.addAll(draft.getPolylines());items.addAll(draft.getDimensionLines());items.addAll(draft.getLabels());
    for(Selectable item:Home.duplicate(items)) {
      item.move(dx,dy);
      if(item instanceof Wall){h.addWall((Wall)item);((Wall)item).setLevel(check);}
      else if(item instanceof Room){h.addRoom((Room)item);((Room)item).setLevel(check);}
      else if(item instanceof HomePieceOfFurniture){h.addPieceOfFurniture((HomePieceOfFurniture)item);((HomePieceOfFurniture)item).setLevel(check);}
      else if(item instanceof Polyline){h.addPolyline((Polyline)item);((Polyline)item).setLevel(check);}
      else if(item instanceof DimensionLine){h.addDimensionLine((DimensionLine)item);((DimensionLine)item).setLevel(check);}
      else if(item instanceof Label){h.addLabel((Label)item);((Label)item).setLevel(check);}
    }
    check.setViewable(false);
    ArrayList<Camera> cameras=new ArrayList<Camera>(h.getStoredCameras());
    Camera overview=camera("Property overview - approximate existing layout",7200,-4500,4100,2650,850,100);
    cameras.add(overview);cameras.add(camera("Front overview",6300,6200,4600,2650,850,100));
    h.setStoredCameras(cameras);h.getTopCamera().setCamera(overview);h.setCamera(h.getTopCamera());
    h.getCompass().setVisible(false);h.setSelectedLevel(main);h.getEnvironment().setAllLevelsVisible(true);h.setSelectedItems(Collections.emptyList());
    try(DefaultHomeOutputStream out=new DefaultHomeOutputStream(new FileOutputStream(a[2]),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())){out.writeHome(h);}
    Home reopened=new HomeFileRecorder().readHome(a[2]);
    if(reopened.getVersion()!=7400)throw new IOException("Expected format 7400, received "+reopened.getVersion());
    System.out.printf("COMBINED_SAVED version=%d levels=%d walls=%d rooms=%d furniture=%d comparison_hidden=%s%n",reopened.getVersion(),reopened.getLevels().size(),reopened.getWalls().size(),reopened.getRooms().size(),reopened.getFurniture().size(),!reopened.getLevels().stream().filter(l->l.getName().startsWith("CHECK -")).findFirst().get().isViewable());
  }
}
