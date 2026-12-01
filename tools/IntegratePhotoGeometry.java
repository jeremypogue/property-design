import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.tools.URLContent;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

/** Replace acknowledged placeholders with explicit photo-derived geometry. */
public class IntegratePhotoGeometry {
  static Home h;static ArrayList<String> changes=new ArrayList<>();
  static double barnCrossAxis(double x,double y){
    double rot=-.40566880,a=.2969200415;
    double xx=x+1848.72419588,yy=y+1535.96988965;
    double sx=Math.cos(rot)*xx+Math.sin(rot)*yy+19094.3625-18195.371;
    double sy=-Math.sin(rot)*xx+Math.cos(rot)*yy+11526.5975-10293.459;
    return (-Math.sin(a)*sx+Math.cos(a)*sy)/30.48;
  }
  static float roofLimit(double v,float previous){
    // Clip source upper walls only where they protrude through the documented
    // roof. Preserve their plan positions and every wall already below it.
    double top=(v<15.05?10+v/6:v>45.06?10+(60.11-v)/6:14+(15.005-Math.abs(v-30.055))/4)*30.48-304.8-3;
    return (float)Math.max(0,Math.min(previous,top));
  }
  static void change(HomeObject o,String action,String detail){
    o.setProperty("propertyDesign.geometryRevision","2026-09-29 photo reconstruction");
    changes.add(o.getId()+"\t"+action+"\t"+detail);
  }
  public static void main(String[] a)throws Exception{
    h=new HomeFileRecorder().readHome(a[0]);File dir=new File(a[1]);
    Level base=h.getLevels().stream().filter(l->l.getName().equals("basement")).findFirst().get();
    Level barn=h.getLevels().stream().filter(l->l.getName().equals("BARN - main floor")).findFirst().get();
    Level pool=new Level("POOL - photo-built pavilions and raised spa",base.getElevation(),0,400);h.addLevel(pool);
    Level barnExterior=new Level("BARN - photo-built roof and entrance porch",barn.getElevation(),0,0);h.addLevel(barnExterior);
    Level storage=new Level("STORAGE - roofed size studies / placement provisional",0,0,0);h.addLevel(storage);
    Level archive=new Level("ARCHIVE - replaced pool fence and spa walls",base.getElevation(),0,0);archive.setViewable(false);archive.setVisible(false);h.addLevel(archive);
    Map<String,Level> levels=new HashMap<>();levels.put("pool",pool);levels.put("barn",barnExterior);levels.put("storage",storage);
    Set<String> oldFrames=new HashSet<>(Arrays.asList("pieceOfFurniture-901cb085-12e6-4d8b-a6d5-809d18d8e5ee","pieceOfFurniture-2fba56b3-5ef6-4789-8626-3c43d37bea9e","pieceOfFurniture-8715653a-c126-42d5-932c-3467a93bbe15"));
    for(HomePieceOfFurniture f:h.getFurniture()){
      if("registered_terrain".equals(f.getProperty("propertyDesign.role")))f.setModelCenteredAtOrigin(false);
      boolean barnRoof=f.getLevel()!=null&&f.getLevel().getName().startsWith("BARN -")&&(f.getName().equals("roof_bnl_notxt")||f.getName().equals("roof1"));
      if(oldFrames.contains(f.getId())||barnRoof){f.setVisible(false);change(f,"hidden-original",barnRoof?"Superseded by continuous documented roof geometry":"Superseded by roofed photo-derived pavilion components");}
    }
    Set<String> walls=new HashSet<>(Arrays.asList("wall-b1ea067f-07c6-46c6-99d3-9a16dc7b2ca6","wall-1abce046-e73a-4699-bed9-d2bea58493f6","wall-ea63ef36-23e2-4a31-b1a0-d9e89d413434","wall-ca0522f5-2fff-4638-9994-bbf7e713e9e5","wall-77b5b09a-011c-4318-8382-c8d286b60d91","wall-01efe013-59c8-4473-aae0-334c25315ee2","wall-034b15a2-e560-47ff-9004-00cea5014391"));
    for(Wall w:h.getWalls())if(walls.contains(w.getId())){w.setLevel(archive);change(w,"archived-original","Original geometry retained on hidden level at the same elevation; replaced by detailed fence or spa shell");}
    for(Wall w:h.getWalls())if(w.getLevel()!=null&&w.getLevel().getName().equals("BARN - loft")){
      float oldStart=w.getHeight(),oldEnd=w.getHeightAtEnd()==null?oldStart:w.getHeightAtEnd();
      float start=roofLimit(barnCrossAxis(w.getXStart(),w.getYStart()),oldStart);
      float end=roofLimit(barnCrossAxis(w.getXEnd(),w.getYEnd()),oldEnd);
      if(start!=oldStart||end!=oldEnd){
        w.setProperty("propertyDesign.originalHeightCm",oldStart+","+oldEnd);
        w.setHeight(start);w.setHeightAtEnd(end);
        change(w,"roof-clearance-height","Upper wall tops lowered where required to clear documented roof pitches; plan positions retained. Original endpoint heights cm: "+oldStart+","+oldEnd);
      }
    }
    for(Room r:h.getRooms())if(r.getId().equals("room-f4c73865-77ca-411f-9271-5e7c6989e037")){
      r.setFloorVisible(false);r.setName("ARCHIVE - old low spa surface");change(r,"hidden-original-surface","Superseded by raised spa water and spillover");
    }
    int added=0;
    for(String line:Files.readAllLines(new File(dir,"components.tsv").toPath())){
      String[] f=line.split("\t");String key=f[0];
      HomePieceOfFurniture piece=new HomePieceOfFurniture(new CatalogPieceOfFurniture(f[1],new URLContent(new File("output/site-assets/roof-icon.png").toURI().toURL()),new URLContent(new URL("jar:"+new File(dir,key+".zip").toURI().toURL()+"!/model.obj")),Float.parseFloat(f[6]),Float.parseFloat(f[7]),Float.parseFloat(f[8]),false,false));
      piece.setX(Float.parseFloat(f[3]));piece.setY(Float.parseFloat(f[4]));piece.setElevation(Float.parseFloat(f[5]));
      piece.setWidthInPlan(piece.getWidth());piece.setDepthInPlan(piece.getDepth());piece.setHeightInPlan(piece.getHeight());
      piece.setBackFaceShown(false);piece.setMovable(false);piece.setDescription(f[9]+"\n"+f[10]);
      piece.setProperty("propertyDesign.componentKey",key);piece.setProperty("propertyDesign.source",f[9]);piece.setProperty("propertyDesign.accuracy",f[10]);
      h.addPieceOfFurniture(piece);piece.setLevel(levels.get(f[2]));change(piece,"added-geometry",f[1]);added++;
    }
    ArrayList<Camera> views=new ArrayList<>(h.getStoredCameras());
    Camera poolView=IntegrateTerrain.camera("PHOTO UPDATE - pool and roofed pavilions",2250,2450,4500,3850,1100,3400);
    Camera barnView=IntegrateTerrain.camera("PHOTO UPDATE - barn entrance and metal roofs",-2850,-6900,5350,-1850,-1700,3750);
    Camera storageView=IntegrateTerrain.camera("PHOTO UPDATE - barn and roofed storage studies",-7000,-10000,8300,-2900,-2800,3650);
    views.add(poolView);views.add(barnView);views.add(storageView);h.setStoredCameras(views);
    h.getTopCamera().setCamera(poolView);h.setCamera(h.getTopCamera());h.setSelectedLevel(pool);h.setSelectedItems(Collections.emptyList());
    h.getEnvironment().setAllLevelsVisible(true);
    h.setName("Pogue property - photo geometry reconstruction");
    h.setProperty("propertyDesign.currentRevision","2026-09-29 actual geometry reconstruction: roofed pavilions, raised spa/spillway, stone bases, fence, barn roofs/porch, roofed storage size studies");
    h.setProperty("propertyDesign.poolPhotoStatus","PHOTO_GEOMETRY_RECONSTRUCTED_DIMENSIONS_PARTLY_PROVISIONAL");
    h.setProperty("propertyDesign.poolPhotoPending","Exact pavilion dimensions, roof junctions, water levels and pool/spa dimensions; detailed furniture, lighting and water jets. Current components are photo-derived approximations anchored to existing layout.");
    h.setProperty("propertyDesign.photoReviewPending","House blueprint substitution and ceilings remain incomplete. Barn exact porch dimensions, stall count/partitions and openings remain to reconcile. Roofed storage placements/heights are provisional. Modern grading and surveyed boundaries unresolved.");
    try(DefaultHomeOutputStream out=new DefaultHomeOutputStream(new FileOutputStream(a[2]),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())){out.writeHome(h);}
    Home check=new HomeFileRecorder().readHome(a[2]);
    if(check.getFurniture().size()!=h.getFurniture().size()||check.getLevels().size()!=h.getLevels().size())throw new IOException("Native reopen mismatch");
    try(PrintWriter out=new PrintWriter(a[3])){out.println("object_id\taction\tdetail");for(String s:changes)out.println(s);}
    System.out.printf("Saved and natively reopened: %d new geometry components; %d change records; %d levels; %d furniture objects.%n",added,changes.size(),check.getLevels().size(),check.getFurniture().size());
    System.exit(0);
  }
}
