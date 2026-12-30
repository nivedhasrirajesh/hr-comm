package com.hrcommunication.dto;

import com.hrcommunication.entity.ResignationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class DashboardDtos {

    private DashboardDtos() {
    }

    public record DashboardResponse(int holidayCount, int eventCount, int announcementCount,
                                    List<ContentDtos.HolidayResponse> holidays,
                                    List<ContentDtos.EventResponse> events,
                                    List<ContentDtos.AnnouncementResponse> announcements,
                                    ContentDtos.ThoughtResponse thought,
                                    ResignationDtos.ResignationResponse resignation,
                                    long pendingTeamRequests) {
    }

    public record HrDashboardResponse(long employeeCount, int upcomingEventCount, long pendingResignationCount,
                                      int activeAnnouncementCount, Map<ResignationStatus, Long> resignationSummary,
                                      List<ActivityItem> recentActivity) {
    }

    public record ActivityItem(String type, String text, String link, LocalDateTime at) {
    }
}
