import java.util.ArrayList;
import java.util.List;

public class Channel {
    private String channelName;
    private List<Subscriber> subscribers;

    public Channel(String name){
        this.subscribers=new ArrayList<>();
        this.channelName=name;
    }

    public void uploadVideo(){
        Video video = new Video("Vines Video");
        for(Subscriber subscriber:subscribers){
            subscriber.notify("New Video uploaded",video);
        }
    }

    public List<Subscriber> getSubscribers() {
        return subscribers;
    }

    public void addSubscriber(Subscriber subscriber){
        this.subscribers.add(subscriber);
    }

    public void add(Subscriber sub){
        this.subscribers.add(sub);
    }
}
