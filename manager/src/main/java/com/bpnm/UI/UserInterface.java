package com.bpnm.UI;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.bpnm.manager.Agent;
import com.bpnm.manager.Agent.Backup;
import com.bpnm.manager.Agent.Job;
import com.bpnm.manager.JobManager;
import com.bpnm.manager.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


public class UserInterface{
@WebServlet("/ui/home/*")
public static  class Dashboard extends HttpServlet {

@Override
public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
    Path htmlpath = Paths.get(System.getProperty("user.dir"), "static", "dashbeard.html");
    Path csspath = Paths.get(System.getProperty("user.dir"), "static", "dashbeard.css");
    Path jspath = Paths.get(System.getProperty("user.dir"), "static", "dashbeard.js");


    if(req.getPathInfo().substring(1).equals("") || req.getPathInfo().substring(1).endsWith(".html")){res.setContentType("text/html");
    res.setCharacterEncoding("UTF-8");

    try (BufferedReader reader = Files.newBufferedReader(htmlpath);
         PrintWriter out = res.getWriter()) {
        String line;
        while ((line = reader.readLine()) != null) {
            out.println(line);
        }
    }}else if(req.getPathInfo().substring(1).endsWith(".css")){
        res.setContentType("text/css");
    res.setCharacterEncoding("UTF-8");

    try (BufferedReader reader = Files.newBufferedReader(csspath);
         PrintWriter out = res.getWriter()) {
        String line;
        while ((line = reader.readLine()) != null) {
            out.println(line);
        }
    }
    }else if(req.getPathInfo().substring(1).endsWith(".js")){
        res.setContentType("text/js");
    res.setCharacterEncoding("UTF-8");

    try (BufferedReader reader = Files.newBufferedReader(jspath);
         PrintWriter out = res.getWriter()) {
        String line;
        while ((line = reader.readLine()) != null) {
            out.println(line);
        }
    }
    }else{
        res.sendError(500);
    }
}




}
//this will get the agent data or rermove the agent or add/connect to a new agent
@WebServlet("/ui/agents/*")
public static  class AgentsHandle extends HttpServlet{
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException{
        if(null != req.getContentType()
        )switch (req.getContentType()) {
            case "agent/del" -> {Agent.dellagent((req.getPathInfo().substring(0)).replace("/", ""));}
            case "agent/all" -> {res.setContentType("application/xml");
                int i = 0;
                
                try (PrintWriter test = res.getWriter()) {
                    test.println("""
                        <?xml version="1.0" encoding="UTF-8"?>
                        <response id =\"res\">""");
                    for (String[] elem : Agent.getagentslist()) {
                        test.println("<agent>\n<address>"+elem[0]+"</address>\n"+
                                "<user>"+ elem[1]+"</user>\n</agent>");
                                i++;
                    }
                    
                    test.println("</response>");
                    test.flush();
                }
}

                
            default -> {res.sendError(404);
            }
        }
         
    }
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException{
        if(req.getContentType().equals("agent/connect")){
            BufferedReader reader = req.getReader();
StringBuilder raw = new StringBuilder();
String line;
while ((line = reader.readLine()) != null) {
    raw.append(line);
}
String address = new String();
String user = new String();
String pass = new String();
String body = raw.toString();  
String[] bodyparts = body.split("&");
PrintWriter text = res.getWriter();
for (String parts :bodyparts){
    String[] var= parts.split("=");
    
                switch (var[0]) {
                    case "address" -> address = var[1];
                    case "user" -> user = var[1];
                    case "pass" -> pass = var[1];
                    default -> {
                        res.sendError(404);
                    }
                }
         
} 

 List<String[]> list = Agent.connect(address, user, pass);
 
 if ( !list.isEmpty()){int i = 0;
                try (PrintWriter test = res.getWriter()) {
                    test.println("""
                        <?xml version="1.0" encoding="UTF-8"?>
                        <response id =\"res\">""");
                    for (String[] elem : list) {
                        test.println("<agent>\n<address>"+elem[0]+"</address>\n"+
                                "<user>"+ elem[1]+"</user>\n</agent>");
                                i++;
                    }
                    
                    test.println("</response>");
                    test.flush();
                }
text.println("succes!");}else{
    text.println("error");
}
}
            


        
    }
}
@WebServlet("/ui/job/*")
public static class Jobhandler extends HttpServlet{
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException{
        
        if(null != req.getContentType())switch (req.getContentType()) {
            case "job/all" -> {
                res.setContentType("text/xml");
                PrintWriter text = res.getWriter();
                String att = req.getPathInfo().substring(1);
                List<String[]> list = Agent.Job.getalljob(att);
                text.println("""
                        <?xml version="1.0" encoding="UTF-8"?>
                        <response>""");
                
                for (String[] ele:list){
                    
                            text.println("<job>");
                    text.println("<job_name >"+ele[0]+"</job_name>");
                    text.println("<job_action>"+ele[1]+"</job_action>");
                    text.println("<from_path>"+ele[2]+"</from_path>");
                    text.println("<to_path>"+ele[3]+"</to_path>");
                    text.println("<trigger>"+ele[4]+"</trigger>");
                    text.println("<user>"+ele[5]+"</user>");
                    text.println("</job>");}
                    
                

                text.println("</response>");
                text.flush();
            }case "job/get" -> {
                res.setContentType("applicatin/json");
                PrintWriter text = res.getWriter();
                String[] att = req.getPathInfo().substring(1).split(":");

                if(att.length==2){text.println(JobManager.getjoblist(att[0]));}else{res.sendError(405);}
            }
            case "job/dell" -> {
                res.setContentType("text/text");
                PrintWriter text = res.getWriter();
                String[] att = req.getPathInfo().substring(1).split(":");
                if(att.length==2){
                text.println(Agent.Job.deljob(att[0], att[1]));
}else{res.sendError(405);}
                
            }
            case "job/des" -> {
                //block job
                res.setContentType("text/text");
                PrintWriter text = res.getWriter();
                String[] att = req.getPathInfo().substring(1).split(":");
                if(att.length==2){
                text.println(Agent.Job.desablejob(att[0], att[1]));}
            }
            case "job/ena" -> {
                //allow job
                res.setContentType("text/text");
                PrintWriter text = res.getWriter();
                String[] att = req.getPathInfo().substring(1).split(":");
                text.println(Agent.Job.enablejob(att[0], att[1]));
            }
            case "job/run" -> {
                //force run job
                res.setContentType("text/text");
                PrintWriter text = res.getWriter();
                String[] att = req.getPathInfo().substring(1).split(":");
                text.println(Agent.Job.runjob(att[0], att[1]));
            }
            default -> {
                res.setStatus(404);
                PrintWriter text = res.getWriter();
                text.println("No seach a contant type!");
            }
        }
        else{res.setStatus(404);

        }
    }
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res ) throws IOException{
        if(null == req.getContentType()){
            PrintWriter text = res.getWriter();
            text.println("NO seach a contant type!");
        }else switch (req.getContentType()) {
            case "job/set" -> {
                //over here dumbass 
                res.setContentType("text/text");
                PrintWriter text = res.getWriter();
                BufferedReader reader = req.getReader();
                List<String> list = new ArrayList<>();
StringBuilder raw = new StringBuilder();
    raw.append(reader.readLine());

String[] body = raw.toString().split("&");
for (String ele : body){
    String[] eles = ele.split("=");
    if (null != eles[0])switch (eles[0]) {
        case "address" -> list.add(0,eles[1]);
        case "jobN" -> list.add(1,eles[1]);
        case "jobA" -> list.add(2,eles[1]);
        case "from" -> list.add(3,eles[1]);
        case "to" -> list.add(4,eles[1]);
        case "trigger" -> list.add(5,eles[1]);
        case "juser" -> { list.add(6,eles[1]);}
        default -> {System.err.println("element is not recognizable!"+eles[0]);}
                    }
}
Agent.Job jobed = new Agent.Job(list.get(1),list.get(2),list.get(3),list.get(4),list.get(5),list.get(6));
        

            text.println(Agent.Job.setjob(list.get(0), jobed));

            }case "job/add" -> {
                //over here dumbass 
                res.setContentType("text/text");
                PrintWriter text = res.getWriter();
                BufferedReader reader = req.getReader();
                List<String> list = new ArrayList<>();
StringBuilder raw = new StringBuilder();
    raw.append(reader.readLine());

String[] body = raw.toString().split("&");
for (String ele : body){
    String[] eles = ele.split("=");
    if (null != eles[0])switch (eles[0]) {
        case "address" -> list.add(0,eles[1]);
        case "jobN" -> list.add(1,eles[1]);
        case "jobA" -> list.add(2,eles[1]);
        case "from" -> list.add(3,eles[1]);
        case "to" -> list.add(4,eles[1]);
        case "trigger" -> list.add(5,eles[1]);
        case "juser" -> list.add(6,eles[1]);
        default -> {System.err.println("element is not recognizable!"+eles[0]);}
                    }
}
        Agent.Job jobed = new Agent.Job(list.get(1),list.get(2),list.get(3),list.get(4),list.get(5),list.get(6));
        

            text.println(Agent.Job.addjob(list.get(0), jobed));

            }
            default -> {
                PrintWriter text = res.getWriter();
                text.println("NO seach a contant type!");
            }
        }
    }}
