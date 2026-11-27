package com.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.model1.User;
import com.model3.UserImplement;
public class UserController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if (action == null || action.trim().isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Action is required");
            return;
        }

        UserImplement ui = new UserImplement();

        // REGISTER
        if (action.equals("register")) {

            String username = request.getParameter("username");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String confirmPassword =
                    request.getParameter("confirmPassword");

            if (username == null || email == null
                    || password == null || confirmPassword == null
                    || username.trim().isEmpty()
                    || email.trim().isEmpty()
                    || password.isEmpty()
                    || confirmPassword.isEmpty()) {

                response.sendRedirect(
                        "http://127.0.0.1:5500/register.html?error=empty");
                return;
            }

            if (!password.equals(confirmPassword)) {
                response.sendRedirect(
                        "http://127.0.0.1:5500/register.html?error=password");
                return;
            }

            User user = new User();

            user.setUsername(username.trim());
            user.setEmail(email.trim());
            user.setPassword(password);
            user.setRole("USER");
            user.setStatus("ACTIVE");

            boolean registered = ui.addUser(user);

            if (registered) {
                response.sendRedirect(
                        "http://127.0.0.1:5500/login.html?registered=success");
            } else {
                response.sendRedirect(
                        "http://127.0.0.1:5500/register.html?error=failed");
            }
        }

        // LOGIN
        else if (action.equals("login")) {

            String username = request.getParameter("username");
            String password = request.getParameter("password");

            if (username == null || password == null
                    || username.trim().isEmpty()
                    || password.isEmpty()) {

                response.sendRedirect(
                        "http://127.0.0.1:5500/login.html?error=empty");
                return;
            }

            User user = ui.login(username.trim(), password);

            if (user != null) {

                HttpSession session = request.getSession(true);

                session.setAttribute("user_id", user.getUser_id());
                session.setAttribute("username", user.getUsername());
                session.setAttribute("role", user.getRole());

                response.sendRedirect(
                        "http://127.0.0.1:5500/dashboard.html?username="
                        + URLEncoder.encode(user.getUsername(), "UTF-8"));

            } else {
                response.sendRedirect(
                        "http://127.0.0.1:5500/login.html?error=invalid");
            }
        }

        // LOGOUT
        else if (action.equals("logout")) {

            HttpSession session = request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            response.sendRedirect(
                    "http://127.0.0.1:5500/login.html?logout=success");
        }
                
       
     // VIEW ALL USERS
     else if (action.equals("viewUsers")) {

         HttpSession session = request.getSession(false);

         if (session == null
                 || session.getAttribute("user_id") == null
                 || !"ADMIN".equals(session.getAttribute("role"))) {

             response.sendError(
                     HttpServletResponse.SC_FORBIDDEN,
                     "Admin access required");
             return;
         }

         List<User> users = ui.getAllUsers();

         request.setAttribute("usersList", users);

         request.getRequestDispatcher("/ViewUsers.jsp")
                .forward(request, response);
     }
    

        
        
        
        // INVALID ACTION
        else {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid action");
        }
    }
}