import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.tools.URLContent;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

/** Add registered terrain to a copy. Existing physical dimensions remain unchanged. */
public class IntegrateTerrain {
  static float value(Properties p,String k){return Float.parseFloat(p.getProperty(k));}
  static Camera camera(String name,float x,float y,float z,float tx,float ty,float tz){
    Camera c=new Camera(x,y,z,(float)Math.atan2(x-tx,ty-y),(float)Math.atan2(z-tz,Math.hypot(x-tx,y-ty)),(float)Math.toRadians(51));
    c.setName(name);return c;
  }
  public static void main(String[] a)throws Exception{
    Home h=new HomeFileRecorder().readHome(a[0]);
    File dir=new File(a[1]);Properties p=new Properties();
    try(InputStream in=new FileInputStream(new File(dir,"terrain.properties"))){p.load(in);}
    float shift=value(p,"shift");
    for(Level l:new ArrayList<Level>(h.getLevels())){
      l.setProperty("propertyDesign.originalElevationCm",Float.toString(l.getElevation()));
      l.setElevation(l.getElevation()+shift);
    }
    int hiddenFloors=0;
    for(Room r:h.getRooms()){
      if(r.getLevel()!=null&&r.getLevel().getName().startsWith("landscape")){
        r.setProperty("propertyDesign.previousFloorVisible",Boolean.toString(r.isFloorVisible()));
        r.setFloorVisible(false);hiddenFloors++;
        r.setProperty("propertyDesign.terrainChange","Original flat landscape surface hidden; registered terrain supplies ground. Outline preserved.");
      }
    }
    Level ground=new Level("SITE - terrain (2019-20; local pads provisional)",0,0,0);
    h.addLevel(ground);
    ground.setProperty("propertyDesign.source","KyFromAbove 2019-2020 LiDAR, 2024 aerial; full rectangular study area, not parcel boundary.");
    URLContent model=new URLContent(new URL("jar:"+new File(dir,"terrain-model.zip").toURI().toURL()+"!/terrain.obj"));
    URLContent icon=new URLContent(new File(dir,"terrain-icon.png").toURI().toURL());
    HomePieceOfFurniture terrain=new HomePieceOfFurniture(new CatalogPieceOfFurniture(
      "Site terrain - LiDAR slopes + aerial",icon,model,value(p,"width"),value(p,"depth"),value(p,"height"),false,false));
    terrain.setX(value(p,"x"));terrain.setY(value(p,"y"));terrain.setElevation(value(p,"elevation"));
    terrain.setWidthInPlan(terrain.getWidth());terrain.setDepthInPlan(terrain.getDepth());terrain.setHeightInPlan(terrain.getHeight());
    terrain.setAngle(0);terrain.setModelCenteredAtOrigin(false);terrain.setBackFaceShown(false);
    terrain.setShininess(0f);terrain.setNameVisible(false);terrain.setCreator("KyFromAbove / property-design terrain registration");
    terrain.setDescription("True-scale public terrain. 2 ft mesh near house, 8 ft elsewhere. Model Z=0 is 450 ft NAVD88. Approximate local pads fitted below existing floor surfaces; broad terrain unchanged.");
    terrain.setProperty("propertyDesign.role","registered_terrain");
    h.addPieceOfFurniture(terrain);terrain.setLevel(ground);

    Level contours=new Level("SITE - contours (5 ft site / 2 ft house)",0,0,0);h.addLevel(contours);
    int count=0,labels=0;
    for(String line:Files.readAllLines(new File(dir,"contours.tsv").toPath())){
      String[] fields=line.split("\t");String[] points=fields[3].split(";");float[][] xy=new float[points.length][2];
      for(int i=0;i<xy.length;i++){String[] pair=points[i].split(",");xy[i][0]=Float.parseFloat(pair[0]);xy[i][1]=Float.parseFloat(pair[1]);}
      boolean detail=fields[2].equals("house");
      Polyline c=new Polyline(xy);c.setColor(detail?0xF7D99B:0xF5EDC9);c.setThickness(detail?6:16);
      c.setVisibleIn3D(true);c.setElevation(Float.parseFloat(fields[0]));
      c.setProperty("propertyDesign.elevationNAVD88ft",fields[1]);c.setProperty("propertyDesign.role","terrain_contour");
      h.addPolyline(c);c.setLevel(contours);count++;
      // Text remains in the editable plan; 3D contour lines carry their real elevation.
      if(xy.length>35||detail){
        int n=xy.length/2;Label label=new Label(fields[1]+" ft",xy[n][0],xy[n][1]);
        label.setColor(0x634A24);label.setStyle(new TextStyle(detail?45:130));
        label.setElevation(c.getElevation());h.addLabel(label);label.setLevel(contours);labels++;
      }
    }
    h.setName("Pogue property - terrain and contours");
    h.setProperty("propertyDesign.status","TERRAIN_INTEGRATED_PROVISIONAL_REGISTRATION_AND_PAD_GRADING");
    h.setProperty("propertyDesign.terrainDatum","NAVD88 feet; new model elevation 0 = 450 ft. Original model zero provisionally = 557 ft. Main floor approximately 566 ft. Not a surveyed floor elevation.");
    h.setProperty("propertyDesign.terrainSource","KyFromAbove 2019-2020 bare earth; 2024 aerial; EPSG3089. Acquisition age may omit later grading.");
    h.setProperty("propertyDesign.terrainScope","2800 by 2800 ft vicinity including neighboring land. No parcel boundary inferred. Model units cm, vertical exaggeration 1.");
    h.setProperty("propertyDesign.terrainFit","Rigid aerial roof registration, no resizing of house or outdoor objects. Original relative elevations retained. Local ground fitted 0.18 ft below modeled floors with 5 ft transition; provisional, not surveyed.");
    h.setProperty("propertyDesign.pending","Measured floor/pool/retaining wall elevations and post-2020 grading; parcel survey; other building geometry; ceiling profiles; final blueprint reconciliation.");
    h.getCompass().setLatitude((float)Math.toRadians(37.006917575843));h.getCompass().setLongitude((float)Math.toRadians(-87.314513450169));
    h.getCompass().setTimeZone("America/Chicago");h.getCompass().setNorthDirection(-value(p,"rotation"));
    h.getCompass().setVisible(false);
    h.getEnvironment().setAllLevelsVisible(true);
    h.getEnvironment().setGroundColor(0x7B806B);h.getEnvironment().setSkyColor(0xDFEAF0);h.getEnvironment().setLightColor(0xB8B8B8);
    ArrayList<Camera> cameras=new ArrayList<Camera>();
    for(Camera old:h.getStoredCameras()){Camera c=old.clone();c.setZ(c.getZ()+shift);cameras.add(c);}
    Camera close=camera("Terrain - house and pool",8300,-6300,shift+5100,2300,850,shift+80);
    cameras.add(close);
    cameras.add(camera("Terrain - house front",-3500,6600,shift+4200,2100,1050,shift+100));
    cameras.add(camera("Terrain - wider house area",15500,-17500,shift+12500,2200,400,shift-200));
    cameras.add(camera("Terrain - full study area, not parcel boundary",98000,-100000,95000,0,0,2000));
    h.setStoredCameras(cameras);h.getTopCamera().setCamera(close);h.setCamera(h.getTopCamera());
    h.getObserverCamera().setZ(h.getObserverCamera().getZ()+shift);
    h.setSelectedItems(Collections.emptyList());
    try(DefaultHomeOutputStream out=new DefaultHomeOutputStream(new FileOutputStream(a[2]),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())){out.writeHome(h);}
    Home check=new HomeFileRecorder().readHome(a[2]);
    if(check.getVersion()!=7400||check.getFurniture().size()!=h.getFurniture().size()||check.getPolylines().size()!=h.getPolylines().size())throw new IOException("Reopen mismatch");
    System.out.printf("TERRAIN_SAVED version=%d levels=%d walls=%d rooms=%d furniture=%d contoursAdded=%d labelsAdded=%d originalLandscapeFloorsHidden=%d shiftCm=%.6f%n",check.getVersion(),check.getLevels().size(),check.getWalls().size(),check.getRooms().size(),check.getFurniture().size(),count,labels,hiddenFloors,shift);
  }
}
