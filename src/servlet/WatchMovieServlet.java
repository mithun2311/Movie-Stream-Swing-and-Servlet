package servlet;

import database.DBConnection;

import java.io.IOException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/watch")
public class WatchMovieServlet extends HttpServlet {

    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String username =
                request.getParameter("user");

        String title =
                request.getParameter("title");

        try {

            Connection con =
                    DBConnection.getConnection();

            // Get Movie Details
            String movieQuery =
                    "SELECT * FROM movies WHERE title=?";

            PreparedStatement moviePs =
                    con.prepareStatement(movieQuery);

            moviePs.setString(1, title);

            ResultSet movieRs =
                    moviePs.executeQuery();

            if (movieRs.next()) {

                String genre =
                        movieRs.getString("genre");

                double rating =
                        movieRs.getDouble("rating");

                int year =
                        movieRs.getInt("year");

                String image =
                        movieRs.getString("image");

                String watchedTime =
                        LocalDateTime.now()
                        .format(
                                DateTimeFormatter.ofPattern(
                                        "dd-MM-yyyy HH:mm:ss"
                                )
                        );

                // Check Existing History
                String checkQuery =
                        "SELECT * FROM history " +
                        "WHERE username=? AND title=?";

                PreparedStatement checkPs =
                        con.prepareStatement(checkQuery);

                checkPs.setString(1, username);

                checkPs.setString(2, title);

                ResultSet checkRs =
                        checkPs.executeQuery();

                // Already Watched -> UPDATE TIME
                if (checkRs.next()) {

                    String updateQuery =
                            "UPDATE history " +
                            "SET watched_time=? " +
                            "WHERE username=? AND title=?";

                    PreparedStatement updatePs =
                            con.prepareStatement(updateQuery);

                    updatePs.setString(1, watchedTime);

                    updatePs.setString(2, username);

                    updatePs.setString(3, title);

                    updatePs.executeUpdate();

                }

                // New Watch -> INSERT
                else {

                    String insertQuery =
                            "INSERT INTO history " +
                            "(username, title, genre, rating, year, watched_time, image) " +
                            "VALUES(?,?,?,?,?,?,?)";

                    PreparedStatement insertPs =
                            con.prepareStatement(insertQuery);

                    insertPs.setString(1, username);

                    insertPs.setString(2, title);

                    insertPs.setString(3, genre);

                    insertPs.setDouble(4, rating);

                    insertPs.setInt(5, year);

                    insertPs.setString(6, watchedTime);

                    insertPs.setString(7, image);

                    insertPs.executeUpdate();
                }
            }

            con.close();

            // Redirect Back
            response.sendRedirect(
                    "dashboard?user=" + username
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}