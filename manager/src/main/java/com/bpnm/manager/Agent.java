package com.bpnm.manager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Agent {
    @JsonProperty("agent_id")
    public int agent_id;
    @JsonProperty("agent_address")
    public String agent_address;
    @JsonProperty("agent_user")
    public String agent_username;
    @JsonProperty("job")
    public List<Job> joblist;

    public static Path path =  Paths.get(System.getProperty("user.dir"),"regesters","regestor.json");
    public Agent(@JsonProperty("agent_address") String agent_address, @JsonProperty("agent_username") String agent_username, @JsonProperty("job") List<Job> joblist ){
        this.agent_id++;
        this.agent_address = agent_address;
        this.joblist=joblist;
        this.agent_username=agent_username;

    }

// get agent list locally
// keep forgeting your next task 
// you dont want to finish right?
//..
//...
// i did 
public static List<String[]> getagentslist() throws IOException{
    if(!Files.exists(path)){
        System.err.println("NO agents regestered yet!");
        return null;
    }
    List<String[]> message = new ArrayList<>();//fixed it FU anyway
    ObjectMapper mapp = new ObjectMapper();
    Base base = mapp.readValue(path.toFile(), Base.class);

    
    
    for (Agent agents : base.agents){
        String[] atts = {agents.agent_address, agents.agent_username};
        message.add(atts);
    }
        return message;
    }
public static List<Agent> getagents() throws JsonParseException, JsonMappingException, IOException{
if(!Files.exists(path)){
        System.err.println("NO agents regestered yet!");
        return null;
    }
    //fixed it FU anyway
    ObjectMapper mapp = new ObjectMapper();
    Base base = mapp.readValue(path.toFile(), Base.class);
    List<Agent> message = base.agents;
    return message;
}

public static void newagent(String address,String message) throws JsonParseException, JsonMappingException, IOException{
    
    boolean agentexist=false;
    if(!path.toFile().exists()){
        path.toFile().createNewFile();
    }else{
    ObjectMapper mapp = new ObjectMapper();
    String usered =new String();
    List<Job> jobs = new ArrayList<>();
    String[] mess = message.split(";");
    String[] agentatt = mess[0].split("&");
    for ( String att : agentatt){
        String[] var = att.split("=");
        switch (var[0]) {
            
            case "user" -> usered=var[1];
            default-> System.err.println("no more attrebutes fo agentes!");
                
        }
    }

    String[] messageP = mess[1].split("[|]");
    for ( String messaged : messageP){
    Map<String,String>joblist = new HashMap<>();
    String[] messagepart = messaged.split("&");
    for(String part:messagepart){
        String[] vars = part.split("=");
        switch (vars[0]) {
            case "Jobname" -> {joblist.put("Jname",vars[1]);}
            case "jAction" -> {joblist.put("jAction",vars[1]);}
            case "frompath" -> {joblist.put("frompath",vars[1]);}
            case "topath" -> {joblist.put("topath",vars[1]);}
            case "trigger" -> {joblist.put("trigger",vars[1]);}
            case "juser" -> {joblist.put("juser",vars[1]);}
            default -> {
            }
        }
}
    

    Job newjob = new Job(joblist.get("Jname"),joblist.get("jAction"), joblist.get("frompath"), joblist.get("topath"), joblist.get("trigger"), joblist.get("juser"));
    jobs.add(newjob);
}

Agent agent = new Agent(address,usered, jobs);
Base base = mapp.readValue(path.toFile(), Base.class);
for (String[] agents : getagentslist()){
    if (agents[0].equals(address)){
        System.err.println("agent "+agent.agent_address+"exist!");
        agentexist = true;

    }
}
if (!agentexist){
base.agents.add(agent);
mapp.writerWithDefaultPrettyPrinter().writeValue(path.toFile(),base);
    } }

}
    
    public static List<String[]> connect(String address, String user, String pass) throws MalformedURLException, ProtocolException,IOException{
        URL url = new URL("http://" + address+":8080"+"/connect");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "manager/connect");
        String jsonInputString = "user="+user+"&pass="+pass;
        
        try (OutputStream os = con.getOutputStream()) {
            byte[] input = jsonInputString.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
        StringBuilder content;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
            String inputLine;
            content = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
        }

        newagent(address,content.toString());
        return getagentslist();
    }
// now I remember 
// this will update the agent as well as the local list file AKA the csv file
//there will be nothing to set for an agent so this will only remove it from the list 

