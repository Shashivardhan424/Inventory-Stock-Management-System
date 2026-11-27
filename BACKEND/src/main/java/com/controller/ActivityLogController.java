
package com.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.model1.ActivityLog;
import com.model2.ActivityLogDesign;
import com.model3.ActivityLogImplement;


public class ActivityLogController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            ActivityLogDesign design = new ActivityLogImplement();

            List<ActivityLog> logs = design.getAllActivities();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            for (ActivityLog log : logs) {

                if (!first) {
                    json.append(",");
                }

                first = false;

                json.append("{")
                    .append("\"id\":").append(log.getActivity_id()).append(",")
                    .append("\"userId\":").append(log.getUser_id()).append(",")
                    .append("\"username\":\"")
                    .append(escape(log.getUsername())).append("\",")
                    .append("\"action\":\"")
                    .append(escape(log.getAction())).append("\",")
                    .append("\"module\":\"")
                    .append(escape(log.getModule())).append("\",")
                    .append("\"description\":\"")
                    .append(escape(log.getDescription())).append("\",")
                    .append("\"date\":\"")
                    .append(escape(String.valueOf(log.getActivity_date())))
                    .append("\"")
                    .append("}");
            }

            json.append("]");

            response.getWriter().write(json.toString());

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().write(
                "{\"error\":\"Unable to load activity logs\"}"
            );
        }
    }

    private String escape(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
}


