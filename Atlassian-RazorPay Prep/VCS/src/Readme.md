Version control system
Requirement 
CRUD files
Insert,delete,update contents of file.
Track versions/commit history.
return to specific version


The task was to implement a version control system similar to Git. The system needed to support:
Adding files for commits
Committing files
Creating different branches
Rolling back to previous commits
The interviewer emphasized the rollback feature and expected a thoughtful and efficient implementation of this functionality.


Model 
File - Name,size,Map<LineNo,LineContent> filecontent, Version.
Commit - int id/hash, Operations - Insert/delete/update particular line - Map<lineno, Linecontent> changes - 
Version - int number,
Service - applycommit/getversion -  
VCS System - create file.
VCSDTO - List<File>, Map<File,List<Commits>> commitMap;

Main - 
create File.
Add commmit to file - updated version of file.
print file - get file contents.

go to previous version - retriveversion(file,5commits back)



how to represent changes?
how to apply changes?

Functionalities - 
Flows - Local file to staging area - Add operation 
        Staging to remote  - commit operation.
