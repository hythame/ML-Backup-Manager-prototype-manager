package com.bpnm.manager;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.opencsv.CSVReader;


public class JobManager {
    
    static public void userlist(String message) throws InterruptedException, IOException{
        String[] submessage = message.split("&");
        List<String> useratt = new ArrayList<>();

        for(String messagepeas : submessage){
            String[] mP = messagepeas.split("=");
            if("user".equalsIgnoreCase(mP[0])){
                useratt.add(0,mP[1]);
            }else if("pass".equalsIgnoreCase(mP[0])){
                useratt.add(1,mP[1]);
            }else if("address".equalsIgnoreCase(mP[0])){
                useratt.add(2,mP[1]);
            }

        }
        User newuser = new User(useratt.get(0),useratt.get(1));
        User.registeruser(newuser);
        
    } 

//get job list with an index or none 
public static List<String[]> getjoblist(String address) throws IOException{
    Path path = Paths.get(System.getProperty("user.dir"), "regesters",address+".csv");
    
    List<String[]> list = new ArrayList<>();
    if (!path.toFile().exists()){
        System.err.println("No list found! maight be incorrect address or the address is not registored!");
        return list =null;
    }
    FileReader reader = new FileReader(path.toFile());
    try (CSVReader csvread = new CSVReader(reader)) {
        List<String[]> CSVcloster = csvread.readAll();         
            list = CSVcloster;// bad code nigga
            
        }
    
return list;
}
// job lists 
// each aget will have its one csv file for its jobs with its addres
// they must be in ./job_registor 


//remove a job from the agent then the local csv file
//if the agent is disconnected or refuses to remove the job
// a message will apear and the job in the csv filw will be marked 
@SuppressWarnings("deprecation")
public static String deljob(String addres, String index) throws IOException{
    String statused = new String();
    URL url = new URL("http://" + addres+ "/"+index);
    Path path = Paths.get(System.getProperty("user.dir"),"jobs", addres.replace("[:]", "[-]")+"_jobs.csv");
    File tempFile = new File(Paths.get(System.getProperty("user.dir"),"temp.csv").toUri());
    HttpURLConnection con = (HttpURLConnection) url.openConnection();
    con.setRequestMethod("GET");
    con.setRequestProperty("Content-Type", "job/del");
    int status = con.getResponseCode();
    if (status <= 400){
        statused = "success";

        try (
            BufferedReader reader = new BufferedReader(new FileReader(path.toFile()));
            BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains(index)) {
                    continue; // skip this line
                }
                writer.write(line);
                writer.newLine(); // add newline
            }
        }

        // Replace original file with the new one
        if (path.toFile().delete()) {
            tempFile.renameTo(path.toFile());
        } else {
            statused = "failed";
            System.err.println("The agent did not responed! it might just refuses to remove the job or it is disconnected!");            
        }
    }
        
