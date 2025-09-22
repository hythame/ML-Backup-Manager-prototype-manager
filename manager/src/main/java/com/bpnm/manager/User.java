package com.bpnm.manager;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;

public class User {
    
    public static String username;
    public static String password;
    public static Path register = Paths.get(System.getProperty("user.dir") ,"regesters", "users.csv");
    public User(String username, String password) throws FileNotFoundException {
        

        this.username = username;
        this.password = password;
        
    }

    
//creates users on the system so samba can recognize them
    public static int adduser(User user) throws IOException, InterruptedException {
    Path bashuser = Paths.get(System.getProperty("user.dir"), "bashuser.sh");
    File useradder = bashuser.toFile();
    Path userpath = Paths.get(Config.getconfig().get("internal"), user.username);

    if (!useradder.exists()) {
        useradder.createNewFile();
    }
    if(!userpath.toFile().exists()){
        Files.createDirectory(userpath);
    }

    // Write the script
    try (FileWriter writinsh = new FileWriter(useradder)) {
       writinsh.write("#!/bin/bash\n");
writinsh.write("useradd -m " + user.username + " && echo '" + user.username + ":" + user.password + "' | chpasswd\n");
writinsh.write("chown -R "+user.username+":nogroup "+Config.getconfig().get("internal")+"/"+user.username+"\n");
writinsh.write("chmod -R 0775 "+Config.getconfig().get("internal")+"/"+user.username+"\n");
        }
        ProcessBuilder pb = new ProcessBuilder("sudo", "smbpasswd", "-s", "-a", username);
    Process processed = pb.start();

    try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(processed.getOutputStream()))) {
        // smbpasswd expects the password twice
        writer.write(user.password);
        writer.newLine();
        writer.write(user.password);
        writer.newLine();
        writer.flush();
    }
    try {
        Set<PosixFilePermission> perms = PosixFilePermissions.fromString("rwxr-xr-x");
        Files.setPosixFilePermissions(bashuser, perms);
    } catch (UnsupportedOperationException e) {
        System.err.println("Warning: Skipping permission set (not POSIX system)");
    }

    // Execute the script
    Process process = new ProcessBuilder("bash", bashuser.toString())
            .inheritIO() // prints script output in console
            .start();

    process.waitFor();
    int exitValue = process.exitValue();
    if (exitValue != 0) {
        System.err.println("Script failed with exit value: " + exitValue);
    }
    User userUser = new User(User.username, User.password);
    Autoconfig.smbConfig(userUser);
    Autoconfig.sambauser(userUser);
    //useradder.delete();
    
    
    return exitValue;
}

public static void registeruser(User user) throws InterruptedException, IOException {
        int scode = adduser(user);
        if(scode ==0){
        String[] header = {"user", "password"};
        if (!register.toFile().exists()) {
            try {
                register.toFile().createNewFile();
                try (CSVWriter writer = new CSVWriter(new java.io.FileWriter(register.toFile(), true))) {
                    writer.writeNext(header);
                }

            } catch (IOException e) {
            }
                }
        try {
            try (CSVWriter writer = new CSVWriter(new java.io.FileWriter(register.toFile(), true))) {                    
                    String[] data = {User.username, User.password};
                    writer.writeNext(data);
                
            }
            
        } catch (IOException e) {
            }
}else {System.err.println("something went wrong! exist with code: " +scode);}}

public static User getuserinfo(String username) throws FileNotFoundException{
    if(!register.toFile().exists()){
        System.err.println("no file found!");
    }else {
        FileReader reader = new FileReader(register.toFile());
        try (CSVReader readed = new CSVReader(reader)) {
            for(String[] lines: readed){
                
                if(lines.length == 3&username.equals(lines[1])){
                    User user = new User(lines[1], lines[2]);
                    return user;
                }

            }
        } catch (FileNotFoundException e) {
            throw e;
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }
    User user = new User("!","!");
        return user;
}
public static List<User> getusers() throws FileNotFoundException{
    List<User> users = new ArrayList<>();
    String[] header = {"usern", "password"};
        if (!register.toFile().exists()) {
            try {
                register.toFile().createNewFile();
                try (CSVWriter writer = new CSVWriter(new java.io.FileWriter(register.toFile(), true))) {
                    writer.writeNext(header);
                }
            } catch (IOException e) {
            }
            User used = new User("!","!");
            users.add(used);
        return users;
                }
FileReader reader = new FileReader(register.toString());
try (CSVReader readCVS = new CSVReader(reader)) {
    for (String[] lines:readCVS){
        User newuser= new User(lines[0],lines[1]);
        users.add(newuser);
    }
} catch (FileNotFoundException e) {
    throw e;
} catch (IOException e) {
System.err.println("error something NGL IDK");
}
return users;
}
public static Set<String> passlessusers() throws JsonParseException, JsonMappingException, IOException{
    Set<String> setofusersfromjob = new HashSet<>();
    Set<String> setofusersfromusers = new HashSet<>();
    for(Agent agent:Agent.getagents()){
    for(Agent.Job job: Agent.Job.getjobs(agent.agent_address)){
        setofusersfromjob.add(job.user.replace("!", ""));
    }
    
}for(User user:User.getusers()){
        setofusersfromusers.add(user.username);
    }
    setofusersfromjob.removeAll(setofusersfromusers);
    return setofusersfromjob;
}
public static boolean userExists(String username) {
        try (BufferedReader br = new BufferedReader(new FileReader("/etc/passwd"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith(username + ":")) {
                    return true;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }


}
