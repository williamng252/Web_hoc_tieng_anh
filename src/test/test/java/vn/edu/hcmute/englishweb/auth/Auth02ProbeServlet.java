package vn.edu.hcmute.englishweb.auth;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import vn.edu.hcmute.englishweb.service.SessionAuth;

/** Test deployment only: exercises the production filter mappings without a feature servlet. */
@WebServlet({"/profile/auth02-probe", "/api/auth02-probe", "/attempts/auth02-probe",
        "/admin/auth02-probe", "/api/admin/auth02-probe"})
public class Auth02ProbeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write("AUTH02_PROTECTED_OK:" + request.getSession(false)
                .getAttribute(SessionAuth.ATTR_USER_ID));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        doGet(request, response);
    }
}
