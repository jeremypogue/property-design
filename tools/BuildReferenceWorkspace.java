import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.tools.URLContent;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

/** A calibrated drawing workspace. It intentionally contains no building geometry. */
public class BuildReferenceWorkspace {
  static final float WIDTH_CM=2443.48f; // Printed 80 ft 2 in, not a field measurement.
  static final float DEPTH_CM=1965.96f; // Printed 64 ft 6 in.
  static final float DPI_SCALE=90f/72f;
  static Level addSheet(Home h, String name, File image, float x0, float y0, float x1, float dimensionY, int index) throws Exception {
    Level l=new Level(name,0f,0f,0f);l.setElevationIndex(index);h.addLevel(l);h.setSelectedLevel(l);
    float scale=WIDTH_CM/((x1-x0)*DPI_SCALE);
    l.setBackgroundImage(new BackgroundImage(new URLContent(image.toURI().toURL()),WIDTH_CM,
      x0*DPI_SCALE,dimensionY*DPI_SCALE,x1*DPI_SCALE,dimensionY*DPI_SCALE,
      x0*DPI_SCALE*scale,y0*DPI_SCALE*scale));
    l.setProperty("propertyDesign.verticalStatus","Reference sheet only. Elevation and height are unset, not physical building levels.");
    DimensionLine width=new DimensionLine(0,0,WIDTH_CM,0,-330f);
    width.setColor(0x13778C);h.addDimensionLine(width);width.setLevel(l);
    DimensionLine depth=new DimensionLine(0,0,0,DEPTH_CM,150f);
    depth.setColor(0x13778C);h.addDimensionLine(depth);depth.setLevel(l);
    Label label=new Label("REFERENCE DRAWING ONLY - actual dimensions and ceiling heights still require confirmation",WIDTH_CM/2,-450f);
    label.setStyle(new TextStyle(19f));label.setColor(0x8B4025);h.addLabel(label);label.setLevel(l);
    return l;
  }
  public static void main(String[] a) throws Exception {
    File input=new File(a[0]),out=new File(a[1]);out.mkdirs();
    Home h=new Home();h.setName("Pogue house - calibrated blueprint references");
    h.getCompass().setVisible(false);
    h.setProperty("propertyDesign.status","REFERENCE_ONLY_NOT_AS_BUILT");
    h.setProperty("propertyDesign.source","Pogue_finals_v2.pdf, pages 3 and 4, Pogue modifications 6-12-09");
    h.setProperty("propertyDesign.asBuiltCorrections","Basement completely remodeled. Pool, pavilion and outdoor kitchen added. Living and master vaulted; dining tray; kitchen clipped. User report 2026-09-28. Heights not yet measured.");
    Level main=addSheet(h,"Main floor - original plan reference",new File(input,"reference-3.png"),251.94f,261.84f,1694.94f,115.74f,0);
    addSheet(h,"Foundation - historic reference only",new File(input,"reference-4.png"),165.36f,280.8f,1608.36f,172.02f,1);
    h.setSelectedLevel(main);h.setBasePlanLocked(true);
    h.setProperty("com.eteks.sweethome3d.SweetHome3D.PlanScale","0.32");
    File model=new File(out,"house-blueprint-reference.sh3d");
    try(DefaultHomeOutputStream stream=new DefaultHomeOutputStream(new FileOutputStream(model),9,ContentRecording.INCLUDE_ALL_CONTENT,true,new HomeXMLExporter())) {stream.writeHome(h);}
    Home reopened=new HomeFileRecorder().readHome(model.getAbsolutePath());
    if(reopened.getLevels().size()!=2||reopened.getDimensionLines().size()!=4||!reopened.getWalls().isEmpty()) throw new IOException("Reference object mismatch");
    for(Level l:reopened.getLevels()) {
      BackgroundImage bg=l.getBackgroundImage();
      double actual=bg.getScale()*Math.hypot(bg.getScaleDistanceXEnd()-bg.getScaleDistanceXStart(),bg.getScaleDistanceYEnd()-bg.getScaleDistanceYStart());
      if(Math.abs(actual-WIDTH_CM)>.01) throw new IOException("Scale mismatch");
      BufferedImage img;
      try(InputStream stream=bg.getImage().openStream()) {img=ImageIO.read(stream);}
      if(img==null||img.getWidth()!=3240||img.getHeight()!=2160) throw new IOException("Embedded image unreadable");
      System.out.printf("READBACK sheet=%s scale_cm_per_pixel=%.9f calibration_length_cm=%.6f embedded_image=%dx%d origin_cm=%.6f,%.6f%n",
        l.getName(),bg.getScale(),actual,img.getWidth(),img.getHeight(),bg.getXOrigin(),bg.getYOrigin());
    }
    System.out.println("REFERENCE_WORKSPACE_WRITTEN "+model.getAbsolutePath());
    System.out.println("STATUS reference sheets only; no reconstructed building, physical elevations, or 3D geometry");
  }
}
