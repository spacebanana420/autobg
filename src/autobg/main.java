package autobg;

import autobg.io.*;
import autobg.cli.*;

public class main {
  public static void main(String[] args) {
    cli.setArgs(args);
    stdout.setPrintLevel();
    if (cli.hasNoArguments()) {help.printSmallHelp(); return;}
    if (cli.getHelp()) {help.printHelp(); return;}
    process.setWallpaperMode();
    wallpaper.setWallpaper();
  }
}
