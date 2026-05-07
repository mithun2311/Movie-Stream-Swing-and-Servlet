package servlet;

import database.DBConnection;

import java.io.IOException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String username =
                request.getParameter("username");

        String password =
                request.getParameter("password");

        try {

            Connection con =
                    DBConnection.getConnection();

            String query =
                    "SELECT * FROM users " +
                    "WHERE username=? AND password=?";

            PreparedStatement ps =
                    con.prepareStatement(query);

            ps.setString(1, username);

            ps.setString(2, password);

            ResultSet rs =
                    ps.executeQuery();

            // Login Success
            if (rs.next()) {

                response.sendRedirect(
                        "dashboard?user=" + username
                );

            }

            // Invalid Login
            else {

                response.getWriter().println(

                        "<html>" +

                        "<body style='font-family:Arial;text-align:center;margin-top:100px;'>" +

                        "<h2>Invalid Username or Password</h2>" +

                        "<br>" +

                        "<a href='index.html'>" +

                        "Back to Login" +

                        "</a>" +

                        "</body>" +

                        "</html>"
                );
            }

            con.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}