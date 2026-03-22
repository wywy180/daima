package com.example.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class SessionManager {
    public static final String USER_ID = "user_id";
    public static final String USERNAME = "username";
    public static final String USER_ROLE = "user_role";

    public static void login(HttpServletRequest req, int userId, String username, String role) {
        HttpSession session = req.getSession(true);
        session.setAttribute(USER_ID, userId);
        session.setAttribute(USERNAME, username);
        session.setAttribute(USER_ROLE, role);
    }

    public static void logout(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public static boolean isLoggedIn(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute(USER_ID) != null;
    }

    public static int getUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (int) session.getAttribute(USER_ID) : -1;
    }

    public static String getUsername(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (String) session.getAttribute(USERNAME) : null;
    }

    public static String getUserRole(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (String) session.getAttribute(USER_ROLE) : null;
    }

    public static boolean isAdmin(HttpServletRequest req) {
        String role = getUserRole(req);
        return "admin".equals(role);
    }
}
