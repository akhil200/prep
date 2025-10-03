file - name, content.
Commit - Parent commit, Map<String,File>
StagingArea - Map<String,File>
Repo - Map<branchname,branch> branches, StagingArea , Current Branch.
Branch - name, HeadCommit.

Committing files
Creating different branches
Rolling back to previous commits

VCS - initialise repo with "main" branch and default commit with empty files.
Main 
addfile - create file and add it to staginarea.
commit = get head commit of current branch and merge changes present in staging area. create and return new commit.
createbranch -new Branch(name,currentbranch.headcommit); 
checkout branch - clear staging area and set current branch.
rollback - get current branch , get branch head commit- traverse to input commit id - set head of branch as that commit and clear the staging area.

print files - get commit head of the current branch and print all the file contents.
diff - get 2 commits - compare the file contents.

