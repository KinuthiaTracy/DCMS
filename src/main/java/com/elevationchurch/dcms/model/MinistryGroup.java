package com.elevationchurch.dcms.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ministry_groups")
public class MinistryGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long groupId;

    private String groupName; // e.g., "Youth Choir"
    private String leaderName; // e.g., "Jane Doe"
    private String meetingSchedule; // e.g., "Saturdays at 4:00 PM"
    private String description; 

    // --- GETTERS AND SETTERS ---
    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getLeaderName() { return leaderName; }
    public void setLeaderName(String leaderName) { this.leaderName = leaderName; }

    public String getMeetingSchedule() { return meetingSchedule; }
    public void setMeetingSchedule(String meetingSchedule) { this.meetingSchedule = meetingSchedule; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}