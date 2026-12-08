**free                                                                                              
ctl-opt dftactgrp(*no) actgrp(*new) option(*srcstmt : *nodebugio);                                  
                                                                                                    
dcl-f QUIZDSPF workstn sfile(QUIZSFL : rrn);                                                        
dcl-f QUIZSCORE usage(*output);                                                                     
                                                                                                    
dcl-ds pgmStatus psds;                                                                              
  jobUser char(10) pos(254);                                                                        
end-ds;                                                                                             
                                                                                                    
dcl-pr CEERAN0 extproc('CEERAN0');                                                                  
  seed int(10);                                                                                     
  ranNum float(8);                                                                                  
  feedback char(12) options(*omit);                                                                 
end-pr;                                                                                             
                                                                                                    
dcl-ds textLines;                                                                                   
  LINE1;                                                                                            
  LINE2;                                                                                            
  LINE3;                                                                                            
  LINE4;                                                                                            
  LINE5;                                                                                            
  LINE6;                                                                                            
  lines like(LINE1) dim(6) pos(1);                                                                  
end-ds;                                                                                             
                                                                                                    
dcl-c BANK_SIZE 20;                                                                                 
dcl-c PICK 5;                                                                                       
dcl-c LINES_PER_Q 6;                                                                                
dcl-c LETTERS 'ABCD';                                                                               
dcl-c INDENT '      ';                                                                              
                                                                                                    
dcl-s qBank char(92) dim(120) ctdata perrcd(1);                                                     
dcl-s rrn packed(4 : 0);                                                                            
dcl-s seed int(10) inz(0);                                                                          
dcl-s used int(5);                                                                                  
dcl-s marked ind;                                                                                   
                                                                                                    
newRound();                                                                                         
                                                                                                    
dou *in03;                                                                                          
  write QUIZFTR;                                                                                    
  exfmt QUIZCTL;                                                                                    
  if *in05;                                                                                         
    newRound();                                                                                     
  elseif not *in03 and not marked;                                                                  
    checkAnswers();                                                                                 
  endif;                                                                                            
enddo;                                                                                              
                                                                                                    
*inlr = *on;                                                                                        
return;                                                                                             
                                                                                                    
dcl-proc newRound;                                                                                  
  dcl-s pool int(5) dim(BANK_SIZE);                                                                 
  dcl-s i int(5);                                                                                   
  dcl-s j int(5);                                                                                   
  dcl-s hold int(5);                                                                                
  dcl-s r float(8);                                                                                 
                                                                                                    
  for i = 1 to BANK_SIZE;                                                                           
    pool(i) = i;                                                                                    
  endfor;                                                                                           
                                                                                                    
  *in90 = *on;                                                                                      
  write QUIZCTL;                                                                                    
  *in90 = *off;                                                                                     
                                                                                                    
  %subarr(*in : 31 : 3) = *off;                                                                     
  *in40 = *off;                                                                                     
  %subarr(*in : 51 : 6) = *off;                                                                     
  %subarr(*in : 71 : 6) = *off;                                                                     
                                                                                                    
  for rrn = 1 to PICK;                                                                              
    CEERAN0(seed : r : *omit);                                                                      
    j = rrn + %int(r * (BANK_SIZE - rrn + 1));                                                      
    hold = pool(rrn);                                                                               
    pool(rrn) = pool(j);                                                                            
    pool(j) = hold;                                                                                 
                                                                                                    
    layoutQuestion((pool(rrn) - 1) * LINES_PER_Q + 1);                                              
    ANSWER = ' ';                                                                                   
    MARK = ' ';                                                                                     
    write QUIZSFL;                                                                                  
  endfor;                                                                                           
                                                                                                    
  marked = *off;                                                                                    
  *in91 = *on;                                                                                      
  *in35 = *off;                                                                                     
  RCDNBR = 1;                                                                                       
  SCORE = ' ';                                                                                      
  MSG = 'Type A, B, C or D for each question.';                                                     
end-proc;                                                                                           
                                                                                                    
dcl-proc layoutQuestion;                                                                            
  dcl-pi *n;                                                                                        
    q int(10) const;                                                                                
  end-pi;                                                                                           
  dcl-s i int(5);                                                                                   
                                                                                                    
  textLines = ' ';                                                                                  
  LINEOPT = ' ';                                                                                    
  used = 0;                                                                                         
  addWrapped(%char(rrn) + '. ' : qBank(q) : ' ');                                                   
  for i = 1 to 4;                                                                                   
    addWrapped('   ' + %subst(LETTERS : i : 1) + '. ' : qBank(q + i)                                
               : %subst(LETTERS : i : 1));                                                          
  endfor;                                                                                           
  QKEY = qBank(q + 5);                                                                              
  markQuestionLines();                                                                              
