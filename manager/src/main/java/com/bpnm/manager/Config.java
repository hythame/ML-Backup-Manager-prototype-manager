package com.bpnm.manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class Config {
    public static Path configfile = Paths.get(System.getProperty("user.dir"),"manager",".config","config.conf" );
    public static Map<String, String> getconfig() throws IOException{
        Map<String, String> mapped = new HashMap<>();
        for(String lines : Files.readAllLines(configfile)){
            String[] attrebutes = lines.split(":");
            if(attrebutes[0].equals("port")){
                mapped.put("port", attrebutes[1]);
            }else if(attrebutes[0].equals("internal")){
                mapped.put("internal", attrebutes[1].replace(";", ""));
            }else if(attrebutes[0].equals("external")){
                mapped.put("external", attrebutes[1].replace(";", ""));
            }else if(attrebutes[0].equals("user")){
                mapped.put("user", attrebutes[1].replace(";", ""));
            }else if(attrebutes[0].equals("pass")){
                mapped.put("pass", attrebutes[1].replace(";", ""));
            }else{}
        }

return mapped;
    }
    
}