@WebServlet("/backup/*")
public static class BackupHander extends HttpServlet {
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException{
        
        
        
        if(req.getContentType()==null){if(req.getPathInfo().length()!=0){
            String body= new String();
            String[] para=req.getPathInfo().substring(1).split(":");
            List<Backup> backups = Agent.Backup.getBackups(para[0], para[1]);
            res.setContentType("text/event-stream;charset=UTF-8");
            ServletOutputStream out = res.getOutputStream();
            
            res.setHeader("Cach-Control", "no-cach");
            res.setHeader("Connection", "keep-alive");
            for (Backup elem : backups) {
                body =body+ "<backup>"+"<time>"+elem.time+"</time><size>"+elem.size+"</size><contants>"+String.join("||", elem.contant)+"</contants></backup>";
                
            }
            String mess = "data: <?xml version=\"1.0\" encoding=\"UTF-8\"?><response>"+body+"</response>\n\n";
            
            out.write(mess.getBytes(StandardCharsets.UTF_8));
            out.flush();


        }}else
        if(req.getContentType().equals("backup/download")){
            String selected = req.getPathInfo().substring(1);
            Backup back = Agent.Backup.getbackup(selected.split(":")[1], selected.split(":")[0], selected.split(":")[2]);
            if(back==null){
                System.err.println("no backup found!");
                res.sendError(404);
            }else{
            String path = back.path;
            
        File file = new File(path);

        // Validate file path to prevent directory traversal
        if (!file.getCanonicalPath().startsWith(path)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        res.setContentType("application/zip");  // Or detect dynamically
    res.setHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
    res.setContentLengthLong(file.length());

    // Stream file content to response
    try (FileInputStream in = new FileInputStream(file);
         OutputStream out = res.getOutputStream()) {

        byte[] buffer = new byte[8192];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
        }
        out.flush();
    }}
        }
    }
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException{
        BufferedReader reader = req.getReader();
                
StringBuilder raw = new StringBuilder();
    raw.append(reader.readLine());
        
        if(req.getContentType().equals("backup/new")){
            int i=0;
            List<String> contant=new ArrayList<>();
            List<String> list=new ArrayList<>();
            
            for(String mess:raw.toString().split("&")){
                switch (mess.split("=")[0]) {
                    case "time" -> {list.add(0,mess.split("=")[1]); }
                    case "size" -> {list.add(1,mess.split("=")[1]);}
                    case "path" -> {list.add(2,mess.split("=")[1]);}
                    case "content" -> {contant.add(mess.split("=")[1]);}
                    default -> res.sendError(400);
                }
            }
            Backup back = new Backup(req.getPathInfo().substring(1).split(":")[0],req.getPathInfo().substring(1).split(":")[1] , list.get(0), Long.parseLong(list.get(1),10), contant);
            Agent.Backup.regestor(back);    
        
        }
    }
}
@WebServlet("/user/*")
public static class UserHandler extends HttpServlet{
    List<String> userlist = new ArrayList<>();
    String alert=new String();
    
@Override
public void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException{


if(req.getContentType()==null){
    res.setContentType("text/event-stream;charset=UTF-8");
            ServletOutputStream out = res.getOutputStream();
            res.setHeader("Cach-Control", "no-cach");
            res.setHeader("Connection", "keep-alive");
            String message = User.passlessusers().toString().replaceAll("[\\[\\]]", "");
            
            if(!userlist.isEmpty()){
    alert = "data: "+message+"\n\n";}
            
            out.write(alert.getBytes(StandardCharsets.UTF_8));
            out.flush();


}else 
if(req.getContentType().equals("user/info")){
    PrintWriter writ = res.getWriter();
    if(User.getuserinfo(req.getPathInfo().substring(1)).username.equals("!")){
    userlist.add(req.getPathInfo().substring(1));
    
for (Agent agent:Agent.getagents()){
    for(Job job:agent.joblist){
        if(job.user.equals(req.getPathInfo().substring(1))){
            job.user = job.user+"!";
            Agent.Job.setjob(agent.agent_address, job);
        }
    }

}
 

} 
    writ.println("username="+User.getuserinfo(req.getPathInfo().substring(1)).username+"&passwd="+User.getuserinfo(req.getPathInfo().substring(1)).password);

}
}
@Override
public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException{
    if(req.getContentType().equals("user/new")){
    BufferedReader reader = req.getReader();
    List<String> list = new ArrayList<>();
    StringBuilder raw = new StringBuilder();
    raw.append(reader.readLine());

String[] body = raw.toString().split("&");
for (String ele : body){
    String[] eles = ele.split("=");
    if (null != eles[0])switch (eles[0]) {
        case "username" -> list.add(0,eles[1]);
        case "passwd" -> list.add(1,eles[1]);
        default -> {System.err.println("element is not recognizable!"+eles[0]);}}
}
    try {
        User newuser = new User(list.get(0),list.get(1));
        User.registeruser(newuser);
    } catch (InterruptedException e) {
System.err.println("yet another error IDK the caus of it! " +e);           }
    res.getWriter().println("user added");

    }

}
}



}