end-proc;                                                                                           
                                                                                                    
dcl-proc markQuestionLines;                                                                         
  dcl-s i int(5);                                                                                   
                                                                                                    
  for i = 1 to %len(LINEOPT);                                                                       
    *in(60 + i) = %subst(LINEOPT : i : 1) = ' ';                                                    
  endfor;                                                                                           
end-proc;                                                                                           
                                                                                                    
dcl-proc addWrapped;                                                                                
  dcl-pi *n;                                                                                        
    lead varchar(6) const;                                                                          
    text char(92) const;                                                                            
    tag char(1) const;                                                                              
  end-pi;                                                                                           
  dcl-s rest varchar(92);                                                                           
  dcl-s prefix varchar(6);                                                                          
  dcl-s p int(10);                                                                                  
                                                                                                    
  rest = %trimr(text);                                                                              
  prefix = lead;                                                                                    
  dow %len(rest) > %len(LINE1) - %len(prefix);                                                      
    p = %scanr(' ' : rest : 1 : %len(LINE1) - %len(prefix) + 1);                                    
    used += 1;                                                                                      
    lines(used) = prefix + %subst(rest : 1 : p - 1);                                                
    %subst(LINEOPT : used : 1) = tag;                                                               
    rest = %subst(rest : p + 1);                                                                    
    prefix = %subst(INDENT : 1 : %len(lead));                                                       
  enddo;                                                                                            
  used += 1;                                                                                        
  lines(used) = prefix + rest;                                                                      
  %subst(LINEOPT : used : 1) = tag;                                                                 
end-proc;                                                                                           
                                                                                                    
dcl-proc checkAnswers;                                                                              
  dcl-s firstBad packed(4 : 0) inz(0);                                                              
  dcl-s right int(5) inz(0);                                                                        
  dcl-s i int(5);                                                                                   
                                                                                                    
  for rrn = 1 to PICK;                                                                              
    chain rrn QUIZSFL;                                                                              
    markQuestionLines();                                                                            
    *in33 = %check(LETTERS : ANSWER) > 0;                                                           
    if *in33 and firstBad = 0;                                                                      
      firstBad = rrn;                                                                               
    endif;                                                                                          
    update QUIZSFL;                                                                                 
  endfor;                                                                                           
                                                                                                    
  if firstBad > 0;                                                                                  
    *in35 = *on;                                                                                    
    RCDNBR = firstBad;                                                                              
    MSG = 'Question ' + %char(firstBad) + ': type A, B, C or D.';                                   
    return;                                                                                         
  endif;                                                                                            
                                                                                                    
  for rrn = 1 to PICK;                                                                              
    chain rrn QUIZSFL;                                                                              
    markQuestionLines();                                                                            
    *in31 = ANSWER = QKEY;                                                                          
    *in32 = not *in31;                                                                              
    *in40 = *on;                                                                                    
    for i = 1 to %len(LINEOPT);                                                                     
      *in(50 + i) = %subst(LINEOPT : i : 1) = QKEY;                                                 
      *in(70 + i) = *in32 and %subst(LINEOPT : i : 1) = ANSWER;                                     
    endfor;                                                                                         
    if *in31;                                                                                       
      MARK = 'OK';                                                                                  
      right += 1;                                                                                   
    else;                                                                                           
      MARK = 'X  Answer: ' + QKEY;                                                                  
    endif;                                                                                          
    update QUIZSFL;                                                                                 
  endfor;                                                                                           
                                                                                                    
  SCTIME = %timestamp();                                                                            
  SCUSER = jobUser;                                                                                 
  SCSCORE = right;                                                                                  
  write SCORER;                                                                                     
                                                                                                    
  marked = *on;                                                                                     
  *in35 = *off;                                                                                     
  RCDNBR = 1;                                                                                       
  SCORE = 'Score: ' + %char(right) + ' of 5';                                                       
  MSG = 'Press F5 for new questions.';                                                              
end-proc;                                                                                           
                                                                                                    
