package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.service.DevelopmentData;

@WebListener
public class PersistenceListener implements ServletContextListener {
    public static final String DATABASE_ATTRIBUTE = DBUtil.class.getName();

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        DBUtil database = null;
        try {
            database = DBUtil.start();
            DevelopmentData.initialize(database);
            context.setAttribute(DATABASE_ATTRIBUTE, database);
        } catch (RuntimeException failure) {
            if (database != null) {
                try {
                    database.close();
                } catch (RuntimeException closeFailure) {
                    failure.addSuppressed(closeFailure);
                }
            }
            context.log("JPA database initialization failed", failure);
            throw new IllegalStateException("Cannot initialize persistence");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        if (context.getAttribute(DATABASE_ATTRIBUTE) instanceof DBUtil database) {
            context.removeAttribute(DATABASE_ATTRIBUTE);
            database.close();
        }
    }
}
