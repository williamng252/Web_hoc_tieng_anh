package vn.edu.hcmute.englishweb.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        request.setAttribute("pageTitle", "ListenLab | Luyện nghe và chép chính tả tiếng Anh");
        request.setAttribute("activePage", "home");
        request.setAttribute("previewMode", Boolean.TRUE);
        request.setAttribute("guestPreview", Boolean.TRUE);
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
