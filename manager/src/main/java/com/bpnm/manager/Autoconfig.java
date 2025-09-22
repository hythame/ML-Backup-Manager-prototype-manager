
package  com.bpnm.manager;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.Set;

public class Autoconfig {

//configure samba to allow b-pnm agents to connect
    public static void smbConfig(User usersatt) throws IOException, InterruptedException {
        
        
        String smbfile = Paths.get("/", "etc","samba", "smb.conf").toString(); 
     try (FileWriter writer = new FileWriter(smbfile, true)) {
    

    Path userDire = Paths.get(
        Config.getconfig().get("internal"),
        User.username
    );

    String mess = "[" + User.username + "]\n"
                + "path = " + userDire + "\n"
                + "valid users = " + User.username + "\n"
                + "read only = no\n"
                + "browsable = yes\n"
                + "writable = yes\n"
                + "create mask = 0777\n"
                + "directory mask = 0777\n"
                + "comment = b-pnm Work bench for " + User.username + "\n";

    
    writer.write(mess);
    writer.flush();
} catch (Exception e) {   // <-- catch *all* exceptions
    System.err.println("Unexpected error: " + e.getMessage());
    e.printStackTrace();
}
    }
//configure samba to run with b-pnm against
public static void preconfig() throws IOException{
    if(!Paths.get("/","etc", "samba", "smb.conf").toFile().exists()){
        System.err.println("samba is missing! install before running ML");
        System.exit(12);
    }
    
    List<String> filelines=  Files.readAllLines(Paths.get("/","etc", "samba", "smb.conf"));
    boolean configred = false;
    for (String line : filelines){
        if(line.equals(";autoconfig was here!")){
            
            configred = true;
            break;
        }
    }
     if(!configred){
       
    String smbfile = Paths.get("/","etc", "samba", "smb.conf").toString();
    File confsmb = new File(smbfile);
    if (!confsmb.exists()) {
        System.err.println("samba may not be installed! b-pnm manager requires samba to run!");
        System.exit(1);
    }
    if (!confsmb.canWrite()) {
        System.err.println("This manager needs to run as root to configure samba!");
        System.exit(1);
    }
    
    try(FileWriter writer = new FileWriter(smbfile, true)){
        writer.write(";autoconfig was here!\n");
        writer.write("[global]\n");
        writer.write("server min protocol = SMB2\n");
        writer.write("server max protocol = SMB3\n");
        writer.close();
        System.out.println("added smb2 config to the file");
        
    } catch (IOException e) {
        System.err.println("Error writing to smb file: " + e.getMessage());
    }}else{System.out.println("no need, smb2 already added to config file!");}

}
//add user to samba automatically
public static void sambauser(User user) throws IOException{
    
    Path bashsmbuser = Paths.get(System.getProperty("user.dir") , "bashsmbuser.sh");
    
    if (!bashsmbuser.toFile().exists()) {
        try (FileWriter writer = new FileWriter(bashsmbuser.toFile())) {
            writer.write("echo ("+user.password+";echo "+user.password+") | smbpasswd -a " + user.username);
            writer.close();
            Set<PosixFilePermission> perms = PosixFilePermissions.fromString("rwxr-xr-x");
            Files.setPosixFilePermissions(bashsmbuser, perms);
            @SuppressWarnings("deprecation")
            Process process = Runtime.getRuntime().exec(bashsmbuser.toString());
            try {
                process.waitFor();
                int exitValue = process.exitValue();
                if (exitValue == 0) {
                    System.out.println("Samba user added successfully");
                } else {
                    System.err.println("Failed to add samba user, exit value: " + exitValue);}
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Process was interrupted: " + e.getMessage());
            }
}
    }
    bashsmbuser.toFile().delete();
}
}


