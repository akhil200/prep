public class Subscriber {
    private String name;

    public Subscriber(String name) {
        this.name=name;
    }

    public void notify(String message,Video video){
        video.setViewCount(video.getViewCount()+1);
        System.out.println(message);
        System.out.println("Watched the video");
    }
}