public static void dellagent(String att) throws IOException {
//write to a temp csv only the other lines/ data and then renaming it after removing the oreginal file 
    ObjectMapper mapp = new ObjectMapper();
    Base base = mapp.readValue(path.toFile(), Base.class);  
    base.agents.removeIf((Agent agent1) -> att.equals(agent1.agent_address));
    mapp.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), base);
    

}
static public class Base{
    @JsonProperty("agents")
    public List<Agent> agents;
   
}
static public class Job{
    @JsonProperty("job_name")
    public String job_name;
    @JsonProperty("job_action")
    public String job_action;
    @JsonProperty("source_path")
    public String source_path;
    @JsonProperty("dest_path")
    public String dest_path;
    @JsonProperty("trigger")
    public String trigger;
    @JsonProperty("user")
    public String user;
    @JsonCreator
    public Job( @JsonProperty("job_name")String job_name,@JsonProperty("job_action")String job_action,@JsonProperty("source_path")String source_path,@JsonProperty("dest_path")String dest_path,@JsonProperty("trigger")String trigger,@JsonProperty("user")String user){
        this.job_name = job_name;
        this.job_action = job_action;
        this.source_path =source_path ;
        this.dest_path = dest_path;
        this.trigger=trigger;
        this.user = user;
    }
    public void setjobname(String job_name){
        this.job_name=job_name;
    }
    public static List<String[]> getalljob(String address) throws JsonParseException, JsonMappingException, IOException{
        List<String[]> result = new ArrayList<>();
        ObjectMapper mapp = new ObjectMapper();
        Base base = mapp.readValue(Agent.path.toFile(), Base.class);
        for ( Agent agent : base.agents){
            if (agent.agent_address.equals(address)){
                for (Job jobs : agent.joblist){
                    String[] atts = {jobs.job_name,jobs.job_action, jobs.source_path, jobs.dest_path, jobs.trigger, jobs.user};
                    result.add(atts);
                }
            }
        }
        return result;
    }
    public static int deljob(String jobname, String address) throws MalformedURLException, IOException{
        ObjectMapper mapp = new ObjectMapper();
        Base base = mapp.readValue(path.toFile(), Base.class);
        URL url = new URL("http://" + address+":8080/connect/"+jobname);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setDoOutput(false);
        con.setRequestMethod("GET");
        con.setRequestProperty("Content-Type", "manager/del");
        if (con.getResponseCode()==200){
            for (Agent agent : base.agents) {
    if (agent.joblist != null) {
        agent.joblist.removeIf(job -> Objects.equals(jobname, job.job_name));
    }
}
mapp.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), base);

}
        
return con.getResponseCode();        
    }
    public static int setjob(String address, Job jobs) throws IOException{
        ObjectMapper mapp = new ObjectMapper();
        Base base = mapp.readValue(path.toFile(), Base.class);
        URL url = new URL("http://" + address+":8080/connect");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setDoOutput(true);
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "manager/set");
        String set = "Jname="+jobs.job_name+"&jAction="+jobs.job_action+"&frompath="+jobs.source_path+"&topath="+jobs.dest_path+"&trigger="+jobs.trigger+"&juser="+jobs.user;
        try (OutputStream os = con.getOutputStream()) {
            byte[] input = set.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
        if (con.getResponseCode()==200){
            for (Agent agent : base.agents) {
    if (agent.joblist != null && agent.agent_address.equals(address)) {
    // remove existing job with the same name
    agent.joblist.removeIf(job -> jobs.job_name.equals(job.job_name));
    
    // add the new job
    agent.joblist.add(jobs);
}

}
mapp.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), base);}

return con.getResponseCode();
    }
public static int addjob(String address, Job jobs) throws IOException{
        ObjectMapper mapp = new ObjectMapper();
        Base base = mapp.readValue(path.toFile(), Base.class);
        URL url = new URL("http://" + address+":8080/connect");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setDoOutput(true);
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "manager/add");
        String set = "Jname="+jobs.job_name+"&jAction="+jobs.job_action+"&frompath="+jobs.source_path+"&topath="+jobs.dest_path+"&trigger="+jobs.trigger+"&juser="+jobs.user;
        try (OutputStream os = con.getOutputStream()) {
            byte[] input = set.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
        if (con.getResponseCode()==200){
            for (Agent agent : base.agents) {
    if (agent.joblist != null && agent.agent_address.equals(address)) {
    // remove existing job with the same name
    agent.joblist.removeIf(job -> jobs.job_name.equals(job.job_name));
    
    // add the new job
    agent.joblist.add(jobs);
}

}
mapp.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), base);}

return con.getResponseCode();
    }
        public static int desablejob(String address, String jobname) throws IOException{
        ObjectMapper mapp = new ObjectMapper();
        Base base = mapp.readValue(path.toFile(), Base.class);
        URL url = new URL("http://" + address+":8080"+"/connect/"+jobname);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setDoOutput(true);
        con.setRequestMethod("GET");
        con.setRequestProperty("Content-Type", "manager/des");
        
        if (con.getResponseCode()==200){
            for (Agent agent : base.agents) {
    if (agent.joblist != null && agent.agent_address.equals(address)) {
        for (Job job : agent.joblist) {
            if (job.job_name.equals(jobname)&&!job.job_name.endsWith("!")) {
                String desjn=jobname+"!";
                job.setjobname(desjn);
            }
        }
        mapp.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), base);
        
    }
}
}

