package org.example;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class CommunityManager {
    private final Set<Long> members = new HashSet<>();

    public boolean addMember(Long userId) {
        return members.add(userId);
    }

    public boolean isMember(Long userId) {
        return members.contains(userId);
    }

    public int getCommunitySize() {
        return members.size();
    }

    public Set<Long> getAllMembers() {
        return Collections.unmodifiableSet(members);
    }
}
