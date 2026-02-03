Design Facebook (LLD) :
Implement the below APIs
public void post(int userId, int postId);
public void follow(int followerId, int followeeId);
public void unfollow(int followerId, int followeeId);
public List<Integer> getNewsFeed(int userId);
public List<Integer> getNewsFeedPaginated(Integer userId, Integer pageNumber);
public void deletePost(int postId);

CQ-:


FB
Map<User,SortedSet<Post>> postMap
Map<User,Set<User>> followMap
Map<User,Set<User>> followeeMap

User - id,name
Post - id,title,userid.

FeedService

FeedGenerationStrategy


Main - post()

Functionality
public void post(int userId, int postId);
public void follow(int followerId, int followeeId);
public void unfollow(int followerId, int followeeId);
public List<Integer> getNewsFeed(int userId);
fetch list of all followees and fetch last 2 posts for each of them.

public List<Integer> getNewsFeedPaginated(Integer userId, Integer pageNumber);
pagination strategy?

public void deletePost(int postId);

Design choices
Should the feed be pull-based (fetched on demand) or push-based (precomputed per user)?
Pagination strategy?


Optimisation?
store feed of users so that after second call it is kind of cached.

