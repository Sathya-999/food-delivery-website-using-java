package com.tap.fooddelivery;

import java.io.File;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

public class EmbeddedTomcatLauncher {
    public static void main(String[] args) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        
        // Set base directory
        String baseDir = new File("target/tomcat").getAbsolutePath();
        tomcat.setBaseDir(baseDir);
        
        // Add webapp
        String webappDir = new File("src/main/webapp").getAbsolutePath();
        Context ctx = tomcat.addWebapp("/fooddelivery", webappDir);
        
        System.out.println("Starting Tomcat on http://localhost:8080/fooddelivery");
        System.out.println("Press Ctrl+C to stop");
        
        tomcat.start();
        tomcat.getServer().await();
    }
}
