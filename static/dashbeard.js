
var http =new XMLHttpRequest();
var job;
var classes = document.getElementsByClassName("vanish");
var tb;
var responsed;
var evt;
var rec;
document.getElementById("new_user").style.display ="none";
document.getElementById("message").onclick=()=>{
  document.getElementById("message").innerHTML=null;
}
document.getElementById("notif").onclick=()=>{
  document.getElementById("notif").innerHTML=null;
}
document.addEventListener("DOMContentLoaded", function() {
  
  for (let i = 0; i < classes.length; i++){
    classes[i].style.display = "none";
    document.getElementById("notif").style.display = "none";
  }
  getagents();
  
});

function getagents(){
  http.open("GET", "/ui/agents");
  http.setRequestHeader("Content-Type","agent/all");
  http.setRequestHeader("Accept", "application/xml");
  http.send();
  http.onreadystatechange = ()=>{
    if(http.readyState==4&&http.status == 200){
  let table = document.getElementById("agents").innerHTML;
  if (http.responseXML == null){
    alert("No agents found!")
  }else{
  for (let i=0; i<http.responseXML.getElementsByTagName("agent").length;i++){
    var address = http.responseXML.getElementsByTagName("agent")[i].getElementsByTagName("address")[0].childNodes[0].nodeValue;
    let user = http.responseXML.getElementsByTagName("agent")[i].getElementsByTagName("user")[0].childNodes[0].nodeValue;
    table=table+"<tr><th>"+address+ "</th><th>"+user+ "</th><th id='extend' onclick = \"getjobs('"+address+"')\" >extand</th><th id='del' onclick = \"delagent('"+address+"')\" >remove</th></tr>"
    
  }document.getElementById("agents").innerHTML = table;
  let classes = document.getElementsByClassName("vanish");
  for (let i = 0; i < classes.length; i++){
    classes[i].style.display = "none";

  }
}}
  }  
}

