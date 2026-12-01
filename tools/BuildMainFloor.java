import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import java.io.*;
import java.util.*;

/** First main-floor geometry draft. Coordinates are blueprint inches, not field measurements. */
public class BuildMainFloor {
  static final float IN=2.54f, HEIGHT=108f; // Plan's 9-foot room height, used only as a draft wall body.
  static Home home;
  static Level level;
  static HomeDoorOrWindow frame;
  static float cm(double in) {return (float)(in*IN);}
  static float[][] pts(double... coordinates) {
    float[][] p=new float[coordinates.length/2][2];
    for(int i=0;i<p.length;i++){p[i][0]=cm(coordinates[i*2]);p[i][1]=cm(coordinates[i*2+1]);}
    return p;
  }
  static Wall wall(String id,double x1,double y1,double x2,double y2,double thickness,String status) {
    Wall w=new Wall(cm(x1),cm(y1),cm(x2),cm(y2),cm(thickness),cm(HEIGHT));
    w.setLeftSideColor(0xE5E1D9);w.setRightSideColor(0xE5E1D9);w.setTopColor(0xA29C93);
    w.setProperty("propertyDesign.id",id);w.setProperty("propertyDesign.source","Pogue_finals_v2.pdf page 3, vector coordinates and printed dimensions");
    w.setProperty("propertyDesign.thicknessStatus",status);
    w.setProperty("propertyDesign.heightStatus","Draft 9-foot wall body from plan room labels. Vault, tray, clipped profiles and actual wall tops pending.");
    home.addWall(w);w.setLevel(level);return w;
  }
  static void label(String text,double x,double y,int color,double size) {
    Label l=new Label(text,cm(x),cm(y));l.setColor(color);l.setStyle(new TextStyle(cm(size)));home.addLabel(l);l.setLevel(level);
  }
  static void room(String name,String ceiling,int color,double... coordinates) {
    Room r=new Room(pts(coordinates));r.setName(name);r.setNameStyle(new TextStyle(cm(9)));r.setNameXOffset(0);r.setNameYOffset(0);
    r.setFloorColor(color);r.setAreaVisible(false);r.setCeilingVisible(false);
    r.setProperty("propertyDesign.ceiling",ceiling);
    r.setProperty("propertyDesign.status","Plan-derived zoning draft. Finished wall surfaces and floor elevations pending; floor colors are display aids.");
    home.addRoom(r);r.setLevel(level);
  }
  static void door(String code,double x,double y,double width,double height,double angle,double thickness) {
    HomeDoorOrWindow d=(HomeDoorOrWindow)Home.duplicate(Collections.singletonList(frame)).get(0);
    d.setName(code+" - nominal opening");d.setWidth(cm(width));d.setHeight(cm(height));d.setDepth(cm(thickness));
    d.setWidthInPlan(cm(width));d.setDepthInPlan(cm(thickness));d.setHeightInPlan(cm(height));
    d.setX(cm(x));d.setY(cm(y));d.setElevation(0);d.setAngle((float)Math.toRadians(angle));d.setModelMirrored(false);
    d.setWallWidth(1);d.setWallHeight(1);d.setWallLeft(0);d.setWallTop(0);d.setWallDistance(0);d.setWallThickness(1);
    d.setWallCutOutOnBothSides(true);d.setCutOutShape("M0,0 v1 h1 v-1 z");d.setSashes(new Sash[0]);
    d.setNameVisible(false);d.setColor(0xC9C1B3);
    d.setProperty("propertyDesign.source","Page 3 door schedule; location from plan vector opening endpoints");
    d.setProperty("propertyDesign.status","Opening placeholder. Door leaves, swings, trim, and slab elevation differences pending.");
    home.addPieceOfFurniture(d);d.setLevel(level);d.setBoundToWall(true);
  }
  static void poly(String kind,int color,boolean closed,double... coordinates) {
    Polyline p=new Polyline(pts(coordinates));p.setColor(color);p.setThickness(cm(1.3));p.setClosedPath(closed);p.setVisibleIn3D(false);
    p.setProperty("propertyDesign.kind",kind);home.addPolyline(p);p.setLevel(level);
  }
  static void window(String code,double x,double y,double width,double height,boolean vertical) {
    double t=5.5;
    if(vertical) poly("window-plan-marker",0x1A839F,true,x-t/2,y-width/2,x+t/2,y-width/2,x+t/2,y+width/2,x-t/2,y+width/2);
    else poly("window-plan-marker",0x1A839F,true,x-width/2,y-t/2,x+width/2,y-t/2,x+width/2,y+t/2,x-width/2,y+t/2);
    Polyline p=home.getPolylines().get(home.getPolylines().size()-1);
    p.setProperty("propertyDesign.windowCode",code);p.setProperty("propertyDesign.nominalWidthIn",Double.toString(width));
    p.setProperty("propertyDesign.nominalHeightIn",Double.toString(height));
    p.setProperty("propertyDesign.status","2D window marker only. Sill/header elevation and stacked transom relationships require verification before a 3D opening is cut.");
  }
  public static void main(String[] args) throws Exception {
    Home source=new HomeFileRecorder().readHome(args[0]);
    for(HomePieceOfFurniture p:source.getFurniture()) if(p instanceof HomeDoorOrWindow && p.getName().equals("Door frame")) frame=(HomeDoorOrWindow)p;
    if(frame==null) throw new IOException("Original door-frame asset missing");
    Home ref=new HomeFileRecorder().readHome(args[1]);
    home=new Home(cm(HEIGHT));home.setName("Pogue house - main floor geometry draft");
    level=new Level("Main floor - geometry draft",0,0,cm(HEIGHT));home.addLevel(level);home.setSelectedLevel(level);
    BackgroundImage bg=ref.getLevels().get(0).getBackgroundImage();
    level.setBackgroundImage(new BackgroundImage(bg.getImage(),bg.getScaleDistance(),bg.getScaleDistanceXStart(),bg.getScaleDistanceYStart(),bg.getScaleDistanceXEnd(),bg.getScaleDistanceYEnd(),bg.getXOrigin(),bg.getYOrigin(),false));
    home.getCompass().setVisible(false);
    home.setProperty("propertyDesign.status","INCOMPLETE_MAIN_FLOOR_GEOMETRY_DRAFT");
    home.setProperty("propertyDesign.confirmed","User: main-floor layout matches blueprint; central FAMILY is living room; exterior framing 2x6; ceiling types recorded in PROJECT_NOTES.md");
    home.setProperty("propertyDesign.origin","Upper-left original main-floor overall dimension datum. Main floor reference elevation 0, not site elevation.");
    home.setProperty("propertyDesign.pending","Finished wall layers; interior framing; window sill heights; exact ceiling profiles; garage/porch elevations; stairs; roof; basement; outdoors; site.");
    // Exterior stud centerline is offset 2.75 inches inward from the printed outer dimension datums.
    // This explicitly preserves the documented footprint while representing 5.5-inch studs, with no finish layers.
    double[][] ring={{2.75,2.75},{271.25,2.75},{271.25,201.75},{582.75,201.75},{582.75,177.75},{629.25,177.75},{629.25,201.75},{959.25,201.75},{959.25,532.25},{797.25,532.25},{797.25,622.25},{662.75,622.25},{662.75,544.25},{549.25,544.25},{549.25,622.25},{414.75,622.25},{414.75,532.25},{271.25,532.25},{271.25,771.25},{132.75,771.25},{132.75,747.25},{2.75,747.25}};
    ArrayList<Wall> exterior=new ArrayList<>();
    for(int i=0;i<ring.length;i++){double[] a=ring[i],b=ring[(i+1)%ring.length];exterior.add(wall("exterior-"+(i+1),a[0],a[1],b[0],b[1],5.5,"Confirmed 2x6 framing, standard dressed depth 5.5 inches. Finish layers excluded. Outside dimension datum preserved as a modeling convention."));}
    for(int i=0;i<exterior.size();i++){exterior.get(i).setWallAtStart(exterior.get((i+exterior.size()-1)%exterior.size()));exterior.get(i).setWallAtEnd(exterior.get((i+1)%exterior.size()));}
    double[][] inside={
      {2.75,201,271.25,201,4},{127,201,127,360,4},
      {212,201,212,290,4},{188,290,212,290,4},{188,290,188,360,4},
      {212,247,350,247,4},{272,247,272,532.25,4},{320,249,320,423,4},{272,421,320,421,4},
      {2.75,360,272,360,4},{272,475,552.48,475,4},{336,475,336,532.25,4},
      {414,475,414,532.25,4},{550.48,475,550.48,544.25,4},{662,475,662,544.25,4},
      {662,476,812,476,6},{798,479,798,532.25,4},
      {717,201.75,717,373,4},{717,405,717,476,4},
      {717,367,959.25,367,4},{865,201.75,865,367,4},{865,266,959.25,266,6},
      {865,321,959.25,321,4},{812,367,812,476,4},{717,411,812,411,4},
      {81.56,282,127,282,4}
    };
    for(int i=0;i<inside.length;i++){double[] a=inside[i];wall("interior-"+(i+1),a[0],a[1],a[2],a[3],a[4],"Thickness traced from plan wall core. Actual interior framing and finished thickness unconfirmed.");}
    door("D12",271.25,139,60,80,90,5.5);door("D05",271.25,746,32,80,90,5.5);
    door("D11",2.75,456,108,84,90,5.5);door("D02",2.75,630,192,84,90,5.5);
    door("D13",606,544.25,60,96,0,5.5);door("D10-rear",538,201.75,36,80,0,5.5);
    door("D15-master-bath",105.52,201,30,80,0,4);door("D15-master-closet",168,201,30,80,0,4);
    door("D09-master-entry",243.8,201,36,80,0,4);door("D07",249.36,247,32,80,0,4);
    door("D06",250,360,32,80,0,4);door("D16",297.46,421,32,80,0,4);
    door("D15-powder",293.8,475,30,80,0,4);door("D09-pantry",371.96,475,36,80,0,4);
    door("D14",519.16,475,48,80,0,4);door("D10-front-room",687.6,476,36,80,0,6);
    door("D04-bedroom3",779.88,367,30,80,0,4);door("D03-closet2",912.48,367,28,80,0,4);
    door("D03-bath3",865,222,28,80,90,4);door("D03-closet3",865,301.52,28,80,90,4);
    door("D04-bedroom2",812,389,30,80,90,4);door("D03-bath2-bedroom",812,433.52,28,80,90,4);
    door("D03-bath2-hall",790.92,411,28,80,0,4);
    window("W04",70,2.75,36,54,false);window("W04",204,2.75,36,54,false);
    window("W04",2.75,34,36,54,true);window("W04",2.75,170,36,54,true);window("W06",2.75,326,48,48,true);
    window("W04",271.25,43,36,54,true);
    for(double x:new double[]{384,420,456,773,809}) window("W04",x,201.75,36,54,false);
    window("W05",674,201.75,36,62,false);window("W01",910,201.75,24,38,false);
    window("W02",370,532.25,32,62,false);
    for(double x:new double[]{466,498,714,746}) window("W02",x,622.25,32,62,false);
    for(double x:new double[]{863,895}) window("W02",x,532.25,32,62,false);
    window("W03",65,747.25,32,64,false);
    for(double x:new double[]{186,218}) window("W02",x,771.25,32,62,false);
    // Upper units share their lower opening's position; kept as metadata-only markers until elevations are known.
    window("W07-upper",482,622.25,64,12,false);window("W07-upper",730,622.25,64,12,false);
    window("W08-upper",674,201.75,36,30,false);window("D08-upper",538,201.75,36,30,false);
    int wood=0xE8DDC8,tile=0xDDDCD5,utility=0xD1D5D4;
    room("Master bedroom","Vaulted; peak and slope pending",wood,5.5,5.5,268.5,5.5,268.5,199,5.5,199);
    room("Master bath","Plan 9-foot ceiling",tile,5.5,203,125,203,125,358,5.5,358);
    room("Master closet","Height pending",wood,129,203,210,203,210,288,186,288,186,358,129,358);
    room("Laundry","Plan 9-foot ceiling",tile,214,249,270,249,270,358,190,358,190,292,214,292);
    room("Passage","Height pending",wood,214,203,268.5,203,268.5,245,214,245);
    room("Garage","Ceiling and slab elevation pending",utility,5.5,362,270,362,270,529.5,268.5,529.5,268.5,768.5,135.5,768.5,135.5,744.5,5.5,744.5);
    room("Kitchen","Clipped ceiling; geometry pending",wood,274,203,474,203,474,473,274,473,274,425,322,425,322,249,274,249);
    room("Living room (plan FAMILY)","High vaulted ceiling; peak and slopes pending",wood,474,204.5,715,204.5,715,473,474,473);
    room("Powder bath","Plan 9-foot ceiling",tile,274,477,334,477,334,529.5,274,529.5);
    room("Pantry","Height pending",wood,338,477,412,477,412,529.5,338,529.5);
    room("Dining room","Tray ceiling; step geometry pending",wood,416,477,548.48,477,548.48,541.5,546.5,541.5,546.5,619.5,417.5,619.5,417.5,529.5,416,529.5);
    room("Entry","Plan 9-foot ceiling",wood,552.48,475,660,475,660,541.5,552.48,541.5);
    room("Front room (plan LIVING)","Plan tray ceiling; profile pending",wood,664,479,796,479,796,529.5,794.5,529.5,794.5,619.5,665.5,619.5,665.5,541.5,664,541.5);
    room("Bedroom 3","Plan 9-foot ceiling",wood,719,204.5,863,204.5,863,365,719,365);
    room("Bath 3","Plan 9-foot ceiling",tile,867,204.5,956.5,204.5,956.5,263,867,263);
    room("Closet 3","Height pending",wood,867,269,956.5,269,956.5,319,867,319);
    room("Closet 2","Height pending",wood,867,323,956.5,323,956.5,365,867,365);
    room("Hall","Height pending",wood,719,369,810,369,810,409,719,409);
    room("Bath 2","Plan 9-foot ceiling",tile,719,413,810,413,810,473,719,473);
    room("Bedroom 2","Plan 9-foot ceiling",wood,814,369,956.5,369,956.5,529.5,800,529.5,800,479,814,479);
    poly("rear-porch-reference",0x729B86,true,493,57,719,57,719,199,632,199,632,175,580,175,580,199,493,199);
    poly("front-porch-reference",0x729B86,true,552,547,660,547,660,625,800,625,800,697,412,697,412,625,552,625);
    poly("stairwell-reference",0x729B86,true,274,249,318,249,318,419,274,419);
    label("Rear porch - construction pending",606,119,0x52745F,8);
    label("Front porch - elevations pending",606,673,0x52745F,8);
    label("Stairs",296,335,0x52745F,7);
    label("MAIN FLOOR GEOMETRY DRAFT",481,-115,0x193949,16);
    label("Plan dimensions + confirmed 2x6 exterior framing | ceilings, finishes and window heights pending",481,-94,0x754B2B,8);
    DimensionLine dx=new DimensionLine(0,0,cm(962),0,cm(-50));home.addDimensionLine(dx);dx.setLevel(level);
    DimensionLine dy=new DimensionLine(0,0,0,cm(774),cm(48));home.addDimensionLine(dy);dy.setLevel(level);
    home.getEnvironment().setGroundColor(0xEEECE7);home.getEnvironment().setSkyColor(0xD7E6ED);
    home.getEnvironment().setLightColor(0xD0D0D0);home.getEnvironment().setCeillingLightColor(0);
    Camera camera=home.getTopCamera();camera.setX(cm(481));camera.setY(cm(1370));camera.setZ(cm(1020));camera.setYaw((float)Math.PI);camera.setPitch((float)Math.toRadians(45));camera.setFieldOfView((float)Math.toRadians(54));home.setCamera(camera);
    home.setProperty("com.eteks.sweethome3d.SweetHome3D.PlanScale","0.42");
    File output=new File(args[2]);output.getParentFile().mkdirs();
    try(DefaultHomeOutputStream stream=new DefaultHomeOutputStream(new FileOutputStream(output),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())) {stream.writeHome(home);}
    Home check=new HomeFileRecorder().readHome(output.getAbsolutePath());
    if(check.getWalls().size()!=home.getWalls().size() || check.getRooms().size()!=home.getRooms().size() || check.getFurniture().size()!=home.getFurniture().size()) throw new IOException("Saved geometry count mismatch");
    double minx=Double.POSITIVE_INFINITY,miny=minx,maxx=Double.NEGATIVE_INFINITY,maxy=maxx;
    int outer=0;
    for(Wall w:check.getWalls()) if(w.getProperty("propertyDesign.id").startsWith("exterior-")) {
      outer++;if(Math.abs(w.getThickness()-cm(5.5))>0.001) throw new IOException("Exterior framing depth mismatch");
      for(float[] p:w.getPoints()){minx=Math.min(minx,p[0]);miny=Math.min(miny,p[1]);maxx=Math.max(maxx,p[0]);maxy=Math.max(maxy,p[1]);}
      if(w.getWallAtStart()==null||w.getWallAtEnd()==null) throw new IOException("Exterior loop disconnected");
    }
    if(Math.abs(maxx-minx-cm(962))>.01||Math.abs(maxy-miny-cm(774))>.01) throw new IOException("Overall dimension mismatch");
    System.out.printf("READBACK walls=%d exterior=%d rooms=%d door_openings=%d window_markers=%d overall_inches=%.5f x %.5f%n",check.getWalls().size(),outer,check.getRooms().size(),check.getFurniture().size(),check.getPolylines().size()-3,(maxx-minx)/IN,(maxy-miny)/IN);
    System.out.println("DRAFT_WRITTEN "+output.getAbsolutePath());
  }
}
