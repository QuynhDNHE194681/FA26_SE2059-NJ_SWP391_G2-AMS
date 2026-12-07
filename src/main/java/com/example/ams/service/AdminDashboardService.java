package com.example.ams.service;

import com.example.ams.dao.AdminDashboardDAO;
import com.example.ams.dto.ActivityDTO;
import com.example.ams.dto.AdminDashboardDTO;

import java.sql.SQLException;
import java.util.List;

public class AdminDashboardService {

    private static final int RECENT_LIMIT = 8;

    private final AdminDashboardDAO dao = new AdminDashboardDAO();

    public AdminDashboardDTO getStats() throws SQLException {
        return dao.loadStats();
    }

    public List<ActivityDTO> getRecentActivities() throws SQLException {
        return dao.findRecentActivities(RECENT_LIMIT);
    }
}