function getjobs(address){
  
  var jttp = new XMLHttpRequest();
  jttp.open("GET", "/ui/job/"+address);
  jttp.setRequestHeader("Content-Type","job/all");
  jttp.setRequestHeader("Accept", "application/xml");
  jttp.overrideMimeType('application/xml');
  jttp.send();
  
  
  jttp.onreadystatechange = ()=>{
    responsed = jttp.responseXML;
    if(jttp.readyState==4&&jttp.status == 200){
    
    let table ="<tr><th>Job name</th><th>Job action</th><th>source path</th><th>destination path</th><th>trigger</th><th>user</th><th>control</th></tr>";
       
    for (let i=0; i<jttp.responseXML.getElementsByTagName("job").length;i++){
      document.getElementById("jobs").innerHTML = null;
      
      var job_name = jttp.responseXML.getElementsByTagName("job")[i].getElementsByTagName("job_name")[0].childNodes[0].nodeValue;
      
      let job_action = jttp.responseXML.getElementsByTagName("job")[i].getElementsByTagName("job_action")[0].childNodes[0].nodeValue;
      
      let fromP = jttp.responseXML.getElementsByTagName("job")[i].getElementsByTagName("from_path")[0].childNodes[0].nodeValue;
      
      let toP = jttp.responseXML.getElementsByTagName("job")[i].getElementsByTagName("to_path")[0].childNodes[0].nodeValue;
      
      let trigger = jttp.responseXML.getElementsByTagName("job")[i].getElementsByTagName("trigger")[0].childNodes[0].nodeValue;
      
      let user = jttp.responseXML.getElementsByTagName("job")[i].getElementsByTagName("user")[0].childNodes[0].nodeValue;
      let style = "";
      let styled = "";
if (job_name.endsWith("!")) {
    style = "style='text-decoration: line-through;'";
}
if (user.endsWith("!")) {
    styled = "style='color: red;'";
}
var addbutton = "<button id='addjob' onclick='addjob(\""+address+"\")'>add new job</button><br>";
console.log(user)
let tb = "<tr><th " + style + ">" + job_name.replace("!","") + "</th><th " + style + ">" + job_action + "</th><th " + style + ">" + fromP + "</th><th " + style + ">" + toP + "</th><th " + style + ">" + trigger + "</th><th " +styled+">"+user.replace("!","")+"</th><th id='control' onclick='show(\"" + job_name + "\",\"" + address + "\",\""+user.replace("!","")+"\")'>control</th></tr>";
console.log(address)
table = table + tb  ;
    
  }
  table = table+'<div id=\"backuptable\"></div>' +addbutton;
  document.getElementById("jobs").innerHTML = "<caption id='tablename'> Job list of "+address+"</caption>"+table;
    for (let i = 0; i < classes.length; i++){
    classes[i].style.display = "none";
  }
}}
};
function show(job, address, user){

  
    let table ="<tr><th>Job name</th><th>Job action</th><th>source path</th><th>destination path</th><th>trigger</th><th>control</th></tr>";
       
    for (let i=0; i<responsed.length;i++){
      var job_name = responsed[i].getElementsByTagName("job_name")[0].childNodes[0].nodeValue;
      
      var job_action = responsed[i].getElementsByTagName("job_action")[0].childNodes[0].nodeValue;
      
      var fromP = responsed[i].getElementsByTagName("from_path")[0].childNodes[0].nodeValue;
      
      var toP = responsed[i].getElementsByTagName("to_path")[0].childNodes[0].nodeValue;
      
      var trigger = responsed[i].getElementsByTagName("trigger")[0].childNodes[0].nodeValue;
      
      tb = "<tr><th>"+job_name+"</th><th>"+job_action+"</th><th>"+fromP+"</th><th>"+toP+"</th><th>"+trigger+"</th><th id='control' 'onclick='show(\""+job_name+"\",\""+address+"\")'>control</th></tr>";
      table=table+ tb;
    
    }
    document.getElementById("job_att").innerHTML = '<p>'+job+'</p><table id="backups"><tr><th>time&date</th> <th>size</th> <th>files</th></tr></table><button type="button" id="del" onclick = "del(\''+job+'\',\''+address+'\')">remove </button>'+
  '<button type="button" id="dess" onclick = "des(\''+address+'\',\''+job+'\')">desable </button>' +
  '<button type="button" id="ena" onclick = "ena(\''+address+'\',\''+job+'\')">enable </button>'+
  '<button type="button" id="run" onclick = "run(\''+address+'\',\''+job+'\')"> run </button><br>'+
    ` <lable for="jobaction">job action</lable>  
      <select id="jobaction">
      <option value="copy">copy</option>
      <option value="send">send</option>
      </select>
      <label for="from">from path</label>
      <input type="text" id="from" required><br>
      <label for="to">to path</label>
      <input type="text" id="to" required><br>
      <label for="trigger">trigger </label>
      <input type="text" id="trigger" required><br>
      <label for="user"> username</label>
      <input type="text" id="user" required><br>`;
    
    document.getElementById("job_att").innerHTML =document.getElementById("job_att").innerHTML+'<button type="button" id="set" onclick = "set(\''+address+'\',\''+job+'\')"> set </button><br>';
    for (let i = 0; i < classes.length; i++){
    classes[i].style.display = "block";
  }

  getbackups(address,job, user)
  
}
function connect(){
  let address = document.getElementById("address_agent").value;
  let user = document.getElementById("username").value;
  let pass = document.getElementById("password").value;
  if(address == "" || user == "" || pass == ""&& pass.length >= 8){
     document.getElementById("message").innerHTML = "please fill the form to connect to the desired agent!";
    }else {fetch("/ui/agents", {
  method: "POST",
  headers: {
    "Content-Type": "agent/connect"
  },
  body: "address="+address+"&user="+user+"&pass="+pass
})
.then(res => res.text())
.then(data => {
  document.getElementById("message").innerHTML = data;
});
 
}
}
function del(job, address){
  if (evt) {
    evt.close();
  }
jtp = new XMLHttpRequest();
  jtp.open("GET", "/ui/job/"+job+":"+address);
  jtp.setRequestHeader("Content-Type","job/dell");
  jtp.send();
  
    
  
  jtp.onreadystatechange = ()=>{if (jtp.status == 200){
    getjobs(address);
    document.getElementById("message").innerHTML = "job "+job+" is deleted from "+address+"!";
    
  }}
  
  
}
function delagent(address){
jtp = new XMLHttpRequest();
alert("remove agent with address" + address+"!")
  jtp.open("GET", "/ui/agents/"+address);
  jtp.setRequestHeader("Content-Type","agent/del");
  jtp.send();
  if (jtp.status == 200){
    document.getElementById("message").innerHTML = "agent"+address+" is deleted !";
  }
  if (evt) {
    evt.close();
  }
  getagents();
}
   
