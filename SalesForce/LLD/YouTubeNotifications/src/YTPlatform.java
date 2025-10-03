public class YTPlatform {

    private Channel channel;

    public YTPlatform(){
    }

    public void createChannel(){
        channel = new Channel("BB");
        Subscriber subscriber1=new Subscriber("ABC");
        Subscriber subscriber2=new Subscriber("zxc");
        channel.addSubscriber(subscriber1);
        channel.addSubscriber(subscriber2);
    }

    public void uploadVideo(){
        channel.uploadVideo();
    }

}
