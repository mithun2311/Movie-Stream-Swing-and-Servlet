package servlet;

import database.DBConnection;
import gui.HistoryMovie;

import java.io.IOException;
import java.io.PrintWriter;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import java.util.ArrayList;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/history")
public class HistoryServlet extends HttpServlet {

    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String username =
                request.getParameter("user");

        String sort =
                request.getParameter("sort");

        String filter =
                request.getParameter("filter");

        response.setContentType("text/html");

        PrintWriter out =
                response.getWriter();

        ArrayList<HistoryMovie> historyList =
                new ArrayList<>();

        try {

            Connection con =
                    DBConnection.getConnection();

            Statement stmt =
                    con.createStatement();

            ResultSet rs =
                    stmt.executeQuery(
                            "SELECT * FROM history " +
                            "WHERE username='" +
                            username +
                            "'"
                    );

            while (rs.next()) {

                String title =
                        rs.getString("title");

                String genre =
                        rs.getString("genre");

                double rating =
                        rs.getDouble("rating");

                int year =
                        rs.getInt("year");

                String watchedTime =
                        rs.getString("watched_time");

                String imagePath =
                        rs.getString("image");

                HistoryMovie movie =
                        new HistoryMovie(
                                title,
                                genre,
                                rating,
                                year,
                                watchedTime,
                                imagePath
                        );

                historyList.add(movie);
            }

            // Comparator Sorting
            if ("rating".equals(sort)) {

                historyList.sort(
                        HistoryMovie.ratingComparator
                );

            } else {

                historyList.sort(
                        HistoryMovie.yearComparator
                );
            }

            // HTML START
            out.println("" +

                    "<html>" +

                    "<head>" +

                    "<title>Watch History</title>" +

                    "<style>" +

                    "body{" +
                    "font-family:Arial;" +
                    "background:#f2f2f2;" +
                    "}" +

                    ".top{" +
                    "text-align:center;" +
                    "margin:20px;" +
                    "}" +

                    ".movies{" +
                    "display:flex;" +
                    "flex-wrap:wrap;" +
                    "justify-content:center;" +
                    "gap:20px;" +
                    "}" +

                    ".card{" +
                    "width:250px;" +
                    "background:white;" +
                    "padding:15px;" +
                    "border-radius:10px;" +
                    "box-shadow:0px 0px 10px gray;" +
                    "text-align:center;" +
                    "}" +

                    "img{" +
                    "width:200px;" +
                    "height:250px;" +
                    "border-radius:10px;" +
                    "}" +

                    "a{" +
                    "padding:10px;" +
                    "background:black;" +
                    "color:white;" +
                    "text-decoration:none;" +
                    "margin:5px;" +
                    "display:inline-block;" +
                    "}" +

                    "</style>" +

                    "</head>" +

                    "<body>"
            );

            // TOP SECTION
            out.println(

                    "<div class='top'>" +

                    "<h1>" +
                    username +
                    " Watch History</h1>" +

                    "<a href='history?user=" +
                    username +
                    "&sort=rating'>Sort by Rating</a>" +

                    "<a href='history?user=" +
                    username +
                    "&sort=year'>Sort by Year</a>" +

                    "<a href='history?user=" +
                    username +
                    "&filter=high'>Rating > 8</a>" +

                    "<a href='dashboard?user=" +
                    username +
                    "'>Back to Dashboard</a>" +

                    "<a href='index.html'>Logout</a>" +

                    "</div>"
            );

            // MOVIES
            out.println("<div class='movies'>");

            for (HistoryMovie movie : historyList) {

                // Filter Logic
                if ("high".equals(filter)) {

                    if (movie.rating <= 8.0) {

                        continue;
                    }
                }

                out.println(

                        "<div class='card'>" +

                        "<img src='" +
                        movie.imagePath +
                        "'><br><br>" +

                        movie.toString() +

                        "<br><br>" +

                        "</div>"
                );
            }

            out.println("</div>");

            out.println("</body></html>");

            con.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}