function set(address, jobname){
if(address == ""||document.getElementById("jobaction").value =="" || document.getElementById("from").value == ""|| document.getElementById("to").value==""||document.getElementById("trigger").value==""){
     document.getElementById("message").innerHTML = "please fill the form to add or set a job!";
    }else {fetch("/ui/job", {
  method: "POST",
  headers: {
    "Content-Type": "job/set"
  },
  //,\''+document.getElementById("jobname").value+'\',\''+document.getElementById("jobaction").value+'\',\''+document.getElementById("from").value+'\',\''+document.getElementById("to").value+'\',\''+document.getElementById("trigger").value+'\',\''+document.getElementById("user").value+'\'
  body: "address="+address+"&jobN="+jobname+"&jobA="+document.getElementById("jobaction").value+"&from="+document.getElementById("from").value+"&to="+document.getElementById("to").value+"&trigger="+document.getElementById("trigger").value+"&juser="+document.getElementById("user").value
})
.then(async response => {
            if (response.status === 200) {
                const data = await response.text();
              document.getElementById("message").innerHTML = data;
              getjobs(address);
              if (evt) {
    evt.close();
  }
            } else {
                const data_1 = await response.text();
              document.getElementById("message").innerHTML = "Error: " + data_1;
            }

        })
        .catch(error => {
            document.getElementById("message").innerHTML = "Request failed: " + error;
        });
 
}

}


function des(address, job){
  let dtp = new XMLHttpRequest();
  dtp.open("GET", "/ui/job/"+address+":"+job);
  dtp.setRequestHeader("Content-Type","job/des");
  dtp.send();
  dtp.onreadystatechange = ()=>{
    console.log("job is desabled!")
    getjobs(address);
    
  }
  if (evt) {
    evt.close();
  }

}
 function ena(address, job){
  let dtp = new XMLHttpRequest();
  dtp.open("GET", "/ui/job/"+address+":"+job);
  dtp.setRequestHeader("Content-Type","job/ena");
  dtp.send();
  dtp.onreadystatechange = ()=>{
    console.log("job is enabled!")
    getjobs(address);
    
  }
  if (evt) {
    evt.close();
  }

}   
 
function addjob(address){
let newjobform=    `   
        <lable for="job_name">job name</lable><br>
        <input type="text" id="job_name" required><br>
        <label for="job_action">job action</label>
       <select id="jobaction">
    
      <option value="copy">copy</option>
      <option value="send">send</option>
      </select>
        <label for="fromN">from path</label>
        <input type="text" id="fromN" required><br>
        <label for="toN">to path</label>
        <input type="text" id="toN" required><br>
        <label for="triggerN">trigger </label>
        <input type="text" id="triggerN" required><br>
        <label for="userN"> username</label>
        <input type="text" id="userN" required><br>`;
document.getElementById("newjobform").innerHTML= newjobform +"<button onclick='newjob(\""+address+"\")'>add job</button>";
}

function newjob(address){
if(address == ""||document.getElementById("jobaction").value =="" ||document.getElementById("job_name").value =="" || document.getElementById("fromN").value == ""|| document.getElementById("toN").value==""||document.getElementById("triggerN").value==""){
     document.getElementById("message").innerHTML = "please fill the form to add or set a job!";
    }else {fetch("/ui/job", {
  method: "POST",
  headers: {
    "Content-Type": "job/add"
  },
  //,\''+document.getElementById("jobname").value+'\',\''+document.getElementById("jobaction").value+'\',\''+document.getElementById("from").value+'\',\''+document.getElementById("to").value+'\',\''+document.getElementById("trigger").value+'\',\''+document.getElementById("user").value+'\'
  body: "address="+address+"&jobN="+document.getElementById("job_name").value+"&jobA="+document.getElementById("jobaction").value+"&from="+document.getElementById("fromN").value+"&to="+document.getElementById("toN").value+"&trigger="+document.getElementById("triggerN").value+"&juser="+document.getElementById("userN").value
})
.then(async response => {
            if (response.status === 200) {
                const data = await response.text();
              document.getElementById("message").innerHTML = data;
              getjobs(address);
            } else {
                const data_1 = await response.text();
              document.getElementById("message").innerHTML = "Error: " + data_1;
            }
        })
        .catch(error => {
            document.getElementById("message").innerHTML = "Request failed: " + error;
        });
 
}

}
function run(address, job){
jtp = new XMLHttpRequest();
  jtp.open("GET", "/ui/job/"+address+":"+job);
  jtp.setRequestHeader("Content-Type","job/run");
  jtp.send();
  jtp.onreadystatechange=()=>{
    if(jtp.readyState == 200){
      document.getElementById("message").innerHTML="job complite its task!";
    }
  }
  if (evt) {
    evt.close();
  }
}

