import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.tools.URLContent;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

/** Integrate selected user-authored barn geometry, documented shed and site references. */
public class IntegrateSiteBuildings {
  static Home h; static Properties p; static File dir;
  static float v(String key){return Float.parseFloat(p.getProperty(key));}
  static float[][] xy(float[][] points,double cx,double cy,double dx,double dy,double angle){
    float[][] out=new float[points.length][2];double c=Math.cos(angle),s=Math.sin(angle);
    for(int i=0;i<points.length;i++){double x=points[i][0]-cx,y=points[i][1]-cy;out[i][0]=(float)(dx+c*x-s*y);out[i][1]=(float)(dy+s*x+c*y);}
    return out;
  }
  static float[][] barn(float[][] points){return xy(points,v("barnSourceX"),v("barnSourceY"),v("barnX"),v("barnY"),v("barnRotation"));}
  static float[][] shed(float[][] points){return xy(points,0,0,v("shedX"),v("shedY"),v("shedAngle"));}
  static float cm(double feet){return (float)(feet*30.48);}
  static Level level(String name,float elevation,float height){Level l=new Level(name,elevation,0,height);h.addLevel(l);return l;}
  static void label(String name,float x,float y,Level level,int color,int size){Label l=new Label(name,x,y);l.setColor(color);l.setStyle(new TextStyle(size));h.addLabel(l);l.setLevel(level);}
  static float[][] parse(String txt){String[] pts=txt.split(";");float[][] p=new float[pts.length][2];for(int i=0;i<p.length;i++){String[] pair=pts[i].split(",");p[i][0]=Float.parseFloat(pair[0]);p[i][1]=Float.parseFloat(pair[1]);}return p;}
  static boolean inBarn(float[][] pts){for(float[] q:pts)if(q[0]<17000||q[0]>20850||q[1]<10000||q[1]>13050)return false;return true;}
  static void provenance(HomeObject o, String source){o.setProperty("propertyDesign.source",source);}
  static HomePieceOfFurniture model(String name,File zip,String modelName,float w,float d,float z){
    try{return new HomePieceOfFurniture(new CatalogPieceOfFurniture(name,new URLContent(new File(dir,"roof-icon.png").toURI().toURL()),new URLContent(new URL("jar:"+zip.toURI().toURL()+"!/"+modelName)),w,d,z,false,false));}
    catch(Exception e){throw new RuntimeException(e);}
  }
  static void dimension(float[] a,float[] b,float offset,Level lev){DimensionLine d=new DimensionLine(a[0],a[1],b[0],b[1],offset);d.setLengthStyle(new TextStyle(40));h.addDimensionLine(d);d.setLevel(lev);}
  static void wallShed(Level lev,double x0,double y0,double x1,double y1,double h0,double h1){
    float[][] q=shed(new float[][]{{cm(x0),cm(y0)},{cm(x1),cm(y1)}});
    Wall w=new Wall(q[0][0],q[0][1],q[1][0],q[1][1],10,cm(h0));w.setHeightAtEnd(cm(h1));
    w.setLeftSideColor(0x9B9C9A);w.setRightSideColor(0x9B9C9A);w.setTopColor(0xD4D5D2);
    provenance(w,"Shed: documented 20x32 core and two 14x30 lean-tos. Wall thickness, lean-to height and opening sizes are provisional; original roof elevation estimated from LiDAR.");h.addWall(w);w.setLevel(lev);
  }
  static void floorShed(Level lev,String name,double x0,double y0,double x1,double y1){
    Room r=new Room(shed(new float[][]{{cm(x0),cm(y0)},{cm(x1),cm(y0)},{cm(x1),cm(y1)},{cm(x0),cm(y1)}}));
    r.setName(name);r.setNameStyle(new TextStyle(28));r.setAreaVisible(false);r.setCeilingVisible(false);r.setFloorColor(0xB6B4AF);h.addRoom(r);r.setLevel(lev);
  }
  public static void main(String[] a)throws Exception{
    h=new HomeFileRecorder().readHome(a[0]);Home source=new HomeFileRecorder().readHome(a[1]);dir=new File(a[2]);
    p=new Properties();try(InputStream in=new FileInputStream(new File(dir,"site.properties"))){p.load(in);}
    // Replace only generated terrain and contour data; all physical house objects remain intact.
    for(HomePieceOfFurniture f:new ArrayList<>(h.getFurniture()))if("registered_terrain".equals(f.getProperty("propertyDesign.role")))h.deletePieceOfFurniture(f);
    for(Polyline q:new ArrayList<>(h.getPolylines()))if("terrain_contour".equals(q.getProperty("propertyDesign.role")))h.deletePolyline(q);
    for(Label q:new ArrayList<>(h.getLabels()))if(q.getLevel()!=null&&q.getLevel().getName().startsWith("SITE - contours"))h.deleteLabel(q);
    Level terrainLevel=null,contourLevel=null;
    for(Level l:h.getLevels()){if(l.getName().startsWith("SITE - terrain"))terrainLevel=l;if(l.getName().startsWith("SITE - contours"))contourLevel=l;}
    Properties terrainProps=new Properties();try(InputStream in=new FileInputStream(new File(dir,"terrain.properties"))){terrainProps.load(in);}
    float[] vals=new float[6];String[] keys={"width","depth","height","x","y","elevation"};for(int i=0;i<6;i++)vals[i]=Float.parseFloat(terrainProps.getProperty(keys[i]));
    HomePieceOfFurniture terrain=model("Site terrain - LiDAR + Bing building-area aerial",new File(dir,"terrain-model.zip"),"terrain.obj",vals[0],vals[1],vals[2]);
    terrain.setX(vals[3]);terrain.setY(vals[4]);terrain.setElevation(vals[5]);terrain.setModelCenteredAtOrigin(false);terrain.setBackFaceShown(false);terrain.setShininess(0f);
    terrain.setWidthInPlan(vals[0]);terrain.setDepthInPlan(vals[1]);terrain.setHeightInPlan(vals[2]);
    terrain.setProperty("propertyDesign.role","registered_terrain");provenance(terrain,"KyFromAbove 2019-2020 bare-earth terrain; local building pads provisionally fitted. Bing/Vexcel imagery around buildings, acquisition date unexposed; KyFromAbove spring 2024 elsewhere.");
    h.addPieceOfFurniture(terrain);terrain.setLevel(terrainLevel);
    contourLevel.setName("SITE - contours (5 ft site / 2 ft buildings)");
    for(String line:Files.readAllLines(new File(dir,"contours.tsv").toPath())){
      String[] f=line.split("\t");float[][] points=parse(f[3]);boolean detail=f[2].equals("house");
      Polyline q=new Polyline(points);q.setColor(detail?0xF7D99B:0xF5EDC9);q.setThickness(detail?6:16);q.setVisibleIn3D(true);q.setElevation(Float.parseFloat(f[0]));
      q.setProperty("propertyDesign.role","terrain_contour");q.setProperty("propertyDesign.elevationNAVD88ft",f[1]);h.addPolyline(q);q.setLevel(contourLevel);
      if(points.length>35||detail)label(f[1]+" ft",points[points.length/2][0],points[points.length/2][1],contourLevel,0x634A24,detail?45:130);
    }
    Map<Level,Level> mapping=new HashMap<>();
    for(Level l:source.getLevels())if(Arrays.asList("main_floor","loft","roof","Level 5","mezzine").contains(l.getName())){
      String name=l.getName().equals("main_floor")?"BARN - main floor":l.getName().equals("Level 5")?"BARN - mezzanine landing":l.getName().equals("mezzine")?"BARN - mezzanine structure":"BARN - "+l.getName();
      Level target=new Level(name,v("barnElevation")+l.getElevation(),l.getFloorThickness(),l.getHeight());h.addLevel(target);mapping.put(l,target);
      provenance(target,"User selected building-v8.sh3d as the barn starting layout. Native geometry retained; placement registered to Bing aerial.");
    }
    ArrayList<Selectable> selected=new ArrayList<>();ArrayList<Level> oldLevels=new ArrayList<>();
    for(Wall w:source.getWalls())if(mapping.containsKey(w.getLevel())&&inBarn(w.getPoints())){selected.add(w);oldLevels.add(w.getLevel());}
    int[] roomIndices={1,2,3,4,15,16,17,18};for(int i:roomIndices){Room r=source.getRooms().get(i);selected.add(r);oldLevels.add(r.getLevel());}
    int skipped=0;
    for(HomePieceOfFurniture f:source.getFurniture()){
      boolean good=mapping.containsKey(f.getLevel())&&f.getX()>17500&&f.getX()<20850&&f.getY()>10000&&f.getY()<13000;
      // Source also contains unrelated buildings, landscaping and conceptual exterior additions.
      if(f.getName().equals("covered+walkway")||f.getName().equals("4x4x8 Treated Post")||(f.getLevel()!=null&&f.getLevel().getName().equals("roof")&&f.getName().equals("roof_bnl_notxt")&&f.getY()>12400))good=false;
      if(good){selected.add(f);oldLevels.add(f.getLevel());}else skipped++;
    }
    List<Selectable> copies=Home.duplicate(selected);int bw=0,br=0,bf=0;
    for(int i=0;i<copies.size();i++){
      Selectable o=copies.get(i);Level lev=mapping.get(oldLevels.get(i));HomeObject orig=(HomeObject)selected.get(i);
      provenance((HomeObject)o,"building-v8.sh3d, object "+orig.getId()+"; rigid XY placement into property coordinates. Native dimensions retained.");
      ((HomeObject)o).setProperty("propertyDesign.sourceObjectId",orig.getId());
      if(o instanceof Wall){Wall w=(Wall)o;float[][] q=barn(new float[][]{{w.getXStart(),w.getYStart()},{w.getXEnd(),w.getYEnd()}});w.setXStart(q[0][0]);w.setYStart(q[0][1]);w.setXEnd(q[1][0]);w.setYEnd(q[1][1]);h.addWall(w);w.setLevel(lev);bw++;}
      else if(o instanceof Room){Room r=(Room)o;r.setPoints(barn(r.getPoints()));h.addRoom(r);r.setLevel(lev);br++;}
      else if(o instanceof HomePieceOfFurniture){HomePieceOfFurniture f=(HomePieceOfFurniture)o;float[][] q=barn(new float[][]{{f.getX(),f.getY()}});f.setAngle(f.getAngle()+v("barnRotation"));f.setX(q[0][0]);f.setY(q[0][1]);h.addPieceOfFurniture(f);f.setLevel(lev);bf++;}
    }
    Level barnFloor=h.getLevels().stream().filter(l->l.getName().equals("BARN - main floor")).findFirst().get();
    label("BARN - documented 60 x 80 ft",v("barnX"),v("barnY")+1700,barnFloor,0x233F4A,48);
    float[][] footprint=barn(new float[][]{{18195.37f,10293.46f},{20541.98f,11011.44f},{19986.26f,12757.71f},{17653.84f,12043.78f}});
    Level slab=level("BARN - supporting floor reference",v("barnElevation")-1,0);
    Room base=new Room(footprint);base.setFloorColor(0xA7A59D);base.setCeilingVisible(false);base.setAreaVisible(false);
    provenance(base,"Provisional supporting floor immediately below retained native rooms. Fills uncovered parts of the barn footprint; surface material and floor construction are unverified.");h.addRoom(base);base.setLevel(slab);
    dimension(footprint[0],footprint[1],-140,barnFloor);dimension(footprint[1],footprint[2],-140,barnFloor);
    // Shed floor sizes follow the improvement log, not the inaccurate appraisal sketch.
    Level shedFloor=level("SHED - 20x32 core + two 14x30 lean-tos",v("shedElevation"),cm(9.4));
    provenance(shedFloor,"Feb 2018 and Feb 2024 improvement records. Approximate aerial placement and LiDAR-based original roof heights. Openings and lean-to heights need measurements.");
    floorShed(shedFloor,"Original shed 20 x 32 ft",-10,-16,10,16);floorShed(shedFloor,"Lean-to 14 x 30 ft",-24,-15,-10,15);floorShed(shedFloor,"Lean-to 14 x 30 ft",10,-15,24,15);
    for(double y:new double[]{-16,16}){wallShed(shedFloor,-10,y,0,y,9.4,11.25);wallShed(shedFloor,0,y,10,y,11.25,9.4);}
    for(double x:new double[]{-10,10})wallShed(shedFloor,x,-16,x,16,9.4,9.4);
    for(double y:new double[]{-15,15}){wallShed(shedFloor,-24,y,-10,y,7.067,9.4);wallShed(shedFloor,10,y,24,y,9.4,7.067);}
    wallShed(shedFloor,-24,-15,-24,15,7.067,7.067);wallShed(shedFloor,24,-15,24,15,7.067,7.067);
    Level shedRoof=level("SHED - roof (LiDAR/profile reference)",v("shedElevation"),0);
    for(String line:Files.readAllLines(new File(dir,"shed-roofs.tsv").toPath())){
      String[] f=line.split("\t");float[][] q=shed(new float[][]{{Float.parseFloat(f[1]),Float.parseFloat(f[2])}});
      HomePieceOfFurniture roof=model("Shed roof - "+f[0],new File(dir,f[0]+".zip"),"roof.obj",Float.parseFloat(f[4]),Float.parseFloat(f[5]),Float.parseFloat(f[6]));
      roof.setX(q[0][0]);roof.setY(q[0][1]);roof.setAngle(v("shedAngle"));roof.setElevation(Float.parseFloat(f[3]));roof.setBackFaceShown(false);h.addPieceOfFurniture(roof);roof.setLevel(shedRoof);
      provenance(roof,f[0].startsWith("original")?"Original shed roof height estimated from 2019-2020 LiDAR; plan dimensions from improvement record.":"Documented 14x30 lean-to footprint; 2:12 roof pitch used provisionally pending roof measurements.");
    }
    HomeDoorOrWindow garage=null,door=null;
    for(HomePieceOfFurniture f:source.getFurniture())if(f instanceof HomeDoorOrWindow){if(f.getName().equals("Garage door"))garage=(HomeDoorOrWindow)f;if(f.getName().equals("Emergency glass double door"))door=(HomeDoorOrWindow)f;}
    if(garage!=null)for(int side:new int[]{-1,1}){
      HomeDoorOrWindow g=(HomeDoorOrWindow)Home.duplicate(Collections.singletonList(garage)).get(0);g.setName("Shed garage opening - size to confirm");float[][] q=shed(new float[][]{{cm(side*17),cm(15)}});
      g.setWidth(cm(9));g.setHeight(cm(6.75));g.setDepth(18);g.setWidthInPlan(g.getWidth());g.setDepthInPlan(g.getDepth());g.setHeightInPlan(g.getHeight());g.setAngle(v("shedAngle")+(float)Math.PI);g.setX(q[0][0]);g.setY(q[0][1]);g.setElevation(0);h.addPieceOfFurniture(g);g.setLevel(shedFloor);provenance(g,"Approximate visible garage-opening location from appraisal photo; opening size provisional.");
    }
    if(door!=null){HomeDoorOrWindow d=(HomeDoorOrWindow)Home.duplicate(Collections.singletonList(door)).get(0);d.setName("Shed double entry - size to confirm");float[][] q=shed(new float[][]{{0,cm(16)}});d.setWidth(cm(6));d.setHeight(cm(7));d.setDepth(18);d.setWidthInPlan(d.getWidth());d.setDepthInPlan(d.getDepth());d.setHeightInPlan(d.getHeight());d.setX(q[0][0]);d.setY(q[0][1]);d.setAngle(v("shedAngle")+(float)Math.PI);d.setElevation(0);h.addPieceOfFurniture(d);d.setLevel(shedFloor);}
    float[][] sq=shed(new float[][]{{cm(-24),cm(-16)},{cm(24),cm(-16)},{cm(24),cm(16)},{cm(-24),cm(16)}});dimension(sq[0],sq[1],-160,shedFloor);dimension(sq[1],sq[2],-160,shedFloor);
    Level water=level("SITE - pond shorelines (aerial outlines)",0,0);
    for(String line:Files.readAllLines(new File(dir,"site-outlines.tsv").toPath())){String[] f=line.split("\t");float[][] q=parse(f[2]);Polyline poly=new Polyline(q);poly.setClosedPath(true);poly.setColor(Integer.parseInt(f[1],16));poly.setThickness(20);h.addPolyline(poly);poly.setLevel(water);label(f[0],q[0][0],q[0][1],water,0x267C9B,55);provenance(poly,"Bing aerial traced shoreline. 2D only: water elevations, bathymetry and post-2020 grading are unverified.");}
    Level storage=level("LOCATION CHECK - hay and bedding (confirmed sizes)",0,0);
    for(String line:Files.readAllLines(new File(dir,"storage-footprints.tsv").toPath())){String[] f=line.split("\t");float[][] q=parse(f[1]);Polyline poly=new Polyline(q);poly.setClosedPath(true);poly.setColor(0xB36118);poly.setThickness(16);poly.setDashStyle(Polyline.DashStyle.DASH);h.addPolyline(poly);poly.setLevel(storage);label(f[0],(q[0][0]+q[2][0])/2,(q[0][1]+q[2][1])/2,storage,0xA3591B,42);dimension(q[0],q[1],-110,storage);dimension(q[1],q[2],-110,storage);provenance(poly,"Jeremy confirmed footprint dimensions and southeast-of-barn direction. Position, spacing and orientation are provisional layout references. Both roofed; heights pending.");}
    Level planning=level("PLANNING - paddocks and riding ring",0,0);planning.setProperty("propertyDesign.status","Ready for proposed layouts after boundary, paddock count and riding-ring dimensions/use are established. No speculative fences or property line inserted.");
    h.setName("Pogue property - buildings and site planning");h.setProperty("propertyDesign.status","SITE_BUILDINGS_ADDED_WORKING_MODEL_INCOMPLETE");h.setProperty("propertyDesign.pending","Verified boundary; storage placement and roof heights; paddock/ring layout criteria; modern grading; house blueprint reconciliation and ceiling profiles.");
    h.setProperty("propertyDesign.imagery","Bing / Vexcel around buildings, acquisition date unexposed; KyFromAbove spring 2024 elsewhere. Terrain remains 2019-2020 with provisional building pads.");
    ArrayList<Camera> cams=new ArrayList<>(h.getStoredCameras());
    Camera site=IntegrateTerrain.camera("Site - house, barn and shed",7500,11200,12500,0,400,3450);
    Camera barns=IntegrateTerrain.camera("Site - barn and shed close",-8200,5900,7800,-2200,100,3600);
    Camera overhead=IntegrateTerrain.camera("Site - planning overview",5000,6500,23000,-400,250,3500);
    cams.add(site);cams.add(barns);cams.add(overhead);h.setStoredCameras(cams);h.getTopCamera().setCamera(site);h.setCamera(h.getTopCamera());
    h.setSelectedLevel(barnFloor);h.setSelectedItems(Collections.emptyList());h.getEnvironment().setAllLevelsVisible(true);
    try(DefaultHomeOutputStream out=new DefaultHomeOutputStream(new FileOutputStream(a[3]),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())){out.writeHome(h);}
    Home check=new HomeFileRecorder().readHome(a[3]);
    if(check.getWalls().size()!=h.getWalls().size()||check.getFurniture().size()!=h.getFurniture().size())throw new IOException("Native reopen mismatch");
    System.out.printf("SITE_SAVED levels=%d walls=%d rooms=%d furniture=%d barnWalls=%d barnRooms=%d barnFurniture=%d unrelatedSourceFurnitureExcluded=%d%n",check.getLevels().size(),check.getWalls().size(),check.getRooms().size(),check.getFurniture().size(),bw,br,bf,skipped);
  }
}