return statused;
}
//this function will desable the job indicated in the index 
// means that the job will be skeped but can run forcably 
//donnow what I was on
//as soon as I do i'll let you know
@SuppressWarnings("deprecation")
public static String craplejob(String addres,String index) throws IOException{
    String statused; 
    URL url = new URL("http://" + addres+ "/"+index);
    Path path = Paths.get(System.getProperty("user.dir"),"jobs", addres.replace("[:]", "[-]")+"_jobs.csv");
        
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
    con.setRequestMethod("GET");
    con.setRequestProperty("Content-Type", "job/des");
    int status = con.getResponseCode();
    if (status <=400 ){
        statused = "success";
           
FileReader read = new FileReader(path.toFile());
        try (CSVReader readed = new CSVReader(read)) {
            int lineToUpdate = 0; 
            String lined = new String();
            for (String[] lines : readed) {
                String line = lines[lineToUpdate];
                String[] atts = line.split(",");
                if (atts[0].equals(index)){
                    lined = line;
                    break;
                }
                lineToUpdate ++;
            }
   
            

            // Step 1: Read all lines
            List<String> lines = Files.readAllLines(path);

            // Step 2: Modify the specific line (if it exists)
            if (lineToUpdate < lines.size()) {
                // Example: update the second column
                lines.set(lineToUpdate,"(I)"+ lined );
            }

            // Step 3: Write all lines back
            Files.write(path, lines);
        }
    }else {
            statused = "failed";
            System.err.println("The agent did not responed! it might just refuses to remove the job or it is disconnected!");
        }
return statused;
}
//at lest we saved him
@SuppressWarnings("deprecation")
public static String savejob(String addres,String index) throws IOException{
    String statused; 
    URL url = new URL("http://" + addres+ "/"+index);
    Path path = Paths.get(System.getProperty("user.dir"),"jobs", addres.replace("[:]", "[-]")+"_jobs.csv");
        
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
    con.setRequestMethod("GET");
    con.setRequestProperty("Content-Type", "job/ena");
    int status = con.getResponseCode();
    if (status <=400 ){
        statused = "success";
           
FileReader read = new FileReader(path.toFile());
        try (CSVReader readed = new CSVReader(read)) {
            int lineToUpdate = 0; 
            String lined = new String();
            for (String[] lines : readed) {
                String line = lines[lineToUpdate];
                String[] atts = line.split(",");
                if (atts[0].equals(index)){
                    lined = line;
                    break;
                }
                lineToUpdate ++;
            }
   
            

            // Step 1: Read all lines
            List<String> lines = Files.readAllLines(path);

            // Step 2: Modify the specific line (if it exists)
            if (lineToUpdate < lines.size()) {
                // Example: update the second column
                lines.set(lineToUpdate,lined.replace("[(I)]", "") );
            }

            // Step 3: Write all lines back
            Files.write(path, lines);
        }
    }else {
            statused = "failed";
            System.err.println("The agent did not responed! it might just refuses to remove the job or it is disconnected!");
        }
return statused;
}
@SuppressWarnings("deprecation")
public static String runjob(String addres,String index) throws IOException{
    String statused; 
    URL url = new URL("http://" + addres+ "/"+index);
        
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
    con.setRequestMethod("GET");
    con.setRequestProperty("Content-Type", "job/run");
    int status = con.getResponseCode();
    if (status <=400 ){
        statused = "success";
        
    }else {
            statused = "failed";
            System.err.println("The agent did not responed! it might just refuses to remove the job or it is disconnected!");
        }
return statused;
}
@SuppressWarnings("deprecation")
public static String setjob(String addres,String job, String att) throws IOException{
    String message;
    URL url = new URL("http://" + addres+ "/"+job);
    Path path = Paths.get(System.getProperty("user.dir"),"jobs", addres.replace("[:]", "[-]")+"_jobs.csv");
        
    HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "application/json");
        String jsonInputString = "{\"jobn\": "+job+", \"att\": "+att+"}";
        
        try (OutputStream os = con.getOutputStream()) {
            byte[] input = jsonInputString.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
            int status = con.getResponseCode();
    if (status <=400 ){
        message = "succes";
        
           
FileReader read = new FileReader(path.toFile());
        try (CSVReader readed = new CSVReader(read)) {
            int lineToUpdate = 0; 
            @SuppressWarnings("unused")
            String lined = new String();
            for (String[] lines : readed) {
                String line = lines[lineToUpdate];
                String[] atts = line.split(",");
                if (atts[0].equals(job)){
                    lined = line;
                    break;
                }
                lineToUpdate ++;
            }
   
            

            // Step 1: Read all lines
            List<String> lines = Files.readAllLines(path);

            // Step 2: Modify the specific line (if it exists)
            if (lineToUpdate < lines.size()) {
                // Example: update the second column
                lines.set(lineToUpdate,att.replace("[{}]", ""));
            }

            // Step 3: Write all lines back
            Files.write(path, lines);
        }
    }else {
            message = "fail";
            System.err.println("The agent did not responed! it might just refuses to remove the job or it is disconnected!");
        }
    
   
            

            
return message;
}
@SuppressWarnings("deprecation")
public static String addjob(String addres, String att) throws IOException{
    String message;
    List<String> list = new ArrayList<>();
    URL url = new URL("http://" + addres);
    Path path = Paths.get(System.getProperty("user.dir"),"jobs", addres.replace("[:]", "[-]")+"_jobs.csv");
        
    HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "application/json");
        String jsonInputString = "{ \"att\": "+att+"}";
        
        try (OutputStream os = con.getOutputStream()) {
            byte[] input = jsonInputString.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
            int status = con.getResponseCode();
    if (status <=400 ){
        message = "succes";
        
           
FileReader read = new FileReader(path.toFile());
        try (CSVReader readed = new CSVReader(read)) {
            for(String[] lines : readed.readAll())
            {list.add(Arrays.toString(lines));}
            list.add(att);

            
            Files.write(path, list);
        }
    }else {
            message = "fail";
            System.err.println("The agent did not responed! it might just refuses to remove the job or it is disconnected!");
        }
    
   
            

            
return message;
}

}
