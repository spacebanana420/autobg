package autobg;

import autobg.cli.cli;
import autobg.io.*;

import java.util.ArrayList;
import java.io.File;

//Class that can set a single wallpaper or cycle between many in a path
public class wallpaper {
  public static void setWallpaper() {
    String wallpaperPath = cli.getWallpaperPath();
    if (wallpaperPath == null) {
      stdout.print("No path to an image file or directory was provided, ignoring.");
      return;
    }
    
    File f = new File(wallpaperPath);
    String fullPath = f.getAbsolutePath();
    boolean isFile = f.isFile();
    boolean isDir = f.isDirectory();
    if (!isFile && !isDir) {
      stdout.error("The wallpaper path "+wallpaperPath+" does not lead to a file or directory!");
      return;
    }
    if (isDir) setWallpaperDirectory(fullPath);
    else {
      setWallpaper(wallpaperPath);
      fileio.updateWayfireConfig("swaybg -i \""+fullPath+"\"");
    }
  }

  //Set a single image as wallpaper
  private static void setWallpaper(String path) {
    if (supportedFormat(path)) {
      stdout.print("Setting wallpaper at path "+path);
      process.swaybg_setWallpaper(path, null);
      return;
    }
    stdout.error(
       "The image format for the wallpaper at "+path+" is unsupported!"
      +"\nSupported values: png, jpg, gif, tga, tiff"
    );
  }

  //Parse the files of a directory, the ones that are valid images are set as wallpapers
  private static void setWallpaperDirectory(String path) {
    ArrayList<String> wallpapers = getWallpapersFromPath(path);
    if (wallpapers.size() == 0) {
      stdout.error("No supported images were found in "+path+"\nQuitting.");
      return;
    }
    int time = cli.getWallpaperTime();
    int time_ms;
    if (time == -1) {
      stdout.print("Using default time of 30 seconds.");
      time_ms = 30000;
    }
    else {
      stdout.print("Cycling between wallpapers every "+time+" seconds.");
      time_ms = time * 1000;
    }
    fileio.updateWayfireConfig("autobg -t "+time+" \""+path+"\"");
    Process previousSwayInstance = null;      
    while (true) {
      for (String wallpaper : wallpapers) {
        if (!new File(wallpaper).isFile()) {
          stdout.error("Error setting wallpaper image at path "+wallpaper+"\nThe file seems to be missing! Skipping.");
          continue;
        }
        stdout.print("Setting wallpaper at path "+wallpaper);
        Process currentInstance = process.swaybg_setWallpaper(wallpaper, previousSwayInstance);
        previousSwayInstance = currentInstance;
        try {Thread.sleep(time_ms);}
        catch (InterruptedException e) {stdout.error("Process was unexpectedly interrupted.");}
      }
    }
  }

  //swaybg supports PNG out of the box, but with potential to support the other formats specified below if pixbuf is installed
  private static boolean supportedFormat(String path) {
    int start_i = -1; //Where the file extension starts
    for (int i = path.length()-1; i >= 0; i--) { //Find the start of the extension in the file name by looking for "."
      if (path.charAt(i) == '.') {start_i = i; break;}
    }
    if (start_i == -1) return false;

    var extension = new StringBuilder();
    for (int i = start_i; i < path.length(); i++) {extension.append(path.charAt(i));}
    String extension_str = extension.toString().toLowerCase();

    for (String format : new String[]{".png", ".jpg", ".jpeg", ".gif", ".tga", ".tiff"}) {if (format.equals(extension_str)) return true;}
    return false;
  }

  //Retrieves the files from a path that count as valid images that swaybg can read
  private static ArrayList<String> getWallpapersFromPath(String path) {
    var images = new ArrayList<String>();
    String[] subpaths = new File(path).list();
    for (String file : subpaths) {
      File f = new File(path+"/"+file);
      if (!f.isFile()) continue;
      if (!supportedFormat(file)) continue;
      
      String fullPath = f.getAbsolutePath();
      images.add(fullPath);
      stdout.print_verbose("Retrieved image file "+fullPath);
    }
    return images;
  }
}
