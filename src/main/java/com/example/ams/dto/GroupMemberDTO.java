package com.example.ams.dto;

/** Một thành viên trong nhóm của sinh viên (card My Group). */
public class GroupMemberDTO {
    private final String fullName;
    private final String username;
    private final boolean me;

    public GroupMemberDTO(String fullName, String username, boolean me) {
        this.fullName = fullName;
        this.username = username;
        this.me = me;
    }

    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public boolean isMe() { return me; }
}