return con.getResponseCode();
    }
       public static int enablejob(String address, String jobname) throws IOException{
        ObjectMapper mapp = new ObjectMapper();
        Base base = mapp.readValue(path.toFile(), Base.class);
        String urled = "http://" + address+":8080"+"/connect/"+jobname.replace("!", "");
        URL url = new URL(urled);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setDoOutput(false);
        con.setRequestMethod("GET");
        con.setRequestProperty("Content-Type", "manager/ena");
        if (con.getResponseCode()==200){
            for (Agent agent : base.agents) {
    if (agent.joblist != null && agent.agent_address.equals(address)) {
        for (Job job : agent.joblist) {
            if (job.job_name.equals(jobname)) {
                job.setjobname(jobname.replace("!", ""));
            }
        }
    }


}
mapp.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), base);}

return con.getResponseCode();
    }

public static String runjob(String address, String job) throws JsonParseException, JsonMappingException, IOException{
        String respone = new String();
        URL url = new URL("http://" + address+":8080/connect/"+job);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setDoOutput(true);
        con.setRequestMethod("GET");
        con.setRequestProperty("Content-Type", "manager/run");
        if(con.getResponseCode()== 200){
            respone="job is running!";
        }
        return respone;
}
public static List<Job> getjobs(String address) throws JsonParseException, JsonMappingException, IOException{
        List<Job> result = new ArrayList<>();
        ObjectMapper mapp = new ObjectMapper();
        Base base = mapp.readValue(Agent.path.toFile(), Base.class);
        for ( Agent agent : base.agents){
            if (agent.agent_address.equals(address)){
                for (Job jobs : agent.joblist){
                    result.add(jobs);
                }
            }else if(address.equals("all")){
                    result=agent.joblist;
                }
        }
        return result;
    }
    public static Job getjob(String address, String jobname ) throws JsonParseException, JsonMappingException, IOException{
        List<Job> result = new ArrayList<>();
        ObjectMapper mapp = new ObjectMapper();
        Base base = mapp.readValue(Agent.path.toFile(), Base.class);
        for ( Agent agent : base.agents){
            if (agent.agent_address.equals(address)){
                for (Job jobs : agent.joblist){
                    result.add(jobs);
                }
            }else if(address.equals("all")){
                    result=agent.joblist;
                }
        }
        for(Job job : result){
            if(job.job_name.equals(jobname)){
                return job;
            }
        }
        Job newjob = new Job("", "", "", "", "", "");
        return newjob;
    }

}
public static class Backup{
    @JsonProperty("adress")
    public String address;
    @JsonProperty("jobname")
    public String jobname;
    @JsonProperty("time")
    public String time;
    @JsonProperty("size")
    public long size;
    @JsonProperty("path")
    public String path;
    public List<String> contant;
    private static final Path backuppath;
    static {
    String dir = System.getProperty("user.dir");
    if (dir == null) {
        throw new IllegalStateException("System property user.dir is not set");
    }
    backuppath = Paths.get(dir, "regesters", "backup_info.json");
}
    public Backup(@JsonProperty("address")String address,@JsonProperty("jobname")String jobname,@JsonProperty("time")String time, @JsonProperty("size")long size, @JsonProperty("contant")List<String> contant){
        this.address=address;
        this.jobname=jobname;
        this.time=time;
        this.size=size;
        this.contant=contant;

    }
    
    public static void regestor(Backup backup) throws JsonGenerationException, JsonMappingException, IOException{
        if(!backuppath.toFile().exists()){
            backuppath.toFile().createNewFile();
        }
        ObjectMapper mapp = new ObjectMapper();
        Agent.Container cont = new Agent.Container();
        for (Backup backups: getBackups("all", "all")){
            cont.backups.add(backups);
        }
        backup.path= Paths.get(Config.getconfig().get("internal"),Job.getjob(backup.address, backup.jobname).user,backup.jobname+"_"+backup.time+".zip").toString();
        cont.backups.add(backup);
        
        mapp.writerWithDefaultPrettyPrinter().writeValue(backuppath.toFile(), cont);
    }
    public static List<Backup> getBackups(String job, String address) throws JsonParseException, JsonMappingException, IOException{
        List<Backup> list = new ArrayList<>();
        ObjectMapper mapp = new ObjectMapper();
        Agent.Container cont = mapp.readValue(backuppath.toFile(), Agent.Container.class);
        
        for (Backup backups : cont.backups){
           
            if(backups.address.equals(address) && backups.jobname.equals(job)){
                
                list.add(backups);
            }else if (address.equals("all")&&job.equals("all")){
                list.add(backups);
            }
        }
        return list;
    }
    public  static Backup getbackup(String job, String address, String time) throws JsonParseException, JsonMappingException, IOException{
        for (Backup backup : getBackups(job, address)){
            if(backup.time.equals(time)){
                return backup;
            }
        }
        System.err.println("no backup found!");
        return null;
    }

}
public static class Container{
    @JsonProperty("backups")
    public List<Backup> backups = new ArrayList<>();

    
}
 



}
