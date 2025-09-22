package com.bpnm.manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;

import com.bpnm.UI.UserInterface;
import com.bpnm.UI.UserInterface.AgentsHandle;

public class Main{
    public static void main(String[] args) throws Exception {
        prepear();
        webinterface();
        

    }
    public static void webinterface() throws Exception{
        //Autoconfig configure = new Autoconfig();
        
        //configure.preconfig();
        Autoconfig.preconfig();
        
        Server server = new Server(Integer.parseInt(Config.getconfig().get("port")));
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        
        
        
        
        context.addServlet(UserInterface.Dashboard.class, "/ui/home/*");
        

        context.addServlet(AgentsHandle.class, "/ui/agents/*");
        context.addServlet(UserInterface.Jobhandler.class, "/ui/job/*");
        context.addServlet(UserInterface.BackupHander.class, "/backup/*");
        context.addServlet(UserInterface.UserHandler.class, "/user/*");
        
        server.setHandler(context);
        server.start();
        server.join();
    }
    public static void prepear() throws IOException{
        if(isValidPath(Config.getconfig().get("external"))){
        Path external = Paths.get(Config.getconfig().get("external"));
        if(!external.toFile().exists()){
            external.toFile().createNewFile();
        }
    }else{System.out.println("no valid external path!");}
           
        if(isValidPath(Config.getconfig().get("internal"))){Path internal = Paths.get(Config.getconfig().get("internal"));
        
        if(!internal.toFile().exists()){
            Files.createDirectories(internal);
        }}else{System.err.println("no valid interna path!");System.exit(10);}
    }
    public static boolean isValidPath(String path) {
    try {
        Paths.get(path);
    } catch (InvalidPathException | NullPointerException ex) {
        return false;
    }
    return true;
}

    
}