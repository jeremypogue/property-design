import com.eteks.sweethome3d.io.*;
import com.eteks.sweethome3d.model.*;
import com.eteks.sweethome3d.plugin.*;
import com.eteks.sweethome3d.swing.*;
import java.io.File;
import java.util.*;

public class CheckPluginPackage {
  public static void main(String[] args)throws Exception {
    final DefaultUserPreferences preferences=new DefaultUserPreferences();
    HomeApplication app=new HomeApplication(){public HomeRecorder getHomeRecorder(){return new HomeFileRecorder();}public UserPreferences getUserPreferences(){return preferences;}public String getVersion(){return "7.2";}};
    Home h=new HomeFileRecorder().readHome(args[0]);app.addHome(h);
    PluginManager manager=new PluginManager(new java.net.URL[]{new File(args[1]).toURI().toURL()});
    HomePluginController controller=new HomePluginController(h,app,new SwingViewFactory(),new FileContentManager(preferences),manager);
    List<Plugin> plugins=controller.getPlugins();if(plugins.size()!=1)throw new AssertionError("Expected one packaged plugin, got "+plugins.size());
    Plugin p=plugins.get(0);if(p.getHome()!=h||p.getHomeController()!=controller||p.getUndoableEditSupport()==null)throw new AssertionError("Live Home/controller/undo wiring missing");
    PluginAction a=p.getActions()[0];if(!"Whole property 2D".equals(a.getPropertyValue(PluginAction.Property.NAME))||!"Tools".equals(a.getPropertyValue(PluginAction.Property.MENU)))throw new AssertionError("Menu action incorrect");
    System.out.println("PASS: Packaged plugin discovered by native 7.2 PluginManager; Tools menu action bound to the same Home, HomeController and undo support.");System.exit(0);
  }
}
