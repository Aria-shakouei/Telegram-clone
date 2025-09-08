package telegram.finalproject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Channel extends Chat {

    private String channelName;
    private final UUID ownerId;
    private List<User> subscribers;

    public Channel(String channelName, User owner) {
        super();
        this.channelName = channelName;
        this.ownerId = owner.getUserId();
        this.subscribers = new ArrayList<>();
        this.subscribers.add(owner); // صاحب کانال به طور خودکار عضو است
    }

    public void addSubscriber(User user) {
        if (!subscribers.contains(user)) {
            subscribers.add(user);
        }
    }

    public void removeSubscriber(User user) {
        subscribers.remove(user);
    }

    // Getters and Setters
    public String getChannelName() {
        return channelName;
    }

    public List<User> getSubscribers() {
        return subscribers;
    }

    public UUID getOwnerId() {
        return ownerId;
    }
}
