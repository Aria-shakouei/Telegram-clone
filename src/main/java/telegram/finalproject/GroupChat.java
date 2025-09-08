package telegram.finalproject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class GroupChat extends Chat {

    private String groupName;
    private final UUID creatorId;
    private List<User> members;

    public GroupChat(String groupName, User creator) {
        super();
        this.groupName = groupName;
        this.creatorId = creator.getUserId();
        this.members = new ArrayList<>();
        this.members.add(creator);
    }

    public void addMember(User user) {
        if (!members.contains(user)) {
            members.add(user);
        }
    }

    public void removeMember(User user) {
        members.remove(user);
    }

    // Getters and Setters
    public String getGroupName() {
        return groupName;
    }

    public List<User> getMembers() {
        return members;
    }
}