function newuser(){
  let username=document.getElementById("user_name").value;
  let userpass = document.getElementById("pass_wd").value;
  if(username && userpass&&userpass.length>=8){
  fetch("/user", {
  method: "POST",
  headers: {
    "Content-Type": "user/new"
  },
  //,\''+document.getElementById("jobname").value+'\',\''+document.getElementById("jobaction").value+'\',\''+document.getElementById("from").value+'\',\''+document.getElementById("to").value+'\',\''+document.getElementById("trigger").value+'\',\''+document.getElementById("user").value+'\'
  body: "username="+username+"&passwd="+userpass
})
.then(async response =>{document.getElementById("message").innerHTML=await response.text()});
}else{document.getElementById("message").innerHTML="messing username or passwoed! pleas inter both before adding user"}
}

function getbackups(address, job, user) {
 if (evt) {
    evt.close();
  }

  evt = new EventSource("/backup/" + job + ":" + address);

    evt.onmessage = function(e) {
      rec=e.data.length;
        

        // Parse string to XML
        let parser = new DOMParser();
        let xmlDoc = parser.parseFromString(e.data, "application/xml");

        let bacuptable = document.getElementById("backups");
        let message = "";

        // Loop over backup entries
        let times = xmlDoc.getElementsByTagName("time");
        let sizes = xmlDoc.getElementsByTagName("size");
        let contents = xmlDoc.getElementsByTagName("contants");
        for (let i = 0; i < times.length; i++) {
            let time = times[i].textContent;
            let size = sizes[i].textContent;
            let content = contents[i]?.textContent || "";
            let backupname = job+"_"+time;
            

            message += `
                <tr>
                    <td>${time}</td>
                    <td>${size}</td>
                    <td>${content}</td>
                    <td onclick='getbackup("${user}","${backupname}","${address}")'>download</td>
                </tr>`;
        }
        bacuptable.innerHTML = "<tr><th>time&date</th> <th>size</th> <th>files</th><th>download</tr>"+message;
    };
}
function showuseradder(){
document.getElementById("new_user").style.display = "block";
document.getElementById("hide").style.display = "none";
}
var evtSource = new EventSource("/user");

evtSource.onmessage = function(event) {
    var data = event.data;
    document.getElementById("notif").style.display="block";
    document.getElementById("notif").innerHTML="⚠️ users missing: " + data;
};
function getbackup(jobname, backuptime, address){

    let xhr = new XMLHttpRequest();
    xhr.open("GET", "/backup/" + address+":"+jobname+":"+backuptime, true);
    xhr.setRequestHeader("Content-Type","backup/download")
    xhr.responseType = "blob";   // important: we want binary data, not text

    xhr.onload = function () {
        if (xhr.status === 200) {
            // Create a blob URL from the response
            let blob = xhr.response;
            let url = window.URL.createObjectURL(blob);

            // Create a temporary link element
            let a = document.createElement("a");
            a.href = url;
            a.download = filename; // suggest filename to save as
            document.body.appendChild(a);
            a.click();

            // Clean up
            a.remove();
            window.URL.revokeObjectURL(url);
        } else {
            console.error("Download failed, status:", xhr.status);
            document.getElementById("message").innerHTML = "Download failed, status: "+xhr.status
        }
    };

    xhr.onerror = function () {
        console.error("Network error while downloading file");
    };

    xhr.send();
}



