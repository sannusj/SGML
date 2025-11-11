package usco.edu.co.SGML.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String dashboard(){return "dashboard";}
    @GetMapping("/tickets")
    public String tickets(){return "tickets";}
    @GetMapping("/tickets/nuevo")
    public String ticketForm(){return "ticket-form";}
    @GetMapping("/ordenes")
    public String ordenes(){return "ordenes";}
    @GetMapping("/preventivos")
    public String preventivos(){return "preventivos";}
    @GetMapping("/reportes")
    public String reportes(){return "reportes-dashboard";}
    @GetMapping("/notificaciones")
    public String notificaciones(){return "notificaciones";}
    @GetMapping("/tickets/{id}")
    public String ticketDetalle(){return "ticket-detail";}

    @GetMapping(value = "/login", produces = "text/html")
    public String login(){
        return "login"; // plantilla en minúsculas para evitar problemas de resolución
    }
}