**ctdata qBank                                                                                      
What is the main role of X-Analysis in the modernization journey?                                   
It assigns X-Modernize AI user roles                                                                
It downloads the converted application                                                              
It processes customer payments                                                                      
It analyzes the application and creates App Areas                                                   
D                                                                                                   
Why should an App Area be created instead of immediately modernizing the entire application?        
To remove the application's dependencies                                                            
To modernize manageable, meaningful parts of the application                                        
To avoid analyzing the application                                                                  
To combine unrelated applications                                                                   
B                                                                                                   
Where do you obtain the information needed to connect X-Analysis with X-Modernize AI?               
Studio Project Details under App Areas                                                              
Modernization Slice Conversion Summary                                                              
Customer Portal Configuration under XA Integration                                                  
Downloaded converted-code folder                                                                    
C                                                                                                   
How is the connection between X-Analysis and X-Modernize AI completed?                              
By giving both products the same project name                                                       
By downloading the config file from X-Modernize AI Studio and uploading it to X-Analysis            
By creating matching user passwords                                                                 
By downloading a completed Slice                                                                    
B                                                                                                   
What is the main purpose of the X-Modernize AI Customer Portal?                                     
To manage account information, configuration, and access to Studio                                  
To create and submit Modernization Slices                                                           
To run the downloaded converted application                                                         
To define application programs in X-Analysis                                                        
A                                                                                                   
What is the main purpose of X-Modernize AI Studio?                                                  
To manage invoices and payment methods                                                              
To install X-Analysis on IBM i                                                                      
To manage Projects, App Areas, and Modernization Slices                                             
To create customer login credentials                                                                
C                                                                                                   
Where do you configure your own LLM API for use with X-Modernize AI?                                
Inside the downloaded converted code                                                                
In Customer Portal Configuration under LLM API Keys                                                 
Inside the Studio Project description                                                               
Inside an X-Analysis App Area                                                                       
B                                                                                                   
What information is generally required when adding your own LLM API?                                
Project name, App Area, and output folder                                                           
Username, project status, and credit balance                                                        
Repository name, Slice name, and description                                                        
LLM provider, reference name, and API key                                                           
D                                                                                                   
What LLM option is already available if a customer does not add their own API?                      
The preconfigured Fresche LLM                                                                       
The Modernization Slice                                                                             
The X-Analysis repository                                                                           
The customer's Git provider                                                                         
A                                                                                                   
Which methods can be used to move an App Area from X-Analysis to X-Modernize AI?                    
Customer Portal message or support ticket                                                           
LLM API or converted-code download                                                                  
Direct upload to X-Modernize AI or download and upload a ZIP                                        
Email attachment or printed report                                                                  
C                                                                                                   
Where can you manually upload an exported App Area ZIP in X-Modernize AI Studio?                    
On the Studio sign-in page                                                                          
On Project Details using Upload App Areas                                                           
On the Conversion Summary page                                                                      
On the Customer Portal Account page                                                                 
B                                                                                                   
Where do uploaded App Areas appear within a Project?                                                
In the Application Areas (App Areas) section                                                        
In the Account Balance section                                                                      
In the Customer Support section                                                                     
In the Transaction History section                                                                  
A                                                                                                   
What information does an App Area represent inside a Project?                                       
As a metadata entry showing selected programs, files, and modules                                   
As a payment record with a credit value                                                             
As an automatically completed modernization                                                         
As a separate X-Modernize AI user account                                                           
A                                                                                                   
How many App Areas can be associated with a Project?                                                
One App Area for each X-Modernize AI user                                                           
Exactly two App Areas per Project                                                                   
Only one App Area for the entire Project                                                            
Multiple App Areas, based on what the application requires                                          
D                                                                                                   
Where are App Areas used during the X-Modernize AI modernization workflow?                          
When creating an account password                                                                   
When purchasing modernization credits                                                               
When configuring Customer Portal preferences                                                        
When creating a Modernization Slice                                                                 
D                                                                                                   
How do you begin adding a Modernization Slice?                                                      
Select Add LLM in the Customer Portal                                                               
Select Download Converted Code                                                                      
Select Add Modernization under Project Details                                                      
Select Initialize Repository in X-Analysis                                                          
C                                                                                                   
What information is used to configure a new Modernization Slice?                                    
Account balance and transaction history                                                             
Organization name and payment method                                                                
Customer password and support-ticket number                                                         
An App Area, unique name, description, and required settings                                        
D                                                                                                   
Where do you select the LLM to use for a particular modernization?                                  
While creating the App Area in X-Analysis                                                           
While reviewing Customer Portal transactions                                                        
During the Modernization Slice submission flow                                                      
After downloading the converted code                                                                
C                                                                                                   
How do you submit a Modernization Slice for conversion?                                             
Move it to the Customer Portal                                                                      
In the ready Slice, select Submit, and complete the choices                                         
Upload it as a new App Area                                                                         
Download it from Project Details                                                                    
B                                                                                                   
Where do you find the output after a Modernization Slice completes?                                 
From the completed Slice using its configured output option                                         
In the LLM API configuration page                                                                   
In the Customer Portal login history                                                                
In the original X-Analysis App Area                                                                 
A                                                                                                   
