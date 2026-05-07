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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String username =
                request.getParameter("username");

        String password =
                request.getParameter("password");

        response.setContentType("text/html");

        try {

            Connection con =
                    DBConnection.getConnection();

            // CHECK EXISTING USER
            String checkQuery =
                    "SELECT * FROM users WHERE username=?";

            PreparedStatement checkPs =
                    con.prepareStatement(checkQuery);

            checkPs.setString(1, username);

            ResultSet rs =
                    checkPs.executeQuery();

            // USER ALREADY EXISTS
            if (rs.next()) {

                response.getWriter().println(

                        "<html>" +

                        "<body style='font-family:Arial;text-align:center;margin-top:100px;'>" +

                        "<h2>User Already Registered</h2>" +

                        "<br>" +

                        "<a href='index.html'>" +

                        "Back" +

                        "</a>" +

                        "</body>" +

                        "</html>"
                );

            }

            // NEW USER
            else {

                String insertQuery =
                        "INSERT INTO users(username, password) VALUES(?,?)";

                PreparedStatement insertPs =
                        con.prepareStatement(insertQuery);

                insertPs.setString(1, username);

                insertPs.setString(2, password);

                insertPs.executeUpdate();

                response.getWriter().println(

                        "<html>" +

                        "<body style='font-family:Arial;text-align:center;margin-top:100px;'>" +

                        "<h2>Registration Successful</h2>" +

                        "<br>" +

                        "<a href='index.html'>" +

                        "Login Now" +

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