public class Video {
    private String title;
    private int viewCount;
    //constructor,getter,setter;

    public Video(String name){
        this.title=name;
        this.viewCount=0;
    }

    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }

    public int getViewCount() {
        return viewCount;
    }
}
