package com.polycafe.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("pageTitle", "Trang chủ - PolyCafe");
        req.setAttribute("pageHeading", "Trang chủ");
        req.setAttribute("pageSubheading", "Giao diện nền (layout) - sẵn sàng bám theo Figma");
        req.setAttribute("activeMenu", "home");
        req.setAttribute("body", "/WEB-INF/views/home-body.jsp");
        req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
    }
}
